package com.nfg.nfgandroid

import android.content.Intent
import android.os.Bundle
import android.widget.ImageButton
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FieldValue

class DropoffStatusActivity : AppCompatActivity() {
    private lateinit var auth: FirebaseAuth
    private lateinit var firestore: FirebaseFirestore
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_dropoff_status)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { view, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Initialize Firebase
        auth = FirebaseAuth.getInstance()
        firestore = FirebaseFirestore.getInstance()

        findViewById<android.widget.TextView>(R.id.btnBack).setOnClickListener { finish() }

        findViewById<com.google.android.material.button.MaterialButton>(R.id.btnOnSiteReceiver).setOnClickListener {
            submitStatusUpdate("On Site at Receiver")
        }
        findViewById<com.google.android.material.button.MaterialButton>(R.id.btnEmpty).setOnClickListener {
            submitStatusUpdate("Empty")
        }
    }
    
    private fun submitStatusUpdate(statusType: String) {
        val user = auth.currentUser
        if (user == null) {
            Toast.makeText(this, "User not logged in", Toast.LENGTH_SHORT).show()
            return
        }
        
        // Get user data from SharedPreferences
        val sharedPreferences = getSharedPreferences("NFGPrefs", MODE_PRIVATE)
        val email = sharedPreferences.getString("user_email", user.email) ?: user.email ?: ""
        val firstName = sharedPreferences.getString("user_first_name", "") ?: ""
        val lastName = sharedPreferences.getString("user_last_name", "") ?: ""
        val phoneNumber = sharedPreferences.getString("user_phone", "") ?: ""
        
        // Create status update document
        val statusUpdate = hashMapOf(
            "driverId" to user.uid,
            "email" to email,
            "firstName" to firstName,
            "lastName" to lastName,
            "phoneNumber" to phoneNumber,
            "reviewed" to false,
            "statusType" to statusType,
            "timestamp" to FieldValue.serverTimestamp()
        )
        
        // Save to Firestore
        firestore.collection("statusUpdates")
            .add(statusUpdate)
            .addOnSuccessListener {
                // Show success dialog and navigate based on status type
                if (statusType == "Empty") {
                    // Navigate to POD upload screen for Empty status
                    startActivity(Intent(this, PODUploadActivity::class.java))
                } else {
                    showSuccessDialog()
                }
            }
            .addOnFailureListener { exception ->
                Toast.makeText(
                    this,
                    "Failed to submit status: ${exception.message}",
                    Toast.LENGTH_SHORT
                ).show()
            }
    }
    
    private fun showSuccessDialog() {
        val dialog = AlertDialog.Builder(this)
            .setMessage(getString(R.string.status_updated))
            .setPositiveButton("Ok") { _, _ ->
                val intent = Intent(this, MainActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                startActivity(intent)
            }
            .setCancelable(false)
            .create()
        dialog.show()
    }
}
