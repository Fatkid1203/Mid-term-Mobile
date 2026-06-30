package com.demo.huynhtanphat_k234111414_m01

import android.content.Intent
import android.database.Cursor
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

/**
 * QUESTION 3 - Customer Home: search and add to cart.
 */
class CustomerHomeActivity : AppCompatActivity() {

    private lateinit var db: DatabaseHelper
    private lateinit var session: SessionManager
    private lateinit var recycler: RecyclerView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_customer_home)

        db = DatabaseHelper(this)
        session = SessionManager(this)

        // Greeting
        val name = session.getCurrentFullName().ifEmpty { "Customer" }
        findViewById<TextView>(R.id.txtGreeting).text = "Hello, $name"

        // Recycler
        recycler = findViewById(R.id.recyclerProducts)
        recycler.layoutManager = LinearLayoutManager(this)
        recycler.adapter = ProductAdapter(this, db.getAllProducts())

        // Search
        val edtKeyword = findViewById<EditText>(R.id.edtKeyword)
        val edtMinPrice = findViewById<EditText>(R.id.edtMinPrice)
        val edtMaxPrice = findViewById<EditText>(R.id.edtMaxPrice)
        findViewById<Button>(R.id.btnSearch).setOnClickListener {
            val keyword = edtKeyword.text.toString()
            val minP = edtMinPrice.text.toString().toDoubleOrNull() ?: 0.0
            val maxP = edtMaxPrice.text.toString().toDoubleOrNull() ?: Double.MAX_VALUE
            (recycler.adapter as ProductAdapter).setCursor(db.searchProducts(keyword, minP, maxP))
        }

        // Cart / Profile / Logout
        findViewById<Button>(R.id.btnCart).setOnClickListener {
            startActivity(Intent(this, CartActivity::class.java))
        }
        findViewById<Button>(R.id.btnProfile).setOnClickListener {
            startActivity(Intent(this, ProfileActivity::class.java))
        }
        findViewById<Button>(R.id.btnLogout).setOnClickListener {
            session.clearSession()
            Toast.makeText(this, "Logged out", Toast.LENGTH_SHORT).show()
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }
    }

    override fun onResume() {
        super.onResume()
        // Refresh product list (in case ratings changed average rating)
        val cur: Cursor = db.getAllProducts()
        (recycler.adapter as ProductAdapter).setCursor(cur)
    }
}