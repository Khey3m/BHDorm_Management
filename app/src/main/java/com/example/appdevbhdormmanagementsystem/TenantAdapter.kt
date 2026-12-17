package com.example.appdevbhdormmanagementsystem

import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class TenantAdapter(
    private var tenants: List<Tenant>,
    private val onDeleteClick: (Tenant) -> Unit
) : RecyclerView.Adapter<TenantAdapter.TenantViewHolder>() {

    class TenantViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvName: TextView = view.findViewById(R.id.tvTenantName)
        val tvRoom: TextView = view.findViewById(R.id.tvTenantRoom)
        val tvContact: TextView = view.findViewById(R.id.tvTenantContact)
        val tvStatus: TextView = view.findViewById(R.id.tvTenantStatus)
        val btnDelete: ImageView = view.findViewById(R.id.btnDelete)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TenantViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_tenant, parent, false)
        return TenantViewHolder(view)
    }

    override fun onBindViewHolder(holder: TenantViewHolder, position: Int) {
        val tenant = tenants[position]
        holder.tvName.text = tenant.name
        holder.tvRoom.text = "Room ${tenant.roomNumber}"
        holder.tvContact.text = tenant.contact
        holder.tvStatus.text = tenant.status
        
        holder.itemView.setOnClickListener {
            val intent = Intent(holder.itemView.context, AddTenantActivity::class.java)
            intent.putExtra("TENANT_ID", tenant.id)
            holder.itemView.context.startActivity(intent)
        }

        holder.btnDelete.setOnClickListener { onDeleteClick(tenant) }
    }

    override fun getItemCount() = tenants.size

    fun updateData(newTenants: List<Tenant>) {
        tenants = newTenants
        notifyDataSetChanged()
    }
}