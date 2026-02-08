package com.nfg.nfgandroid

import android.content.Intent
import android.os.Bundle
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.button.MaterialButton

class ActiveLoadsActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_active_loads)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Load active load data from SharedPreferences
        loadActiveLoadData()

        // Back button
        findViewById<TextView>(R.id.btnBack).setOnClickListener { finish() }

        // View Rate Confirmation button
        findViewById<MaterialButton>(R.id.btnViewRateConfirmation).setOnClickListener {
            Toast.makeText(this, "Rate Confirmation viewing feature coming soon", Toast.LENGTH_SHORT).show()
            // TODO: Implement PDF viewer or navigate to rate confirmation screen
        }

        // Update Status button - navigate to status options
        findViewById<MaterialButton>(R.id.btnUpdateStatus).setOnClickListener {
            startActivity(Intent(this, StatusOptionsActivity::class.java))
        }
    }
    
    private fun loadActiveLoadData() {
        val sharedPreferences = getSharedPreferences("NFGPrefs", MODE_PRIVATE)
        val hasActiveLoad = sharedPreferences.getBoolean("has_active_load", false)
        
        if (hasActiveLoad) {
            // Load data from SharedPreferences
            val loadId = sharedPreferences.getString("active_load_id", "NFG-2025-1047") ?: "NFG-2025-1047"
            val pickupCompany = sharedPreferences.getString("active_load_pickup_company", "ABC Manufacturing Inc.") ?: "ABC Manufacturing Inc."
            val pickupNumber = sharedPreferences.getString("active_load_pickup_number", "PU-789456") ?: "PU-789456"
            val pickupAddress = sharedPreferences.getString("active_load_pickup_address", "1250 Industrial Parkway\nChicago, IL 60607") ?: "1250 Industrial Parkway\nChicago, IL 60607"
            val pickupDate = sharedPreferences.getString("active_load_pickup_date", "Oct 15, 2025") ?: "Oct 15, 2025"
            val pickupTime = sharedPreferences.getString("active_load_pickup_time", "8:00 AM") ?: "8:00 AM"
            val deliveryCompany = sharedPreferences.getString("active_load_delivery_company", "XYZ Distribution Center") ?: "XYZ Distribution Center"
            val deliveryAddress = sharedPreferences.getString("active_load_delivery_address", "4567 Commerce Boulevard\nIndianapolis, IN 46204") ?: "4567 Commerce Boulevard\nIndianapolis, IN 46204"
            val deliveryDate = sharedPreferences.getString("active_load_delivery_date", "Oct 15, 2025") ?: "Oct 15, 2025"
            val deliveryTime = sharedPreferences.getString("active_load_delivery_time", "2:00 PM") ?: "2:00 PM"
            
            // Update UI with loaded data
            findViewById<TextView>(R.id.tvLoadId)?.text = loadId
            findViewById<TextView>(R.id.tvPickupCompany)?.text = pickupCompany
            findViewById<TextView>(R.id.tvPickupNumber)?.text = pickupNumber
            findViewById<TextView>(R.id.tvPickupAddress)?.text = pickupAddress
            findViewById<TextView>(R.id.tvPickupDate)?.text = pickupDate
            findViewById<TextView>(R.id.tvPickupTime)?.text = pickupTime
            findViewById<TextView>(R.id.tvDeliveryCompany)?.text = deliveryCompany
            findViewById<TextView>(R.id.tvDeliveryAddress)?.text = deliveryAddress
            findViewById<TextView>(R.id.tvDeliveryDate)?.text = deliveryDate
            findViewById<TextView>(R.id.tvDeliveryTime)?.text = deliveryTime
        }
        // If no active load, display default hardcoded data (already in XML)
    }
}
