package com.example.fnds2

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.android.volley.Request
import com.android.volley.toolbox.JsonObjectRequest
import com.android.volley.toolbox.Volley
import org.json.JSONObject

class ResetActivity : AppCompatActivity() {

    private var isSending = false  // Prevent multiple clicks

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.reset_password)

        val queue = Volley.newRequestQueue(this)
        val email = intent.getStringExtra("email") ?: ""

        val otpInput = findViewById<EditText>(R.id.otpInput)
        val newPasswordInput = findViewById<EditText>(R.id.newPasswordInput)
        val resetBtn = findViewById<Button>(R.id.resetBtn)

        // ✅ Set button text from string resource
        resetBtn.text = getString(R.string.reset_password)

        resetBtn.setOnClickListener {
            if (isSending) return@setOnClickListener

            val otp = otpInput.text.toString().trim()
            val newPassword = newPasswordInput.text.toString().trim()

            if (otp.isEmpty() || newPassword.isEmpty()) {
                Toast.makeText(this, getString(R.string.error_empty_fields), Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            isSending = true
            resetBtn.isEnabled = false
            resetBtn.text = getString(R.string.processing)

            val url = "https://fastapi-app-jbug.onrender.com/users/reset-password"

            val jsonBody = JSONObject().apply {
                put("email", email)
                put("otp", otp)
                put("new_password", newPassword)
            }

            val request = object : JsonObjectRequest(
                Request.Method.POST, url, jsonBody,
                { response ->
                    val status = response.optString("status", "")
                    val message = response.optString("message", getString(R.string.password_reset_success))

                    if (status.equals("success", ignoreCase = true)) {
                        Toast.makeText(this, "✅ $message", Toast.LENGTH_SHORT).show()
                        goToLogin()
                    } else {
                        Toast.makeText(this, "❌ $message", Toast.LENGTH_SHORT).show()
                    }

                    isSending = false
                    resetBtn.isEnabled = true
                    resetBtn.text = getString(R.string.reset_password)
                },
                { error ->
                    val data = error.networkResponse?.data
                    val msg = if (data != null) {
                        try {
                            JSONObject(String(data)).optString("detail", "Network error")
                        } catch (e: Exception) {
                            "Network error"
                        }
                    } else {
                        error.message ?: "Unknown error"
                    }

                    Toast.makeText(this, "⚠️ $msg", Toast.LENGTH_LONG).show()
                    isSending = false
                    resetBtn.isEnabled = true
                    resetBtn.text = getString(R.string.reset_password)
                }
            ) {
                override fun getHeaders(): MutableMap<String, String> {
                    return hashMapOf("Content-Type" to "application/json")
                }
            }

            // ⏳ Set timeout like in LoginActivity
            request.retryPolicy = com.android.volley.DefaultRetryPolicy(
                55000,
                com.android.volley.DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                com.android.volley.DefaultRetryPolicy.DEFAULT_BACKOFF_MULT
            )

            queue.add(request)
        }
    }

    private fun goToLogin() {
        val intent = Intent(this, LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }
}
