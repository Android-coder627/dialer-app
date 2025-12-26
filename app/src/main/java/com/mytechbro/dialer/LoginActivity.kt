package com.mytechbro.dialer

import android.content.Intent
import android.os.Bundle
import android.view.animation.Animation
import android.view.animation.AnimationUtils
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.mytechbro.dialer.api.RetrofitClient
import com.mytechbro.dialer.activities.MainActivity
import com.mytechbro.dialer.activities.SplashActivity
import kotlinx.coroutines.launch
import com.mytechbro.dialer.model.LoginRequest


class LoginActivity : AppCompatActivity() {

    private lateinit var etEmail: EditText
    private lateinit var etPassword: EditText
    private lateinit var btnLogin: Button
    private lateinit var imgCall: ImageView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        etEmail = findViewById(R.id.etEmail)
        etPassword = findViewById(R.id.etPassword)
        btnLogin = findViewById(R.id.btnLogin)
        imgCall = findViewById(R.id.imgCall)

        val enterAnim = AnimationUtils.loadAnimation(this, R.anim.call_icon_enter)
        imgCall.startAnimation(enterAnim)

        enterAnim.setAnimationListener(object : Animation.AnimationListener {
            override fun onAnimationStart(animation: Animation?) {}

            override fun onAnimationEnd(animation: Animation?) {
                val pulseAnim =
                    AnimationUtils.loadAnimation(this@LoginActivity, R.anim.call_icon_pulse)
                imgCall.startAnimation(pulseAnim)
            }

            override fun onAnimationRepeat(animation: Animation?) {}
        })

        btnLogin.setOnClickListener {
            loginUser()
        }
    }

    private fun loginUser() {
        val email = etEmail.text.toString().trim()
        val password = etPassword.text.toString().trim()

        if (email.isEmpty()) {
            etEmail.error = "Email required"
            return
        }
        if (password.isEmpty()) {
            etPassword.error = "Password required"
            return
        }

        lifecycleScope.launch {
            try {
                val response = RetrofitClient.api.signin(
                    LoginRequest(email, password)
                )

                if (response.isSuccessful && response.body()?.success == true) {

                    // ✅ Save JWT Token
                    getSharedPreferences("auth", MODE_PRIVATE)
                        .edit()
                        .putString("token", response.body()?.token)
                        .apply()

                    val intent = Intent(this@LoginActivity, SplashActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    startActivity(intent)

                } else {
                    Toast.makeText(
                        this@LoginActivity,
                        response.body()?.message ?: "Login failed",
                        Toast.LENGTH_SHORT
                    ).show()
                }

            } catch (e: Exception) {
                Toast.makeText(
                    this@LoginActivity,
                    "Network Error",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }
}
