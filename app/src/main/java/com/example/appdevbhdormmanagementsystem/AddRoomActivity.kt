package com.example.appdevbhdormmanagementsystem

import android.os.Bundle
import android.view.View
import android.widget.*
import com.example.appdevbhdormmanagementsystem.database.*
import java.util.UUID

class AddRoomActivity : ProtectedActivity() {
    private val db by lazy { AppDatabase.getDatabase(this) }
    private var existing: RoomEntity? = null
    private lateinit var roomId: String
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (isFinishing) return
        setContentView(R.layout.activity_add_room)
        roomId = intent.getStringExtra("ROOM_ID") ?: savedInstanceState?.getString("roomId") ?: UUID.randomUUID().toString()
        findViewById<ImageView>(R.id.btnBack).setOnClickListener { finish() }
        val type = findViewById<Spinner>(R.id.spRoomType)
        type.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, listOf("Long-term","Short-term"))
        type.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                findViewById<TextView>(R.id.tvDailyRateLabel).visibility = if (position == 1) View.VISIBLE else View.GONE
                findViewById<EditText>(R.id.etDailyRate).visibility = if (position == 1) View.VISIBLE else View.GONE
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
        runAction {
            existing = db.roomDao().find(roomId)
            existing?.let {
                findViewById<EditText>(R.id.etRoomNumber).setText(it.number)
                findViewById<EditText>(R.id.etMonthlyRate).setText(it.monthlyRate)
                findViewById<EditText>(R.id.etDailyRate).setText(it.dailyRate)
                type.setSelection(if (it.roomType == "Short-term") 1 else 0)
            }
        }
        val save = findViewById<Button>(R.id.btnSave)
        save.setOnClickListener { runAction(save) {
            DormRepository(db).saveRoom(roomId, findViewById<EditText>(R.id.etRoomNumber).text.toString(), type.selectedItem.toString(),
                findViewById<EditText>(R.id.etMonthlyRate).text.toString(), findViewById<EditText>(R.id.etDailyRate).text.toString(), existing?.status ?: "Available")
            Toast.makeText(this, "Room saved", Toast.LENGTH_SHORT).show(); finish()
        } }
    }
    override fun onSaveInstanceState(outState: Bundle) { outState.putString("roomId", roomId); super.onSaveInstanceState(outState) }
}
