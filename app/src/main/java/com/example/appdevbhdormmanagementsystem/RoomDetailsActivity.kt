package com.example.appdevbhdormmanagementsystem

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class RoomDetailsActivity : AppCompatActivity() {
    private lateinit var tvRoomNumber: TextView
    private lateinit var spInventory: Spinner
    private lateinit var etQty: EditText
    private lateinit var btnAdd: Button
    private lateinit var rvItems: RecyclerView
    
    private var room: Room? = null
    private lateinit var availableInventory: List<InventoryItem>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_room_details)
        
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val roomId = intent.getStringExtra("ROOM_ID")
        room = DataManager.rooms.find { it.id == roomId }

        if (room == null) {
            finish()
            return
        }

        initViews()
        setupInventorySpinner()
        setupRecyclerView()

        findViewById<ImageView>(R.id.btnBack).setOnClickListener { finish() }
        
        btnAdd.setOnClickListener {
            addItemToRoom()
        }
    }

    private fun initViews() {
        tvRoomNumber = findViewById(R.id.tvDetailRoomNumber)
        spInventory = findViewById(R.id.spInventoryItems)
        etQty = findViewById(R.id.etAssignQty)
        btnAdd = findViewById(R.id.btnAssignItem)
        rvItems = findViewById(R.id.rvRoomInventory)
        
        tvRoomNumber.text = "Room ${room?.number}"
    }

    private fun setupInventorySpinner() {
        availableInventory = DataManager.inventory.filter { it.availableQuantity > 0 }
        val itemNames = availableInventory.map { "${it.name} (Avail: ${it.availableQuantity})" }
        
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, itemNames)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spInventory.adapter = adapter
    }

    private fun addItemToRoom() {
        if (availableInventory.isEmpty()) return
        
        val selectedItem = availableInventory[spInventory.selectedItemPosition]
        val qty = etQty.text.toString().toIntOrNull() ?: 0
        
        if (qty > 0 && qty <= selectedItem.availableQuantity) {
            selectedItem.availableQuantity -= qty
            
            val existingRoomItem = room?.items?.find { it.name == selectedItem.name }
            if (existingRoomItem != null) {
                existingRoomItem.quantity += qty
            } else {
                room?.items?.add(RoomInventoryItem(selectedItem.name, qty))
            }
            
            etQty.text.clear()
            setupInventorySpinner()
            updateRoomInventoryList()
            Toast.makeText(this, "Item added to room", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(this, "Invalid quantity", Toast.LENGTH_SHORT).show()
        }
    }

    private fun setupRecyclerView() {
        rvItems.layoutManager = LinearLayoutManager(this)
        updateRoomInventoryList()
    }

    private fun updateRoomInventoryList() {
        val adapter = RoomItemAdapter(room?.items ?: mutableListOf()) { roomItem ->
            val globalItem = DataManager.inventory.find { it.name == roomItem.name }
            globalItem?.let { it.availableQuantity += roomItem.quantity }
            room?.items?.remove(roomItem)
            setupInventorySpinner()
            updateRoomInventoryList()
        }
        rvItems.adapter = adapter
    }
}

class RoomItemAdapter(
    private val items: List<RoomInventoryItem>,
    private val onRemove: (RoomInventoryItem) -> Unit
) : RecyclerView.Adapter<RoomItemAdapter.ViewHolder>() {
    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tv: TextView = view.findViewById(android.R.id.text1)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(android.R.layout.simple_list_item_1, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]
        holder.tv.text = "${item.name}: ${item.quantity} units (Long press to remove)"
        holder.itemView.setOnLongClickListener {
            onRemove(item)
            true
        }
    }

    override fun getItemCount() = items.size
}