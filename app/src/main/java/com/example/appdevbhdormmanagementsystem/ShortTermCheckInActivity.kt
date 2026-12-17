package com.example.appdevbhdormmanagementsystem

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.*
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import java.text.SimpleDateFormat
import java.util.*

class ShortTermCheckInActivity : AppCompatActivity() {
    private lateinit var spRoom: Spinner
    private lateinit var etDays: EditText
    private lateinit var etPayment: EditText
    private lateinit var tvDailyRateInfo: TextView
    private lateinit var tvTotalNeeded: TextView
    private lateinit var tvBalance: TextView
    
    private var selectedRoom: Room? = null
    private lateinit var availableRooms: List<Room>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_short_term_check_in)
        
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        initViews()
        setupRoomSpinner()
        setupTextWatchers()

        findViewById<ImageView>(R.id.btnBack).setOnClickListener { finish() }
        findViewById<Button>(R.id.btnSaveCheckIn).setOnClickListener { saveCheckIn() }
    }

    private fun initViews() {
        spRoom = findViewById(R.id.spRoom)
        etDays = findViewById(R.id.etDays)
        etPayment = findViewById(R.id.etPayment)
        tvDailyRateInfo = findViewById(R.id.tvDailyRateInfo)
        tvTotalNeeded = findViewById(R.id.tvShortTotalNeeded)
        tvBalance = findViewById(R.id.tvShortBalance)
    }

    private fun setupRoomSpinner() {
        // FILTER: Only show "Short-term" rooms for Check In/Out
        availableRooms = DataManager.rooms.filter { it.status == "Available" && it.roomType == "Short-term" }
        val roomNumbers = availableRooms.map { it.number }
        
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, roomNumbers)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spRoom.adapter = adapter

        spRoom.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                selectedRoom = availableRooms[position]
                tvDailyRateInfo.text = "Daily Rate: ₱${selectedRoom?.dailyRate ?: "0"}"
                calculateTotals()
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        if (availableRooms.isEmpty()) {
            Toast.makeText(this, "No available Short-term rooms.", Toast.LENGTH_LONG).show()
        }
    }

    private fun setupTextWatchers() {
        val watcher = object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) { calculateTotals() }
        }
        etDays.addTextChangedListener(watcher)
        etPayment.addTextChangedListener(watcher)
    }

    private fun calculateTotals() {
        val dailyRate = selectedRoom?.dailyRate?.toDoubleOrNull() ?: 0.0
        val days = etDays.text.toString().toIntOrNull() ?: 0
        val paid = etPayment.text.toString().toDoubleOrNull() ?: 0.0

        val totalNeeded = dailyRate * days
        val balance = totalNeeded - paid

        tvTotalNeeded.text = "Total Cost: ₱%.2f".format(totalNeeded)
        tvBalance.text = "Balance: ₱%.2f".format(balance)
    }

    private fun saveCheckIn() {
        val name = findViewById<EditText>(R.id.etGuestName).text.toString().trim()
        val room = selectedRoom ?: return
        val days = etDays.text.toString().toIntOrNull() ?: 0
        val paid = etPayment.text.toString().toDoubleOrNull() ?: 0.0

        if (name.isEmpty() || days <= 0 || days > 30) {
            Toast.makeText(this, "Please enter valid name and days (1-30)", Toast.LENGTH_SHORT).show()
            return
        }

        val sdf = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
        val date = sdf.format(Date())

        // 1. Record Check-In
        val record = CheckInOutRecord(
            id = UUID.randomUUID().toString(),
            tenantName = name,
            room = room.number,
            date = date,
            type = "Check-In",
            stayType = "Short-term"
        )
        DataManager.checkInOutRecords.add(record)
        
        // Mark room occupied
        DataManager.rooms.find { it.number == room.number }?.status = "Occupied"

        // 2. Record Payment
        val payment = Payment(
            id = UUID.randomUUID().toString(),
            tenantId = "SHORT_TERM",
            tenantName = name,
            roomNumber = room.number,
            monthlyRate = 0.0,
            monthsToStay = 0,
            daysToStay = days,
            downpayment = paid,
            advancePayment = 0.0,
            date = date,
            status = if (paid >= (room.dailyRate.toDouble() * days)) "Paid" else "Due",
            isShortTerm = true
        )
        DataManager.payments.add(payment)

        Toast.makeText(this, "Check-in successful!", Toast.LENGTH_SHORT).show()
        finish()
    }
}