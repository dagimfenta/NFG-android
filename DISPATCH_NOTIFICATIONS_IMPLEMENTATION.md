# Dispatch Notifications Implementation

## Overview
The NFG Logistics Android app now displays real-time dispatch notifications from Firestore. When an admin dispatches a driver, the driver immediately sees the notification in the app with the ability to view details and accept/decline the load.

## What Was Implemented

### 1. **Data Model (Dispatch.kt)**
Created data classes to represent dispatch information:
- `Dispatch`: Main dispatch data with all fields from Firestore
- `Stop`: Individual stop information (pickup/dropoff)
- Helper functions to format dates and times

**Key Features:**
- Parses Firestore document structure
- Handles nullable fields (like `loadNumber`)
- Formats date/time from ISO format to readable format
- Extracts full address from stop data

### 2. **NotificationsActivity.kt**
Completely refactored to fetch real-time dispatches from Firestore:

**Features:**
- ✅ Real-time Firestore listener for active dispatches
- ✅ Filters dispatches by `driverID` (matches logged-in driver)
- ✅ Filters dispatches by `status` = "active"
- ✅ Dynamically creates notification cards
- ✅ Shows "NEW" badge for unread dispatches (`readByDriver` = false)
- ✅ Marks dispatch as read when clicked
- ✅ Displays load number or "Load number not available"
- ✅ Shows first pickup and last dropoff locations
- ✅ Formats pickup date and time
- ✅ Updates notification badge count automatically
- ✅ Handles empty state (no dispatches)
- ✅ Handles loading state
- ✅ Handles error state

**Removed:**
- ❌ Example hardcoded notifications (NFG-2025-1048, NFG-2025-1049)
- ❌ SharedPreferences-based notification tracking

### 3. **MainActivity.kt**
Updated to show real-time notification badge:

**Features:**
- ✅ Firestore listener for active dispatches
- ✅ Counts unread dispatches (`readByDriver` = false)
- ✅ Updates badge automatically when new dispatches arrive
- ✅ Removes badge when all dispatches are read
- ✅ Cleans up listener on destroy

### 4. **ProfileActivity.kt**
Updated to show real-time notification badge:

**Features:**
- ✅ Same Firestore listener as MainActivity
- ✅ Consistent badge behavior across all screens
- ✅ Cleans up listener on destroy

### 5. **Layout Files**

#### activity_notifications.xml
- Replaced hardcoded notification cards with dynamic container
- Container ID: `notificationsContainer`
- Cards are added programmatically

#### item_dispatch_notification.xml (NEW)
- Template for individual dispatch notification cards
- Shows truck emoji, load number, route, pickup info
- Includes "NEW" badge (visibility controlled by code)

## Firestore Integration

### Query
```kotlin
firestore.collection("dispatches")
    .whereEqualTo("driverID", user.uid)
    .whereEqualTo("status", "active")
    .addSnapshotListener { ... }
```

### Document Structure Expected
```json
{
  "createdAt": Timestamp,
  "driverID": "driver_uid_here",
  "loadNumber": "NFG-2025-1050" or null,
  "rate": 1500.00,
  "rateConfirmation": "url_to_document" or null,
  "status": "active",
  "readByDriver": false,
  "stops": [
    {
      "address": "1926 Fayettville Highway",
      "city": "Lynchburg",
      "companyName": "Jack Daniels Bottling",
      "dateTime": "2025-10-24T08:30",
      "state": "TN",
      "type": "pickup",
      "zipCode": "37352"
    },
    {
      "address": "22815 Glenn Drive",
      "city": "Sterling",
      "companyName": "V Alexander & Co",
      "dateTime": "2025-10-27T10:32",
      "state": "VA",
      "type": "dropoff",
      "zipCode": "20166"
    }
  ]
}
```

### Fields Used
- `driverID`: To filter dispatches for specific driver
- `status`: To show only "active" dispatches
- `loadNumber`: Displayed in notification (or "Load number not available")
- `readByDriver`: To show "NEW" badge and count unread
- `stops`: Array of pickup/dropoff locations
  - First pickup: Used for route display
  - Last dropoff: Used for route display

