package com.example.appdevbhdormmanagementsystem

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.*
import com.example.appdevbhdormmanagementsystem.database.*
import com.example.appdevbhdormmanagementsystem.domain.Money
import java.util.UUID

class ShortTermCheckInActivity : ProtectedActivity() {
    private val db by lazy { AppDatabase.getDatabase(this) }
    private var rooms = emptyList<RoomEntity>()
    private var selected: RoomEntity? = null
    private lateinit var requestId: String
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (isFinishing) return
        requestId = savedInstanceState?.getString("requestId") ?: UUID.randomUUID().toString()
        setContentView(R.layout.activity_short_term_check_in)
        findViewById<ImageView>(R.id.btnBack).setOnClickListener { finish() }
        val spinner = findViewById<Spinner>(R.id.spRoom)
        val save = findViewById<Button>(R.id.btnSaveCheckIn)
        save.isEnabled = false
        runAction {
            rooms = db.roomDao().getAllRooms().filter { it.status == "Available" && it.roomType == "Short-term" }
            spinner.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, rooms.map { "Room ${it.number}" })
            selected = rooms.firstOrNull()
            save.isEnabled = rooms.isNotEmpty()
            if (rooms.isEmpty()) findViewById<TextView>(R.id.tvDailyRateInfo).text = "No available short-term rooms. Add one first."
        }
        spinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) { selected = rooms.getOrNull(position); calculate() }
            override fun onNothingSelected(parent: AdapterView<*>?) { selected = null }
        }
        for (id in listOf(R.id.etDays, R.id.etPayment)) findViewById<EditText>(id).addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) { calculate() }
        })
        save.setOnClickListener {
            runAction(save) {
                val room = selected ?: error("Select a room first.")
                val days = findViewById<EditText>(R.id.etDays).text.toString().toIntOrNull() ?: 0
                val amount = findViewById<EditText>(R.id.etPayment).text.toString().ifBlank { "0" }
                DormRepository(db).checkIn(requestId, findViewById<EditText>(R.id.etGuestName).text.toString(), room.id, days, Money.parse(amount))
                Toast.makeText(this, "Check-in saved", Toast.LENGTH_SHORT).show()
                finish()
            }
        }
    }
    private fun calculate() {
        val room = selected ?: return
        findViewById<TextView>(R.id.tvDailyRateInfo).text = "Daily rate: ₱${room.dailyRate}"
        try {
            val total = Money.total(Money.parse(room.dailyRate), findViewById<EditText>(R.id.etDays).text.toString().toIntOrNull() ?: 0)
            val paid = Money.parse(findViewById<EditText>(R.id.etPayment).text.toString().ifBlank { "0" })
            findViewById<TextView>(R.id.tvShortTotalNeeded).text = "Total cost: ₱${Money.text(total)}"
            findViewById<TextView>(R.id.tvShortBalance).text = "Balance: ₱${Money.text(total-paid)}"
        } catch (_: IllegalArgumentException) { findViewById<TextView>(R.id.tvShortTotalNeeded).text = "Enter a valid duration and amount." }
    }
    override fun onSaveInstanceState(outState: Bundle) { outState.putString("requestId", requestId); super.onSaveInstanceState(outState) }
}
