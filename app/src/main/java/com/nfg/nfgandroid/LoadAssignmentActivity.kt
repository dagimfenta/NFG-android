package com.nfg.nfgandroid

import android.content.Intent
import android.os.Bundle
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.button.MaterialButton
import com.google.firebase.firestore.FirebaseFirestore

class LoadAssignmentActivity : AppCompatActivity() {
    private lateinit var firestore: FirebaseFirestore
    private var dispatchId: String? = null
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_load_assignment)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        firestore = FirebaseFirestore.getInstance()
        
        // Back button
        findViewById<TextView>(R.id.btnBack).setOnClickListener { finish() }

        // Get data from intent
        dispatchId = intent.getStringExtra("DISPATCH_ID")
        val dispatchStatus = intent.getStringExtra("DISPATCH_STATUS") ?: "pending"
        val loadId = intent.getStringExtra("LOAD_ID") ?: "N/A"
        val pickupCompany = intent.getStringExtra("PICKUP_COMPANY") ?: "N/A"
        val pickupNumber = intent.getStringExtra("PICKUP_NUMBER") ?: "N/A"
        val pickupAddress = intent.getStringExtra("PICKUP_ADDRESS") ?: "N/A"
        val pickupDate = intent.getStringExtra("PICKUP_DATE") ?: "N/A"
        val pickupTime = intent.getStringExtra("PICKUP_TIME") ?: "N/A"
        val deliveryCompany = intent.getStringExtra("DELIVERY_COMPANY") ?: "N/A"
        val deliveryAddress = intent.getStringExtra("DELIVERY_ADDRESS") ?: "N/A"
        val deliveryDate = intent.getStringExtra("DELIVERY_DATE") ?: "N/A"
        val deliveryTime = intent.getStringExtra("DELIVERY_TIME") ?: "N/A"

        // Log received data
        android.util.Log.d("LoadAssignmentActivity", "Load ID: $loadId")
        android.util.Log.d("LoadAssignmentActivity", "Pickup: $pickupCompany, $pickupNumber")
        android.util.Log.d("LoadAssignmentActivity", "Pickup Address: $pickupAddress")
        android.util.Log.d("LoadAssignmentActivity", "Pickup Date/Time: $pickupDate at $pickupTime")
        android.util.Log.d("LoadAssignmentActivity", "Delivery: $deliveryCompany")
        android.util.Log.d("LoadAssignmentActivity", "Delivery Address: $deliveryAddress")
        android.util.Log.d("LoadAssignmentActivity", "Delivery Date/Time: $deliveryDate at $deliveryTime")

        // Set data to views
        findViewById<TextView>(R.id.tvLoadId).text = loadId
        findViewById<TextView>(R.id.tvPickupCompany).text = pickupCompany
        findViewById<TextView>(R.id.tvPickupNumber).text = pickupNumber
        findViewById<TextView>(R.id.tvPickupAddress).text = pickupAddress
        findViewById<TextView>(R.id.tvPickupDate).text = pickupDate
        findViewById<TextView>(R.id.tvPickupTime).text = pickupTime
        findViewById<TextView>(R.id.tvDeliveryCompany).text = deliveryCompany
        findViewById<TextView>(R.id.tvDeliveryAddress).text = deliveryAddress
        findViewById<TextView>(R.id.tvDeliveryDate).text = deliveryDate
        findViewById<TextView>(R.id.tvDeliveryTime).text = deliveryTime

        // Check if load is already accepted
        val btnAcceptLoad = findViewById<MaterialButton>(R.id.btnAcceptLoad)
        val btnDeclineLoad = findViewById<MaterialButton>(R.id.btnDeclineLoad)
        
        if (dispatchStatus == "active") {
            // Hide buttons and show accepted message
            btnAcceptLoad.visibility = android.view.View.GONE
            btnDeclineLoad.visibility = android.view.View.GONE
            
            // Show accepted message
            Toast.makeText(this, "This load has already been accepted", Toast.LENGTH_LONG).show()
            return
        }

        // Accept Load button
        findViewById<MaterialButton>(R.id.btnAcceptLoad).setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Accept Load")
                .setMessage("Are you sure you want to accept this load assignment?")
                .setPositiveButton("Accept") { _, _ ->
                    // Mark dispatch as viewed
                    markDispatchAsViewed()
                    
                    // Move current active load to past loads (if exists)
                    moveActiveLoadToPastLoads()
                    
                    // Save new load as active
                    saveLoadAsActive(
                        loadId, pickupCompany, pickupNumber, pickupAddress, 
                        pickupDate, pickupTime, deliveryCompany, deliveryAddress, 
                        deliveryDate, deliveryTime
                    )
                    
                    Toast.makeText(this, "Load accepted! Check Active Loads.", Toast.LENGTH_LONG).show()
                    
                    // Navigate to Active Loads screen
                    val intent = Intent(this, ActiveLoadsActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
                    startActivity(intent)
                    finish()
                }
                .setNegativeButton("Cancel", null)
                .show()
        }

        // Decline Load button
        findViewById<MaterialButton>(R.id.btnDeclineLoad).setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Decline Load")
                .setMessage("Are you sure you want to decline this load assignment?")
                .setPositiveButton("Decline") { _, _ ->
                    // Mark dispatch as declined
                    markDispatchAsDeclined()
                    
                    Toast.makeText(this, "Load declined", Toast.LENGTH_SHORT).show()
                    finish()
                }
                .setNegativeButton("Cancel", null)
                .show()
        }
    }
    
    private fun markDispatchAsViewed() {
        if (dispatchId != null) {
            firestore.collection("dispatches")
                .document(dispatchId!!)
                .update(mapOf(
                    "viewedByDriver" to true,
                    "status" to "active"
                ))
                .addOnSuccessListener {
                    android.util.Log.d("LoadAssignmentActivity", "Dispatch marked as viewed and active")
                }
                .addOnFailureListener { e ->
                    android.util.Log.e("LoadAssignmentActivity", "Failed to mark dispatch: ${e.message}")
                }
        }
    }
    
    private fun markDispatchAsDeclined() {
        if (dispatchId != null) {
            firestore.collection("dispatches")
                .document(dispatchId!!)
                .update(mapOf(
                    "viewedByDriver" to true,
                    "status" to "declined"
                ))
                .addOnSuccessListener {
                    android.util.Log.d("LoadAssignmentActivity", "Dispatch marked as declined")
                }
                .addOnFailureListener { e ->
                    android.util.Log.e("LoadAssignmentActivity", "Failed to mark dispatch: ${e.message}")
                }
        }
    }
    
    private fun moveActiveLoadToPastLoads() {
        val sharedPreferences = getSharedPreferences("NFGPrefs", MODE_PRIVATE)
        val editor = sharedPreferences.edit()
        
        // Check if there's an active load
        val activeLoadId = sharedPreferences.getString("active_load_id", null)
        
        if (activeLoadId != null) {
            // Move active load data to past loads
            editor.putString("past_load_0_id", activeLoadId)
            editor.putString("past_load_0_pickup_company", sharedPreferences.getString("active_load_pickup_company", ""))
            editor.putString("past_load_0_pickup_number", sharedPreferences.getString("active_load_pickup_number", ""))
            editor.putString("past_load_0_pickup_address", sharedPreferences.getString("active_load_pickup_address", ""))
            editor.putString("past_load_0_pickup_date", sharedPreferences.getString("active_load_pickup_date", ""))
            editor.putString("past_load_0_pickup_time", sharedPreferences.getString("active_load_pickup_time", ""))
            editor.putString("past_load_0_delivery_company", sharedPreferences.getString("active_load_delivery_company", ""))
            editor.putString("past_load_0_delivery_address", sharedPreferences.getString("active_load_delivery_address", ""))
            editor.putString("past_load_0_delivery_date", sharedPreferences.getString("active_load_delivery_date", ""))
            editor.putString("past_load_0_delivery_time", sharedPreferences.getString("active_load_delivery_time", ""))
            editor.apply()
        }
    }
    
    private fun saveLoadAsActive(
        loadId: String, pickupCompany: String, pickupNumber: String, pickupAddress: String,
        pickupDate: String, pickupTime: String, deliveryCompany: String, deliveryAddress: String,
        deliveryDate: String, deliveryTime: String
    ) {
        val sharedPreferences = getSharedPreferences("NFGPrefs", MODE_PRIVATE)
        val editor = sharedPreferences.edit()
        
        // Save load as active
        editor.putString("active_load_id", loadId)
        editor.putString("active_load_pickup_company", pickupCompany)
        editor.putString("active_load_pickup_number", pickupNumber)
        editor.putString("active_load_pickup_address", pickupAddress)
        editor.putString("active_load_pickup_date", pickupDate)
        editor.putString("active_load_pickup_time", pickupTime)
        editor.putString("active_load_delivery_company", deliveryCompany)
        editor.putString("active_load_delivery_address", deliveryAddress)
        editor.putString("active_load_delivery_date", deliveryDate)
        editor.putString("active_load_delivery_time", deliveryTime)
        editor.putBoolean("has_active_load", true)
        editor.apply()
    }
}
