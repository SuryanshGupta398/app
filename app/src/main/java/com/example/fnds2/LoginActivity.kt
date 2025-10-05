package com.example.fnds2

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.android.volley.Request
import com.android.volley.toolbox.JsonObjectRequest
import com.android.volley.toolbox.Volley
import org.json.JSONException
import org.json.JSONObject
import androidx.core.content.edit
import com.android.volley.RequestQueue

class LoginActivity : AppCompatActivity() {

    private lateinit var queue: RequestQueue

    override fun attachBaseContext(newBase: Context) {
        val sharedPref = newBase.getSharedPreferences("AppSettings", Context.MODE_PRIVATE)
        val lang = sharedPref.getString("AppLang", "en") ?: "en"
        val context = LocaleHelper.setLocale(newBase, lang)
        super.attachBaseContext(context)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.login)

        // Initialize Volley
        queue = Volley.newRequestQueue(this)

        // Dark mode
        val isDark = getSharedPreferences("AppSettings", Context.MODE_PRIVATE).getBoolean("DarkMode", false)
        if (isDark) setTheme(R.style.Theme_App_Dark)
        else setTheme(R.style.Theme_App_Light)

        val emailInput = findViewById<EditText>(R.id.email)
        val passwordInput = findViewById<EditText>(R.id.password)
        val signInBtn = findViewById<Button>(R.id.loginButton)
        val tvRegister = findViewById<TextView>(R.id.signUp)
        val forgotPasswordText = findViewById<TextView>(R.id.resetPassword)

        // Localized strings
        signInBtn.text = getString(R.string.login)
        tvRegister.text = getString(R.string.sign_up)
        forgotPasswordText.text = getString(R.string.forgot_password)

        tvRegister.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }

        forgotPasswordText.setOnClickListener {
            startActivity(Intent(this, ForgotPasswordActivity::class.java))
        }

        signInBtn.setOnClickListener {
            val email = emailInput.text.toString().trim()
            val password = passwordInput.text.toString().trim()

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, getString(R.string.enter_email_password), Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            loginUser(email, password)
        }
    }

    private fun loginUser(email: String, password: String) {
        val url = "https://fastapi-app-jbug.onrender.com/users/signin"
        val jsonBody = JSONObject().apply {
            put("email", email)
            put("password", password)
        }

        val request = object : JsonObjectRequest(Request.Method.POST, url, jsonBody,
            { response ->
                try {
                    Log.d("LoginResponse", response.toString())
                    val status = response.optString("status", "")
                    val userObj = response.optJSONObject("user")
                    val message = response.optString("message", "")

                    if (status.equals("success", ignoreCase = true) && userObj != null) {
                        val prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE)
                        prefs.edit {
                            putBoolean("isLoggedIn", true)
                            putString("username", userObj.optString("username", ""))
                            putString("full_name", userObj.optString("full_name", ""))
                            putString("email", userObj.optString("email", ""))
                            val localUserId = userObj.optString("email", "").hashCode()
                            putInt("loggedInUserId", localUserId)
                        }

                        Toast.makeText(this, getString(R.string.login_success), Toast.LENGTH_SHORT).show()
                        val intent = Intent(this, MainActivity::class.java)
                        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                        intent.putExtra("openAccount", true)
                        startActivity(intent)
                        finish()
                    } else {
                        Toast.makeText(this, "❌ $message", Toast.LENGTH_LONG).show()
                    }
                } catch (e: JSONException) {
                    e.printStackTrace()
                    Toast.makeText(this, getString(R.string.json_error), Toast.LENGTH_SHORT).show()
                }
            },
            { error ->
                try {
                    val data = error.networkResponse?.data
                    if (data != null) {
                        val errJson = JSONObject(String(data))
                        val msg = errJson.optString("detail", getString(R.string.login_failed))
                        Toast.makeText(this, "❌ $msg", Toast.LENGTH_LONG).show()
                        Log.e("LoginError", errJson.toString())
                    } else {
                        Toast.makeText(this, "⚠️ ${getString(R.string.network_error)}: ${error.message}", Toast.LENGTH_SHORT).show()
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                    Toast.makeText(this, getString(R.string.error_unexpected), Toast.LENGTH_SHORT).show()
                }
            }
        ) {
            override fun getHeaders(): MutableMap<String, String> {
                return hashMapOf("Content-Type" to "application/json")
            }
        }

        // Timeout 55 seconds
        request.retryPolicy = com.android.volley.DefaultRetryPolicy(
            55000,
            com.android.volley.DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
            com.android.volley.DefaultRetryPolicy.DEFAULT_BACKOFF_MULT
        )

        queue.add(request)
    }
}
