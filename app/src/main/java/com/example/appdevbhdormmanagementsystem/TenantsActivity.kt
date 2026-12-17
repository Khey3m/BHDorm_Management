package com.example.appdevbhdormmanagementsystem

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.appdevbhdormmanagementsystem.database.AppDatabase
import com.example.appdevbhdormmanagementsystem.database.TenantEntity
import com.google.android.material.floatingactionbutton.FloatingActionButton
import kotlinx.coroutines.launch

class TenantsActivity : AppCompatActivity() {
    private lateinit var adapter: TenantAdapter
    private lateinit var tvEmptyState: TextView
    private lateinit var db: AppDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_tenants)
        
        db = AppDatabase.getDatabase(this)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        tvEmptyState = findViewById(R.id.tvEmptyState)
        val rvTenants = findViewById<RecyclerView>(R.id.rvTenants)
        rvTenants.layoutManager = LinearLayoutManager(this)
        
        adapter = TenantAdapter(mutableListOf()) { tenant ->
            deleteTenant(tenant)
        }
        rvTenants.adapter = adapter

        findViewById<ImageView>(R.id.btnBack).setOnClickListener { finish() }

        val addIntent = Intent(this, AddTenantActivity::class.java)
        findViewById<ImageView>(R.id.btnAddTenant).setOnClickListener { startActivity(addIntent) }
        findViewById<FloatingActionButton>(R.id.fabAdd).setOnClickListener { startActivity(addIntent) }
    }

    override fun onResume() {
        super.onResume()
        updateList()
    }

    private fun updateList() {
        lifecycleScope.launch {
            val tenants = db.tenantDao().getAllTenants()
            val tenantList = tenants.map { 
                Tenant(it.id, it.name, it.roomNumber, it.contact, it.status)
            }.toMutableList()

            if (tenantList.isEmpty()) {
                tvEmptyState.visibility = View.VISIBLE
            } else {
                tvEmptyState.visibility = View.GONE
            }
            adapter.updateData(tenantList)
        }
    }

    private fun deleteTenant(tenant: Tenant) {
        lifecycleScope.launch {
            // Find the room and update its status
            val rooms = db.roomDao().getAllRooms()
            val room = rooms.find { it.number == tenant.roomNumber }
            if (room != null) {
                db.roomDao().insertRoom(room.copy(status = "Available"))
            }
            
            db.tenantDao().deleteTenant(TenantEntity(tenant.id, tenant.name, tenant.roomNumber, tenant.contact, tenant.status))
            updateList()
        }
    }
}