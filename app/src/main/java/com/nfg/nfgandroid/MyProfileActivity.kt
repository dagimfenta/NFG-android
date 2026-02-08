package com.nfg.nfgandroid

import android.os.Bundle
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.button.MaterialButton
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class MyProfileActivity : AppCompatActivity() {
    private lateinit var auth: FirebaseAuth
    private lateinit var firestore: FirebaseFirestore
    
    private lateinit var tvAvatar: TextView
    private lateinit var tvName: TextView
    private lateinit var tvPhone: TextView
    private lateinit var tvEmail: TextView
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_my_profile)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Initialize Firebase
        auth = FirebaseAuth.getInstance()
        firestore = FirebaseFirestore.getInstance()
        
        // Initialize views
        tvAvatar = findViewById(R.id.tvAvatar)
        tvName = findViewById(R.id.tvName)
        tvPhone = findViewById(R.id.tvPhone)
        tvEmail = findViewById(R.id.tvEmail)

        // Back button
        findViewById<TextView>(R.id.btnBack).setOnClickListener { finish() }

        // Edit Profile button
        findViewById<MaterialButton>(R.id.btnEditProfile).setOnClickListener {
            Toast.makeText(this, "Edit Profile feature coming soon", Toast.LENGTH_SHORT).show()
        }
        
        // Load user profile data
        loadUserProfile()
    }
    
    private fun loadUserProfile() {
        val user = auth.currentUser
        if (user == null) {
            Toast.makeText(this, "User not logged in", Toast.LENGTH_SHORT).show()
            finish()
            return
        }
        
        // Show loading state
        tvName.text = "Loading..."
        tvPhone.text = "Loading..."
        tvEmail.text = user.email ?: "No email"
        
        // Fetch user data from Firestore
        firestore.collection("users").document(user.uid)
            .get()
            .addOnSuccessListener { document ->
                if (document.exists()) {
                    // Get user data
                    val firstName = document.getString("firstName") ?: ""
                    val lastName = document.getString("lastName") ?: ""
                    val phone = document.getString("phone") ?: document.getString("phoneNumber") ?: "No phone number"
                    val email = document.getString("email") ?: user.email ?: "No email"
                    
                    // Display full name
                    val fullName = "$firstName $lastName".trim()
                    tvName.text = if (fullName.isNotEmpty()) fullName else "No name"
                    
                    // Display phone
                    tvPhone.text = phone
                    
                    // Display email
                    tvEmail.text = email
                    
                    // Update avatar with initials
                    val initials = getInitials(firstName, lastName)
                    tvAvatar.text = initials
                } else {
                    // Document doesn't exist
                    tvName.text = "Profile not found"
                    tvPhone.text = "N/A"
                    Toast.makeText(this, "User profile not found in database", Toast.LENGTH_SHORT).show()
                }
            }
            .addOnFailureListener { exception ->
                // Error loading profile
                tvName.text = "Error loading profile"
                tvPhone.text = "N/A"
                Toast.makeText(this, "Error: ${exception.message}", Toast.LENGTH_SHORT).show()
            }
    }
    
    private fun getInitials(firstName: String, lastName: String): String {
        val first = firstName.trim().firstOrNull()?.uppercaseChar() ?: ""
        val last = lastName.trim().firstOrNull()?.uppercaseChar() ?: ""
        return "$first$last".ifEmpty { "?" }
    }
}
