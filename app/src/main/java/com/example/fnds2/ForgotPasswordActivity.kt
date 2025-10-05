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

class ForgotPasswordActivity : AppCompatActivity() {

    private var isSending = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.forgot_password)

        val emailInput = findViewById<EditText>(R.id.email)
        val sendOtpBtn = findViewById<Button>(R.id.sendOtpBtn)
        val queue = Volley.newRequestQueue(this)

        sendOtpBtn.setOnClickListener {
            if (isSending) return@setOnClickListener

            val email = emailInput.text.toString().trim()
            if (email.isEmpty()) {
                Toast.makeText(this, "Please enter email", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            isSending = true
            sendOtpBtn.isEnabled = false

            val jsonBody = JSONObject().apply { put("email", email) }
            val url = "https://fastapi-app-jbug.onrender.com/users/forgot-password"

            val request = object : JsonObjectRequest(Request.Method.POST, url, jsonBody,
                { response ->
                    try {
                        val status = response.optString("status", "")
                        val message = response.optString("message", "")

                        if (status == "success") {
                            Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
                            val intent = Intent(this, ResetActivity::class.java)
                            intent.putExtra("email", email)
                            startActivity(intent)
                        } else {
                            Toast.makeText(this, "❌ $message", Toast.LENGTH_LONG).show()
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                        Toast.makeText(this, "Unexpected server response", Toast.LENGTH_SHORT).show()
                    } finally {
                        isSending = false
                        sendOtpBtn.isEnabled = true
                    }
                },
                { error ->
                    val errorMsg = error.networkResponse?.data?.let { String(it) } ?: error.message ?: "Unknown error"
                    Toast.makeText(this, "Network Error: $errorMsg", Toast.LENGTH_LONG).show()
                    isSending = false
                    sendOtpBtn.isEnabled = true
                }) {

                override fun getHeaders(): MutableMap<String, String> {
                    val headers = HashMap<String, String>()
                    headers["Content-Type"] = "application/json"
                    return headers
                }
            }

            queue.add(request)
        }
    }
}
