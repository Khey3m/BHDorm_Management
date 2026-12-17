package com.example.appdevbhdormmanagementsystem

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.appdevbhdormmanagementsystem.database.*

class RoomDetailsActivity : ProtectedActivity() {
    private val db by lazy { AppDatabase.getDatabase(this) }
    private lateinit var roomId: String
    private var available = emptyList<InventoryItemEntity>()
    private lateinit var adapter: RoomItemAdapter
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (isFinishing) return
        roomId = intent.getStringExtra("ROOM_ID") ?: run { finish(); return }
        setContentView(R.layout.activity_room_details)
        findViewById<ImageView>(R.id.btnBack).setOnClickListener { finish() }
        adapter = RoomItemAdapter { assignment ->
            AlertDialog.Builder(this).setTitle("Return assigned items?").setMessage("Return ${assignment.quantity} ${assignment.name} to available stock?")
                .setNegativeButton("Cancel", null).setPositiveButton("Return") { _, _ -> runAction { DormRepository(db).returnInventory(assignment.autoId); refresh() } }.show()
        }
        findViewById<RecyclerView>(R.id.rvRoomInventory).apply { layoutManager = LinearLayoutManager(this@RoomDetailsActivity); adapter = this@RoomDetailsActivity.adapter }
        val save = findViewById<Button>(R.id.btnAssignItem)
        save.setOnClickListener {
            runAction(save) {
                val position = findViewById<Spinner>(R.id.spInventoryItems).selectedItemPosition
                val item = available.getOrNull(position) ?: error("Choose an available item first.")
                val quantity = findViewById<EditText>(R.id.etAssignQty).text.toString().toIntOrNull() ?: 0
                DormRepository(db).assignInventory(roomId, item.id, quantity)
                findViewById<EditText>(R.id.etAssignQty).text.clear()
                refresh()
            }
        }
        runAction { refresh() }
    }
    private suspend fun refresh() {
        val room = db.roomDao().find(roomId) ?: run { finish(); return }
        findViewById<TextView>(R.id.tvDetailRoomNumber).text = "Room ${room.number}"
        available = db.inventoryDao().getAllInventory().filter { it.availableQuantity > 0 }
        findViewById<Spinner>(R.id.spInventoryItems).adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, available.map { "${it.name} · ${it.availableQuantity} available" })
        findViewById<Button>(R.id.btnAssignItem).isEnabled = available.isNotEmpty()
        adapter.update(db.roomDao().getRoomInventory(roomId))
    }
}

class RoomItemAdapter(private val onRemove: (RoomInventoryItemEntity) -> Unit) : RecyclerView.Adapter<RoomItemAdapter.Holder>() {
    private var items = emptyList<RoomInventoryItemEntity>()
    class Holder(view: View) : RecyclerView.ViewHolder(view) { val text: TextView = view.findViewById(android.R.id.text1) }
    override fun onCreateViewHolder(parent: ViewGroup, type: Int) = Holder(LayoutInflater.from(parent.context).inflate(android.R.layout.simple_list_item_1, parent, false))
    override fun getItemCount() = items.size
    override fun onBindViewHolder(holder: Holder, position: Int) {
        val item = items[position]
        holder.text.text = "${item.name}: ${item.quantity} · Tap to return"
        holder.itemView.setOnClickListener { onRemove(item) }
    }
    fun update(value: List<RoomInventoryItemEntity>) { items = value; notifyDataSetChanged() }
}
