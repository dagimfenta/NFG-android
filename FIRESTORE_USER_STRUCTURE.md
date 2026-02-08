# Firestore User Document Structure

## Overview
This document describes the required structure for user documents in the Firestore `users` collection for the NFG Logistics Android app.

## Collection: `users`

### Document ID
- **Must be the Firebase Authentication UID** of the user

### Required Fields

| Field Name | Type | Required | Description | Example |
|------------|------|----------|-------------|---------|
| `email` | string | Yes | User's email address | `"driver@nfglogistics.com"` |
| `role` | string | Yes | User role (must be "driver" for app access) | `"driver"` or `"admin"` |
| `firstName` | string | Yes | User's first name | `"John"` |
| `lastName` | string | Yes | User's last name | `"Doe"` |
| `phone` or `phoneNumber` | string | Yes | User's phone number | `"+1234567890"` or `"(555) 123-4567"` |

### Optional Fields

| Field Name | Type | Description | Example |
|------------|------|-------------|---------|
| `name` | string | Full name (alternative to firstName/lastName) | `"John Doe"` |
| `truckNumber` | string | Assigned truck number | `"TRK-001"` |
| `licenseNumber` | string | Driver's license number | `"DL123456"` |
| `licenseExpiry` | string/timestamp | License expiration date | `"2026-12-31"` |
| `status` | string | Account status | `"active"`, `"inactive"`, `"suspended"` |
| `createdAt` | timestamp | Account creation date | Firestore timestamp |
| `updatedAt` | timestamp | Last update date | Firestore timestamp |

## Example User Document

### Complete Driver Document
```json
{
  "email": "john.driver@nfglogistics.com",
  "role": "driver",
  "firstName": "John",
  "lastName": "Doe",
  "phone": "+1234567890",
  "truckNumber": "TRK-001",
  "licenseNumber": "DL123456",
  "licenseExpiry": "2026-12-31",
  "status": "active",
  "createdAt": "2025-10-15T14:30:00Z",
  "updatedAt": "2025-10-15T14:30:00Z"
}
```

### Minimal Driver Document
```json
{
  "email": "jane.driver@nfglogistics.com",
  "role": "driver",
  "firstName": "Jane",
  "lastName": "Smith",
  "phone": "(555) 987-6543"
}
```

### Admin Document (Cannot access Android app)
```json
{
  "email": "admin@nfglogistics.com",
  "role": "admin",
  "firstName": "Admin",
  "lastName": "User",
  "phone": "+1234567891"
}
```

## Field Name Flexibility

The app checks for multiple possible field names for phone numbers:
- `phone` (preferred)
- `phoneNumber` (alternative)

If both exist, `phone` takes precedence.

## How the App Uses This Data

### Login Flow
1. User authenticates with Firebase Auth
2. App queries: `users/{userId}`
3. Checks `role` field:
   - If `"driver"` → Fetches and saves user details
   - If not `"driver"` → Denies access
4. Saves to SharedPreferences:
   - `user_email`
   - `user_id`
   - `user_role`
   - `user_first_name`
   - `user_last_name`
   - `user_phone`

### My Profile Screen
1. Fetches document: `users/{userId}`
2. Displays:
   - **Name**: `firstName + " " + lastName`
   - **Phone**: `phone` or `phoneNumber`
   - **Email**: `email` (or from Firebase Auth)
   - **Avatar**: Initials from `firstName` and `lastName`

## Creating User Documents

### Option 1: Firebase Console (Manual)

1. Go to Firestore Database
2. Navigate to `users` collection
3. Click "Add document"
4. **Document ID**: Paste Firebase Auth UID
5. Add fields as shown in examples above
6. Click "Save"

### Option 2: Firebase Admin SDK (Programmatic)

```javascript
// Example using Firebase Admin SDK (Node.js)
const admin = require('firebase-admin');
const db = admin.firestore();

async function createUserDocument(uid, userData) {
  await db.collection('users').doc(uid).set({
    email: userData.email,
    role: 'driver',
    firstName: userData.firstName,
    lastName: userData.lastName,
    phone: userData.phone,
    createdAt: admin.firestore.FieldValue.serverTimestamp(),
    updatedAt: admin.firestore.FieldValue.serverTimestamp()
  });
}
```

### Option 3: Cloud Function (Automatic on User Creation)

```javascript
// Automatically create user document when Auth user is created
exports.createUserDocument = functions.auth.user().onCreate(async (user) => {
  await admin.firestore().collection('users').doc(user.uid).set({
    email: user.email,
    role: 'driver', // Default role
    firstName: '',
    lastName: '',
    phone: '',
    createdAt: admin.firestore.FieldValue.serverTimestamp()
  });
});
```

## Validation Rules

### Firestore Security Rules

```javascript
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    match /users/{userId} {
      // Users can read their own document
      allow read: if request.auth != null && request.auth.uid == userId;
      
      // Users can update their own document (except role)
      allow update: if request.auth != null 
                    && request.auth.uid == userId
                    && request.resource.data.role == resource.data.role;
      
      // Only admins can create/delete (implement admin check)
      allow create, delete: if false; // Restrict for now
    }
  }
}
```

## Common Issues & Solutions

### Issue: "Profile not found"
**Cause**: User document doesn't exist in Firestore
**Solution**: Create a document with the user's Firebase Auth UID

### Issue: "No name" displayed
**Cause**: `firstName` or `lastName` fields are missing or empty
**Solution**: Add/update these fields in the user document

### Issue: "No phone number" displayed
**Cause**: Neither `phone` nor `phoneNumber` field exists
**Solution**: Add at least one of these fields

### Issue: Avatar shows "?"
**Cause**: Both `firstName` and `lastName` are empty
**Solution**: Add proper name fields to generate initials

## Best Practices

1. ✅ **Always create user document** when creating Firebase Auth user
2. ✅ **Use consistent field names** across all documents
3. ✅ **Validate phone number format** before saving
4. ✅ **Set default role** to prevent access issues
5. ✅ **Add timestamps** for audit trail
6. ✅ **Keep email in sync** with Firebase Auth email
7. ✅ **Use proper capitalization** for names

## Testing Checklist

- [ ] Create test user in Firebase Auth
- [ ] Create corresponding Firestore document
- [ ] Verify all required fields are present
- [ ] Test login with driver role
- [ ] Open "My Profile" screen
- [ ] Verify name displays correctly
- [ ] Verify phone displays correctly
- [ ] Verify email displays correctly
- [ ] Verify avatar shows correct initials
- [ ] Test with missing fields (should show fallback text)

## Migration Script (Optional)

If you have existing users without Firestore documents:

```javascript
// Migrate existing Auth users to Firestore
const admin = require('firebase-admin');
admin.initializeApp();

async function migrateUsers() {
  const listUsersResult = await admin.auth().listUsers();
  const db = admin.firestore();
  
  for (const user of listUsersResult.users) {
    const userDoc = await db.collection('users').doc(user.uid).get();
    
    if (!userDoc.exists) {
      await db.collection('users').doc(user.uid).set({
        email: user.email,
        role: 'driver', // Set appropriate default
        firstName: '',
        lastName: '',
        phone: user.phoneNumber || '',
        createdAt: admin.firestore.FieldValue.serverTimestamp()
      });
      console.log(`Created document for user: ${user.email}`);
    }
  }
}

migrateUsers();
```
