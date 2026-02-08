package com.nfg.nfgandroid

import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.badge.BadgeDrawable
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import com.google.android.material.switchmaterial.SwitchMaterial
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration

class ProfileActivity : AppCompatActivity() {
    private lateinit var sharedPreferences: SharedPreferences
    private lateinit var auth: FirebaseAuth
    private lateinit var firestore: FirebaseFirestore
    private var dispatchListener: ListenerRegistration? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_profile)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        sharedPreferences = getSharedPreferences("NFGPrefs", MODE_PRIVATE)
        auth = FirebaseAuth.getInstance()
        firestore = FirebaseFirestore.getInstance()

        // My Profile card
        findViewById<MaterialCardView>(R.id.cardMyProfile).setOnClickListener {
            startActivity(Intent(this, MyProfileActivity::class.java))
        }

        // Notifications toggle
        val switchNotifications = findViewById<SwitchMaterial>(R.id.switchNotifications)
        switchNotifications.isChecked = sharedPreferences.getBoolean("notifications_enabled", true)
        switchNotifications.setOnCheckedChangeListener { _, isChecked ->
            sharedPreferences.edit().putBoolean("notifications_enabled", isChecked).apply()
            val message = if (isChecked) "Notifications enabled" else "Notifications disabled"
            Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
        }

        // Dark Mode toggle
        val switchDarkMode = findViewById<SwitchMaterial>(R.id.switchDarkMode)
        switchDarkMode.isChecked = sharedPreferences.getBoolean("dark_mode_enabled", false)
        switchDarkMode.setOnCheckedChangeListener { _, isChecked ->
            sharedPreferences.edit().putBoolean("dark_mode_enabled", isChecked).apply()
            if (isChecked) {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
            } else {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
            }
        }

        // Support / Help card
        findViewById<MaterialCardView>(R.id.cardSupport).setOnClickListener {
            Toast.makeText(this, "Support feature coming soon", Toast.LENGTH_SHORT).show()
        }

        // Log Out button
        findViewById<MaterialButton>(R.id.btnLogOut).setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Log Out")
                .setMessage("Are you sure you want to log out?")
                .setPositiveButton("Log Out") { _, _ ->
                    // Sign out from Firebase
                    auth.signOut()
                    
                    // Clear local session data
                    sharedPreferences.edit().apply {
                        remove("user_email")
                        remove("user_id")
                        apply()
                    }
                    
                    Toast.makeText(this, "Logged out successfully", Toast.LENGTH_SHORT).show()
                    
                    // Navigate to login screen
                    val intent = Intent(this, LoginActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    startActivity(intent)
                    finish()
                }
                .setNegativeButton("Cancel", null)
                .show()
        }

        val bottomNav = findViewById<BottomNavigationView>(R.id.bottomNav)
        bottomNav.selectedItemId = R.id.nav_profile
        
        // Start listening for dispatch updates
        listenForDispatches(bottomNav)
        
        bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> {
                    startActivity(
                        Intent(
                            this,
                            MainActivity::class.java
                        ).addFlags(Intent.FLAG_ACTIVITY_NO_ANIMATION)
                    )
                    overridePendingTransition(R.anim.fade_in, R.anim.fade_out)
                    finish()
                    true
                }

                R.id.nav_notifications -> {
                    startActivity(
                        Intent(
                            this,
                            NotificationsActivity::class.java
                        ).addFlags(Intent.FLAG_ACTIVITY_NO_ANIMATION)
                    )
                    overridePendingTransition(R.anim.fade_in, R.anim.fade_out)
                    finish()
                    true
                }

                R.id.nav_profile -> true
                else -> false
            }
        }
    }
    
    override fun onDestroy() {
        super.onDestroy()
        // Remove Firestore listener
        dispatchListener?.remove()
    }
    
    private fun listenForDispatches(bottomNav: BottomNavigationView) {
        val user = auth.currentUser
        if (user == null) {
            return
        }
        
        // Listen for dispatches assigned to this driver
        dispatchListener = firestore.collection("dispatches")
            .whereEqualTo("driverID", user.uid)
            .addSnapshotListener { snapshots, error ->
                if (error != null) {
                    // Silently fail - not critical
                    return@addSnapshotListener
                }
                
                if (snapshots == null) {
                    return@addSnapshotListener
                }
                
                // Count unviewed dispatches
                val unviewedCount = snapshots.documents.count { document ->
                    val viewedByDriver = document.getBoolean("viewedByDriver") ?: false
                    !viewedByDriver
                }
                
                // Update badge
                if (unviewedCount > 0) {
                    val badge = bottomNav.getOrCreateBadge(R.id.nav_notifications)
                    badge.isVisible = true
                    badge.number = unviewedCount
                    badge.backgroundColor = getColor(R.color.nfg_blue)
                } else {
                    bottomNav.removeBadge(R.id.nav_notifications)
                }
            }
    }
}
