package com.demo.huynhtanphat_k234111414_m01

import android.content.Context
import android.database.Cursor
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class CartAdapter(
    private val context: Context,
    private var cursor: Cursor
) : RecyclerView.Adapter<CartAdapter.CartVH>() {

    class CartVH(view: View) : RecyclerView.ViewHolder(view) {
        val txtName: TextView = view.findViewById(R.id.txtProductName)
        val txtQty: TextView = view.findViewById(R.id.txtQty)
        val txtPrice: TextView = view.findViewById(R.id.txtPrice)
    }

    fun setCursor(c: Cursor) {
        cursor = c
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CartVH {
        val v = LayoutInflater.from(context).inflate(R.layout.item_cart, parent, false)
        return CartVH(v)
    }

    override fun getItemCount(): Int = cursor.count

    override fun onBindViewHolder(holder: CartVH, position: Int) {
        if (!cursor.moveToPosition(position)) return
        val name = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_PRODUCT_NAME))
        val qty = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_QUANTITY))
        val line = cursor.getDouble(cursor.getColumnIndexOrThrow("LineTotal"))
        holder.txtName.text = name
        holder.txtQty.text = "Qty: $qty"
        holder.txtPrice.text = Money.format(line)
    }
}