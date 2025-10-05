package com.example.fnds2

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.appcompat.app.AppCompatDelegate
import androidx.fragment.app.Fragment
import com.google.android.material.switchmaterial.SwitchMaterial

class SettingsFragment : Fragment() {
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.settings, container, false)

        val switchTheme = view.findViewById<SwitchMaterial>(R.id.switchTheme)
        val tvLanguage = view.findViewById<TextView>(R.id.btnLanguage)
        val sharedPref = requireContext().getSharedPreferences("AppSettings", 0)

        val isDark = sharedPref.getBoolean("DarkMode", false)
        switchTheme.isChecked = isDark
        AppCompatDelegate.setDefaultNightMode(
            if (isDark) AppCompatDelegate.MODE_NIGHT_YES else AppCompatDelegate.MODE_NIGHT_NO
        )

        // Theme toggle
        switchTheme.setOnCheckedChangeListener { _, checked ->
            val mode = if (checked) AppCompatDelegate.MODE_NIGHT_YES else AppCompatDelegate.MODE_NIGHT_NO
            AppCompatDelegate.setDefaultNightMode(mode)
            sharedPref.edit().putBoolean("DarkMode", checked).apply()
        }

        // Language selection
        tvLanguage.setOnClickListener {
            val languages = resources.getStringArray(R.array.language_names)
            val codes = resources.getStringArray(R.array.language_codes)

            androidx.appcompat.app.AlertDialog.Builder(requireContext())
                .setTitle(getString(R.string.choose_language))
                .setItems(languages) { _, which ->
                    val selectedLang = codes[which]
                    sharedPref.edit().putString("AppLang", selectedLang).apply()
                    LocaleHelper.setLocale(requireContext(), selectedLang)

                    // Restart activity to apply language
                    val intent = requireActivity().intent
                    requireActivity().finish()
                    startActivity(intent)
                }
                .show()
        }
        val tvHistory = view.findViewById<TextView>(R.id.btnHistory)
        tvHistory.setOnClickListener {
            requireActivity().supportFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, HistoryActivity()) // container from MainActivity
                .addToBackStack(null) // so user can press back to return
                .commit()
        }



        return view
    }
}
