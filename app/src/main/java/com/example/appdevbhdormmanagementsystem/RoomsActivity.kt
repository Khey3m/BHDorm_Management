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

class RoomsActivity : ProtectedActivity() {
    private lateinit var adapter: RoomAdapter
    private lateinit var tvEmptyState: TextView
    private lateinit var db: AppDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (isFinishing) return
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
        runAction {
            val roomEntities = db.roomDao().getAllRooms()
            val rooms = roomEntities.map { 
                Room(it.id, it.number, it.status, it.monthlyRate, it.dailyRate, it.roomType,
                    db.roomDao().getRoomInventory(it.id).map { item -> RoomInventoryItem(item.name, item.quantity) }.toMutableList())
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
        androidx.appcompat.app.AlertDialog.Builder(this).setTitle("Delete room?").setMessage("Only unoccupied rooms without history or assignments can be deleted.")
            .setNegativeButton("Cancel", null).setPositiveButton("Delete") { _, _ -> runAction {
                com.example.appdevbhdormmanagementsystem.database.DormRepository(db).deleteRoom(room.id); updateList()
            } }.show()
    }
}
