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
import com.example.appdevbhdormmanagementsystem.database.PaymentEntity
import com.google.android.material.floatingactionbutton.FloatingActionButton
import kotlinx.coroutines.launch

class PaymentsActivity : ProtectedActivity() {
    private lateinit var adapter: PaymentAdapter
    private lateinit var tvEmptyState: TextView
    private lateinit var db: AppDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (isFinishing) return
        enableEdgeToEdge()
        setContentView(R.layout.activity_payments)
        
        db = AppDatabase.getDatabase(this)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        tvEmptyState = findViewById(R.id.tvEmptyState)
        val rvPayments = findViewById<RecyclerView>(R.id.rvPayments)
        
        rvPayments.layoutManager = LinearLayoutManager(this)
        
        adapter = PaymentAdapter(mutableListOf()) { payment ->
            deletePayment(payment)
        }
        rvPayments.adapter = adapter

        findViewById<ImageView>(R.id.btnBack).setOnClickListener { finish() }

        val addIntent = Intent(this, RecordPaymentActivity::class.java)
        findViewById<ImageView>(R.id.btnAddPayment).setOnClickListener { startActivity(addIntent) }
        findViewById<FloatingActionButton>(R.id.fabAdd).setOnClickListener { startActivity(addIntent) }
    }

    override fun onResume() {
        super.onResume()
        updateList()
    }

    private fun updateList() {
        runAction {
            val paymentEntities = db.paymentDao().getAllPayments()
            val ledger = db.paymentDao().getAllTransactions()
            val payments = paymentEntities.map {
                Payment(
                    it.id, it.tenantId, it.tenantName, it.roomNumber,
                    it.monthlyRate, it.monthsToStay, it.daysToStay,
                    it.downpayment, it.advancePayment, it.date, com.example.appdevbhdormmanagementsystem.domain.PaymentTotals.forRecord(it, ledger).status, it.isShortTerm, it.dailyRate, ledger.filter { row -> row.paymentId == it.id }.map { row -> Transaction(row.id,row.paymentId,row.tenantName,row.amount,row.date,row.type) }
                )
            }.toMutableList()

            if (payments.isEmpty()) {
                tvEmptyState.visibility = View.VISIBLE
            } else {
                tvEmptyState.visibility = View.GONE
            }
            adapter.updateData(payments)
        }
    }

    private fun deletePayment(payment: Payment) {
        androidx.appcompat.app.AlertDialog.Builder(this).setTitle("Delete payment record?").setMessage("This deletes the local payment and its transaction records.")
            .setNegativeButton("Cancel", null).setPositiveButton("Delete") { _, _ -> runAction {
                com.example.appdevbhdormmanagementsystem.database.DormRepository(db).deletePayment(payment.id); updateList()
            } }.show()
    }
}