# Dispatch Notifications - Quick Reference

## For Admins: How to Dispatch a Driver

### Create Dispatch Document in Firestore

**Collection:** `dispatches`

**Required Fields:**
```javascript
{
  "createdAt": Timestamp (now),
  "driverID": "driver_uid_from_users_collection",
  "status": "active",
  "readByDriver": false,
  "stops": [
    {
      "address": "123 Main St",
      "city": "Nashville",
      "companyName": "ABC Company",
      "dateTime": "2025-10-24T08:30",
      "state": "TN",
      "type": "pickup",
      "zipCode": "37201"
    },
    {
      "address": "456 Oak Ave",
      "city": "Memphis",
      "companyName": "XYZ Warehouse",
      "dateTime": "2025-10-24T14:00",
      "state": "TN",
      "type": "dropoff",
      "zipCode": "38103"
    }
  ]
}
```

**Optional Fields:**
```javascript
{
  "loadNumber": "NFG-2025-1050",
  "rate": 1500.00,
  "rateConfirmation": "https://example.com/rate-confirmation.pdf"
}
```

### Important Notes:

1. **driverID**: Must match the UID from the `users` collection
2. **status**: Must be "active" for driver to see it
3. **readByDriver**: Always start with `false`
4. **dateTime**: Format must be "YYYY-MM-DDTHH:MM"
5. **type**: Must be either "pickup" or "dropoff"
6. **loadNumber**: If not provided, app shows "Load number not available"

## For Developers: Key Implementation Details

### Firestore Query
```kotlin
firestore.collection("dispatches")
    .whereEqualTo("driverID", user.uid)
    .whereEqualTo("status", "active")
    .addSnapshotListener { ... }
```

### Mark as Read
```kotlin
firestore.collection("dispatches")
    .document(dispatchId)
    .update("readByDriver", true)
```

### Get Unread Count
```kotlin
val unreadCount = dispatches.count { !it.readByDriver }
```

### Date/Time Parsing
```kotlin
// Input: "2025-10-24T08:30"
// Output: "Oct 24, 2025" and "8:30 AM"
stop.getFormattedDate()
stop.getFormattedTime()
```

## Firestore Security Rules

```javascript
match /dispatches/{dispatchId} {
  // Drivers can read their own dispatches
  allow read: if request.auth != null && 
    resource.data.driverID == request.auth.uid;
  
  // Drivers can update readByDriver field
  allow update: if request.auth != null && 
    resource.data.driverID == request.auth.uid &&
    request.resource.data.diff(resource.data).affectedKeys()
      .hasOnly(['readByDriver']);
  
  // Admins can create dispatches
  allow create: if isAdmin();
}
```

## Testing Checklist

- [ ] Create dispatch in Firestore
- [ ] Verify driver sees notification immediately
- [ ] Verify load number displays correctly (or "not available")
- [ ] Verify route shows first pickup → last dropoff
- [ ] Verify "NEW" badge appears
- [ ] Click notification
- [ ] Verify "NEW" badge disappears
- [ ] Verify badge count decreases
- [ ] Verify LoadAssignmentActivity opens with correct data
- [ ] Change status to "past"
- [ ] Verify notification disappears from list

## Common Issues & Solutions

### Issue: Notification not appearing
**Solution:** Check driverID matches user's UID and status is "active"

### Issue: "Load number not available" always shows
**Solution:** Add `loadNumber` field to dispatch document

### Issue: Badge not updating
**Solution:** Ensure Firestore listener is active and not removed

### Issue: Wrong date/time format
**Solution:** Use "YYYY-MM-DDTHH:MM" format (e.g., "2025-10-24T08:30")

### Issue: Permission denied error
**Solution:** Update Firestore security rules to allow driver read access

## Example Dispatch Document

```json
{
  "createdAt": {
    "_seconds": 1729872000,
    "_nanoseconds": 0
  },
  "driverID": "abc123xyz789",
  "loadNumber": "NFG-2025-1050",
  "rate": 1500.00,
  "rateConfirmation": null,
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

## Notification Badge Logic

**Badge appears when:**
- At least one dispatch has `readByDriver: false`

**Badge count:**
- Number of dispatches with `readByDriver: false`

**Badge disappears when:**
- All dispatches have `readByDriver: true`
- OR no active dispatches exist

## Files Modified

| File | Change |
|------|--------|
| `models/Dispatch.kt` | NEW - Data model |
| `NotificationsActivity.kt` | REFACTORED - Real-time Firestore |
| `MainActivity.kt` | UPDATED - Badge listener |
| `ProfileActivity.kt` | UPDATED - Badge listener |
| `activity_notifications.xml` | UPDATED - Dynamic container |
| `item_dispatch_notification.xml` | NEW - Card template |

## Quick Commands

### Firebase Console
```
https://console.firebase.google.com/project/nfg-logistics/firestore
```

### Create Test Dispatch (Firebase Console)
1. Go to Firestore Database
2. Click "dispatches" collection
3. Click "Add document"
4. Use auto-generated ID
5. Add fields as shown in example above
6. Click "Save"

### View Driver UID
1. Go to Firestore Database
2. Click "users" collection
3. Find driver by email
4. Copy document ID (this is the UID)

## Support

For issues or questions, refer to:
- `DISPATCH_NOTIFICATIONS_IMPLEMENTATION.md` - Full documentation
- `FIRESTORE_STATUS_UPDATES.md` - Status updates documentation
- Firebase Console - Real-time data inspection
