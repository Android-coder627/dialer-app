package com.mytechbro.dialer.activities

import android.annotation.SuppressLint
import android.content.Intent
import com.goodwy.commons.activities.BaseSplashActivity
import com.mytechbro.dialer.LoginActivity

@SuppressLint("CustomSplashScreen")
class SplashActivity : BaseSplashActivity() {

    override fun initActivity() {
        val prefs = getSharedPreferences("auth", MODE_PRIVATE)
        val token = prefs.getString("token", null)

        if (!token.isNullOrEmpty()) {
            // ✅ User already logged in
            startActivity(Intent(this, MainActivity::class.java))
        } else {
            // ❌ Not logged in
            startActivity(Intent(this, LoginActivity::class.java))
        }
        finish()
    }
}
