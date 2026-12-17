package com.example.appdevbhdormmanagementsystem

import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.appdevbhdormmanagementsystem.database.*
import com.example.appdevbhdormmanagementsystem.domain.Money
import com.example.appdevbhdormmanagementsystem.domain.PaymentTotals
import java.util.UUID

class PaymentDetailsActivity : ProtectedActivity() {
    private val db by lazy { AppDatabase.getDatabase(this) }
    private var current: PaymentEntity? = null
    private var totals: PaymentTotals? = null
    private lateinit var paymentId: String
    private val transactions = TransactionAdapter(emptyList())
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (isFinishing) return
        paymentId = intent.getStringExtra("PAYMENT_ID") ?: run { finish(); return }
        setContentView(R.layout.activity_payment_details)
        findViewById<ImageView>(R.id.btnBack).setOnClickListener { finish() }
        findViewById<EditText>(R.id.etDetailMonths).isEnabled = false
        findViewById<RecyclerView>(R.id.rvTransactions).apply { layoutManager = LinearLayoutManager(this@PaymentDetailsActivity); adapter = transactions }
        findViewById<Button>(R.id.btnAddTransaction).setOnClickListener { button ->
            runAction(button) {
                val amount = Money.parse(findViewById<EditText>(R.id.etAddAmount).text.toString())
                DormRepository(db).addPayment(paymentId, amount, UUID.randomUUID().toString())
                findViewById<EditText>(R.id.etAddAmount).text.clear()
                refresh()
            }
        }
        findViewById<Button>(R.id.btnPayFullMonth).setOnClickListener { button ->
            runAction(button) {
                val payment = current ?: error("Reload this payment.")
                val due = totals?.balance ?: error("Reload this payment.")
                val rate = Money.fromStored(if (payment.isShortTerm) payment.dailyRate else payment.monthlyRate)
                DormRepository(db).addPayment(paymentId, minOf(rate, due), UUID.randomUUID().toString())
                refresh()
            }
        }
        findViewById<TextView>(R.id.tvFullyPaidMsg).setOnClickListener {
            val row = current ?: return@setOnClickListener
            val summary = totals ?: return@setOnClickListener
            AlertDialog.Builder(this).setTitle("Payment summary")
                .setMessage("${row.tenantName}\nRoom ${row.roomNumber}\nRecorded total: ₱${Money.text(summary.total)}\nPaid: ₱${Money.text(summary.paid)}\nBalance: ₱${Money.text(summary.balance)}\n\nLocal record only; no funds are transferred by this app.")
                .setPositiveButton("Close", null).show()
        }
        runAction { refresh() }
    }
    private suspend fun refresh() {
        val row = db.paymentDao().find(paymentId) ?: run {
            Toast.makeText(this, "Payment record no longer exists", Toast.LENGTH_LONG).show(); finish(); return
        }
        val ledger = db.paymentDao().transactionsFor(paymentId)
        val summary = PaymentTotals.forRecord(row, ledger)
        current = row; totals = summary
        findViewById<TextView>(R.id.tvDetailTenantName).text = row.tenantName
        findViewById<TextView>(R.id.tvDetailRoomInfo).text = "Room ${row.roomNumber} · " + if (row.isShortTerm) "₱${Money.text(Money.fromStored(row.dailyRate))} per day" else "₱${Money.text(Money.fromStored(row.monthlyRate))} per month"
        findViewById<TextView>(R.id.detailDurationLabel).text = if (row.isShortTerm) "Days to stay:" else "Months to stay:"
        findViewById<EditText>(R.id.etDetailMonths).setText((if (row.isShortTerm) row.daysToStay else row.monthsToStay).toString())
        findViewById<TextView>(R.id.tvDetailTotalNeeded).text = "Recorded total: ₱${Money.text(summary.total)}"
        findViewById<TextView>(R.id.tvDetailTotalPaid).text = "Total paid: ₱${Money.text(summary.paid)}"
        findViewById<TextView>(R.id.tvDetailBalance).text = "Balance: ₱${Money.text(summary.balance)}"
        if (summary.needsReview) {
            findViewById<TextView>(R.id.tvDetailTotalNeeded).text = "Older record · original rate or duration needs review"
            findViewById<TextView>(R.id.tvDetailBalance).text = "Balance unavailable until the original record is reviewed"
        }
        findViewById<Button>(R.id.btnPayFullMonth).text = if (row.isShortTerm) "Record next daily amount" else "Record next monthly amount"
        findViewById<View>(R.id.layoutAddPayment).visibility = if (!summary.needsReview && summary.balance > 0) View.VISIBLE else View.GONE
        findViewById<TextView>(R.id.tvFullyPaidMsg).apply {
            visibility = if (!summary.needsReview && summary.balance <= 0) View.VISIBLE else View.GONE
            text = "Fully paid · View payment summary"
        }
        transactions.updateData(ledger.map { Transaction(it.id, it.paymentId, it.tenantName, it.amount, it.date, it.type) })
    }
}
