package com.nfg.nfgandroid

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.badge.BadgeDrawable
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration

class MainActivity : AppCompatActivity() {
    private lateinit var auth: FirebaseAuth
    private lateinit var firestore: FirebaseFirestore
    private var dispatchListener: ListenerRegistration? = null
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        auth = FirebaseAuth.getInstance()
        firestore = FirebaseFirestore.getInstance()

        findViewById<com.google.android.material.button.MaterialButton>(R.id.btnLoads).setOnClickListener {
            startActivity(Intent(this, LoadsOptionsActivity::class.java))
        }
        findViewById<com.google.android.material.button.MaterialButton>(R.id.btnStatus).setOnClickListener {
            startActivity(Intent(this, StatusOptionsActivity::class.java))
        }
        findViewById<com.google.android.material.button.MaterialButton>(R.id.btnReceipt).setOnClickListener {
            startActivity(Intent(this, ReceiptOptionsActivity::class.java))
        }

        val bottomNav = findViewById<BottomNavigationView>(R.id.bottomNav)
        bottomNav.selectedItemId = R.id.nav_home
        
        // Start listening for dispatch updates
        listenForDispatches(bottomNav)
        
        bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> true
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

                R.id.nav_profile -> {
                    startActivity(
                        Intent(
                            this,
                            ProfileActivity::class.java
                        ).addFlags(Intent.FLAG_ACTIVITY_NO_ANIMATION)
                    )
                    overridePendingTransition(R.anim.fade_in, R.anim.fade_out)
                    finish()
                    true
                }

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