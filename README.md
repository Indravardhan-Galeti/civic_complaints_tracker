# Civic Complaint Tracker (Android, Kotlin + Compose)

Citizens can report civic issues (potholes, garbage, streetlights, etc.) with photo and location. Complaints are stored in Firebase (Firestore + Storage). Map is powered by Google Maps. Each complaint has a status: Pending, In Progress, Resolved.

## Features
- Report complaint with title, description, category, photo, and map location
- See list of complaints with status chips
- View details and update status (Pending/In Progress/Resolved)
- Google Map for selecting location

## Tech
- Jetpack Compose, Material 3, Navigation Compose
- Firebase Firestore (data) + Storage (photos)
- Google Maps Compose + Play Services Location
- Kotlin Coroutines

## Setup
1. Open this project in Android Studio (Giraffe or newer).
2. Firebase
   - Create a Firebase project at https://console.firebase.google.com
   - Add Android app with package `com.example.civiccomplainttracker`
   - Download `google-services.json` and place it at `app/google-services.json`
   - Enable Firestore and Storage in Firebase Console
3. Google Maps API
   - Create a Maps API key at https://console.cloud.google.com/apis/credentials
   - Enable Maps SDK for Android
   - Put the key in `AndroidManifest.xml` replacing `YOUR_GOOGLE_MAPS_API_KEY_HERE`
4. Run the app on a device (grant location permission).

## Notes
- First build will fail until you add `google-services.json` and a valid Maps API key.
- Storage rules: For testing you may set lenient rules; for production lock down by auth.
