-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod

# Kotlinx Serialization
-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class * {
    @kotlinx.serialization.Serializable <fields>;
}
-keep,includedescriptorclasses class com.northfield.evload.**$$serializer { *; }
-keepclassmembers class com.northfield.evload.** {
    *** Companion;
}

# Room entities & Database constructors
-keep class * extends androidx.room.RoomDatabase {
    <init>(...);
}
-keep class * extends androidx.room.RoomOpenHelper { *; }
-keep @androidx.room.Entity class * { *; }
-keep @androidx.room.Dao interface * { *; }

# Play Billing v8
-keep class com.android.billingclient.api.** { *; }

# Firebase AI Logic & Firestore models
-keepclassmembers class com.northfield.evload.data.sync.** { *; }
-keepclassmembers class com.northfield.evload.data.ai.** { *; }

# AndroidViewModel reflection constructors
-keepclassmembers class * extends androidx.lifecycle.AndroidViewModel {
    <init>(android.app.Application);
    <init>(android.app.Application, ...);
}

# Jetpack Glance
-keep class androidx.glance.** { *; }
-keep class com.northfield.evload.widget.** { *; }
