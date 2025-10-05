package com.example.fnds2

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import models.User
import models.RegisterResponse
import network.RetrofitClient
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class RegisterActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.register)

        val emailLayout = findViewById<TextInputLayout>(R.id.emailLayout)
        val passwordLayout = findViewById<TextInputLayout>(R.id.passwordLayout)
        val nameLayout = findViewById<TextInputLayout>(R.id.nameLayout)
        val usernameLayout = findViewById<TextInputLayout>(R.id.userNameLayout)
        val confirmPasswordLayout = findViewById<TextInputLayout>(R.id.passwordsLayout)

        val etName = findViewById<TextInputEditText>(R.id.FullName)
        val etUsername = findViewById<TextInputEditText>(R.id.userName)
        val etEmail = findViewById<TextInputEditText>(R.id.userEmail)
        val etPassword = findViewById<TextInputEditText>(R.id.userPassword)
        val etConfirmPassword = findViewById<TextInputEditText>(R.id.userConfirmPassword)
        val btnSignUp = findViewById<Button>(R.id.btnSignUp)
        val tvLogin = findViewById<TextView>(R.id.tvLogin)
        // Redirect to Login page
        tvLogin.setOnClickListener {
            val intent = Intent(this, LoginActivity::class.java)
            startActivity(intent)
            finish() // optional → removes RegisterActivity from back stack
        }

        btnSignUp.setOnClickListener {
            val fullName = etName.text.toString().trim()
            val username = etUsername.text.toString().trim()
            val email = etEmail.text.toString().trim()
            val password = etPassword.text.toString()
            val confirmPassword = etConfirmPassword.text.toString()

            var isValid = true

            // Full Name validation
            if (fullName.isEmpty()) {
                nameLayout.error = "Full name is required"
                isValid = false
            } else if (fullName.length < 3) {
                nameLayout.error = "Full name must be at least 3 characters"
                isValid = false
            } else {
                nameLayout.error = null
            }

            // Username validation
            if (username.isEmpty()) {
                usernameLayout.error = "Username is required"
                isValid = false
            } else if (username.length < 3) {
                usernameLayout.error = "Username must be at least 3 characters"
                isValid = false
            } else {
                usernameLayout.error = null
            }

            // Email validation
            if (email.isEmpty()) {
                emailLayout.error = "Email is required"
                isValid = false
            } else if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                emailLayout.error = "Invalid email format"
                isValid = false
            } else {
                emailLayout.error = null
            }

            // Password validation
            val passwordRegex = Regex("^(?=.*[A-Za-z])(?=.*[0-9])(?=.*[_@#])[A-Za-z0-9_@#]{6,}$")
            if (password.isEmpty()) {
                passwordLayout.error = "Password is required"
                isValid = false
            } else if (!passwordRegex.matches(password)) {
                passwordLayout.error =
                    "Password must be at least 6 characters, alphanumeric, and contain at least one of _ @ #"
                isValid = false
            } else {
                passwordLayout.error = null
            }

            // Confirm Password validation
            if (confirmPassword.isEmpty()) {
                confirmPasswordLayout.error = "Confirm password is required"
                isValid = false
            } else if (password != confirmPassword) {
                confirmPasswordLayout.error = "Passwords do not match"
                isValid = false
            } else {
                confirmPasswordLayout.error = null
            }

            if (!isValid) return@setOnClickListener

            // ✅ If all valid → make API call
            val user = User(fullName, username, email, password)

            RetrofitClient.instance.registerUser(user).enqueue(object : Callback<RegisterResponse> {
                override fun onResponse(call: Call<RegisterResponse>, response: Response<RegisterResponse>) {
                    if (response.isSuccessful) {
                        val registerResponse = response.body()
                        if (registerResponse != null && registerResponse.status.equals("success", true)) {
                            Toast.makeText(this@RegisterActivity, "✅ ${registerResponse.message}", Toast.LENGTH_SHORT).show()
                            Handler(Looper.getMainLooper()).postDelayed({
                                startActivity(Intent(this@RegisterActivity, LoginActivity::class.java))
                                finish()
                            }, 2000)
                        } else {
                            Toast.makeText(this@RegisterActivity, "❌ ${registerResponse?.message ?: "Unknown error"}", Toast.LENGTH_LONG).show()
                        }
                    } else {
                        val errorMsg = response.errorBody()?.string() ?: "Unknown error"
                        Toast.makeText(this@RegisterActivity, "Error: $errorMsg", Toast.LENGTH_LONG).show()
                    }
                }

                override fun onFailure(call: Call<RegisterResponse>, t: Throwable) {
                    Toast.makeText(this@RegisterActivity, "Failed: ${t.message}", Toast.LENGTH_LONG).show()
                }
            })
        }

    }
}
