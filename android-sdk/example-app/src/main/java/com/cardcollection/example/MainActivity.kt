package com.cardcollection.example

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.cardcollection.example.SettingsFragment
class MainActivity : AppCompatActivity() {

    private lateinit var toolbar: MaterialToolbar
    private lateinit var bottomNavigation: BottomNavigationView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        toolbar = findViewById(R.id.toolbar)
        bottomNavigation = findViewById(R.id.bottomNavigation)

        // Setup toolbar
        setSupportActionBar(toolbar)

        bottomNavigation.setOnItemSelectedListener { item ->
            val fragment = when (item.itemId) {
                R.id.nav_browse -> {
                    toolbar.title = "Browse Cards"
                    HomeFragment.newInstance()
                }
                R.id.nav_collection -> {
                    toolbar.title = "My Collection"
                    CollectionFragment.newInstance()
                }
                R.id.nav_settings -> {
                    toolbar.title = "Settings"
                    SettingsFragment.newInstance()  // We'll create this next
                }
                else -> return@setOnItemSelectedListener false
            }

            loadFragment(fragment)
            true
        }

        // Load initial fragment
        if (savedInstanceState == null) {
            loadFragment(HomeFragment.newInstance())
        }
    }

    private fun loadFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, fragment)
            .commit()
    }
}
