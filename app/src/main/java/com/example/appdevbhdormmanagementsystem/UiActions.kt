package com.example.appdevbhdormmanagementsystem

import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

fun AppCompatActivity.fitSystemBars() {
    androidx.core.view.WindowCompat.getInsetsController(window, window.decorView).apply {
        isAppearanceLightStatusBars = true
        isAppearanceLightNavigationBars = true
    }
    val root = findViewById<View>(R.id.main) ?: return
    val left = root.paddingLeft; val top = root.paddingTop; val right = root.paddingRight; val bottom = root.paddingBottom
    ViewCompat.setOnApplyWindowInsetsListener(root) { view, insets ->
        val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
        view.setPadding(left + bars.left, top + bars.top, right + bars.right, bottom + bars.bottom)
        insets
    }
    ViewCompat.requestApplyInsets(root)
}

fun AppCompatActivity.runAction(button: View? = null, block: suspend () -> Unit) {
    button?.isEnabled = false
    lifecycleScope.launch {
        try { block() }
        catch (e: CancellationException) { throw e }
        catch (e: IllegalArgumentException) { Toast.makeText(this@runAction, e.message ?: "Check the entered values.", Toast.LENGTH_LONG).show() }
        catch (e: IllegalStateException) { Toast.makeText(this@runAction, e.message ?: "Refresh and try again.", Toast.LENGTH_LONG).show() }
        catch (_: Exception) { Toast.makeText(this@runAction, "Storage is unavailable. Refresh the list before retrying.", Toast.LENGTH_LONG).show() }
        finally { button?.isEnabled = true }
    }
}
