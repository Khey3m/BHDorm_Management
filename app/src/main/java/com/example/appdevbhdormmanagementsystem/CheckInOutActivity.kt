package com.example.appdevbhdormmanagementsystem

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.appdevbhdormmanagementsystem.database.AppDatabase
import com.example.appdevbhdormmanagementsystem.database.DormRepository
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton
import com.google.android.material.tabs.TabLayout
import androidx.appcompat.app.AlertDialog

class CheckInOutActivity : ProtectedActivity() {
    private val db by lazy { AppDatabase.getDatabase(this) }
    private lateinit var stays: RecordAdapter
    private lateinit var reservations: RecordAdapter
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (isFinishing) return
        setContentView(R.layout.activity_check_in_out)
        stays = RecordAdapter { row ->
            AlertDialog.Builder(this).setTitle("Check out this guest?").setMessage("Room availability will be updated. Payment history and any balance are retained.")
                .setNegativeButton("Cancel", null).setPositiveButton("Check out") { _, _ -> runAction { DormRepository(db).checkOut(row.id); refresh() } }.show()
        }
        reservations = RecordAdapter { row ->
            AlertDialog.Builder(this).setTitle("Complete this reservation?").setMessage("This records reservation completion only. Use Check-in to assign a short-term room.")
                .setNegativeButton("Cancel", null).setPositiveButton("Complete") { _, _ -> runAction { DormRepository(db).completeReservation(row.id); refresh() } }.show()
        }
        findViewById<RecyclerView>(R.id.rvCheckInOut).apply { layoutManager = LinearLayoutManager(this@CheckInOutActivity); adapter = stays }
        findViewById<RecyclerView>(R.id.rvReservations).apply { layoutManager = LinearLayoutManager(this@CheckInOutActivity); adapter = reservations }
        val stayLayout = findViewById<View>(R.id.checkInOutLayout)
        val reservationLayout = findViewById<View>(R.id.reservationsLayout)
        val checkIn = findViewById<ExtendedFloatingActionButton>(R.id.fabCheckIn)
        val reserve = findViewById<ExtendedFloatingActionButton>(R.id.fabReserve)
        findViewById<TabLayout>(R.id.tabLayout).addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab?) {
                val showStays = tab?.position == 0
                stayLayout.visibility = if (showStays) View.VISIBLE else View.GONE
                reservationLayout.visibility = if (showStays) View.GONE else View.VISIBLE
                checkIn.visibility = if (showStays) View.VISIBLE else View.GONE
                reserve.visibility = if (showStays) View.GONE else View.VISIBLE
            }
            override fun onTabUnselected(tab: TabLayout.Tab?) {}
            override fun onTabReselected(tab: TabLayout.Tab?) {}
        })
        checkIn.setOnClickListener { startActivity(Intent(this, ShortTermCheckInActivity::class.java)) }
        reserve.setOnClickListener { startActivity(Intent(this, AddReservationActivity::class.java)) }
        findViewById<ImageView>(R.id.btnBack).setOnClickListener { finish() }
    }
    override fun onResume() { super.onResume(); if (!isFinishing && ::stays.isInitialized) runAction { refresh() } }
    private suspend fun refresh() {
        val records = db.checkInOutDao().getAllRecords()
        val completed = records.filter { it.type == "Check-Out" }.map { it.stayId }.toSet()
        stays.update(records.asReversed().map {
            RecordRow(it.id, it.tenantName, "Room ${it.room} · ${it.type} · ${it.date}", if (it.type == "Check-In" && it.stayId.isNotBlank() && it.stayId !in completed) "Check out" else null)
        }, "No stays yet. Add a check-in to begin.")
        reservations.update(db.reservationDao().getAllReservations().asReversed().map {
            RecordRow(it.id, it.tenantName, "${it.contact} · ${it.date} · ${it.status}", if (it.status == "Pending") "Complete" else null)
        }, "No reservations yet.")
    }
}
