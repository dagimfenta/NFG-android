package com.nfg.nfgandroid

import android.os.Bundle
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.button.MaterialButton

class LoadDetailsActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_load_details)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Back button
        findViewById<TextView>(R.id.btnBack).setOnClickListener { finish() }

        // Get data from intent
        val loadId = intent.getStringExtra("LOAD_ID") ?: "N/A"
        val pickupCompany = intent.getStringExtra("PICKUP_COMPANY") ?: "N/A"
        val pickupAddress = intent.getStringExtra("PICKUP_ADDRESS") ?: "N/A"
        val pickupDate = intent.getStringExtra("PICKUP_DATE") ?: "N/A"
        val pickupTime = intent.getStringExtra("PICKUP_TIME") ?: "N/A"
        val deliveryCompany = intent.getStringExtra("DELIVERY_COMPANY") ?: "N/A"
        val deliveryAddress = intent.getStringExtra("DELIVERY_ADDRESS") ?: "N/A"
        val deliveryDate = intent.getStringExtra("DELIVERY_DATE") ?: "N/A"
        val deliveryTime = intent.getStringExtra("DELIVERY_TIME") ?: "N/A"

        // Set data to views
        findViewById<TextView>(R.id.tvLoadId).text = loadId
        findViewById<TextView>(R.id.tvPickupCompany).text = pickupCompany
        findViewById<TextView>(R.id.tvPickupAddress).text = pickupAddress
        findViewById<TextView>(R.id.tvPickupDate).text = pickupDate
        findViewById<TextView>(R.id.tvPickupTime).text = pickupTime
        findViewById<TextView>(R.id.tvDeliveryCompany).text = deliveryCompany
        findViewById<TextView>(R.id.tvDeliveryAddress).text = deliveryAddress
        findViewById<TextView>(R.id.tvDeliveryDate).text = deliveryDate
        findViewById<TextView>(R.id.tvDeliveryTime).text = deliveryTime

        // View Rate Confirmation button
        findViewById<MaterialButton>(R.id.btnViewRateConfirmation).setOnClickListener {
            Toast.makeText(this, "Rate Confirmation viewing feature coming soon", Toast.LENGTH_SHORT).show()
            // TODO: Implement PDF viewer or navigate to rate confirmation screen
        }
    }
}
