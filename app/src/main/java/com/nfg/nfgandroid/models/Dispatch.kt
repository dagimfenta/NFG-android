package com.nfg.nfgandroid.models

import com.google.firebase.Timestamp
import java.text.SimpleDateFormat
import java.util.*

data class Dispatch(
    val id: String = "",
    val driverID: String = "",
    val loadNumber: String = "",
    val rate: String = "",
    val createdAt: Timestamp? = null,
    val stops: List<Stop> = emptyList(),
    val rateConfirmationUrl: String? = null,
    val viewedByDriver: Boolean = false,
    val status: String = "pending"  // pending, active, declined
)

data class Stop(
    val companyName: String = "",
    val address: String = "",
    val city: String = "",
    val state: String = "",
    val zipCode: String = "",
    val dateTime: Timestamp? = null,
    val type: String = "",
    val pickupNumber: String = ""
) {
    fun getFullAddress(): String {
        return "$address\n$city, $state $zipCode"
    }
    
    fun getFormattedDateTime(): Pair<String, String> {
        return try {
            if (dateTime == null) {
                return Pair("Date not available", "")
            }
            
            val date = dateTime.toDate()
            val dateFormat = SimpleDateFormat("MMM dd, yyyy", Locale.US)
            val timeFormat = SimpleDateFormat("h:mm a", Locale.US)
            
            val formattedDate = dateFormat.format(date)
            val formattedTime = timeFormat.format(date)
            
            Pair(formattedDate, formattedTime)
        } catch (e: Exception) {
            Pair("Invalid date", "")
        }
    }
}

// Extension functions to get formatted date and time separately
fun Stop.getFormattedDate(): String = getFormattedDateTime().first
fun Stop.getFormattedTime(): String = getFormattedDateTime().second
