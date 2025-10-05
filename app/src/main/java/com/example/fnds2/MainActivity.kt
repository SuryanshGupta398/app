package com.example.fnds2

import android.content.Context
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import androidx.fragment.app.Fragment
import androidx.activity.OnBackPressedCallback
import androidx.core.content.ContextCompat
import androidx.appcompat.app.AlertDialog
import com.google.android.material.bottomnavigation.BottomNavigationView

class MainActivity : AppCompatActivity() {
    override fun attachBaseContext(newBase: Context) {
        val sharedPref = newBase.getSharedPreferences("AppSettings", 0)
        val lang = sharedPref.getString("AppLang", "en") ?: "en"
        val context = LocaleHelper.setLocale(newBase, lang)
        super.attachBaseContext(context)
    }

    private var currentFragmentTag: String = "home"
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val bottomNav = findViewById<BottomNavigationView>(R.id.bottomNavigation)

        if (savedInstanceState == null) {
            loadFragment(HomeActivity(),"home")
            bottomNav.selectedItemId = R.id.home
        }
        if (intent.getBooleanExtra("openAccount", false)) {
            bottomNav.selectedItemId = R.id.nav_account
            supportFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, AccountFragment())
                .commit()
        }

        bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.home -> {
                    loadFragment(HomeActivity(),"home")
                    true
                }
                R.id.nav_account -> {
                    loadFragment(AccountFragment(),"account")
                    true
                }
                R.id.nav_news -> {
                    loadFragment(NewsActivity(),"news")
                    true
                }
                R.id.nav_saved ->{
                    loadFragment(SavedFragment(),"saved")
                    true
                }
                R.id.nav_settings ->{
                    loadFragment(SettingsFragment(),"settings")
                    true
                }
                else -> false
            }
        }
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (currentFragmentTag == "home") {
                    showExitDialog()
                } else {
                    loadFragment(HomeActivity(),"home")
                    bottomNav.selectedItemId = R.id.home
                }

            }
        })
    }

    fun loadFragment(fragment: Fragment,tag: String) {
        currentFragmentTag = tag
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, fragment)
            .commit()
    }

    private fun showExitDialog() {
        MaterialAlertDialogBuilder(this)
            .setTitle(getString(R.string.exit_app)) // multilingual
            .setMessage(getString(R.string.exit_app_message)) // multilingual
            .setPositiveButton(getString(R.string.yes)) { _, _ -> finish() }
            .setNegativeButton(getString(R.string.no), null)
            .show()
            .also { dialog ->
                dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                    ?.setTextColor(ContextCompat.getColor(this, android.R.color.black))
                dialog.getButton(AlertDialog.BUTTON_NEGATIVE)
                    ?.setTextColor(ContextCompat.getColor(this, android.R.color.black))
            }
    }

}
