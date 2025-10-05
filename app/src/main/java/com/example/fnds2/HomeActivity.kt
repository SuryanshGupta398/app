package com.example.fnds2

import android.annotation.SuppressLint
import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.card.MaterialCardView

class HomeActivity : Fragment() {
    @SuppressLint("SetTextI18n")
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.home, container, false)
        val tvWelcome = view.findViewById<TextView>(R.id.tvWelcome)

        // 🔹 Get full_name from SharedPreferences
        val sharedPref = requireContext().getSharedPreferences("UserPrefs", Context.MODE_PRIVATE)
        val fullName = sharedPref.getString("full_name", "Guest User") ?: "Guest User"

        // 🔹 Display personalized welcome message
        tvWelcome.text = getString(R.string.welcome_message, fullName)

        // Ensure marquee starts after the view is laid out
        tvWelcome.post {
            tvWelcome.isSelected = true
            tvWelcome.requestFocus()
        }

        // Button to Verify News
        val btnVerifyNews = view.findViewById<MaterialCardView>(R.id.cardVerifyNews)
        btnVerifyNews.setOnClickListener {
            (activity as? MainActivity)?.loadFragment(Verify_news_activity(), "verify_news")
        }

        // Button to Categories
        val btnCategories = view.findViewById<MaterialCardView>(R.id.cardCategories)
        btnCategories.setOnClickListener {
            (activity as? MainActivity)?.loadFragment(Categories(), "categories")
        }
        val savedBtn = view.findViewById<MaterialCardView>(R.id.cardSaved)
        savedBtn.setOnClickListener {
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, SavedFragment()) // fragmentContainer is your FrameLayout ID
                .addToBackStack(null)
                .commit()

            val bottomNav = requireActivity().findViewById<BottomNavigationView>(R.id.bottomNavigation)
            bottomNav.selectedItemId = R.id.nav_saved
        }


        return view
    }
}
