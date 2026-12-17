package com.example.appdevbhdormmanagementsystem

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.*
import com.example.appdevbhdormmanagementsystem.database.*
import com.example.appdevbhdormmanagementsystem.domain.Money
import java.util.UUID

class RecordPaymentActivity : ProtectedActivity() {
    private val db by lazy { AppDatabase.getDatabase(this) }
    private var tenants = emptyList<TenantEntity>()
    private var selected: TenantEntity? = null
    private var room: RoomEntity? = null
    private lateinit var requestId: String
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (isFinishing) return
        requestId = savedInstanceState?.getString("requestId") ?: UUID.randomUUID().toString()
        setContentView(R.layout.activity_record_payment)
        val spinner = findViewById<Spinner>(R.id.spTenant)
        val save = findViewById<Button>(R.id.btnSave)
        save.isEnabled = false
        findViewById<ImageView>(R.id.btnBack).setOnClickListener { finish() }
        runAction {
            val rooms = db.roomDao().getAllRooms()
            tenants = db.tenantDao().getAllTenants().filter { tenant -> rooms.any { it.number == tenant.roomNumber && it.roomType == "Long-term" } }
            spinner.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, tenants.map { it.name })
            save.isEnabled = tenants.isNotEmpty()
            if (tenants.isEmpty()) findViewById<TextView>(R.id.tvRoomInfo).text = "No long-term tenants. Add a room and tenant first."
        }
        spinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                selected = tenants.getOrNull(position)
                runAction {
                    room = db.roomDao().getAllRooms().singleOrNull { it.number == selected?.roomNumber }
                    findViewById<TextView>(R.id.tvRoomInfo).text = room?.let { "Room ${it.number} · ₱${it.monthlyRate} per month" } ?: "Room unavailable"
                    calculate()
                }
            }
            override fun onNothingSelected(parent: AdapterView<*>?) { selected = null; room = null }
        }
        for (id in listOf(R.id.etMonthsToStay, R.id.etDownpayment, R.id.etAdvancePayment)) findViewById<EditText>(id).addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) { calculate() }
        })
        save.setOnClickListener {
            runAction(save) {
                val tenant = selected ?: error("Choose a tenant first.")
                val months = findViewById<EditText>(R.id.etMonthsToStay).text.toString().toIntOrNull() ?: 0
                DormRepository(db).recordRent(requestId, tenant.id, months, amount(R.id.etDownpayment), amount(R.id.etAdvancePayment))
                Toast.makeText(this, "Payment record saved", Toast.LENGTH_SHORT).show()
                finish()
            }
        }
    }
    private fun amount(id: Int) = Money.parse(findViewById<EditText>(id).text.toString().ifBlank { "0" })
    private fun calculate() {
        val current = room ?: return
        try {
            val total = Money.total(Money.parse(current.monthlyRate), findViewById<EditText>(R.id.etMonthsToStay).text.toString().toIntOrNull() ?: 0)
            val paid = Math.addExact(amount(R.id.etDownpayment), amount(R.id.etAdvancePayment))
            findViewById<TextView>(R.id.tvTotalNeeded).text = "Total rent: ₱${Money.text(total)}"
            findViewById<TextView>(R.id.tvTotalPaid).text = "Initial payment: ₱${Money.text(paid)}"
            findViewById<TextView>(R.id.tvBalance).text = "Balance: ₱${Money.text(total-paid)}"
        } catch (_: IllegalArgumentException) { findViewById<TextView>(R.id.tvTotalNeeded).text = "Enter valid months and amounts." }
    }
    override fun onSaveInstanceState(outState: Bundle) { outState.putString("requestId", requestId); super.onSaveInstanceState(outState) }
}
