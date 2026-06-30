package com.demo.huynhtanphat_k234111414_m01

import android.database.Cursor
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.RatingBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.demo.huynhtanphat_k234111414_m01.DatabaseHelper.Companion.COL_AVG_RATING
import androidx.core.content.ContextCompat
import com.demo.huynhtanphat_k234111414_m01.DatabaseHelper.Companion.COL_COMMENT
import com.demo.huynhtanphat_k234111414_m01.DatabaseHelper.Companion.COL_FULL_NAME
import com.demo.huynhtanphat_k234111414_m01.DatabaseHelper.Companion.COL_PRODUCT_DESC
import com.demo.huynhtanphat_k234111414_m01.DatabaseHelper.Companion.COL_PRODUCT_NAME
import com.demo.huynhtanphat_k234111414_m01.DatabaseHelper.Companion.COL_RATING
import com.demo.huynhtanphat_k234111414_m01.DatabaseHelper.Companion.COL_UNIT_PRICE

/**
 * QUESTION 5 - Product Detail with rating + comment.
 * INSERT into ProductRating + UPDATE Product.AverageRating.
 */
class ProductDetailActivity : AppCompatActivity() {

    private lateinit var db: DatabaseHelper
    private lateinit var session: SessionManager
    private var productId: Int = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_product_detail)

        db = DatabaseHelper(this)
        session = SessionManager(this)
        productId = intent.getIntExtra("productId", -1)
        if (productId == -1) {
            finish()
            return
        }

        val txtName = findViewById<TextView>(R.id.txtName)
        val txtDesc = findViewById<TextView>(R.id.txtDescription)
        val txtPrice = findViewById<TextView>(R.id.txtPrice)
        val txtAvg = findViewById<TextView>(R.id.txtAvgRating)
        val ratingBar = findViewById<RatingBar>(R.id.ratingBar)
        val edtComment = findViewById<EditText>(R.id.edtComment)
        val btnSubmit = findViewById<Button>(R.id.btnSubmit)
        val reviewsContainer = findViewById<LinearLayout>(R.id.reviewsContainer)

        // Load product info
        val cursor: Cursor = db.getProductById(productId)
        if (cursor.moveToFirst()) {
            txtName.text = cursor.getString(cursor.getColumnIndexOrThrow(COL_PRODUCT_NAME))
            txtDesc.text = cursor.getString(cursor.getColumnIndexOrThrow(COL_PRODUCT_DESC))
            txtPrice.text = Money.format(cursor.getDouble(cursor.getColumnIndexOrThrow(COL_UNIT_PRICE)))
            txtAvg.text = String.format("Average rating: %.1f", cursor.getDouble(cursor.getColumnIndexOrThrow(COL_AVG_RATING)))
        }
        cursor.close()

        btnSubmit.setOnClickListener {
            val userId = session.getCurrentUserId()
            if (userId == -1) {
                Toast.makeText(this, "Please login first.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val rating = ratingBar.rating.toInt().coerceIn(1, 5)
            val comment = edtComment.text.toString().trim()
            db.insertRatingAndComment(userId, productId, rating, comment)
            Toast.makeText(this, "Thanks for your rating!", Toast.LENGTH_SHORT).show()
            edtComment.setText("")
            refreshProductInfo(txtName, txtDesc, txtPrice, txtAvg)
            refreshReviews(reviewsContainer)
        }

        refreshReviews(reviewsContainer)
    }

    private fun refreshProductInfo(
        txtName: TextView, txtDesc: TextView, txtPrice: TextView, txtAvg: TextView
    ) {
        val c = db.getProductById(productId)
        if (c.moveToFirst()) {
            txtName.text = c.getString(c.getColumnIndexOrThrow(COL_PRODUCT_NAME))
            txtDesc.text = c.getString(c.getColumnIndexOrThrow(COL_PRODUCT_DESC))
            txtPrice.text = Money.format(c.getDouble(c.getColumnIndexOrThrow(COL_UNIT_PRICE)))
            txtAvg.text = String.format("Average rating: %.1f", c.getDouble(c.getColumnIndexOrThrow(COL_AVG_RATING)))
        }
        c.close()
    }

    private fun refreshReviews(container: LinearLayout) {
        container.removeAllViews()
        val c = db.getProductRatings(productId)
        if (c.count == 0) {
            val tv = TextView(this)
            tv.text = "No reviews yet."
            tv.setTextColor(ContextCompat.getColor(this, R.color.text_secondary))
            container.addView(tv)
        }
        while (c.moveToNext()) {
            val name = c.getString(c.getColumnIndexOrThrow(COL_FULL_NAME))
            val rating = c.getInt(c.getColumnIndexOrThrow(COL_RATING))
            val comment = c.getString(c.getColumnIndexOrThrow(COL_COMMENT)) ?: ""
            val tv = TextView(this)
            val stars = "★".repeat(rating) + "☆".repeat(5 - rating)
            tv.text = "$name $stars\n${comment.ifEmpty { "(no comment)" }}"
            tv.setTextColor(ContextCompat.getColor(this, R.color.text_primary))
            tv.setPadding(0, 8, 0, 16)
            container.addView(tv)
        }
        c.close()
    }
}