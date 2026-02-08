package com.nfg.nfgandroid

import android.os.Bundle
import android.content.Intent
import android.widget.ImageButton
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import kotlin.jvm.java

class StatusOptionsActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_status_options)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { view, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        findViewById<android.widget.TextView>(R.id.btnBack).setOnClickListener { finish() }

        findViewById<com.google.android.material.button.MaterialButton>(R.id.btnPickUp).setOnClickListener {
            startActivity(Intent(this, PickupStatusActivity::class.java))
        }
        findViewById<com.google.android.material.button.MaterialButton>(R.id.btnDropOff).setOnClickListener {
            startActivity(Intent(this, DropoffStatusActivity::class.java))
        }
    }
}