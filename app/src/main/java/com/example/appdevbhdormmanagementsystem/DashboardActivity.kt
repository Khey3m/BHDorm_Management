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

class DashboardActivity : AppCompatActivity() {
    private lateinit var tvTotalTenants: TextView
    private lateinit var tvRoomsAvailable: TextView
    private lateinit var tvPaymentsDue: TextView
    private lateinit var db: AppDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_dashboard)
        
        db = AppDatabase.getDatabase(this)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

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
        lifecycleScope.launch {
            val tenants = db.tenantDao().getAllTenants()
            val rooms = db.roomDao().getAllRooms()
            val payments = db.paymentDao().getAllPayments()

            tvTotalTenants.text = tenants.size.toString()
            tvRoomsAvailable.text = rooms.count { it.status == "Available" }.toString()
            tvPaymentsDue.text = payments.count { it.status == "Due" }.toString()
        }
    }
}