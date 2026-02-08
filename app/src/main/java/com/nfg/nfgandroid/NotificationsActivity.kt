package com.nfg.nfgandroid

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.badge.BadgeDrawable
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.card.MaterialCardView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.nfg.nfgandroid.models.Dispatch
import com.nfg.nfgandroid.models.Stop
import com.nfg.nfgandroid.models.getFormattedDate
import com.nfg.nfgandroid.models.getFormattedTime

class NotificationsActivity : AppCompatActivity() {
    private lateinit var sharedPreferences: android.content.SharedPreferences
    private lateinit var auth: FirebaseAuth
    private lateinit var firestore: FirebaseFirestore
    private var dispatchListener: ListenerRegistration? = null
    private lateinit var notificationsContainer: LinearLayout
    private val dispatches = mutableListOf<Dispatch>()
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_notifications)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        
        sharedPreferences = getSharedPreferences("NFGPrefs", MODE_PRIVATE)
        auth = FirebaseAuth.getInstance()
        firestore = FirebaseFirestore.getInstance()
        
        // Get the container from the layout
        notificationsContainer = findViewById(R.id.notificationsContainer)

        // Load dispatches from Firestore
        loadDispatches()

        val bottomNav = findViewById<BottomNavigationView>(R.id.bottomNav)
        bottomNav.selectedItemId = R.id.nav_notifications
        
        // Update badge on bottom nav
        updateNotificationBadge(bottomNav)
        
        bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> {
                    startActivity(
                        Intent(
                            this,
                            MainActivity::class.java
                        ).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
                    )
                    true
                }
                R.id.nav_notifications -> true
                R.id.nav_profile -> {
                    startActivity(
                        Intent(
                            this,
                            ProfileActivity::class.java
                        ).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
                    )
                    true
                }
                else -> false
            }
        }
    }
    
    override fun onResume() {
        super.onResume()
        val bottomNav = findViewById<BottomNavigationView>(R.id.bottomNav)
        updateNotificationBadge(bottomNav)
    }
    
    override fun onDestroy() {
        super.onDestroy()
        // Remove Firestore listener
        dispatchListener?.remove()
    }
    
    private fun loadDispatches() {
        val user = auth.currentUser
        if (user == null) {
            Toast.makeText(this, "User not logged in", Toast.LENGTH_SHORT).show()
            return
        }
        
        // Log user UID for debugging
        android.util.Log.d("NotificationsActivity", "Loading dispatches for user UID: ${user.uid}")
        
        // Show loading state
        notificationsContainer.removeAllViews()
        val loadingView = TextView(this).apply {
            text = "Loading dispatches..."
            textSize = 16f
            setPadding(24, 24, 24, 24)
        }
        notificationsContainer.addView(loadingView)
        
        // Listen for dispatches assigned to this driver
        dispatchListener = firestore.collection("dispatches")
            .whereEqualTo("driverID", user.uid)
            .addSnapshotListener { snapshots, error ->
                if (error != null) {
                    android.util.Log.e("NotificationsActivity", "Firestore error: ${error.message}", error)
                    Toast.makeText(this, "Error loading dispatches: ${error.message}", Toast.LENGTH_SHORT).show()
                    notificationsContainer.removeAllViews()
                    val errorView = TextView(this).apply {
                        text = "Error loading dispatches"
                        textSize = 16f
                        setPadding(24, 24, 24, 24)
                    }
                    notificationsContainer.addView(errorView)
                    return@addSnapshotListener
                }
                
                android.util.Log.d("NotificationsActivity", "Query successful, found ${snapshots?.documents?.size ?: 0} documents")
                
                dispatches.clear()
                notificationsContainer.removeAllViews()
                
                if (snapshots == null || snapshots.isEmpty) {
                    // No dispatches found
                    val emptyView = TextView(this).apply {
                        text = "No new dispatches"
                        textSize = 16f
                        setPadding(24, 24, 24, 24)
                        setTextColor(getColor(R.color.nfg_gray))
                    }
                    notificationsContainer.addView(emptyView)
                    updateNotificationBadge(findViewById(R.id.bottomNav))
                    return@addSnapshotListener
                }
                
                for (document in snapshots.documents) {
                    try {
                        val stops = document.get("stops") as? List<HashMap<String, Any>> ?: emptyList()
                        android.util.Log.d("NotificationsActivity", "Parsing dispatch ${document.id} with ${stops.size} stops")
                        
                        val stopsList = stops.mapIndexed { index, stopMap ->
                            val dateTime = stopMap["dateTime"] as? com.google.firebase.Timestamp
                            val pickupNumber = stopMap["pickupNumber"] as? String ?: ""
                            
                            android.util.Log.d("NotificationsActivity", "Stop $index: type=${stopMap["type"]}, dateTime=$dateTime, pickupNumber=$pickupNumber")
                            
                            Stop(
                                companyName = stopMap["companyName"] as? String ?: "",
                                address = stopMap["address"] as? String ?: "",
                                city = stopMap["city"] as? String ?: "",
                                state = stopMap["state"] as? String ?: "",
                                zipCode = stopMap["zipCode"] as? String ?: "",
                                dateTime = dateTime,
                                type = stopMap["type"] as? String ?: "",
                                pickupNumber = pickupNumber
                            )
                        }
                        
                        val dispatch = Dispatch(
                            id = document.id,
                            driverID = document.getString("driverID") ?: "",
                            loadNumber = document.getString("loadNumber") ?: "",
                            rate = document.getString("rate") ?: "",
                            createdAt = document.getTimestamp("createdAt"),
                            stops = stopsList,
                            rateConfirmationUrl = document.getString("rateConfirmationUrl"),
                            viewedByDriver = document.getBoolean("viewedByDriver") ?: false,
                            status = document.getString("status") ?: "pending"
                        )
                        
                        dispatches.add(dispatch)
                    } catch (e: Exception) {
                        // Skip malformed documents
                        android.util.Log.e("NotificationsActivity", "Error parsing dispatch: ${e.message}", e)
                    }
                }
                
                // Display dispatches
                displayDispatches()
                updateNotificationBadge(findViewById(R.id.bottomNav))
            }
    }
    
    private fun displayDispatches() {
        notificationsContainer.removeAllViews()
        
        if (dispatches.isEmpty()) {
            val emptyView = TextView(this).apply {
                text = "No new dispatches"
                textSize = 16f
                setPadding(24, 24, 24, 24)
                setTextColor(getColor(R.color.nfg_gray))
            }
            notificationsContainer.addView(emptyView)
            return
        }
        
        for (dispatch in dispatches) {
            val cardView = createDispatchCard(dispatch)
            notificationsContainer.addView(cardView)
        }
    }
    
    private fun createDispatchCard(dispatch: Dispatch): View {
        val inflater = LayoutInflater.from(this)
        val cardView = inflater.inflate(R.layout.item_dispatch_notification, notificationsContainer, false)
        
        // Get views
        val tvLoadNumber = cardView.findViewById<TextView>(R.id.tvLoadNumber)
        val tvRoute = cardView.findViewById<TextView>(R.id.tvRoute)
        val tvPickupInfo = cardView.findViewById<TextView>(R.id.tvPickupInfo)
        val tvNewBadge = cardView.findViewById<TextView>(R.id.tvNewBadge)
        
        // Set load number
        if (dispatch.loadNumber.isEmpty()) {
            tvLoadNumber.text = "Load number not available"
        } else {
            tvLoadNumber.text = dispatch.loadNumber
        }
        
        // Get earliest pickup and latest delivery based on dateTime
        val pickupStops = dispatch.stops.filter { it.type.equals("pickup", ignoreCase = true) }
        val deliveryStops = dispatch.stops.filter { it.type.equals("delivery", ignoreCase = true) }
        
        if (pickupStops.isNotEmpty() && deliveryStops.isNotEmpty()) {
            // Find earliest pickup (minimum dateTime)
            val earliestPickup = pickupStops.minByOrNull { it.dateTime?.seconds ?: Long.MAX_VALUE }
            
            // Find latest delivery (maximum dateTime)
            val latestDelivery = deliveryStops.maxByOrNull { it.dateTime?.seconds ?: Long.MIN_VALUE }
            
            if (earliestPickup != null && latestDelivery != null) {
                android.util.Log.d("NotificationsActivity", "Earliest pickup dateTime: ${earliestPickup.dateTime}")
                android.util.Log.d("NotificationsActivity", "Formatted date: ${earliestPickup.getFormattedDate()}, time: ${earliestPickup.getFormattedTime()}")
                
                tvRoute.text = "📥 ${earliestPickup.city}, ${earliestPickup.state} → 📤 ${latestDelivery.city}, ${latestDelivery.state}"
                tvPickupInfo.text = "Pickup: ${earliestPickup.getFormattedDate()} at ${earliestPickup.getFormattedTime()}"
            } else {
                tvRoute.text = "Route information not available"
                tvPickupInfo.text = ""
            }
        } else {
            tvRoute.text = "Route information not available"
            tvPickupInfo.text = ""
        }
        
        // Show NEW badge only if not viewed by driver
        tvNewBadge.visibility = if (dispatch.viewedByDriver) View.GONE else View.VISIBLE
        
        // Set click listener
        cardView.setOnClickListener {
            openDispatchDetails(dispatch)
        }
        
        return cardView
    }
    
    private fun openDispatchDetails(dispatch: Dispatch) {
        // Mark as viewed immediately in local list
        val index = dispatches.indexOf(dispatch)
        if (index != -1) {
            dispatches[index] = dispatch.copy(viewedByDriver = true)
            displayDispatches()
            updateNotificationBadge(findViewById(R.id.bottomNav))
        }
        
        // Get earliest pickup and latest delivery based on dateTime
        val pickupStops = dispatch.stops.filter { it.type.equals("pickup", ignoreCase = true) }
        val deliveryStops = dispatch.stops.filter { it.type.equals("delivery", ignoreCase = true) }
        
        if (pickupStops.isEmpty() || deliveryStops.isEmpty()) {
            Toast.makeText(this, "Invalid dispatch data", Toast.LENGTH_SHORT).show()
            return
        }
        
        // Find earliest pickup (minimum dateTime)
        val earliestPickup = pickupStops.minByOrNull { it.dateTime?.seconds ?: Long.MAX_VALUE }
        
        // Find latest delivery (maximum dateTime)
        val latestDelivery = deliveryStops.maxByOrNull { it.dateTime?.seconds ?: Long.MIN_VALUE }
        
        if (earliestPickup == null || latestDelivery == null) {
            Toast.makeText(this, "Invalid dispatch data", Toast.LENGTH_SHORT).show()
            return
        }
        
        android.util.Log.d("NotificationsActivity", "Opening details - Pickup dateTime: ${earliestPickup.dateTime}")
        android.util.Log.d("NotificationsActivity", "Pickup formatted: ${earliestPickup.getFormattedDate()} at ${earliestPickup.getFormattedTime()}")
        android.util.Log.d("NotificationsActivity", "Delivery formatted: ${latestDelivery.getFormattedDate()} at ${latestDelivery.getFormattedTime()}")
        
        val intent = Intent(this, LoadAssignmentActivity::class.java)
        intent.putExtra("DISPATCH_ID", dispatch.id)
        intent.putExtra("DISPATCH_STATUS", dispatch.status)
        intent.putExtra("LOAD_ID", if (dispatch.loadNumber.isEmpty()) "Load number not available" else dispatch.loadNumber)
        intent.putExtra("PICKUP_COMPANY", earliestPickup.companyName)
        intent.putExtra("PICKUP_NUMBER", earliestPickup.pickupNumber)
        intent.putExtra("PICKUP_ADDRESS", earliestPickup.getFullAddress())
        intent.putExtra("PICKUP_DATE", earliestPickup.getFormattedDate())
        intent.putExtra("PICKUP_TIME", earliestPickup.getFormattedTime())
        intent.putExtra("DELIVERY_COMPANY", latestDelivery.companyName)
        intent.putExtra("DELIVERY_ADDRESS", latestDelivery.getFullAddress())
        intent.putExtra("DELIVERY_DATE", latestDelivery.getFormattedDate())
        intent.putExtra("DELIVERY_TIME", latestDelivery.getFormattedTime())
        startActivity(intent)
    }
    
    private fun updateNotificationBadge(bottomNav: BottomNavigationView) {
        // Count unviewed dispatches
        val unviewedCount = dispatches.count { !it.viewedByDriver }
        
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
