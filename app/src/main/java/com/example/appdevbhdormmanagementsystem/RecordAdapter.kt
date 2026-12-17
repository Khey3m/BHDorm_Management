package com.example.appdevbhdormmanagementsystem

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

data class RecordRow(val id: String, val title: String, val detail: String, val action: String?)

class RecordAdapter(private val activate: (RecordRow) -> Unit) : RecyclerView.Adapter<RecordAdapter.Holder>() {
    private var rows = emptyList<RecordRow>()
    class Holder(view: View) : RecyclerView.ViewHolder(view) {
        val title: TextView = view.findViewById(R.id.recordTitle)
        val detail: TextView = view.findViewById(R.id.recordDetail)
        val action: Button = view.findViewById(R.id.recordAction)
    }
    override fun onCreateViewHolder(parent: ViewGroup, type: Int) = Holder(LayoutInflater.from(parent.context).inflate(R.layout.item_record, parent, false))
    override fun getItemCount() = rows.size
    override fun onBindViewHolder(holder: Holder, position: Int) {
        val row = rows[position]
        holder.title.text = row.title; holder.detail.text = row.detail
        holder.action.visibility = if (row.action == null) View.GONE else View.VISIBLE
        holder.action.text = row.action; holder.action.setOnClickListener { activate(row) }
    }
    fun update(value: List<RecordRow>, empty: String) { rows = value.ifEmpty { listOf(RecordRow("", empty, "", null)) }; notifyDataSetChanged() }
}
