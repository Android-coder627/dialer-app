package com.mytechbro.dialer.services

import android.telecom.Call
import android.telecom.CallAudioState
import android.telecom.InCallService
import com.goodwy.commons.extensions.baseConfig
import com.goodwy.commons.extensions.canUseFullScreenIntent
import com.goodwy.commons.extensions.hasPermission
import com.goodwy.commons.helpers.PERMISSION_POST_NOTIFICATIONS
import com.mytechbro.dialer.activities.CallActivity
import com.mytechbro.dialer.extensions.config
import com.mytechbro.dialer.extensions.isOutgoing
import com.mytechbro.dialer.extensions.keyguardManager
import com.mytechbro.dialer.extensions.powerManager
import com.mytechbro.dialer.helpers.*
import com.mytechbro.dialer.models.Events
import com.mytechbro.dialer.recording.CallRecorder
import com.mytechbro.dialer.recording.RecordingIndicator
import org.greenrobot.eventbus.EventBus
import android.media.AudioManager
import com.mytechbro.dialer.deviceowner.DeviceOwnerHelper

class CallService : InCallService() {

    private val context = this
    private val callNotificationManager by lazy { CallNotificationManager(this) }

    // 🔴 Recorder instance
    private var callRecorder: CallRecorder? = null
    private var recordingStarted = false  // 🔹 flag
    private var recordingStopped = false  // 🔹 flag


    private val callListener = object : Call.Callback() {
        override fun onStateChanged(call: Call, state: Int) {
            super.onStateChanged(call, state)

            when (state) {
                Call.STATE_ACTIVE, Call.STATE_DIALING -> {

                    // ✅ Check if app is device owner
                    if (!DeviceOwnerHelper.isDeviceOwner(context)) {
                        logE("CALL_REC", "❌ Not a device owner. Call recording blocked by system.")
                        RecordingIndicator.showBlocked(context)
                        return
                    }

                    if (!recordingStarted) {
                        enableSpeaker() // optional speaker fallback
                        if (callRecorder == null) callRecorder = CallRecorder(context)

                        val started = callRecorder?.start() ?: false
                        if (started) {
                            RecordingIndicator.showRecording(context)
                            recordingStarted = true
                            recordingStopped = false
                        } else {
                            RecordingIndicator.hide(context)
                            RecordingIndicator.showBlocked(context)
                            recordingStarted = false
                        }
                    }
                }

                Call.STATE_DISCONNECTED, Call.STATE_DISCONNECTING -> {
                    stopRecordingIfNeeded()
                }
            }
            // ⬇️ Existing notification logic
            if (state == Call.STATE_DISCONNECTED || state == Call.STATE_DISCONNECTING) {
                callNotificationManager.cancelNotification()
            } else {
                callNotificationManager.setupNotification()
            }

                if (baseConfig.flashForAlerts) {
                MyCameraImpl.newInstance(context).stopSOS()
            }
        }
    }

    override fun onCallAdded(call: Call) {
        super.onCallAdded(call)

        CallManager.onCallAdded(call)
        CallManager.inCallService = this
        call.registerCallback(callListener)

        val isOutgoing = call.isOutgoing()
        val isIncoming = !isOutgoing
        val isDeviceLocked = !powerManager.isInteractive || keyguardManager.isDeviceLocked

        val lowPriority = when {
            isDeviceLocked -> false
            isIncoming && !isDeviceLocked -> config.showIncomingCallsFullScreen
            else -> true
        }

        callNotificationManager.setupNotification(lowPriority)

        if (
            lowPriority ||
            !hasPermission(PERMISSION_POST_NOTIFICATIONS) ||
            !canUseFullScreenIntent()
        ) {
            try {
                val needSelectSIM = isOutgoing && call.details.accountHandle == null
                startActivity(CallActivity.getStartIntent(this, needSelectSIM = needSelectSIM))
            } catch (_: Exception) {
                callNotificationManager.setupNotification()
            }
        }
    }

    override fun onCallRemoved(call: Call) {
        super.onCallRemoved(call)
        call.unregisterCallback(callListener)

        stopRecordingIfNeeded()

        val wasPrimaryCall = call == CallManager.getPrimaryCall()
        CallManager.onCallRemoved(call)
        EventBus.getDefault().post(Events.RefreshCallLog)

        if (CallManager.getPhoneState() == NoCall) {
            CallManager.inCallService = null
            callNotificationManager.cancelNotification()
        } else {
            callNotificationManager.setupNotification()
            if (wasPrimaryCall) {
                startActivity(CallActivity.getStartIntent(this))
            }
        }

        if (baseConfig.flashForAlerts) {
            MyCameraImpl.newInstance(this).stopSOS()
        }
    }

    override fun onCallAudioStateChanged(audioState: CallAudioState?) {
        super.onCallAudioStateChanged(audioState)
        audioState?.let { CallManager.onAudioStateChanged(it) }
    }

    override fun onSilenceRinger() {
        super.onSilenceRinger()
        if (baseConfig.flashForAlerts) MyCameraImpl.newInstance(this).stopSOS()
    }

    override fun onDestroy() {
        super.onDestroy()
        callNotificationManager.cancelNotification()

        stopRecordingIfNeeded()

        if (baseConfig.flashForAlerts) MyCameraImpl.newInstance(this).stopSOS()
    }

    private fun logE(tag: String, msg: String) {
        android.util.Log.e(tag, msg)
    }

    private fun stopRecordingIfNeeded() {
        if (!recordingStopped) {
            callRecorder?.stop()
            callRecorder = null
            RecordingIndicator.hide(context)
            recordingStopped = true
            recordingStarted = false
        }
    }

    private fun enableSpeaker() {
        try {
            val audioManager = getSystemService(AUDIO_SERVICE) as AudioManager
            audioManager.mode = AudioManager.MODE_IN_CALL
            audioManager.isSpeakerphoneOn = true
        } catch (e: Exception) {
            android.util.Log.e("CALL_REC", "Failed to enable speaker", e)
        }
    }
}
