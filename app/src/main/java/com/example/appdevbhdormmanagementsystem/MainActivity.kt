package com.example.appdevbhdormmanagementsystem

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.appdevbhdormmanagementsystem.database.AppDatabase
import com.example.appdevbhdormmanagementsystem.database.PortfolioSeeder
import com.example.appdevbhdormmanagementsystem.security.AuthRepository
import kotlinx.coroutines.launch
import kotlinx.coroutines.CancellationException

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        AuthSession.signedIn = false
        setContentView(R.layout.activity_main)
        fitSystemBars()
        if (BuildConfig.PORTFOLIO_DEMO) {
            findViewById<TextView>(R.id.authTitle).text = "BHDorm Demo"
            findViewById<TextView>(R.id.authIntro).text = "Fictional portfolio workspace. Changes stay in this separate demo app."
        }
        val username = findViewById<EditText>(R.id.etUsername)
        val password = findViewById<EditText>(R.id.etPassword)
        val login = findViewById<Button>(R.id.btnLogin)
        val register = findViewById<TextView>(R.id.btnRegister)
        val db = AppDatabase.getDatabase(this)
        login.isEnabled = !BuildConfig.PORTFOLIO_DEMO
        if (BuildConfig.PORTFOLIO_DEMO) {
            register.text = "Fill fictional demo login"
            register.setOnClickListener { username.setText("demo"); password.setText("PortfolioDemo!42") }
            lifecycleScope.launch {
                try { PortfolioSeeder.ensure(db); login.isEnabled = true }
                catch (e: CancellationException) { throw e }
                catch (_: Exception) { Toast.makeText(this@MainActivity, "Demo setup could not finish. Reopen the app.", Toast.LENGTH_LONG).show() }
            }
        } else register.setOnClickListener { startActivity(Intent(this, RegisterActivity::class.java)) }
        login.setOnClickListener {
            if (username.text.isBlank() || password.text.isBlank()) {
                password.error = "Enter your username and password."
                return@setOnClickListener
            }
            login.isEnabled = false
            login.text = "Signing in…"
            register.isEnabled = false
            lifecycleScope.launch {
                try {
                    if (AuthRepository(db).signIn(username.text.toString().trim(), password.text.toString())) {
                        AuthSession.signedIn = true
                        password.text.clear()
                        startActivity(Intent(this@MainActivity, DashboardActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK))
                        finish()
                    } else password.error = "Username or password is incorrect."
                } catch (e: CancellationException) { throw e }
                catch (_: Exception) { password.error = "Sign-in is unavailable. Try again." }
                finally { login.isEnabled = true; login.text = "Sign in"; register.isEnabled = true }
            }
        }
    }
}
