package com.example.appdevbhdormmanagementsystem

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton
import com.google.android.material.tabs.TabLayout

class CheckInOutActivity : AppCompatActivity() {
    private lateinit var tabLayout: TabLayout
    private lateinit var checkInOutLayout: View
    private lateinit var reservationsLayout: View
    private lateinit var fabCheckIn: ExtendedFloatingActionButton
    private lateinit var fabReserve: ExtendedFloatingActionButton

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_check_in_out)
        
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        tabLayout = findViewById(R.id.tabLayout)
        checkInOutLayout = findViewById(R.id.checkInOutLayout)
        reservationsLayout = findViewById(R.id.reservationsLayout)
        fabCheckIn = findViewById(R.id.fabCheckIn)
        fabReserve = findViewById(R.id.fabReserve)

        findViewById<ImageView>(R.id.btnBack).setOnClickListener { finish() }

        tabLayout.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab?) {
                if (tab?.position == 0) {
                    checkInOutLayout.visibility = View.VISIBLE
                    reservationsLayout.visibility = View.GONE
                    fabCheckIn.visibility = View.VISIBLE
                    fabReserve.visibility = View.GONE
                } else {
                    checkInOutLayout.visibility = View.GONE
                    reservationsLayout.visibility = View.VISIBLE
                    fabCheckIn.visibility = View.GONE
                    fabReserve.visibility = View.VISIBLE
                }
            }
            override fun onTabUnselected(tab: TabLayout.Tab?) {}
            override fun onTabReselected(tab: TabLayout.Tab?) {}
        })

        fabCheckIn.setOnClickListener {
            startActivity(Intent(this, ShortTermCheckInActivity::class.java))
        }

        fabReserve.setOnClickListener {
            startActivity(Intent(this, AddReservationActivity::class.java))
        }
        
        setupRecyclerViews()
    }

    private fun setupRecyclerViews() {
        val rvCheckInOut = findViewById<RecyclerView>(R.id.rvCheckInOut)
        rvCheckInOut.layoutManager = LinearLayoutManager(this)
        // Set adapter for check-in/out records
        
        val rvReservations = findViewById<RecyclerView>(R.id.rvReservations)
        rvReservations.layoutManager = LinearLayoutManager(this)
        // Set adapter for reservations
    }
}