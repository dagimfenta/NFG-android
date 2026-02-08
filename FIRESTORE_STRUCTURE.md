# Firestore Structure Reference

## Collection: `dispatches`

### Document Structure

```javascript
{
  // Driver Assignment
  "driverId": "abc123xyz789",           // String - Firebase Auth UID of assigned driver
  
  // Load Information
  "loadNumber": "PU-789456",            // String - Load/pickup number
  "rate": 3500,                         // Number - Payment amount
  
  // Timestamps
  "createdAt": Timestamp,               // Timestamp - When dispatch was created
  
  // Rate Confirmation
  "rateConfirmationUrl": "https://...", // String (optional) - Firebase Storage URL
  
  // Stops Array
  "stops": [
    {
      "type": "pickup",                 // String - "pickup" or "dropoff"
      "companyName": "ABC Manufacturing", // String
      "address": "1250 Industrial Parkway", // String
      "city": "Chicago",                // String
      "state": "IL",                    // String
      "zipCode": "60607",               // String
      "dateTime": Timestamp             // Timestamp - When to arrive
    },
    {
      "type": "dropoff",
      "companyName": "XYZ Warehouse",
      "address": "789 Commerce Blvd",
      "city": "Indianapolis",
      "state": "IN",
      "zipCode": "46225",
      "dateTime": Timestamp
    }
  ]
}
```

## Field Details

### `driverId` (String, Required)
- **Purpose:** Links dispatch to specific driver
- **Value:** Firebase Authentication UID
- **Example:** `"xY91bjkLmPQRsTuVwXyZ123456"`
- **How to get:** `FirebaseAuth.getInstance().currentUser?.uid`
- **Used for:** Filtering dispatches by driver

### `loadNumber` (String, Required)
- **Purpose:** Unique identifier for the load
- **Format:** Usually "PU-" followed by numbers
- **Example:** `"PU-789456"`
- **Display:** Show as-is or "Load number not available" if empty

### `rate` (Number, Required)
- **Purpose:** Payment amount for the load
- **Type:** Number (can be integer or decimal)
- **Example:** `3500` or `3500.50`
- **Display:** Format as currency: `$3,500.00`

### `createdAt` (Timestamp, Required)
- **Purpose:** When the dispatch was created
- **Type:** Firestore Timestamp
- **Example:** `Timestamp(seconds=1729872000, nanoseconds=0)`
- **Display:** Format as date/time
- **Used for:** Sorting dispatches (newest first)

### `rateConfirmationUrl` (String, Optional)
- **Purpose:** Link to rate confirmation PDF
- **Type:** String (URL)
- **Example:** `"https://firebasestorage.googleapis.com/.../rateconf.pdf"`
- **Display:** Show "View Rate Confirmation" button if present
- **Action:** Open PDF viewer with this URL

### `stops` (Array, Required)
- **Purpose:** List of pickup and dropoff locations
- **Type:** Array of Map objects
- **Minimum:** At least 1 pickup and 1 dropoff
- **Order:** Can be in any order (app should sort)

#### Stop Object Fields

##### `type` (String, Required)
- **Values:** `"pickup"` or `"dropoff"`
- **Purpose:** Indicates if this is a pickup or delivery location
- **Used for:** Grouping and ordering stops

##### `companyName` (String, Required)
- **Purpose:** Name of the company at this location
- **Example:** `"Jack Daniels Bottling"`
- **Display:** Show prominently in stop details

##### `address` (String, Required)
- **Purpose:** Street address
- **Example:** `"1926 Fayettville Highway"`
- **Display:** Part of full address

##### `city` (String, Required)
- **Purpose:** City name
- **Example:** `"Lynchburg"`
- **Display:** Used in route summary and full address

##### `state` (String, Required)
- **Purpose:** State abbreviation
- **Format:** 2-letter uppercase
- **Example:** `"TN"`
- **Display:** Used in route summary and full address

##### `zipCode` (String, Required)
- **Purpose:** ZIP/postal code
- **Example:** `"37352"`
- **Display:** Part of full address

##### `dateTime` (Timestamp, Required)
- **Purpose:** When to arrive at this location
- **Type:** Firestore Timestamp
- **Example:** `Timestamp(seconds=1729843800, nanoseconds=0)`
- **Display:** Format as "Oct 24, 2025 at 8:30 AM"

## Example Document

```javascript
dispatches/63R1sprK1j5dxjJrfu08
{
  "driverId": "xY91bjkLmPQRsTuVwXyZ",
  "loadNumber": "PU-789456",
  "rate": 3500,
  "createdAt": October 24, 2025 at 8:00:00 AM UTC-5,
  "rateConfirmationUrl": "https://firebasestorage.googleapis.com/v0/b/nfg-logistics.appspot.com/o/rateConfirmations%2F63R1sprK1j5dxjJrfu08.pdf?alt=media",
  "stops": [
    {
      "type": "pickup",
      "companyName": "Jack Daniels Bottling",
      "address": "1926 Fayettville Highway",
      "city": "Lynchburg",
      "state": "TN",
      "zipCode": "37352",
      "dateTime": October 24, 2025 at 8:30:00 AM UTC-5
    },
    {
      "type": "dropoff",
      "companyName": "V Alexander & Co",
      "address": "22815 Glenn Drive",
      "city": "Sterling",
      "state": "VA",
      "zipCode": "20166",
      "dateTime": October 27, 2025 at 10:32:00 AM UTC-5
    }
  ]
}
```

