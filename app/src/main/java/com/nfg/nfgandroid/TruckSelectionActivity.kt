package com.nfg.nfgandroid

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.card.MaterialCardView

class TruckSelectionActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_truck_selection)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        findViewById<TextView>(R.id.btnBack).setOnClickListener { finish() }

        // Generate truck numbers N1 to N20
        val truckNumbers = (1..20).map { "N$it" }

        val recyclerView = findViewById<RecyclerView>(R.id.rvTruckNumbers)
        recyclerView.layoutManager = GridLayoutManager(this, 3)
        recyclerView.adapter = TruckNumberAdapter(truckNumbers) { truckNumber ->
            // Navigate to road service receipt upload
            val intent = Intent(this, RoadServiceReceiptUploadActivity::class.java)
            intent.putExtra("TRUCK_NUMBER", truckNumber)
            startActivity(intent)
        }
    }
}

class TruckNumberAdapter(
    private val truckNumbers: List<String>,
    private val onTruckSelected: (String) -> Unit
) : RecyclerView.Adapter<TruckNumberAdapter.TruckViewHolder>() {

    class TruckViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val cardTruck: MaterialCardView = view.findViewById(R.id.cardTruck)
        val tvTruckNumber: TextView = view.findViewById(R.id.tvTruckNumber)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TruckViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_truck_number, parent, false)
        return TruckViewHolder(view)
    }

    override fun onBindViewHolder(holder: TruckViewHolder, position: Int) {
        val truckNumber = truckNumbers[position]
        holder.tvTruckNumber.text = truckNumber
        holder.cardTruck.setOnClickListener {
            onTruckSelected(truckNumber)
        }
    }

    override fun getItemCount() = truckNumbers.size
}
