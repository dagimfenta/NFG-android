# Firestore Database Setup Guide - User Roles

## Overview
The NFG Logistics Android app now implements role-based authentication. Only users with the `driver` role can access the app. Admin users will be denied access.

## Firestore Database Structure

### Collection: `users`
Each user document should be stored with their Firebase Auth UID as the document ID.

**Document Structure:**
```
users/
  └── {userId} (Firebase Auth UID)
      ├── email: string
      ├── role: string ("driver" or "admin")
      ├── name: string (optional)
      ├── phone: string (optional)
      └── createdAt: timestamp (optional)
```

## Setup Steps

### 1. Enable Firestore in Firebase Console

1. Go to [Firebase Console](https://console.firebase.google.com/project/nfg-logistics)
2. Click **Build** → **Firestore Database**
3. Click **Create database**
4. Choose **Start in production mode** (we'll set rules next)
5. Select your preferred location (e.g., `us-central1`)
6. Click **Enable**

### 2. Set Firestore Security Rules

Go to **Firestore Database** → **Rules** tab and add these rules:

```javascript
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    // Users collection
    match /users/{userId} {
      // Users can only read their own document
      allow read: if request.auth != null && request.auth.uid == userId;
      
      // Only authenticated users can write (for now - you may want to restrict this further)
      allow write: if request.auth != null && request.auth.uid == userId;
    }
    
    // Deny all other access by default
    match /{document=**} {
      allow read, write: if false;
    }
  }
}
```

Click **Publish** to save the rules.

### 3. Create User Documents

For each user in Firebase Authentication, create a corresponding document in Firestore:

#### Option A: Manual Creation (Firebase Console)

1. Go to **Firestore Database** → **Data** tab
2. Click **Start collection**
3. Collection ID: `users`
4. Click **Next**
5. Document ID: Paste the user's Firebase Auth UID (from Authentication tab)
6. Add fields:
   - Field: `email`, Type: string, Value: user's email
   - Field: `role`, Type: string, Value: `driver` or `admin`
   - Field: `name`, Type: string, Value: user's full name (optional)
7. Click **Save**

#### Option B: Using Firebase Console (Batch Import)

You can use the Firebase Admin SDK or a script to batch create user documents. Here's an example structure:

**Example Driver User:**
```json
{
  "email": "driver@nfglogistics.com",
  "role": "driver",
  "name": "John Doe",
  "phone": "+1234567890",
  "createdAt": "2025-10-15T14:30:00Z"
}
```

**Example Admin User:**
```json
{
  "email": "admin@nfglogistics.com",
  "role": "admin",
  "name": "Jane Smith",
  "phone": "+1234567891",
  "createdAt": "2025-10-15T14:30:00Z"
}
```

### 4. Test the Role-Based Authentication

#### Test Case 1: Driver Login (Should Succeed)
1. Create a user in Firebase Authentication
2. Create a Firestore document with `role: "driver"`
3. Try to log in to the Android app
4. ✅ Should successfully log in and navigate to MainActivity

#### Test Case 2: Admin Login (Should Fail)
1. Create a user in Firebase Authentication
2. Create a Firestore document with `role: "admin"`
3. Try to log in to the Android app
4. ❌ Should show error: "Access denied. This app is only for drivers."
5. User should be signed out automatically

#### Test Case 3: Missing User Document (Should Fail)
1. Create a user in Firebase Authentication
2. Do NOT create a Firestore document
3. Try to log in to the Android app
4. ❌ Should show error: "User profile not found. Please contact support."

## How It Works

### Login Flow:
1. User enters email and password
2. Firebase Authentication validates credentials
3. App queries Firestore: `users/{userId}`
4. App checks the `role` field:
   - If `role == "driver"` → Allow access
   - If `role == "admin"` → Deny access and sign out
   - If document doesn't exist → Deny access and sign out
5. User role is saved to SharedPreferences for future reference

### Auto-Login Check:
- When app starts, if user is already authenticated:
  - App checks Firestore for user role
  - Only proceeds to MainActivity if role is "driver"
  - Otherwise, signs out and stays on login screen

## Important Notes

⚠️ **Critical:** Every user in Firebase Authentication MUST have a corresponding document in the `users` collection with a valid `role` field.

⚠️ **Security:** The current Firestore rules allow users to read/write their own documents. You may want to restrict write access further in production.

## Troubleshooting

### "User profile not found"
- Check that the user document exists in Firestore
- Verify the document ID matches the Firebase Auth UID
- Check Firestore security rules allow read access

### "Error verifying user role"
- Check internet connection
- Verify Firestore is enabled in Firebase Console
- Check Firestore security rules
- Look at Logcat for detailed error messages

### "Access denied. This app is only for drivers."
- User has `role: "admin"` in Firestore
- Change the role to `"driver"` if they should have access

## Next Steps

1. ✅ Enable Firestore in Firebase Console
2. ✅ Set up security rules
3. ✅ Create user documents for all existing users
4. ✅ Test with both driver and admin accounts
5. Consider creating a web admin panel to manage user roles
6. Consider adding more user fields (truck number, license info, etc.)

## Additional User Fields (Optional)

You can extend the user document with additional fields:

```json
{
  "email": "driver@nfglogistics.com",
  "role": "driver",
  "name": "John Doe",
  "phone": "+1234567890",
  "truckNumber": "TRK-001",
  "licenseNumber": "DL123456",
  "licenseExpiry": "2026-12-31",
  "status": "active",
  "createdAt": "2025-10-15T14:30:00Z",
  "updatedAt": "2025-10-15T14:30:00Z"
}
```

These fields can be displayed in the Profile section of the app.
