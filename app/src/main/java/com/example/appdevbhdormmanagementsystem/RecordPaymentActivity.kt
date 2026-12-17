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
import androidx.lifecycle.lifecycleScope
import com.example.appdevbhdormmanagementsystem.database.AppDatabase
import com.example.appdevbhdormmanagementsystem.database.PaymentEntity
import com.example.appdevbhdormmanagementsystem.database.TransactionEntity
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class RecordPaymentActivity : AppCompatActivity() {
    private lateinit var spTenant: Spinner
    private lateinit var tvRoomInfo: TextView
    private lateinit var etMonthsToStay: EditText
    private lateinit var etDownpayment: EditText
    private lateinit var etAdvancePayment: EditText
    private lateinit var tvTotalNeeded: TextView
    private lateinit var tvTotalPaid: TextView
    private lateinit var tvBalance: TextView
    
    private var selectedTenant: Tenant? = null
    private var selectedRoom: Room? = null
    private lateinit var db: AppDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_record_payment)
        
        db = AppDatabase.getDatabase(this)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        initViews()
        setupTenantSpinner()
        setupTextWatchers()

        findViewById<ImageView>(R.id.btnBack).setOnClickListener { finish() }
        findViewById<Button>(R.id.btnSave).setOnClickListener { savePayment() }
    }

    private fun initViews() {
        spTenant = findViewById(R.id.spTenant)
        tvRoomInfo = findViewById(R.id.tvRoomInfo)
        etMonthsToStay = findViewById(R.id.etMonthsToStay)
        etDownpayment = findViewById(R.id.etDownpayment)
        etAdvancePayment = findViewById(R.id.etAdvancePayment)
        tvTotalNeeded = findViewById(R.id.tvTotalNeeded)
        tvTotalPaid = findViewById(R.id.tvTotalPaid)
        tvBalance = findViewById(R.id.tvBalance)
    }

    private fun setupTenantSpinner() {
        lifecycleScope.launch {
            val tenantEntities = db.tenantDao().getAllTenants()
            val tenants = tenantEntities.map {
                Tenant(it.id, it.name, it.roomNumber, it.contact, it.status)
            }
            val tenantNames = tenants.map { it.name }
            
            val adapter = ArrayAdapter(this@RecordPaymentActivity, android.R.layout.simple_spinner_item, tenantNames)
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            spTenant.adapter = adapter

            spTenant.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
                override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                    selectedTenant = tenants[position]
                    lifecycleScope.launch {
                        val roomEntities = db.roomDao().getAllRooms()
                        val roomEntity = roomEntities.find { it.number == selectedTenant?.roomNumber }
                        selectedRoom = roomEntity?.let {
                            Room(it.id, it.number, it.status, it.monthlyRate, it.dailyRate, it.roomType)
                        }
                        updateRoomInfo()
                        calculateTotals()
                    }
                }
                override fun onNothingSelected(parent: AdapterView<*>?) {}
            }
        }
    }

    private fun updateRoomInfo() {
        selectedRoom?.let {
            tvRoomInfo.text = "Room: ${it.number} | Rate: ₱${it.monthlyRate}"
        } ?: run {
            tvRoomInfo.text = "Room: - | Rate: ₱0.00"
        }
    }

    private fun setupTextWatchers() {
        val watcher = object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                calculateTotals()
            }
        }
        etMonthsToStay.addTextChangedListener(watcher)
        etDownpayment.addTextChangedListener(watcher)
        etAdvancePayment.addTextChangedListener(watcher)
    }

    private fun calculateTotals() {
        val rate = selectedRoom?.monthlyRate?.toDoubleOrNull() ?: 0.0
        val months = etMonthsToStay.text.toString().toIntOrNull() ?: 0
        val down = etDownpayment.text.toString().toDoubleOrNull() ?: 0.0
        val advance = etAdvancePayment.text.toString().toDoubleOrNull() ?: 0.0

        val totalNeeded = rate * months
        val totalPaid = down + advance
        val balance = totalNeeded - totalPaid

        tvTotalNeeded.text = "Total Needed: ₱%.2f".format(totalNeeded)
        tvTotalPaid.text = "Total Paid: ₱%.2f".format(totalPaid)
        tvBalance.text = "Balance: ₱%.2f".format(balance)
    }

    private fun savePayment() {
        val tenant = selectedTenant ?: return
        val room = selectedRoom ?: return
        val months = etMonthsToStay.text.toString().toIntOrNull() ?: 0
        val down = etDownpayment.text.toString().toDoubleOrNull() ?: 0.0
        val advance = etAdvancePayment.text.toString().toDoubleOrNull() ?: 0.0

        if (months <= 0) {
            Toast.makeText(this, "Please enter valid months", Toast.LENGTH_SHORT).show()
            return
        }

        val sdf = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
        val currentDate = sdf.format(Date())

        val totalNeeded = room.monthlyRate.toDouble() * months
        val totalPaid = down + advance
        val status = if (totalPaid >= totalNeeded) "Paid" else "Due"

        val paymentId = UUID.randomUUID().toString()
        val paymentEntity = PaymentEntity(
            id = paymentId,
            tenantId = tenant.id,
            tenantName = tenant.name,
            roomNumber = room.number,
            monthlyRate = room.monthlyRate.toDouble(),
            monthsToStay = months,
            daysToStay = 0,
            downpayment = down,
            advancePayment = advance,
            date = currentDate,
            status = status,
            isShortTerm = false
        )

        lifecycleScope.launch {
            db.paymentDao().insertPayment(paymentEntity)

            // RECORD INITIAL TRANSACTIONS
            if (down > 0) {
                db.paymentDao().insertTransaction(TransactionEntity(
                    id = UUID.randomUUID().toString(),
                    paymentId = paymentId,
                    tenantName = tenant.name,
                    amount = down,
                    date = currentDate,
                    type = "Initial Downpayment"
                ))
            }
            if (advance > 0) {
                db.paymentDao().insertTransaction(TransactionEntity(
                    id = UUID.randomUUID().toString(),
                    paymentId = paymentId,
                    tenantName = tenant.name,
                    amount = advance,
                    date = currentDate,
                    type = "Advance Payment"
                ))
            }

            Toast.makeText(this@RecordPaymentActivity, "Payment recorded successfully", Toast.LENGTH_SHORT).show()
            finish()
        }
    }
}