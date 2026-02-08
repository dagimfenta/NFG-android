package com.nfg.nfgandroid

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class LoginActivity : AppCompatActivity() {
    private lateinit var etEmail: TextInputEditText
    private lateinit var etPassword: TextInputEditText
    private lateinit var tvError: TextView
    private lateinit var btnLogin: MaterialButton
    private lateinit var auth: FirebaseAuth
    private lateinit var firestore: FirebaseFirestore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_login)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Initialize Firebase Auth and Firestore
        auth = FirebaseAuth.getInstance()
        firestore = FirebaseFirestore.getInstance()

        // Check if user is already logged in
        if (auth.currentUser != null) {
            // Verify role before navigating
            checkUserRoleAndNavigate()
            return
        }

        // Initialize views
        etEmail = findViewById(R.id.etEmail)
        etPassword = findViewById(R.id.etPassword)
        tvError = findViewById(R.id.tvError)
        btnLogin = findViewById(R.id.btnLogin)

        // Login button click
        btnLogin.setOnClickListener {
            attemptLogin()
        }

        // Forgot password click
        findViewById<TextView>(R.id.tvForgotPassword).setOnClickListener {
            handleForgotPassword()
        }

        // Disable back button on login screen - user must login to proceed
        onBackPressedDispatcher.addCallback(this, object : androidx.activity.OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                // Do nothing - disable back button
            }
        })
    }

    private fun attemptLogin() {
        // Hide previous error
        tvError.visibility = View.GONE

        // Get input values
        val email = etEmail.text.toString().trim()
        val password = etPassword.text.toString()

        // Validate inputs
        if (email.isEmpty()) {
            tvError.text = "Please enter your email"
            tvError.visibility = View.VISIBLE
            etEmail.requestFocus()
            return
        }

        if (password.isEmpty()) {
            tvError.text = "Please enter your password"
            tvError.visibility = View.VISIBLE
            etPassword.requestFocus()
            return
        }

        // Disable login button and show loading state
        btnLogin.isEnabled = false
        btnLogin.text = "Logging in..."

        // Sign in with Firebase Authentication
        auth.signInWithEmailAndPassword(email, password)
            .addOnCompleteListener(this) { task ->
                // Re-enable button
                btnLogin.isEnabled = true
                btnLogin.text = "Login"

                if (task.isSuccessful) {
                    // Sign in success - now check user role
                    val user = auth.currentUser
                    if (user != null) {
                        checkUserRole(user.uid)
                    } else {
                        btnLogin.isEnabled = true
                        btnLogin.text = "Login"
                        tvError.text = "Authentication error. Please try again."
                        tvError.visibility = View.VISIBLE
                    }
                } else {
                    // Sign in failed
                    val errorMessage = when {
                        task.exception?.message?.contains("password") == true -> 
                            "Invalid email or password"
                        task.exception?.message?.contains("network") == true -> 
                            "Network error. Please check your connection"
                        task.exception?.message?.contains("user") == true -> 
                            "No account found with this email"
                        else -> 
                            "Login failed: ${task.exception?.message}"
                    }
                    
                    tvError.text = errorMessage
                    tvError.visibility = View.VISIBLE
                    etPassword.text?.clear()
                    etPassword.requestFocus()
                }
            }
    }
    
    private fun handleForgotPassword() {
        val email = etEmail.text.toString().trim()
        
        if (email.isEmpty()) {
            tvError.text = "Please enter your email address first"
            tvError.visibility = View.VISIBLE
            etEmail.requestFocus()
            return
        }
        
        // Disable button temporarily
        btnLogin.isEnabled = false
        
        auth.sendPasswordResetEmail(email)
            .addOnCompleteListener { task ->
                btnLogin.isEnabled = true
                
                if (task.isSuccessful) {
                    tvError.text = "Password reset email sent. Check your inbox."
                    tvError.setTextColor(getColor(R.color.nfg_blue))
                    tvError.visibility = View.VISIBLE
                } else {
                    tvError.text = "Failed to send reset email: ${task.exception?.message}"
                    tvError.visibility = View.VISIBLE
                }
            }
    }

    private fun checkUserRole(userId: String) {
        // Keep loading state
        btnLogin.text = "Verifying role..."
        
        firestore.collection("users").document(userId)
            .get()
            .addOnSuccessListener { document ->
                btnLogin.isEnabled = true
                btnLogin.text = "Login"
                
                if (document.exists()) {
                    val role = document.getString("role")
                    
                    if (role == "driver") {
                        // User is a driver - allow access
                        val user = auth.currentUser
                        
                        // Get user details
                        val firstName = document.getString("firstName") ?: ""
                        val lastName = document.getString("lastName") ?: ""
                        val phone = document.getString("phone") ?: document.getString("phoneNumber") ?: ""
                        
                        // Save to SharedPreferences
                        val sharedPreferences = getSharedPreferences("NFGPrefs", MODE_PRIVATE)
                        sharedPreferences.edit().apply {
                            putString("user_email", user?.email)
                            putString("user_id", user?.uid)
                            putString("user_role", role)
                            putString("user_first_name", firstName)
                            putString("user_last_name", lastName)
                            putString("user_phone", phone)
                            apply()
                        }
                        
                        navigateToMainActivity()
                    } else {
                        // User is not a driver - deny access
                        auth.signOut()
                        tvError.text = "Access denied. This app is only for drivers."
                        tvError.visibility = View.VISIBLE
                        etPassword.text?.clear()
                    }
                } else {
                    // User document doesn't exist
                    auth.signOut()
                    tvError.text = "User profile not found. Please contact support."
                    tvError.visibility = View.VISIBLE
                    etPassword.text?.clear()
                }
            }
            .addOnFailureListener { exception ->
                btnLogin.isEnabled = true
                btnLogin.text = "Login"
                auth.signOut()
                tvError.text = "Error verifying user role: ${exception.message}"
                tvError.visibility = View.VISIBLE
                etPassword.text?.clear()
            }
    }
    
    private fun checkUserRoleAndNavigate() {
        val user = auth.currentUser
        if (user == null) {
            return
        }
        
        firestore.collection("users").document(user.uid)
            .get()
            .addOnSuccessListener { document ->
                if (document.exists()) {
                    val role = document.getString("role")
                    if (role == "driver") {
                        navigateToMainActivity()
                    } else {
                        // Not a driver - sign out and stay on login
                        auth.signOut()
                    }
                } else {
                    // No user document - sign out
                    auth.signOut()
                }
            }
            .addOnFailureListener {
                // Error checking role - sign out to be safe
                auth.signOut()
            }
    }

    private fun navigateToMainActivity() {
        val intent = Intent(this, MainActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }
}
