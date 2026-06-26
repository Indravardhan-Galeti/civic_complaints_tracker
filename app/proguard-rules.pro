# Keep Firebase models using reflection
-keepclassmembers class ** {
    @com.google.firebase.firestore.PropertyName <fields>;
}
