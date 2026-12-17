package com.example.appdevbhdormmanagementsystem

import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView

class PaymentAdapter(
    private var payments: List<Payment>,
    private val onDeleteClick: (Payment) -> Unit
) : RecyclerView.Adapter<PaymentAdapter.PaymentViewHolder>() {

    class PaymentViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvName: TextView = view.findViewById(R.id.tvPaymentTenantName)
        val tvRoom: TextView = view.findViewById(R.id.tvPaymentRoom)
        val tvDetails: TextView = view.findViewById(R.id.tvPaymentDetails)
        val tvBalance: TextView = view.findViewById(R.id.tvPaymentBalance)
        val tvStatus: TextView = view.findViewById(R.id.tvPaymentStatus)
        val btnDelete: ImageView = view.findViewById(R.id.btnDeletePayment)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PaymentViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_payment, parent, false)
        return PaymentViewHolder(view)
    }

    override fun onBindViewHolder(holder: PaymentViewHolder, position: Int) {
        val payment = payments[position]
        holder.tvName.text = payment.tenantName
        holder.tvRoom.text = "Room ${payment.roomNumber}"
        holder.tvDetails.text = if (payment.status == "Needs review") "Older record · rate or duration needs review" else "${if (payment.isShortTerm) "${payment.daysToStay} days" else "${payment.monthsToStay} months"} | Total: ₱%.2f".format(payment.totalAmountNeeded)
        
        if (payment.status != "Needs review" && payment.balance > 0) {
            holder.tvBalance.text = "Balance: ₱%.2f".format(payment.balance)
            holder.tvBalance.visibility = View.VISIBLE
        } else {
            holder.tvBalance.visibility = View.GONE
        }

        holder.tvStatus.text = payment.status
        val context = holder.itemView.context
        if (payment.status == "Paid") {
            holder.tvStatus.setTextColor(ContextCompat.getColor(context, R.color.status_green))
            holder.tvStatus.setBackgroundResource(R.drawable.bg_card)
            holder.tvStatus.backgroundTintList = ContextCompat.getColorStateList(context, R.color.status_green_bg)
        } else {
            holder.tvStatus.setTextColor(ContextCompat.getColor(context, R.color.status_red))
            holder.tvStatus.setBackgroundResource(R.drawable.bg_card)
            holder.tvStatus.backgroundTintList = ContextCompat.getColorStateList(context, R.color.status_red_bg)
        }

        holder.itemView.setOnClickListener {
            val intent = Intent(context, PaymentDetailsActivity::class.java)
            intent.putExtra("PAYMENT_ID", payment.id)
            context.startActivity(intent)
        }

        holder.btnDelete.setOnClickListener { onDeleteClick(payment) }
    }

    override fun getItemCount() = payments.size

    fun updateData(newPayments: List<Payment>) {
        payments = newPayments
        notifyDataSetChanged()
    }
}
