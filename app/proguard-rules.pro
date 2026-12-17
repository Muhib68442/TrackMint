# Room generated implementations and annotated classes
-keep class * extends androidx.room.RoomDatabase { *; }
-keep @androidx.room.Entity class * { *; }
-keep @androidx.room.Dao interface * { *; }

# kotlinx.serialization backup models
-keepattributes *Annotation*, InnerClasses, Signature, EnclosingMethod, Exceptions
-dontnote kotlinx.serialization.**
-keepclassmembers class kotlinx.serialization.json.** { *** Companion; }
-keepclasseswithmembers class * {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class com.muhib68442.trackmint.**$$serializer { *; }
-keepclassmembers @kotlinx.serialization.Serializable class com.muhib68442.trackmint.** {
    *** Companion;
}

# Hilt / Dagger generated graph
-keep class dagger.hilt.** { *; }
-keep class javax.inject.** { *; }
-keep class * extends android.app.Application