## Android Data Models

### Kotlin Classes

```kotlin
data class Dispatch(
    val id: String = "",
    val driverId: String = "",
    val loadNumber: String = "",
    val rate: Double = 0.0,
    val createdAt: Timestamp? = null,
    val stops: List<Stop> = emptyList(),
    val rateConfirmationUrl: String? = null
)

data class Stop(
    val companyName: String = "",
    val address: String = "",
    val city: String = "",
    val state: String = "",
    val zipCode: String = "",
    val dateTime: Timestamp? = null,
    val type: String = ""
)
```

### Parsing from Firestore

```kotlin
val stops = document.get("stops") as? List<HashMap<String, Any>> ?: emptyList()
val stopsList = stops.map { stopMap ->
    Stop(
        companyName = stopMap["companyName"] as? String ?: "",
        address = stopMap["address"] as? String ?: "",
        city = stopMap["city"] as? String ?: "",
        state = stopMap["state"] as? String ?: "",
        zipCode = stopMap["zipCode"] as? String ?: "",
        dateTime = stopMap["dateTime"] as? com.google.firebase.Timestamp,
        type = stopMap["type"] as? String ?: ""
    )
}

val dispatch = Dispatch(
    id = document.id,
    driverId = document.getString("driverId") ?: "",
    loadNumber = document.getString("loadNumber") ?: "",
    rate = document.getDouble("rate") ?: 0.0,
    createdAt = document.getTimestamp("createdAt"),
    stops = stopsList,
    rateConfirmationUrl = document.getString("rateConfirmationUrl")
)
```

## Firestore Query

### Get Dispatches for Specific Driver

```kotlin
firestore.collection("dispatches")
    .whereEqualTo("driverId", currentUserUid)
    .orderBy("createdAt", Query.Direction.DESCENDING)
    .addSnapshotListener { snapshots, error ->
        // Handle results
    }
```

### Query Explanation

- **`whereEqualTo("driverId", currentUserUid)`**: Only get dispatches for this driver
- **`orderBy("createdAt", Query.Direction.DESCENDING)`**: Newest dispatches first
- **`addSnapshotListener`**: Real-time updates when data changes

## Security Rules

```javascript
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    match /dispatches/{dispatchId} {
      // Drivers can read their own dispatches
      allow read: if request.auth != null && 
        resource.data.driverId == request.auth.uid;
      
      // Admins can create dispatches
      allow create: if isAdmin();
      
      // Admins can update dispatches
      allow update: if isAdmin();
      
      // Admins can delete dispatches
      allow delete: if isAdmin();
    }
  }
}
```

## Display Guidelines

### Route Summary
- **Format:** `📥 {pickupCity}, {pickupState} → 📤 {dropoffCity}, {dropoffState}`
- **Example:** `📥 Lynchburg, TN → 📤 Sterling, VA`
- **Use:** First pickup and last dropoff

### Full Address
- **Format:** `{address}\n{city}, {state} {zipCode}`
- **Example:** 
  ```
  1926 Fayettville Highway
  Lynchburg, TN 37352
  ```

### Date/Time
- **Date Format:** `MMM dd, yyyy` → `Oct 24, 2025`
- **Time Format:** `h:mm a` → `8:30 AM`
- **Combined:** `Oct 24, 2025 at 8:30 AM`

### Rate
- **Format:** `$#,###.##`
- **Example:** `$3,500.00`

### Load Number
- **If present:** Display as-is
- **If empty:** Display "Load number not available"

## Common Issues

### Issue: Dispatches not appearing
**Cause:** Field name mismatch
**Solution:** Use exact field names (case-sensitive):
- ✅ `driverId` (not `driverID` or `driver_id`)
- ✅ `loadNumber` (not `load_number`)
- ✅ `rateConfirmationUrl` (not `rateConfirmation`)

### Issue: Date/time not displaying
**Cause:** Wrong data type
**Solution:** Use `Timestamp` type, not `String`
```kotlin
dateTime = stopMap["dateTime"] as? com.google.firebase.Timestamp
```

### Issue: Stops not parsing
**Cause:** Treating stops as string instead of array
**Solution:** Parse as `List<HashMap<String, Any>>`
```kotlin
val stops = document.get("stops") as? List<HashMap<String, Any>>
```

### Issue: Permission denied
**Cause:** Security rules not allowing read
**Solution:** Update Firestore rules to allow driver read access

## Testing

### Create Test Dispatch

1. Go to Firebase Console → Firestore Database
2. Click "dispatches" collection
3. Click "Add document"
4. Use auto-generated ID
5. Add fields:
   - `driverId`: Copy from users collection
   - `loadNumber`: "TEST-001"
   - `rate`: 1500
   - `createdAt`: Click "Timestamp" → "Now"
   - `stops`: Click "Array" → Add maps with all required fields
   - `rateConfirmationUrl`: (optional) Add URL
6. Click "Save"

### Verify in App

1. Log in as the driver (matching `driverId`)
2. Go to Notifications screen
3. Should see the test dispatch
4. Badge should show "1"
5. Click to view details

## Notes

- All field names are **case-sensitive**
- `driverId` must match Firebase Auth UID exactly
- Timestamps are in UTC (app converts to local time)
- Stops can be in any order (app sorts by type)
- `rateConfirmationUrl` is optional
- At least one pickup and one dropoff required
