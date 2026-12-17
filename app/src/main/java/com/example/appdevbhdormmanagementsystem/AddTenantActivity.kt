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
import com.example.appdevbhdormmanagementsystem.database.TenantEntity
import kotlinx.coroutines.launch
import java.util.UUID

class AddTenantActivity : AppCompatActivity() {
    private var tenantId: String? = null
    private lateinit var spRoomAssignment: Spinner
    private lateinit var tvNoRoomsWarning: TextView
    private var availableRooms: List<RoomEntity> = emptyList()
    private lateinit var db: AppDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_add_tenant)
        
        db = AppDatabase.getDatabase(this)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val etName = findViewById<EditText>(R.id.etFullName)
        val etContact = findViewById<EditText>(R.id.etContactNumber)
        spRoomAssignment = findViewById(R.id.spRoomAssignment)
        tvNoRoomsWarning = findViewById(R.id.tvNoRoomsWarning)
        val btnSave = findViewById<Button>(R.id.btnSave)

        tenantId = intent.getStringExtra("TENANT_ID")
        
        lifecycleScope.launch {
            setupRoomSpinner()
            
            tenantId?.let { id ->
                val tenants = db.tenantDao().getAllTenants()
                val tenant = tenants.find { it.id == id }
                tenant?.let {
                    etName.setText(it.name)
                    etContact.setText(it.contact)
                    btnSave.text = "Update Tenant"
                }
            }
        }

        findViewById<ImageView>(R.id.btnBack).setOnClickListener { finish() }

        btnSave.setOnClickListener {
            val name = etName.text.toString().trim()
            val contact = etContact.text.toString().trim()
            
            if (availableRooms.isEmpty() && tenantId == null) {
                Toast.makeText(this, "Please add an available Long-term room first", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (name.isNotEmpty() && contact.isNotEmpty()) {
                val selectedRoomNumber = spRoomAssignment.selectedItem.toString()
                
                lifecycleScope.launch {
                    val allRooms = db.roomDao().getAllRooms()
                    
                    if (tenantId == null) {
                        val newTenant = TenantEntity(
                            id = UUID.randomUUID().toString(),
                            name = name,
                            contact = contact,
                            roomNumber = selectedRoomNumber,
                            status = "Active"
                        )
                        db.tenantDao().insertTenant(newTenant)
                        
                        // Update room status
                        val room = allRooms.find { it.number == selectedRoomNumber }
                        room?.let { db.roomDao().insertRoom(it.copy(status = "Occupied")) }
                        
                        Toast.makeText(this@AddTenantActivity, "Tenant saved", Toast.LENGTH_SHORT).show()
                    } else {
                        val tenants = db.tenantDao().getAllTenants()
                        val tenant = tenants.find { it.id == tenantId }
                        tenant?.let {
                            val oldRoomNumber = it.roomNumber
                            if (oldRoomNumber != selectedRoomNumber) {
                                val oldRoom = allRooms.find { it.number == oldRoomNumber }
                                oldRoom?.let { r -> db.roomDao().insertRoom(r.copy(status = "Available")) }
                                
                                val newRoom = allRooms.find { it.number == selectedRoomNumber }
                                newRoom?.let { r -> db.roomDao().insertRoom(r.copy(status = "Occupied")) }
                            }
                            
                            val updatedTenant = it.copy(
                                name = name,
                                contact = contact,
                                roomNumber = selectedRoomNumber
                            )
                            db.tenantDao().insertTenant(updatedTenant)
                        }
                        Toast.makeText(this@AddTenantActivity, "Tenant updated", Toast.LENGTH_SHORT).show()
                    }
                    finish()
                }
            } else {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private suspend fun setupRoomSpinner() {
        val allRooms = db.roomDao().getAllRooms()
        // FILTER: Only show "Long-term" rooms for tenants
        var filteredRooms = allRooms.filter { it.status == "Available" && it.roomType == "Long-term" }
        
        tenantId?.let { id ->
            val tenants = db.tenantDao().getAllTenants()
            val tenant = tenants.find { it.id == id }
            tenant?.let { t ->
                val currentRoom = allRooms.find { it.number == t.roomNumber }
                if (currentRoom != null && !filteredRooms.any { it.number == currentRoom.number }) {
                    filteredRooms = filteredRooms + currentRoom
                }
            }
        }

        availableRooms = filteredRooms

        if (availableRooms.isEmpty()) {
            tvNoRoomsWarning.text = "No available Long-term rooms."
            tvNoRoomsWarning.visibility = View.VISIBLE
            spRoomAssignment.visibility = View.GONE
        } else {
            tvNoRoomsWarning.visibility = View.GONE
            spRoomAssignment.visibility = View.VISIBLE
            
            val roomNumbers = availableRooms.map { it.number }
            val adapter = ArrayAdapter(this@AddTenantActivity, android.R.layout.simple_spinner_item, roomNumbers)
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            spRoomAssignment.adapter = adapter

            tenantId?.let { id ->
                val tenants = db.tenantDao().getAllTenants()
                val tenant = tenants.find { it.id == id }
                val selection = roomNumbers.indexOf(tenant?.roomNumber)
                if (selection != -1) spRoomAssignment.setSelection(selection)
            }
        }
    }
}