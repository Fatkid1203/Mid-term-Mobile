package com.demo.huynhtanphat_k234111414_m01

import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.demo.huynhtanphat_k234111414_m01.DatabaseHelper.Companion.COL_AVG_RATING
import com.demo.huynhtanphat_k234111414_m01.DatabaseHelper.Companion.COL_PRODUCT_DESC
import com.demo.huynhtanphat_k234111414_m01.DatabaseHelper.Companion.COL_PRODUCT_ID
import com.demo.huynhtanphat_k234111414_m01.DatabaseHelper.Companion.COL_PRODUCT_NAME
import com.demo.huynhtanphat_k234111414_m01.DatabaseHelper.Companion.COL_UNIT_PRICE

/**
 * ProductAdapter - simple RecyclerView Adapter backed by a Cursor.
 * Used for product search results on CustomerHomeActivity.
 */
class ProductAdapter(
    private val context: Context,
    private var cursor: android.database.Cursor
) : RecyclerView.Adapter<ProductAdapter.ProductVH>() {

    private val db = DatabaseHelper(context)
    private val session = SessionManager(context)

    class ProductVH(view: View) : RecyclerView.ViewHolder(view) {
        val txtName: TextView = view.findViewById(R.id.txtProductName)
        val txtDesc: TextView = view.findViewById(R.id.txtDescription)
        val txtPrice: TextView = view.findViewById(R.id.txtPrice)
        val txtRating: TextView = view.findViewById(R.id.txtRating)
        val btnDetail: Button = view.findViewById(R.id.btnDetail)
        val btnAddCart: Button = view.findViewById(R.id.btnAddCart)
    }

    fun setCursor(newCursor: android.database.Cursor) {
        cursor = newCursor
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProductVH {
        val view = LayoutInflater.from(context).inflate(R.layout.item_product, parent, false)
        return ProductVH(view)
    }

    override fun getItemCount(): Int = cursor.count

    override fun onBindViewHolder(holder: ProductVH, position: Int) {
        if (!cursor.moveToPosition(position)) return
        val productId = cursor.getInt(cursor.getColumnIndexOrThrow(COL_PRODUCT_ID))
        val name = cursor.getString(cursor.getColumnIndexOrThrow(COL_PRODUCT_NAME))
        val desc = cursor.getString(cursor.getColumnIndexOrThrow(COL_PRODUCT_DESC))
        val price = cursor.getDouble(cursor.getColumnIndexOrThrow(COL_UNIT_PRICE))
        val rating = cursor.getDouble(cursor.getColumnIndexOrThrow(COL_AVG_RATING))

        holder.txtName.text = name
        holder.txtDesc.text = desc ?: ""
        holder.txtPrice.text = Money.format(price)
        holder.txtRating.text = String.format("★ %.1f", rating)

        holder.btnDetail.setOnClickListener {
            val intent = Intent(context, ProductDetailActivity::class.java)
            intent.putExtra("productId", productId)
            context.startActivity(intent)
        }

        holder.btnAddCart.setOnClickListener {
            val userId = session.getCurrentUserId()
            if (userId == -1) {
                Toast.makeText(context, "Please login first.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            db.addToCart(userId, productId, 1)
            Toast.makeText(context, "Added to cart", Toast.LENGTH_SHORT).show()
        }
    }
}