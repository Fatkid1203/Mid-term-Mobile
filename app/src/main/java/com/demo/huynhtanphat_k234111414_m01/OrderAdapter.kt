package com.demo.huynhtanphat_k234111414_m01

import android.content.Context
import android.database.Cursor
import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class OrderAdapter(
    private val context: Context,
    private var cursor: Cursor
) : RecyclerView.Adapter<OrderAdapter.OrderVH>() {

    class OrderVH(view: View) : RecyclerView.ViewHolder(view) {
        val txtId: TextView = view.findViewById(R.id.txtOrderId)
        val txtStatus: TextView = view.findViewById(R.id.txtStatus)
        val txtCustomer: TextView = view.findViewById(R.id.txtCustomer)
        val txtEmail: TextView = view.findViewById(R.id.txtEmail)
        val txtDate: TextView = view.findViewById(R.id.txtOrderDate)
        val txtTotal: TextView = view.findViewById(R.id.txtOrderTotal)
    }

    fun setCursor(c: Cursor) {
        cursor = c
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): OrderVH {
        val v = LayoutInflater.from(context).inflate(R.layout.item_order, parent, false)
        return OrderVH(v)
    }

    override fun getItemCount(): Int = cursor.count

    override fun onBindViewHolder(holder: OrderVH, position: Int) {
        if (!cursor.moveToPosition(position)) return
        holder.txtId.text = "Order #${cursor.getInt(0)}"
        holder.txtCustomer.text = cursor.getString(1)
        holder.txtEmail.text = cursor.getString(2)
        holder.txtDate.text = cursor.getString(3)
        val status = cursor.getString(4)
        holder.txtStatus.text = status
        val total = cursor.getDouble(5)
        holder.txtTotal.text = Money.format(total)

        // Color-code status
        val color = when (status) {
            "COMPLETED" -> Color.parseColor("#388E3C")
            "DELIVERING" -> Color.parseColor("#1565C0")
            "PENDING" -> Color.parseColor("#FF6F00")
            "CANCELLED" -> Color.parseColor("#D32F2F")
            else -> Color.GRAY
        }
        holder.txtStatus.setBackgroundColor(color)
    }
}