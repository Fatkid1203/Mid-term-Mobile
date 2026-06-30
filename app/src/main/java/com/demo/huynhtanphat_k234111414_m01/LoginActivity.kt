package com.demo.huynhtanphat_k234111414_m01

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

/**
 * QUESTION 2 - Login + Account Lockout.
 *
 * Uses SQLiteOpenHelper to verify credentials, increments FailedAttempts,
 * and locks account after 3 failed attempts.
 */
class LoginActivity : AppCompatActivity() {

    private lateinit var db: DatabaseHelper
    private lateinit var session: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        db = DatabaseHelper(this)
        session = SessionManager(this)

        // Auto-redirect if already logged in
        if (session.isLoggedIn()) {
            goToHome(session.getCurrentRole())
            return
        }

        val edtEmail = findViewById<EditText>(R.id.edtEmail)
        val edtPassword = findViewById<EditText>(R.id.edtPassword)
        val btnLogin = findViewById<Button>(R.id.btnLogin)
        val txtMessage = findViewById<TextView>(R.id.txtMessage)

        btnLogin.setOnClickListener {
            val email = edtEmail.text.toString().trim()
            val password = edtPassword.text.toString().trim()

            if (email.isEmpty() || password.isEmpty()) {
                txtMessage.text = "Please enter email and password."
                return@setOnClickListener
            }

            val result = db.loginUser(email, password)
            if (result.success) {
                session.saveSession(result.userId, result.email, result.role, result.fullName)
                Toast.makeText(this, "Welcome ${result.fullName}", Toast.LENGTH_SHORT).show()
                goToHome(result.role)
            } else {
                txtMessage.text = result.message
            }
        }
    }

    private fun goToHome(role: String) {
        val intent = when (role) {
            "ADMIN" -> Intent(this, AdminDashboardActivity::class.java)
            else -> Intent(this, CustomerHomeActivity::class.java)
        }
        startActivity(intent)
        finish()
    }
}