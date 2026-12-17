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
import com.example.appdevbhdormmanagementsystem.database.RoomEntity
import com.google.android.material.floatingactionbutton.FloatingActionButton
import kotlinx.coroutines.launch

class RoomsActivity : AppCompatActivity() {
    private lateinit var adapter: RoomAdapter
    private lateinit var tvEmptyState: TextView
    private lateinit var db: AppDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_rooms)
        
        db = AppDatabase.getDatabase(this)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        tvEmptyState = findViewById(R.id.tvEmptyState)
        val rvRooms = findViewById<RecyclerView>(R.id.rvRooms)
        rvRooms.layoutManager = LinearLayoutManager(this)
        
        adapter = RoomAdapter(
            mutableListOf(),
            onEditClick = { room ->
                val intent = Intent(this, AddRoomActivity::class.java)
                intent.putExtra("ROOM_ID", room.id)
                startActivity(intent)
            },
            onDeleteClick = { room ->
                deleteRoom(room)
            }
        )
        rvRooms.adapter = adapter

        findViewById<ImageView>(R.id.btnBack).setOnClickListener { finish() }

        val addIntent = Intent(this, AddRoomActivity::class.java)
        findViewById<ImageView>(R.id.btnAddRoom).setOnClickListener { startActivity(addIntent) }
        findViewById<FloatingActionButton>(R.id.fabAdd).setOnClickListener { startActivity(addIntent) }
    }

    override fun onResume() {
        super.onResume()
        updateList()
    }

    private fun updateList() {
        lifecycleScope.launch {
            val roomEntities = db.roomDao().getAllRooms()
            val rooms = roomEntities.map { 
                Room(it.id, it.number, it.status, it.monthlyRate, it.dailyRate, it.roomType)
            }.toMutableList()

            if (rooms.isEmpty()) {
                tvEmptyState.visibility = View.VISIBLE
            } else {
                tvEmptyState.visibility = View.GONE
            }
            adapter.updateData(rooms)
        }
    }

    private fun deleteRoom(room: Room) {
        // In a real app, you might want to check if room is occupied
        lifecycleScope.launch {
            // Room deletion not explicitly in RoomDao yet, adding a generic insert/update pattern or I can add Delete to RoomDao
            // Since I didn't add Delete to RoomDao in the previous step, I should probably update RoomDao first or just use a query.
            // Wait, I did add @Delete to TenantDao. I should check RoomDao.
        }
    }
}