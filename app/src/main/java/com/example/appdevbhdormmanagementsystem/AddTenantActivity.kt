package com.example.appdevbhdormmanagementsystem

import android.os.Bundle
import android.view.View
import android.widget.*
import com.example.appdevbhdormmanagementsystem.database.*
import java.util.UUID

class AddTenantActivity : ProtectedActivity() {
    private val db by lazy { AppDatabase.getDatabase(this) }
    private lateinit var tenantId: String
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (isFinishing) return
        setContentView(R.layout.activity_add_tenant)
        tenantId = intent.getStringExtra("TENANT_ID") ?: savedInstanceState?.getString("tenantId") ?: UUID.randomUUID().toString()
        findViewById<ImageView>(R.id.btnBack).setOnClickListener { finish() }
        val spinner = findViewById<Spinner>(R.id.spRoomAssignment)
        val save = findViewById<Button>(R.id.btnSave)
        save.isEnabled = false
        runAction {
            val old = db.tenantDao().getAllTenants().singleOrNull { it.id == tenantId }
            val rooms = db.roomDao().getAllRooms().filter { it.roomType == "Long-term" && (it.status == "Available" || it.number == old?.roomNumber) }
            spinner.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, rooms.map { it.number })
            findViewById<TextView>(R.id.tvNoRoomsWarning).visibility = if (rooms.isEmpty()) View.VISIBLE else View.GONE
            save.isEnabled = rooms.isNotEmpty()
            old?.let {
                findViewById<EditText>(R.id.etFullName).setText(it.name)
                findViewById<EditText>(R.id.etContactNumber).setText(it.contact)
                spinner.setSelection(rooms.indexOfFirst { row -> row.number == it.roomNumber }.coerceAtLeast(0))
            }
        }
        save.setOnClickListener { runAction(save) {
            DormRepository(db).saveTenant(tenantId, findViewById<EditText>(R.id.etFullName).text.toString(),
                findViewById<EditText>(R.id.etContactNumber).text.toString(), spinner.selectedItem?.toString() ?: "")
            Toast.makeText(this, "Tenant saved", Toast.LENGTH_SHORT).show(); finish()
        } }
    }
    override fun onSaveInstanceState(outState: Bundle) { outState.putString("tenantId", tenantId); super.onSaveInstanceState(outState) }
}
