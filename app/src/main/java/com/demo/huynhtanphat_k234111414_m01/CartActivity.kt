package com.demo.huynhtanphat_k234111414_m01

import android.content.Intent
import android.database.Cursor
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.demo.huynhtanphat_k234111414_m01.DatabaseHelper.Companion.COL_IS_LOCKED

/**
 * QUESTION 4 - Cart + Checkout.
 * Login check, lock check, INSERT Orders + OrderDetail, UPDATE TotalAmount, DELETE Cart.
 */
class CartActivity : AppCompatActivity() {

    private lateinit var db: DatabaseHelper
    private lateinit var session: SessionManager
    private lateinit var adapter: CartAdapter
    private lateinit var recycler: RecyclerView
    private lateinit var txtTotal: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_cart)

        db = DatabaseHelper(this)
        session = SessionManager(this)

        recycler = findViewById(R.id.recyclerCart)
        recycler.layoutManager = LinearLayoutManager(this)
        adapter = CartAdapter(this, db.getCartItems(session.getCurrentUserId()))
        recycler.adapter = adapter

        txtTotal = findViewById(R.id.txtTotal)

        findViewById<Button>(R.id.btnBack).setOnClickListener {
            finish()
        }

        findViewById<Button>(R.id.btnCheckout).setOnClickListener {
            handleCheckout()
        }

        updateTotal()
    }

    override fun onResume() {
        super.onResume()
        refresh()
    }

    private fun refresh() {
        adapter.setCursor(db.getCartItems(session.getCurrentUserId()))
        updateTotal()
    }

    private fun updateTotal() {
        val total = db.getCartTotal(session.getCurrentUserId())
        txtTotal.text = "Total: ${Money.format(total)}"
    }

    private fun handleCheckout() {
        val userId = session.getCurrentUserId()

        // 1. Login check
        if (!session.isLoggedIn() || userId == -1) {
            Toast.makeText(this, "Please login to checkout.", Toast.LENGTH_SHORT).show()
            startActivity(Intent(this, LoginActivity::class.java))
            return
        }

        // 2. Check Users table by UserID - check IsLocked
        val userCursor: Cursor = db.getUserById(userId)
        if (!userCursor.moveToFirst()) {
            userCursor.close()
            Toast.makeText(this, "User not found.", Toast.LENGTH_SHORT).show()
            return
        }
        val isLocked = userCursor.getInt(userCursor.getColumnIndexOrThrow(COL_IS_LOCKED))
        userCursor.close()
        if (isLocked == 1) {
            Toast.makeText(this, "Your account is locked. Checkout blocked.", Toast.LENGTH_LONG).show()
            return
        }

        // 3. Cart empty?
        val items = db.getCartItems(userId)
        if (items.count == 0) {
            items.close()
            Toast.makeText(this, "Your cart is empty.", Toast.LENGTH_SHORT).show()
            return
        }
        items.close()

        // 4. Perform checkout
        val orderId = db.checkout(userId)
        if (orderId > 0) {
            Toast.makeText(this, "Order placed successfully (#$orderId)", Toast.LENGTH_LONG).show()
            refresh()
        } else {
            Toast.makeText(this, "Checkout failed.", Toast.LENGTH_SHORT).show()
        }
    }
}