## User Flow

### 1. Admin Dispatches Driver
```
Admin creates dispatch in Firestore
    ↓
Document added to "dispatches" collection
    ↓
driverID = driver's UID
status = "active"
readByDriver = false (default)
```

### 2. Driver Receives Notification
```
Firestore listener detects new document
    ↓
NotificationsActivity updates UI
    ↓
Notification badge appears on bottom nav
    ↓
Driver sees "NEW" badge on notification card
```

### 3. Driver Views Notification
```
Driver clicks notification card
    ↓
App marks readByDriver = true in Firestore
    ↓
Opens LoadAssignmentActivity with dispatch details
    ↓
"NEW" badge disappears
    ↓
Notification badge count decreases
```

### 4. Driver Accepts/Declines Load
```
Driver views load details
    ↓
Clicks "Accept Load" or "Decline Load"
    ↓
(Future: Update dispatch status in Firestore)
    ↓
Navigate to Active Loads or back to Notifications
```

## Load Number Handling

The app now properly handles the `loadNumber` field:

### If loadNumber exists:
```
Display: "NFG-2025-1050"
```

### If loadNumber is null or empty:
```
Display: "Load number not available"
```

This ensures drivers always see meaningful information even if the load number hasn't been assigned yet.

## Date/Time Formatting

### Input Format (Firestore)
```
"2025-10-24T08:30"
```

### Output Format (App)
```
Date: "Oct 24, 2025"
Time: "8:30 AM"
```

The `Stop` data class includes helper functions:
- `getFormattedDateTime()`: Returns Pair(date, time)
- `getFormattedDate()`: Returns formatted date
- `getFormattedTime()`: Returns formatted time

## Notification Badge Logic

### Badge Count
- Counts dispatches where `readByDriver` = false
- Updates automatically when:
  - New dispatch is added
  - Dispatch is marked as read
  - Dispatch status changes to "past"

### Badge Display
- **Red badge with number**: Unread dispatches exist
- **No badge**: All dispatches read or no dispatches

### Badge Locations
- MainActivity (Home screen)
- NotificationsActivity (Notifications screen)
- ProfileActivity (Profile screen)

## Real-Time Updates

The app uses Firestore `addSnapshotListener` for real-time updates:

### Benefits:
- ✅ No need to refresh manually
- ✅ Instant notification when dispatched
- ✅ Badge updates immediately
- ✅ Multiple devices stay in sync

### Listener Lifecycle:
- **Created**: When activity starts
- **Active**: Listens for changes while activity is alive
- **Removed**: When activity is destroyed (prevents memory leaks)

## Error Handling

### Scenarios Handled:

