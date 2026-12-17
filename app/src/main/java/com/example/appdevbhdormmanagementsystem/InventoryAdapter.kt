package com.example.appdevbhdormmanagementsystem

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class InventoryAdapter(
    private var items: List<InventoryItem>,
    private val onDeleteClick: (InventoryItem) -> Unit
) : RecyclerView.Adapter<InventoryAdapter.InventoryViewHolder>() {

    class InventoryViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvName: TextView = view.findViewById(R.id.tvItemName)
        val tvQuantity: TextView = view.findViewById(R.id.tvItemQuantity)
        val tvRoom: TextView = view.findViewById(R.id.tvRoomAssignment)
        val btnDelete: ImageView = view.findViewById(R.id.btnDeleteInventory)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): InventoryViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_inventory, parent, false)
        return InventoryViewHolder(view)
    }

    override fun onBindViewHolder(holder: InventoryViewHolder, position: Int) {
        val item = items[position]
        holder.tvName.text = item.name
        holder.tvQuantity.text = "Total: ${item.totalQuantity} | Available: ${item.availableQuantity}"
        
        // Find where these items are located
        val locations = mutableListOf<String>()
        DataManager.rooms.forEach { room ->
            room.items.find { it.name == item.name }?.let {
                locations.add("Room ${room.number}(${it.quantity})")
            }
        }
        
        holder.tvRoom.text = if (locations.isEmpty()) "Not assigned to any room" else "Located in: ${locations.joinToString(", ")}"
        
        holder.btnDelete.setOnClickListener { onDeleteClick(item) }
    }

    override fun getItemCount() = items.size

    fun updateData(newItems: List<InventoryItem>) {
        items = newItems
        notifyDataSetChanged()
    }
}