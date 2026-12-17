package com.example.appdevbhdormmanagementsystem

import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.appdevbhdormmanagementsystem.database.AppDatabase
import com.example.appdevbhdormmanagementsystem.database.RoomEntity
import kotlinx.coroutines.launch
import java.util.UUID

class AddRoomActivity : AppCompatActivity() {
    private var roomId: String? = null
    private lateinit var db: AppDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_add_room)
        
        db = AppDatabase.getDatabase(this)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val etRoomNumber = findViewById<EditText>(R.id.etRoomNumber)
        val spRoomType = findViewById<Spinner>(R.id.spRoomType)
        val etMonthlyRate = findViewById<EditText>(R.id.etMonthlyRate)
        val etDailyRate = findViewById<EditText>(R.id.etDailyRate)
        val tvDailyRateLabel = findViewById<TextView>(R.id.tvDailyRateLabel)
        val btnSave = findViewById<Button>(R.id.btnSave)

        // Setup Room Type Spinner
        val types = listOf("Long-term", "Short-term")
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, types)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spRoomType.adapter = adapter

        spRoomType.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                if (types[position] == "Short-term") {
                    tvDailyRateLabel.visibility = View.VISIBLE
                    etDailyRate.visibility = View.VISIBLE
                } else {
                    tvDailyRateLabel.visibility = View.GONE
                    etDailyRate.visibility = View.GONE
                }
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        roomId = intent.getStringExtra("ROOM_ID")
        if (roomId != null) {
            lifecycleScope.launch {
                val rooms = db.roomDao().getAllRooms()
                val room = rooms.find { it.id == roomId }
                room?.let {
                    etRoomNumber.setText(it.number)
                    etMonthlyRate.setText(it.monthlyRate)
                    etDailyRate.setText(it.dailyRate)
                    spRoomType.setSelection(types.indexOf(it.roomType))
                    btnSave.text = "Update Room"
                }
            }
        }

        findViewById<ImageView>(R.id.btnBack).setOnClickListener { finish() }

        btnSave.setOnClickListener {
            val number = etRoomNumber.text.toString().trim()
            val rate = etMonthlyRate.text.toString().trim()
            val dRate = etDailyRate.text.toString().trim()
            val type = spRoomType.selectedItem.toString()

            if (number.isNotEmpty() && rate.isNotEmpty()) {
                lifecycleScope.launch {
                    if (roomId == null) {
                        val newRoom = RoomEntity(
                            id = UUID.randomUUID().toString(),
                            number = number,
                            status = "Available",
                            monthlyRate = rate,
                            dailyRate = if (type == "Short-term") dRate else "0",
                            roomType = type
                        )
                        db.roomDao().insertRoom(newRoom)
                        Toast.makeText(this@AddRoomActivity, "Room added", Toast.LENGTH_SHORT).show()
                    } else {
                        val rooms = db.roomDao().getAllRooms()
                        val room = rooms.find { it.id == roomId }
                        room?.let {
                            val updatedRoom = it.copy(
                                number = number,
                                monthlyRate = rate,
                                dailyRate = if (type == "Short-term") dRate else "0",
                                roomType = type
                            )
                            db.roomDao().insertRoom(updatedRoom)
                        }
                        Toast.makeText(this@AddRoomActivity, "Room updated", Toast.LENGTH_SHORT).show()
                    }
                    finish()
                }
            } else {
                Toast.makeText(this, "Please fill required fields", Toast.LENGTH_SHORT).show()
            }
        }
    }
}