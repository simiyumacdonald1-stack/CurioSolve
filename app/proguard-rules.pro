# Keep Firebase / Firestore data model classes
-keepattributes *Annotation*
-keepclassmembers class com.curiosolve.app.model.** { *; }
-keepclassmembers class * {
    @com.google.firebase.firestore.PropertyName <fields>;
    @com.google.firebase.firestore.PropertyName <methods>;
}
