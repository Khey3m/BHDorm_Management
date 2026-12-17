package com.example.appdevbhdormmanagementsystem

import android.os.Bundle
import android.view.View
import android.widget.*
import com.example.appdevbhdormmanagementsystem.database.*

class AddInventoryItemActivity : ProtectedActivity() {
    private val db by lazy { AppDatabase.getDatabase(this) }
    private var rooms = emptyList<RoomEntity>()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (isFinishing) return
        setContentView(R.layout.activity_add_inventory_item)
        findViewById<ImageView>(R.id.btnBack).setOnClickListener { finish() }
        val spinner = findViewById<Spinner>(R.id.spRoomAssign)
        val save = findViewById<Button>(R.id.btnSave)
        runAction {
            rooms = db.roomDao().getAllRooms()
            spinner.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, listOf("None") + rooms.map { it.number })
        }
        spinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                for (item in listOf(R.id.tvAssignQtyLabel, R.id.etAssignQuantity)) findViewById<View>(item).visibility = if (position > 0) View.VISIBLE else View.GONE
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
        save.setOnClickListener { runAction(save) {
            val selected = rooms.getOrNull(spinner.selectedItemPosition - 1)
            val quantity = findViewById<EditText>(R.id.etQuantity).text.toString().toIntOrNull() ?: 0
            val assignment = if (selected == null) 0 else findViewById<EditText>(R.id.etAssignQuantity).text.toString().toIntOrNull() ?: 0
            DormRepository(db).addStock(findViewById<EditText>(R.id.etItemName).text.toString(), quantity, selected?.id, assignment)
            Toast.makeText(this, "Stock saved", Toast.LENGTH_SHORT).show(); finish()
        } }
    }
}
