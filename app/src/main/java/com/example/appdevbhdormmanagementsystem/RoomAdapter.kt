package com.example.appdevbhdormmanagementsystem

import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView

class RoomAdapter(
    private var rooms: List<Room>,
    private val onEditClick: (Room) -> Unit,
    private val onDeleteClick: (Room) -> Unit
) : RecyclerView.Adapter<RoomAdapter.RoomViewHolder>() {

    class RoomViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvNumber: TextView = view.findViewById(R.id.tvRoomNumber)
        val tvRate: TextView = view.findViewById(R.id.tvMonthlyRate)
        val tvItems: TextView = view.findViewById(R.id.tvInventoryItems)
        val tvStatus: TextView = view.findViewById(R.id.tvRoomStatus)
        val btnEdit: ImageView = view.findViewById(R.id.btnEditRoom)
        val btnDelete: ImageView = view.findViewById(R.id.btnDeleteRoom)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RoomViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_room, parent, false)
        return RoomViewHolder(view)
    }

    override fun onBindViewHolder(holder: RoomViewHolder, position: Int) {
        val room = rooms[position]
        holder.tvNumber.text = "Room ${room.number} (${room.roomType})"
        holder.tvRate.text = if (room.roomType == "Long-term") "₱${room.monthlyRate}/mo" else "₱${room.dailyRate}/day"
        
        val itemSummary = if (room.items.isEmpty()) "No items" else room.items.joinToString { "${it.name}(${it.quantity})" }
        holder.tvItems.text = itemSummary
        
        holder.tvStatus.text = room.status

        val context = holder.itemView.context
        if (room.status == "Available") {
            holder.tvStatus.setTextColor(ContextCompat.getColor(context, R.color.status_green))
            holder.tvStatus.setBackgroundResource(R.drawable.bg_card)
            holder.tvStatus.backgroundTintList = ContextCompat.getColorStateList(context, R.color.status_green_bg)
        } else {
            holder.tvStatus.setTextColor(ContextCompat.getColor(context, R.color.status_red))
            holder.tvStatus.setBackgroundResource(R.drawable.bg_card)
            holder.tvStatus.backgroundTintList = ContextCompat.getColorStateList(context, R.color.status_red_bg)
        }

        // Edit button goes to AddRoomActivity (the form)
        holder.btnEdit.setOnClickListener { onEditClick(room) }
        
        // Clicking the item goes to Room Details for Inventory Management
        holder.itemView.setOnClickListener {
            val intent = Intent(context, RoomDetailsActivity::class.java)
            intent.putExtra("ROOM_ID", room.id)
            context.startActivity(intent)
        }

        holder.btnDelete.setOnClickListener { onDeleteClick(room) }
    }

    override fun getItemCount() = rooms.size

    fun updateData(newRooms: List<Room>) {
        rooms = newRooms
        notifyDataSetChanged()
    }
}