1. **User not logged in**
   - Shows toast message
   - Returns early (doesn't query Firestore)

2. **Firestore query error**
   - Shows error message
   - Displays "Error loading dispatches"

3. **No dispatches found**
   - Shows "No new dispatches" message
   - Removes notification badge

4. **Malformed dispatch document**
   - Skips the document
   - Continues processing other dispatches

5. **Invalid dispatch data (no stops)**
   - Shows toast: "Invalid dispatch data"
   - Doesn't open LoadAssignmentActivity

## Security Considerations

### Firestore Rules Required
```javascript
match /dispatches/{dispatchId} {
  // Drivers can read their own dispatches
  allow read: if request.auth != null && 
    resource.data.driverID == request.auth.uid;
  
  // Drivers can update readByDriver field only
  allow update: if request.auth != null && 
    resource.data.driverID == request.auth.uid &&
    request.resource.data.diff(resource.data).affectedKeys()
      .hasOnly(['readByDriver']);
}
```

### What This Ensures:
- ✅ Drivers only see their own dispatches
- ✅ Drivers can mark dispatches as read
- ✅ Drivers cannot modify other fields
- ✅ Drivers cannot see other drivers' dispatches

## Testing

### Test Scenarios

1. **New Dispatch Created**
   - Admin creates dispatch in Firestore
   - Driver app should show notification immediately
   - Badge count should increase

2. **Load Number Present**
   - Dispatch has `loadNumber` field
   - Should display the load number

3. **Load Number Missing**
   - Dispatch has null or empty `loadNumber`
   - Should display "Load number not available"

4. **Click Notification**
   - Click notification card
   - Should mark as read in Firestore
   - "NEW" badge should disappear
   - Badge count should decrease
   - Should open LoadAssignmentActivity

5. **Multiple Dispatches**
   - Multiple active dispatches for driver
   - All should appear in list
   - Badge count should match unread count

6. **No Dispatches**
   - No active dispatches for driver
   - Should show "No new dispatches"
   - No badge should appear

7. **Dispatch Status Changed**
   - Admin changes status to "past"
   - Dispatch should disappear from list
   - Badge count should update

## Future Enhancements

Consider adding:

- [ ] **Accept/Decline in Firestore**: Update dispatch status when driver accepts/declines
- [ ] **Push Notifications**: Send push notification when new dispatch is created
- [ ] **Dispatch History**: Show past dispatches in separate screen
- [ ] **Multiple Stops Display**: Show all stops, not just first/last
- [ ] **Rate Display**: Show rate in notification
- [ ] **Rate Confirmation View**: Allow viewing rate confirmation document
- [ ] **Dispatch Details Screen**: Dedicated screen for full dispatch details
- [ ] **Offline Support**: Cache dispatches for offline viewing
- [ ] **Search/Filter**: Search dispatches by load number, date, location
- [ ] **Sort Options**: Sort by date, load number, pickup location

## Migration Notes

### What Changed:
- ❌ Removed hardcoded example notifications
- ❌ Removed SharedPreferences notification tracking
- ✅ Added Firestore real-time listeners
- ✅ Added dynamic notification cards
- ✅ Added Dispatch data model

### What Stayed:
- ✅ LoadAssignmentActivity (still used for details)
- ✅ Bottom navigation behavior
- ✅ UI design and styling
- ✅ Accept/Decline functionality

### Breaking Changes:
- Old SharedPreferences keys no longer used:
  - `notification_1_viewed`
  - `notification_2_viewed`
  - `unviewed_notifications_count`

## Troubleshooting

### Notifications Not Appearing

**Check:**
1. User is logged in
2. Dispatch `driverID` matches user's UID
3. Dispatch `status` is "active"
4. Firestore security rules allow read access
5. Internet connection is active

### Badge Not Updating

**Check:**
1. Firestore listener is active
2. `readByDriver` field is being updated
3. Listener is not being removed prematurely

### "Load number not available" Always Showing

**Check:**
1. Dispatch document has `loadNumber` field
2. `loadNumber` is not null or empty string
3. Field name is exactly "loadNumber" (case-sensitive)

## Code Structure

```
app/src/main/java/com/nfg/nfgandroid/
├── models/
│   └── Dispatch.kt (NEW)
├── MainActivity.kt (UPDATED)
├── NotificationsActivity.kt (REFACTORED)
├── ProfileActivity.kt (UPDATED)
└── LoadAssignmentActivity.kt (UNCHANGED)

app/src/main/res/layout/
├── activity_notifications.xml (UPDATED)
└── item_dispatch_notification.xml (NEW)
```

## Summary

The dispatch notification system is now fully integrated with Firestore:

- ✅ Real-time updates when admin dispatches driver
- ✅ Displays load number or "not available" message
- ✅ Shows first pickup and last dropoff locations
- ✅ Marks notifications as read when viewed
- ✅ Updates badge count automatically
- ✅ Removes example hardcoded notifications
- ✅ Consistent badge behavior across all screens
- ✅ Proper error handling and empty states
- ✅ Memory leak prevention (listener cleanup)

Drivers will now receive instant notifications when dispatched and can view all relevant load information before accepting or declining.
