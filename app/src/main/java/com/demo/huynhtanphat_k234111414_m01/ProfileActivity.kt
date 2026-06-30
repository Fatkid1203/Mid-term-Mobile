package com.demo.huynhtanphat_k234111414_m01

import android.graphics.Color
import android.os.Bundle
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

/**
 * QUESTION 6 - My Profile (stats + word cloud).
 *
 * Aggregates:
 *  - COUNT(*) FROM Orders WHERE UserID=?
 *  - COUNT(*) WHERE Status='DELIVERING'
 *  - IFNULL(SUM(TotalAmount),0) WHERE Status='COMPLETED'
 *
 * Word cloud:
 *  - SELECT Comment FROM ProductRating WHERE UserID=? AND Comment IS NOT NULL
 *  - Tokenize, count frequency, display TextViews with size by frequency.
 */
class ProfileActivity : AppCompatActivity() {

    private lateinit var db: DatabaseHelper
    private lateinit var session: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profile)

        db = DatabaseHelper(this)
        session = SessionManager(this)

        val userId = session.getCurrentUserId()
        if (userId == -1) {
            finish()
            return
        }

        findViewById<TextView>(R.id.txtName).text = session.getCurrentFullName()
        findViewById<TextView>(R.id.txtEmail).text = session.getCurrentEmail()

        findViewById<Button>(R.id.btnBack).setOnClickListener { finish() }

        // Stats
        val stats = db.getCustomerProfileStats(userId)
        findViewById<TextView>(R.id.txtTotalOrders).text = "Total orders: ${stats.totalOrders}"
        findViewById<TextView>(R.id.txtDelivering).text = "Delivering: ${stats.deliveringOrders}"
        findViewById<TextView>(R.id.txtCompleted).text = "Completed: ${stats.completedOrders}"
        findViewById<TextView>(R.id.txtTotalSpent).text = "Total spent: ${Money.format(stats.totalSpent)}"

        // Word cloud
        val comments = db.getCustomerComments(userId)
        val container = findViewById<LinearLayout>(R.id.wordCloudContainer)
        val noComments = findViewById<TextView>(R.id.txtNoComments)

        if (comments.isEmpty()) {
            noComments.visibility = View.VISIBLE
            container.visibility = View.GONE
        } else {
            noComments.visibility = View.GONE
            container.visibility = View.VISIBLE
            renderWordCloud(container, comments)
        }
    }

    private fun renderWordCloud(container: LinearLayout, comments: List<String>) {
        // Tokenize & count
        val stopWords = setOf(
            "the", "a", "an", "and", "or", "but", "is", "are", "was", "were",
            "for", "of", "to", "in", "on", "at", "by", "with", "this", "that",
            "i", "you", "it", "be", "as", "from", "have", "has", "had", "not"
        )

        val freq = HashMap<String, Int>()
        for (c in comments) {
            val tokens = c.lowercase()
                .replace(Regex("[^a-z0-9 ]"), " ")
                .split(Regex("\\s+"))
                .filter { it.isNotBlank() && it !in stopWords && it.length > 2 }
            for (t in tokens) {
                freq[t] = (freq[t] ?: 0) + 1
            }
        }

        if (freq.isEmpty()) {
            container.visibility = View.GONE
            findViewById<TextView>(R.id.txtNoComments).visibility = View.VISIBLE
            return
        }

        // Sort by frequency desc, take top 25
        val sorted = freq.entries.sortedByDescending { it.value }.take(25)
        val maxFreq = sorted.first().value
        val minFreq = sorted.last().value
        val colorOptions = listOf(
            Color.parseColor("#1565C0"),
            Color.parseColor("#FF6F00"),
            Color.parseColor("#388E3C"),
            Color.parseColor("#7B1FA2"),
            Color.parseColor("#D32F2F")
        )

        for ((idx, entry) in sorted.withIndex()) {
            val tv = TextView(this)
            // Map frequency to font size 12sp..28sp
            val range = (maxFreq - minFreq).coerceAtLeast(1)
            val ratio = (entry.value - minFreq).toFloat() / range
            val sizeSp = (12 + ratio * 16)
            tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, sizeSp)
            tv.setTextColor(colorOptions[idx % colorOptions.size])
            tv.text = "${entry.key} (${entry.value})"
            tv.setPadding(8, 4, 8, 4)
            tv.gravity = Gravity.START
            container.addView(tv)
        }
    }
}