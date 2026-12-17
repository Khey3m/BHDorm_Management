package com.example.appdevbhdormmanagementsystem

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.*
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import java.text.SimpleDateFormat
import java.util.*

class PaymentDetailsActivity : AppCompatActivity() {
    private lateinit var tvTenantName: TextView
    private lateinit var tvRoomInfo: TextView
    private lateinit var etMonths: EditText
    private lateinit var tvTotalNeeded: TextView
    private lateinit var tvTotalPaid: TextView
    private lateinit var tvBalance: TextView
    private lateinit var etAddAmount: EditText
    private lateinit var btnAddPay: Button
    private lateinit var btnPayFullMonth: Button
    private lateinit var layoutAddPayment: View
    private lateinit var tvFullyPaidMsg: TextView
    private lateinit var rvTransactions: RecyclerView
    private lateinit var transAdapter: TransactionAdapter

    private var payment: Payment? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_payment_details)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val paymentId = intent.getStringExtra("PAYMENT_ID")
        payment = DataManager.payments.find { it.id == paymentId }

        if (payment == null) {
            Toast.makeText(this, "Payment record not found", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        initViews()
        displayData()
        setupListeners()
        setupRecyclerView()
    }

    private fun initViews() {
        tvTenantName = findViewById(R.id.tvDetailTenantName)
        tvRoomInfo = findViewById(R.id.tvDetailRoomInfo)
        etMonths = findViewById(R.id.etDetailMonths)
        tvTotalNeeded = findViewById(R.id.tvDetailTotalNeeded)
        tvTotalPaid = findViewById(R.id.tvDetailTotalPaid)
        tvBalance = findViewById(R.id.tvDetailBalance)
        etAddAmount = findViewById(R.id.etAddAmount)
        btnAddPay = findViewById(R.id.btnAddTransaction)
        btnPayFullMonth = findViewById(R.id.btnPayFullMonth)
        layoutAddPayment = findViewById(R.id.layoutAddPayment)
        tvFullyPaidMsg = findViewById(R.id.tvFullyPaidMsg)
        rvTransactions = findViewById(R.id.rvTransactions)
    }

    private fun displayData() {
        payment?.let {
            tvTenantName.text = it.tenantName
            tvRoomInfo.text = "Room ${it.roomNumber} | ₱${it.monthlyRate}/month"
            etMonths.setText(it.monthsToStay.toString())
            btnPayFullMonth.text = "Pay Monthly Rate (₱${it.monthlyRate})"
            updateFinancials()
        }
    }

    private fun updateFinancials() {
        payment?.let { p ->
            val totalNeeded = p.totalAmountNeeded
            val totalPaid = p.getTotalPaid()
            val balance = p.balance

            tvTotalNeeded.text = "Total Needed: ₱%.2f".format(totalNeeded)
            tvTotalPaid.text = "Total Paid: ₱%.2f".format(totalPaid)
            tvBalance.text = "Balance: ₱%.2f".format(balance)
            
            p.status = if (balance <= 0) "Paid" else "Due"

            if (balance <= 0) {
                layoutAddPayment.visibility = View.GONE
                tvFullyPaidMsg.visibility = View.VISIBLE
                // We only show receipt when it transitions to fully paid or if specifically requested?
                // The user says "when the paid payment is already like fully paid it should ... show the total and reciept"
            } else {
                layoutAddPayment.visibility = View.VISIBLE
                tvFullyPaidMsg.visibility = View.GONE
            }
        }
    }

    private fun showReceiptDialog() {
        val view = layoutInflater.inflate(R.layout.layout_receipt, null)
        val tvName = view.findViewById<TextView>(R.id.tvReceiptTenant)
        val tvRoom = view.findViewById<TextView>(R.id.tvReceiptRoom)
        val tvDuration = view.findViewById<TextView>(R.id.tvReceiptDuration)
        val tvDate = view.findViewById<TextView>(R.id.tvReceiptDate)
        val tvTotal = view.findViewById<TextView>(R.id.tvReceiptTotal)

        payment?.let {
            tvName.text = it.tenantName
            tvRoom.text = "Room ${it.roomNumber}"
            tvDuration.text = "${it.monthsToStay} months"
            tvDate.text = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()).format(Date())
            tvTotal.text = "₱%.2f".format(it.getTotalPaid())
        }

        AlertDialog.Builder(this)
            .setView(view)
            .setPositiveButton("Close", null)
            .show()
    }

    private fun setupListeners() {
        findViewById<ImageView>(R.id.btnBack).setOnClickListener { finish() }

        etMonths.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                val newMonths = s.toString().toIntOrNull() ?: 0
                payment?.monthsToStay = newMonths
                updateFinancials()
            }
        })

        btnPayFullMonth.setOnClickListener {
            payment?.let { p ->
                if (p.balance <= 0) {
                    Toast.makeText(this, "Already fully paid", Toast.LENGTH_SHORT).show()
                } else {
                    recordTransaction(p.monthlyRate, "Monthly Rent Payment")
                }
            }
        }

        btnAddPay.setOnClickListener {
            val amount = etAddAmount.text.toString().toDoubleOrNull() ?: 0.0
            payment?.let { p ->
                if (p.balance <= 0) {
                    Toast.makeText(this, "Already fully paid", Toast.LENGTH_SHORT).show()
                } else if (amount > 0) {
                    if (amount > p.balance) {
                        Toast.makeText(this, "Amount exceeds balance. Paying ₱${p.balance} instead.", Toast.LENGTH_SHORT).show()
                        recordTransaction(p.balance, "Final Payment")
                    } else {
                        recordTransaction(amount, "Partial Payment")
                    }
                    etAddAmount.text.clear()
                }
            }
        }
        
        tvFullyPaidMsg.setOnClickListener {
            showReceiptDialog()
        }
    }

    private fun recordTransaction(amount: Double, type: String) {
        payment?.let { p ->
            val sdf = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
            val transaction = Transaction(
                id = UUID.randomUUID().toString(),
                paymentId = p.id,
                tenantName = p.tenantName,
                amount = amount,
                date = sdf.format(Date()),
                type = type
            )
            DataManager.transactions.add(transaction)
            updateFinancials()
            transAdapter.updateData(DataManager.transactions.filter { it.paymentId == p.id })
            
            if (p.balance <= 0) {
                showReceiptDialog()
            }
        }
    }

    private fun setupRecyclerView() {
        rvTransactions.layoutManager = LinearLayoutManager(this)
        val currentPaymentId = payment?.id ?: ""
        val filteredTrans = DataManager.transactions.filter { it.paymentId == currentPaymentId }
        transAdapter = TransactionAdapter(filteredTrans)
        rvTransactions.adapter = transAdapter
    }
}