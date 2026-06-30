package com.demo.huynhtanphat_k234111414_m01

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.util.TypedValue
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

/**
 * Admin Dashboard - combines all 4 admin sections:
 *  - Q7 Order Management (LIMIT/OFFSET pagination)
 *  - Q8 Revenue by Category (GROUP BY, SUM)
 *  - Q9 Top 10 Best-Selling Products (LIMIT 10)
 *  - Q10 Customer Segmentation (UPDATE ... CASE)
 */
class AdminDashboardActivity : AppCompatActivity() {

    private lateinit var db: DatabaseHelper
    private lateinit var session: SessionManager

    private var currentPage = 0
    private val pageSize = 5
    private var totalOrders = 0

    private lateinit var recyclerOrders: RecyclerView
    private lateinit var orderAdapter: OrderAdapter
    private lateinit var txtPageInfo: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_admin_dashboard)

        db = DatabaseHelper(this)
        session = SessionManager(this)

        // Role guard
        if (!session.isLoggedIn() || session.getCurrentRole() != "ADMIN") {
            Toast.makeText(this, "Admin access only.", Toast.LENGTH_SHORT).show()
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return
        }

        // Q7 - Orders
        recyclerOrders = findViewById(R.id.recyclerOrders)
        recyclerOrders.layoutManager = LinearLayoutManager(this)
        txtPageInfo = findViewById<TextView>(R.id.txtOrderPageInfo)

        totalOrders = db.getTotalOrdersCount()
        loadOrders()

        findViewById<Button>(R.id.btnOrdersPrev).setOnClickListener {
            if (currentPage > 0) {
                currentPage--
                loadOrders()
            } else {
                Toast.makeText(this, "Already on first page.", Toast.LENGTH_SHORT).show()
            }
        }
        findViewById<Button>(R.id.btnOrdersNext).setOnClickListener {
            if ((currentPage + 1) * pageSize < totalOrders) {
                currentPage++
                loadOrders()
            } else {
                Toast.makeText(this, "No more pages.", Toast.LENGTH_SHORT).show()
            }
        }

        // Q8 - Revenue by Category
        renderRevenueByCategory()

        // Q9 - Top 10 Best-Selling
        renderTopProducts()

        // Q10 - Customer Segmentation
        renderSegmentation()

        findViewById<Button>(R.id.btnUpdateTiers).setOnClickListener {
            db.updateCustomerTiers()
            Toast.makeText(this, "Customer tiers updated.", Toast.LENGTH_SHORT).show()
            renderSegmentation()
        }

        // Logout
        findViewById<Button>(R.id.btnLogout).setOnClickListener {
            session.clearSession()
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }
    }

    private fun loadOrders() {
        orderAdapter = OrderAdapter(this, db.getAdminOrders(currentPage, pageSize))
        recyclerOrders.adapter = orderAdapter
        val totalPages = if (totalOrders == 0) 0 else ((totalOrders + pageSize - 1) / pageSize)
        txtPageInfo.text = "Page ${currentPage + 1} of $totalPages (Total: $totalOrders orders)"
    }

    // ----- Q8 - Revenue by Category with bar chart -----
    private fun renderRevenueByCategory() {
        val container = findViewById<LinearLayout>(R.id.revenueContainer)
        container.removeAllViews()
        val data = db.getRevenueByCategory()
        if (data.isEmpty()) {
            val tv = TextView(this)
            tv.text = "No completed orders yet."
            tv.setTextColor(ContextCompat.getColor(this, R.color.text_secondary))
            container.addView(tv)
            return
        }

        // Header row
        val header = TextView(this)
        header.text = "Category                Sold      Revenue"
        header.setTextColor(ContextCompat.getColor(this, R.color.text_primary))
        header.setTypeface(null, android.graphics.Typeface.BOLD)
        container.addView(header)

        val maxRev = data.maxOf { it.totalRevenue }.coerceAtLeast(1.0)
        for (row in data) {
            val rowLayout = LinearLayout(this)
            rowLayout.orientation = LinearLayout.HORIZONTAL
            rowLayout.gravity = android.view.Gravity.CENTER_VERTICAL
            rowLayout.setPadding(0, 6, 0, 6)

            val label = TextView(this)
            label.text = row.categoryName
            label.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f)
            label.layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.0f)
            rowLayout.addView(label)

            // Bar chart via ProgressBar horizontal
            val bar = ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal)
            val barParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 3.0f)
            barParams.setMargins(8, 0, 8, 0)
            bar.layoutParams = barParams
            bar.max = 100
            bar.progress = ((row.totalRevenue / maxRev) * 100).toInt()
            bar.progressTintList = android.content.res.ColorStateList.valueOf(Color.parseColor("#1565C0"))
            rowLayout.addView(bar)

            val value = TextView(this)
            value.text = "${row.totalProductsSold} · ${Money.format(row.totalRevenue)}"
            value.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f)
            value.setTextColor(ContextCompat.getColor(this, R.color.primary))
            value.layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT)
            rowLayout.addView(value)

            container.addView(rowLayout)
        }
    }

    // ----- Q9 - Top 10 Best-Selling -----
    private fun renderTopProducts() {
        val container = findViewById<LinearLayout>(R.id.topProductsContainer)
        container.removeAllViews()
        val data = db.getTop10BestSellingProducts()
        if (data.isEmpty()) {
            val tv = TextView(this)
            tv.text = "No completed orders yet."
            tv.setTextColor(ContextCompat.getColor(this, R.color.text_secondary))
            container.addView(tv)
            return
        }
        for ((idx, p) in data.withIndex()) {
            val tv = TextView(this)
            tv.text = String.format("#%d  %s  —  %d sold", idx + 1, p.productName, p.totalQuantitySold)
            tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f)
            tv.setPadding(0, 6, 0, 6)
            tv.setTextColor(ContextCompat.getColor(this, if (idx < 3) R.color.accent else R.color.text_primary))
            if (idx < 3) tv.setTypeface(null, android.graphics.Typeface.BOLD)
            container.addView(tv)
        }
    }

    // ----- Q10 - Customer Segmentation -----
    private fun renderSegmentation() {
        val container = findViewById<LinearLayout>(R.id.segmentationContainer)
        container.removeAllViews()
        val data = db.getCustomerSegmentation()
        if (data.isEmpty()) {
            val tv = TextView(this)
            tv.text = "No customers."
            tv.setTextColor(ContextCompat.getColor(this, R.color.text_secondary))
            container.addView(tv)
            return
        }

        // Header
        val header = TextView(this)
        header.text = "Customer                Spent          Tier"
        header.setTextColor(ContextCompat.getColor(this, R.color.text_primary))
        header.setTypeface(null, android.graphics.Typeface.BOLD)
        container.addView(header)

        for (c in data) {
            val row = TextView(this)
            row.text = String.format("%s — %s — %s", c.fullName, Money.format(c.totalSpent), c.tier)
            row.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f)
            row.setPadding(0, 6, 0, 6)
            val color = when (c.tier) {
                "Gold" -> Color.parseColor("#FFD700")
                "Silver" -> Color.parseColor("#9E9E9E")
                else -> Color.parseColor("#CD7F32")
            }
            row.setTextColor(color)
            if (c.tier == "Gold") row.setTypeface(null, android.graphics.Typeface.BOLD)
            container.addView(row)
        }
    }
}