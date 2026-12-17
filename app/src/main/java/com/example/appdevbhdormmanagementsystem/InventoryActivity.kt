package com.example.appdevbhdormmanagementsystem

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.appdevbhdormmanagementsystem.database.AppDatabase
import com.example.appdevbhdormmanagementsystem.database.InventoryItemEntity
import com.google.android.material.floatingactionbutton.FloatingActionButton
import kotlinx.coroutines.launch

class InventoryActivity : ProtectedActivity() {
    private lateinit var adapter: InventoryAdapter
    private lateinit var tvEmptyState: TextView
    private lateinit var db: AppDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (isFinishing) return
        enableEdgeToEdge()
        setContentView(R.layout.activity_inventory)
        
        db = AppDatabase.getDatabase(this)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        tvEmptyState = findViewById(R.id.tvEmptyState)
        val rvInventory = findViewById<RecyclerView>(R.id.rvInventory)
        rvInventory.layoutManager = LinearLayoutManager(this)
        
        adapter = InventoryAdapter(mutableListOf()) { item ->
            deleteInventoryItem(item)
        }
        rvInventory.adapter = adapter

        findViewById<ImageView>(R.id.btnBack).setOnClickListener { finish() }

        val addIntent = Intent(this, AddInventoryItemActivity::class.java)
        findViewById<ImageView>(R.id.btnAddItem).setOnClickListener { startActivity(addIntent) }
        findViewById<FloatingActionButton>(R.id.fabAdd).setOnClickListener { startActivity(addIntent) }
    }

    override fun onResume() {
        super.onResume()
        updateList()
    }

    private fun updateList() {
        runAction {
            val itemEntities = db.inventoryDao().getAllInventory()
            val assignments = db.roomDao().allAssignments()
            val rooms = db.roomDao().getAllRooms()
            val inventory = itemEntities.map {
                InventoryItem(it.id, it.name, it.totalQuantity, it.availableQuantity, assignments.filter { row -> row.name.equals(it.name, true) }.joinToString { row -> "Room ${rooms.find { room -> room.id == row.roomId }?.number ?: "?"}: ${row.quantity}" })
            }.toMutableList()

            if (inventory.isEmpty()) {
                tvEmptyState.visibility = View.VISIBLE
            } else {
                tvEmptyState.visibility = View.GONE
            }
            adapter.updateData(inventory)
        }
    }

    private fun deleteInventoryItem(item: InventoryItem) {
        androidx.appcompat.app.AlertDialog.Builder(this).setTitle("Delete inventory item?").setMessage("Return all assigned stock first.")
            .setNegativeButton("Cancel", null).setPositiveButton("Delete") { _, _ -> runAction {
                com.example.appdevbhdormmanagementsystem.database.DormRepository(db).deleteInventory(item.id); updateList()
            } }.show()
    }
}
