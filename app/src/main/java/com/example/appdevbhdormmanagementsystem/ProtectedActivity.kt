package com.example.appdevbhdormmanagementsystem

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity

object AuthSession { var signedIn = false }

open class ProtectedActivity : AppCompatActivity() {
    override fun setContentView(layoutResID: Int) { super.setContentView(layoutResID); fitSystemBars() }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (!AuthSession.signedIn) {
            startActivity(Intent(this, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK))
            finish()
        }
    }
}
