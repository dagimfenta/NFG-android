package com.nfg.nfgandroid

import android.content.ClipData
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView

class PODUploadActivity : AppCompatActivity() {
    private lateinit var cardSelectedCount: MaterialCardView
    private lateinit var scrollViewImages: androidx.core.widget.NestedScrollView
    private lateinit var layoutImagePreviews: LinearLayout
    private lateinit var tvSelectedCount: TextView
    private lateinit var btnSubmitPOD: MaterialButton
    private val selectedImageUris = mutableListOf<Uri>()

    // Multiple images picker launcher
    private val pickMultipleImagesLauncher = registerForActivityResult(
        ActivityResultContracts.GetMultipleContents()
    ) { uris: List<Uri> ->
        if (uris.isNotEmpty()) {
            selectedImageUris.clear()
            selectedImageUris.addAll(uris)
            displayImages()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_pod_upload)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Initialize views
        cardSelectedCount = findViewById(R.id.cardSelectedCount)
        scrollViewImages = findViewById(R.id.scrollViewImages)
        layoutImagePreviews = findViewById(R.id.layoutImagePreviews)
        tvSelectedCount = findViewById(R.id.tvSelectedCount)
        btnSubmitPOD = findViewById(R.id.btnSubmitPOD)

        // Back button
        findViewById<TextView>(R.id.btnBack).setOnClickListener { finish() }

        // Select Images button
        findViewById<MaterialButton>(R.id.btnSelectImages).setOnClickListener {
            pickMultipleImagesLauncher.launch("image/*")
        }

        // Clear Selection button
        findViewById<MaterialButton>(R.id.btnClearSelection).setOnClickListener {
            clearSelection()
        }

        // Submit POD button
        btnSubmitPOD.setOnClickListener {
            submitPOD()
        }
    }

    private fun displayImages() {
        if (selectedImageUris.isEmpty()) {
            cardSelectedCount.visibility = View.GONE
            scrollViewImages.visibility = View.GONE
            btnSubmitPOD.isEnabled = false
            return
        }

        // Show count card and image previews
        cardSelectedCount.visibility = View.VISIBLE
        scrollViewImages.visibility = View.VISIBLE
        btnSubmitPOD.isEnabled = true

        // Update count text
        val pageText = if (selectedImageUris.size == 1) "page" else "pages"
        tvSelectedCount.text = "${selectedImageUris.size} $pageText selected"

        // Clear existing previews
        layoutImagePreviews.removeAllViews()

        // Add image previews
        selectedImageUris.forEachIndexed { index, uri ->
            val imageCard = createImagePreviewCard(uri, index + 1)
            layoutImagePreviews.addView(imageCard)
        }
    }

    private fun createImagePreviewCard(uri: Uri, pageNumber: Int): View {
        val cardView = MaterialCardView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                resources.displayMetrics.widthPixels / 3,
                resources.displayMetrics.widthPixels / 3
            ).apply {
                marginEnd = 16
            }
            radius = 16f
            cardElevation = 4f
            setCardBackgroundColor(getColor(R.color.white))
        }

        val frameLayout = LinearLayout(this).apply {
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            orientation = LinearLayout.VERTICAL
        }

        val imageView = ImageView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                0
            ).apply {
                weight = 1f
            }
            scaleType = ImageView.ScaleType.CENTER_CROP
            setImageURI(uri)
        }

        val pageLabel = TextView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
            text = "Page $pageNumber"
            textSize = 12f
            setTextColor(getColor(R.color.nfg_text_dark))
            gravity = android.view.Gravity.CENTER
            setPadding(8, 8, 8, 8)
            setBackgroundColor(getColor(R.color.nfg_blue_light))
        }

        frameLayout.addView(imageView)
        frameLayout.addView(pageLabel)
        cardView.addView(frameLayout)

        return cardView
    }

    private fun clearSelection() {
        selectedImageUris.clear()
        displayImages()
        Toast.makeText(this, "Selection cleared", Toast.LENGTH_SHORT).show()
    }

    private fun submitPOD() {
        if (selectedImageUris.isEmpty()) {
            Toast.makeText(this, "Please select at least one image", Toast.LENGTH_SHORT).show()
            return
        }

        val pageText = if (selectedImageUris.size == 1) "page" else "pages"
        AlertDialog.Builder(this)
            .setTitle("Submit POD")
            .setMessage("Are you sure you want to submit ${selectedImageUris.size} $pageText of Proof of Delivery?")
            .setPositiveButton("Submit") { _, _ ->
                // TODO: Upload POD images to server
                
                // Move active load to past loads
                moveActiveLoadToPastLoads()
                
                // Show status updated dialog
                showStatusUpdatedDialog()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
    
    private fun moveActiveLoadToPastLoads() {
        val sharedPreferences = getSharedPreferences("NFGPrefs", MODE_PRIVATE)
        val editor = sharedPreferences.edit()
        
        // Check if there's an active load
        val activeLoadId = sharedPreferences.getString("active_load_id", null)
        
        if (activeLoadId != null) {
            // Move active load data to past loads (slot 0)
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
            
            // Clear active load
            editor.remove("active_load_id")
            editor.remove("active_load_pickup_company")
            editor.remove("active_load_pickup_number")
            editor.remove("active_load_pickup_address")
            editor.remove("active_load_pickup_date")
            editor.remove("active_load_pickup_time")
            editor.remove("active_load_delivery_company")
            editor.remove("active_load_delivery_address")
            editor.remove("active_load_delivery_date")
            editor.remove("active_load_delivery_time")
            editor.putBoolean("has_active_load", false)
            
            editor.apply()
        }
    }
    
    private fun showStatusUpdatedDialog() {
        AlertDialog.Builder(this)
            .setTitle("Status Updated")
            .setMessage("Your delivery status has been updated and POD has been submitted successfully!")
            .setPositiveButton("OK") { _, _ ->
                // Navigate back to MainActivity
                val intent = Intent(this, MainActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                startActivity(intent)
                finish()
            }
            .setCancelable(false)
            .show()
    }
}
