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
import com.example.appdevbhdormmanagementsystem.database.InventoryItemEntity
import com.example.appdevbhdormmanagementsystem.database.RoomInventoryItemEntity
import kotlinx.coroutines.launch
import java.util.*

class AddInventoryItemActivity : AppCompatActivity() {
    private lateinit var db: AppDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_add_inventory_item)
        
        db = AppDatabase.getDatabase(this)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val etItemName = findViewById<EditText>(R.id.etItemName)
        val etQuantity = findViewById<EditText>(R.id.etQuantity)
        val spRoomAssign = findViewById<Spinner>(R.id.spRoomAssign)
        val tvAssignQtyLabel = findViewById<TextView>(R.id.tvAssignQtyLabel)
        val etAssignQuantity = findViewById<EditText>(R.id.etAssignQuantity)
        val btnSave = findViewById<Button>(R.id.btnSave)

        lifecycleScope.launch {
            val roomEntities = db.roomDao().getAllRooms()
            val roomNumbers = mutableListOf("None")
            roomNumbers.addAll(roomEntities.map { it.number })
            val adapter = ArrayAdapter(this@AddInventoryItemActivity, android.R.layout.simple_spinner_item, roomNumbers)
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            spRoomAssign.adapter = adapter
        }

        spRoomAssign.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                if (position == 0) { // "None"
                    tvAssignQtyLabel.visibility = View.GONE
                    etAssignQuantity.visibility = View.GONE
                } else {
                    tvAssignQtyLabel.visibility = View.VISIBLE
                    etAssignQuantity.visibility = View.VISIBLE
                }
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        findViewById<ImageView>(R.id.btnBack).setOnClickListener { finish() }

        btnSave.setOnClickListener {
            val name = etItemName.text.toString().trim()
            val quantityStr = etQuantity.text.toString().trim()
            val assignQtyStr = etAssignQuantity.text.toString().trim()
            val selectedRoomNum = spRoomAssign.selectedItem.toString()

            if (name.isNotEmpty() && quantityStr.isNotEmpty()) {
                val totalQty = quantityStr.toIntOrNull() ?: 0
                var assignQty = 0
                
                if (selectedRoomNum != "None") {
                    assignQty = assignQtyStr.toIntOrNull() ?: 0
                    if (assignQty > totalQty) {
                        Toast.makeText(this, "Assign quantity cannot be more than total quantity", Toast.LENGTH_SHORT).show()
                        return@setOnClickListener
                    }
                }

                lifecycleScope.launch {
                    val inventory = db.inventoryDao().getAllInventory()
                    var item = inventory.find { it.name.lowercase() == name.lowercase() }
                    
                    if (item == null) {
                        val newItem = InventoryItemEntity(
                            id = UUID.randomUUID().toString(),
                            name = name,
                            totalQuantity = totalQty,
                            availableQuantity = totalQty - assignQty
                        )
                        db.inventoryDao().insertInventoryItem(newItem)
                    } else {
                        val updatedItem = item.copy(
                            totalQuantity = item.totalQuantity + totalQty,
                            availableQuantity = item.availableQuantity + (totalQty - assignQty)
                        )
                        db.inventoryDao().insertInventoryItem(updatedItem)
                    }

                    if (selectedRoomNum != "None" && assignQty > 0) {
                        val rooms = db.roomDao().getAllRooms()
                        val room = rooms.find { it.number == selectedRoomNum }
                        room?.let {
                            db.roomDao().insertRoomInventory(RoomInventoryItemEntity(
                                roomId = it.id,
                                name = name,
                                quantity = assignQty
                            ))
                        }
                    }

                    Toast.makeText(this@AddInventoryItemActivity, "Inventory updated", Toast.LENGTH_SHORT).show()
                    finish()
                }
            } else {
                Toast.makeText(this, "Please fill required fields", Toast.LENGTH_SHORT).show()
            }
        }
    }
}