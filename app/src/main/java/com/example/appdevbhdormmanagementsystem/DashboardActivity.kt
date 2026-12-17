package com.example.appdevbhdormmanagementsystem

import android.content.Intent
import android.os.Bundle
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.appdevbhdormmanagementsystem.database.AppDatabase
import kotlinx.coroutines.launch

class DashboardActivity : ProtectedActivity() {
    private lateinit var tvTotalTenants: TextView
    private lateinit var tvRoomsAvailable: TextView
    private lateinit var tvPaymentsDue: TextView
    private lateinit var db: AppDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (isFinishing) return
        enableEdgeToEdge()
        setContentView(R.layout.activity_dashboard)
        
        db = AppDatabase.getDatabase(this)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        findViewById<android.widget.Button>(R.id.btnSignOut).setOnClickListener {
            AuthSession.signedIn = false
            startActivity(Intent(this, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)); finish()
        }
        if (BuildConfig.PORTFOLIO_DEMO) findViewById<TextView>(R.id.dashboardTitle).text = "BHDorm · Demo"
        tvTotalTenants = findViewById(R.id.tvTotalTenants)
        tvRoomsAvailable = findViewById(R.id.tvRoomsAvailable)
        tvPaymentsDue = findViewById(R.id.tvPaymentsDue)

        findViewById<LinearLayout>(R.id.btnTenants).setOnClickListener {
            startActivity(Intent(this, TenantsActivity::class.java))
        }

        findViewById<LinearLayout>(R.id.btnRooms).setOnClickListener {
            startActivity(Intent(this, RoomsActivity::class.java))
        }

        findViewById<LinearLayout>(R.id.btnPayments).setOnClickListener {
            startActivity(Intent(this, PaymentsActivity::class.java))
        }

        findViewById<LinearLayout>(R.id.btnInventory).setOnClickListener {
            startActivity(Intent(this, InventoryActivity::class.java))
        }

        findViewById<LinearLayout>(R.id.btnCheckInOut).setOnClickListener {
            startActivity(Intent(this, CheckInOutActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        updateStats()
    }

    private fun updateStats() {
        runAction {
            val tenants = db.tenantDao().getAllTenants()
            val rooms = db.roomDao().getAllRooms()
            val payments = db.paymentDao().getAllPayments()

            tvTotalTenants.text = tenants.size.toString()
            tvRoomsAvailable.text = rooms.count { it.status == "Available" }.toString()
            tvPaymentsDue.text = payments.count { com.example.appdevbhdormmanagementsystem.domain.PaymentTotals.forRecord(it, db.paymentDao().transactionsFor(it.id)).status != "Paid" }.toString()
        }
    }
}
