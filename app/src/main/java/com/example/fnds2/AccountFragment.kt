package com.example.fnds2

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.appcompat.app.AlertDialog
import androidx.core.content.ContextCompat
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.android.volley.Request
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import java.net.URLEncoder

class AccountFragment : Fragment() {

    private lateinit var tvUsername: TextView
    private lateinit var tvEmail: TextView
    private lateinit var btnLogin: Button
    private lateinit var btnRegister: Button
    private lateinit var btnLogout: Button
    private lateinit var btnDelete: Button

    private val sharedPrefName = "UserPrefs"

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.account, container, false)

        // Initialize views
        tvUsername = view.findViewById(R.id.tvUsername)
        tvEmail = view.findViewById(R.id.tvEmail)
        btnLogin = view.findViewById(R.id.btnLogin)
        btnRegister = view.findViewById(R.id.btnRegister)
        btnLogout = view.findViewById(R.id.logOut)
        btnDelete = view.findViewById(R.id.deleteAccount)

        // Buttons click listeners
        btnLogin.setOnClickListener {
            startActivity(Intent(requireContext(), LoginActivity::class.java))
        }

        btnRegister.setOnClickListener {
            startActivity(Intent(requireContext(), RegisterActivity::class.java))
        }

        btnLogout.setOnClickListener { logoutUser() }
        btnDelete.setOnClickListener { confirmDeleteAccount() }

        return view
    }

    override fun onResume() {
        super.onResume()
        refreshUI()
    }

    private fun refreshUI() {
        val sharedPref = requireContext().getSharedPreferences(sharedPrefName, Context.MODE_PRIVATE)
        val isLoggedIn = sharedPref.getBoolean("isLoggedIn", false)

        if (isLoggedIn) {
            val fullName = sharedPref.getString("full_name", getString(R.string.guest_user))
            val email = sharedPref.getString("email", "guest@gmail.com")

            tvUsername.text = fullName
            tvEmail.text = email

            btnLogin.visibility = View.GONE
            btnRegister.visibility = View.GONE
            btnLogout.visibility = View.VISIBLE
            btnDelete.visibility = View.VISIBLE
        } else {
            tvUsername.text = getString(R.string.guest_user)
            tvEmail.text = "guest@gmail.com"

            btnLogin.visibility = View.VISIBLE
            btnRegister.visibility = View.VISIBLE
            btnLogout.visibility = View.GONE
            btnDelete.visibility = View.GONE
        }
    }

    private fun logoutUser() {
        val sharedPref = requireContext().getSharedPreferences(sharedPrefName, Context.MODE_PRIVATE)
        if (!sharedPref.getBoolean("isLoggedIn", false)) {
            Toast.makeText(requireContext(), getString(R.string.no_account_logged_in), Toast.LENGTH_SHORT).show()
            return
        }

        val dialog = MaterialAlertDialogBuilder(requireContext())
            .setTitle(getString(R.string.logout))
            .setMessage(getString(R.string.logout_confirm))
            .setPositiveButton(getString(R.string.yes)) { _, _ ->
                sharedPref.edit().clear().apply()
                refreshUI()
                Toast.makeText(requireContext(), getString(R.string.logged_out_success), Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton(getString(R.string.cancel), null)
            .create()

        dialog.setOnShowListener {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE)?.setTextColor(ContextCompat.getColor(requireContext(), android.R.color.black))
            dialog.getButton(AlertDialog.BUTTON_NEGATIVE)?.setTextColor(ContextCompat.getColor(requireContext(), android.R.color.black))
        }

        dialog.show()
    }

    private fun confirmDeleteAccount() {
        val sharedPref = requireContext().getSharedPreferences(sharedPrefName, Context.MODE_PRIVATE)
        val email = sharedPref.getString("email", null)
        if (email == null) {
            Toast.makeText(requireContext(), getString(R.string.no_account_found), Toast.LENGTH_SHORT).show()
            return
        }

        val dialog = MaterialAlertDialogBuilder(requireContext())
            .setTitle(getString(R.string.delete_account))
            .setMessage(getString(R.string.delete_account_confirm))
            .setPositiveButton(getString(R.string.yes)) { _, _ ->
                deleteAccount(email)
            }
            .setNegativeButton(getString(R.string.cancel), null)
            .create()

        dialog.setOnShowListener {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE)?.setTextColor(ContextCompat.getColor(requireContext(), android.R.color.black))
            dialog.getButton(AlertDialog.BUTTON_NEGATIVE)?.setTextColor(ContextCompat.getColor(requireContext(), android.R.color.black))
        }

        dialog.show()
    }

    private fun deleteAccount(email: String) {
        val encodedEmail = URLEncoder.encode(email, "UTF-8")
        val url = "https://fastapi-app-jbug.onrender.com/users/delete/$encodedEmail"

        val request = StringRequest(Request.Method.DELETE, url,
            { response ->
                val sharedPref = requireContext().getSharedPreferences(sharedPrefName, Context.MODE_PRIVATE)
                sharedPref.edit().clear().apply()
                refreshUI()
                Toast.makeText(requireContext(), getString(R.string.account_deleted), Toast.LENGTH_SHORT).show()
            },
            { error ->
                Toast.makeText(requireContext(), getString(R.string.delete_failed, error.message ?: "Unknown error"), Toast.LENGTH_SHORT).show()
            }
        )

        Volley.newRequestQueue(requireContext()).add(request)
    }
}
