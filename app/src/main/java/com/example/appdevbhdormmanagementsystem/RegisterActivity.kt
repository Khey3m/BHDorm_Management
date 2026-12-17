package com.example.appdevbhdormmanagementsystem

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.appdevbhdormmanagementsystem.database.AppDatabase
import com.example.appdevbhdormmanagementsystem.security.AuthRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

class RegisterActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)
        fitSystemBars()
        val username = findViewById<EditText>(R.id.etRegUsername)
        val password = findViewById<EditText>(R.id.etRegPassword)
        val button = findViewById<Button>(R.id.btnConfirmRegister)
        findViewById<TextView>(R.id.btnBackToLogin).setOnClickListener { finish() }
        button.setOnClickListener {
            button.isEnabled = false
            lifecycleScope.launch {
                try {
                    AuthRepository(AppDatabase.getDatabase(this@RegisterActivity)).register(username.text.toString().trim(), password.text.toString())
                    password.text.clear()
                    Toast.makeText(this@RegisterActivity, "Account created. Sign in to continue.", Toast.LENGTH_LONG).show()
                    finish()
                } catch (e: CancellationException) { throw e }
                catch (e: IllegalArgumentException) { password.error = e.message }
                catch (_: Exception) { password.error = "Account could not be created. Try again." }
                finally { button.isEnabled = true }
            }
        }
    }
}
