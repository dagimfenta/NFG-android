package com.nfg.nfgandroid

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.card.MaterialCardView

class PastLoadsActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_past_loads)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Back button
        findViewById<TextView>(R.id.btnBack).setOnClickListener { finish() }

        // Load completed load from SharedPreferences (if exists)
        loadCompletedLoad()

        // Load 1 - NFG-2025-1046
        findViewById<MaterialCardView>(R.id.cardLoad1).setOnClickListener {
            val intent = Intent(this, LoadDetailsActivity::class.java)
            intent.putExtra("LOAD_ID", "NFG-2025-1046")
            intent.putExtra("PICKUP_COMPANY", "Detroit Steel Works")
            intent.putExtra("PICKUP_ADDRESS", "3400 Industrial Drive\nDetroit, MI 48201")
            intent.putExtra("PICKUP_DATE", "Oct 13, 2025")
            intent.putExtra("PICKUP_TIME", "7:00 AM")
            intent.putExtra("DELIVERY_COMPANY", "Cleveland Manufacturing Co.")
            intent.putExtra("DELIVERY_ADDRESS", "2890 Lakeside Avenue\nCleveland, OH 44114")
            intent.putExtra("DELIVERY_DATE", "Oct 13, 2025")
            intent.putExtra("DELIVERY_TIME", "3:30 PM")
            startActivity(intent)
        }

        // Load 2 - NFG-2025-1045
        findViewById<MaterialCardView>(R.id.cardLoad2).setOnClickListener {
            val intent = Intent(this, LoadDetailsActivity::class.java)
            intent.putExtra("LOAD_ID", "NFG-2025-1045")
            intent.putExtra("PICKUP_COMPANY", "Milwaukee Packaging Inc.")
            intent.putExtra("PICKUP_ADDRESS", "1800 Commerce Street\nMilwaukee, WI 53202")
            intent.putExtra("PICKUP_DATE", "Oct 11, 2025")
            intent.putExtra("PICKUP_TIME", "6:30 AM")
            intent.putExtra("DELIVERY_COMPANY", "Gateway Distribution Center")
            intent.putExtra("DELIVERY_ADDRESS", "5500 Gateway Boulevard\nSt. Louis, MO 63101")
            intent.putExtra("DELIVERY_DATE", "Oct 11, 2025")
            intent.putExtra("DELIVERY_TIME", "4:00 PM")
            startActivity(intent)
        }

        // Load 3 - NFG-2025-1044
        findViewById<MaterialCardView>(R.id.cardLoad3).setOnClickListener {
            val intent = Intent(this, LoadDetailsActivity::class.java)
            intent.putExtra("LOAD_ID", "NFG-2025-1044")
            intent.putExtra("PICKUP_COMPANY", "Columbus Wholesale Supply")
            intent.putExtra("PICKUP_ADDRESS", "920 Industrial Parkway\nColumbus, OH 43215")
            intent.putExtra("PICKUP_DATE", "Oct 9, 2025")
            intent.putExtra("PICKUP_TIME", "8:00 AM")
            intent.putExtra("DELIVERY_COMPANY", "Pittsburgh Logistics Hub")
            intent.putExtra("DELIVERY_ADDRESS", "4100 Liberty Avenue\nPittsburgh, PA 15224")
            intent.putExtra("DELIVERY_DATE", "Oct 9, 2025")
            intent.putExtra("DELIVERY_TIME", "2:00 PM")
            startActivity(intent)
        }

        // Load 4 - NFG-2025-1043
        findViewById<MaterialCardView>(R.id.cardLoad4).setOnClickListener {
            val intent = Intent(this, LoadDetailsActivity::class.java)
            intent.putExtra("LOAD_ID", "NFG-2025-1043")
            intent.putExtra("PICKUP_COMPANY", "ABC Manufacturing Inc.")
            intent.putExtra("PICKUP_ADDRESS", "1250 Industrial Parkway\nChicago, IL 60607")
            intent.putExtra("PICKUP_DATE", "Oct 7, 2025")
            intent.putExtra("PICKUP_TIME", "7:30 AM")
            intent.putExtra("DELIVERY_COMPANY", "XYZ Distribution Center")
            intent.putExtra("DELIVERY_ADDRESS", "4567 Commerce Boulevard\nIndianapolis, IN 46204")
            intent.putExtra("DELIVERY_DATE", "Oct 7, 2025")
            intent.putExtra("DELIVERY_TIME", "1:45 PM")
            startActivity(intent)
        }

        // Load 5 - NFG-2025-1042
        findViewById<MaterialCardView>(R.id.cardLoad5).setOnClickListener {
            val intent = Intent(this, LoadDetailsActivity::class.java)
            intent.putExtra("LOAD_ID", "NFG-2025-1042")
            intent.putExtra("PICKUP_COMPANY", "Louisville Supply Co.")
            intent.putExtra("PICKUP_ADDRESS", "2200 River Road\nLouisville, KY 40202")
            intent.putExtra("PICKUP_DATE", "Oct 5, 2025")
            intent.putExtra("PICKUP_TIME", "9:00 AM")
            intent.putExtra("DELIVERY_COMPANY", "Music City Warehouse")
            intent.putExtra("DELIVERY_ADDRESS", "3300 Broadway\nNashville, TN 37203")
            intent.putExtra("DELIVERY_DATE", "Oct 5, 2025")
            intent.putExtra("DELIVERY_TIME", "2:30 PM")
            startActivity(intent)
        }
    }
    
    private fun loadCompletedLoad() {
        val sharedPreferences = getSharedPreferences("NFGPrefs", MODE_PRIVATE)
        val completedLoadId = sharedPreferences.getString("past_load_0_id", null)
        
        if (completedLoadId != null) {
            // Show the completed load card (cardLoad0) if it exists in the layout
            val cardLoad0 = findViewById<MaterialCardView>(R.id.cardLoad0)
            cardLoad0?.visibility = View.VISIBLE
            
            // Update the card with completed load data
            findViewById<TextView>(R.id.tvLoad0Id)?.text = completedLoadId
            
            val pickupCompany = sharedPreferences.getString("past_load_0_pickup_company", "")
            val deliveryCompany = sharedPreferences.getString("past_load_0_delivery_company", "")
            val pickupDate = sharedPreferences.getString("past_load_0_pickup_date", "")
            
            findViewById<TextView>(R.id.tvLoad0Route)?.text = "$pickupCompany → $deliveryCompany"
            findViewById<TextView>(R.id.tvLoad0Date)?.text = pickupDate
            
            // Set click listener for completed load
            cardLoad0?.setOnClickListener {
                val intent = Intent(this, LoadDetailsActivity::class.java)
                intent.putExtra("LOAD_ID", completedLoadId)
                intent.putExtra("PICKUP_COMPANY", pickupCompany)
                intent.putExtra("PICKUP_NUMBER", sharedPreferences.getString("past_load_0_pickup_number", ""))
                intent.putExtra("PICKUP_ADDRESS", sharedPreferences.getString("past_load_0_pickup_address", ""))
                intent.putExtra("PICKUP_DATE", pickupDate)
                intent.putExtra("PICKUP_TIME", sharedPreferences.getString("past_load_0_pickup_time", ""))
                intent.putExtra("DELIVERY_COMPANY", deliveryCompany)
                intent.putExtra("DELIVERY_ADDRESS", sharedPreferences.getString("past_load_0_delivery_address", ""))
                intent.putExtra("DELIVERY_DATE", sharedPreferences.getString("past_load_0_delivery_date", ""))
                intent.putExtra("DELIVERY_TIME", sharedPreferences.getString("past_load_0_delivery_time", ""))
                startActivity(intent)
            }
        }
    }
}
