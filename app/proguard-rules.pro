# Add project specific ProGuard rules here.
# You can control the set of applied configuration files using the
# proguardFiles setting in build.gradle.
#
# For more details, see
#   http://developer.android.com/guide/developing/tools/proguard.html

# If your project uses WebView with JS, uncomment the following
# and specify the fully qualified class name to the JavaScript interface
# class:
#-keepclassmembers class fqcn.of.javascript.interface.for.webview {
#   public *;
#}

# Preserve line numbers for crash stack traces while hiding source filenames
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile
-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod

# Keep Kotlin Metadata and Coroutines reflection metadata
-keep class kotlin.Metadata { *; }

# Keep Cloud Firestore model classes serialized/deserialized via reflection
-keepclassmembers class com.example.data.remote.** {
    public <init>(...);
    public <fields>;
    public <methods>;
}
-keep class com.example.data.remote.** { *; }

# Keep Room entities, DAOs, and database classes
-keep class com.example.data.local.entity.** { *; }
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class *
-dontwarn androidx.room.paging.**

# Keep Firebase & Google Credential Manager classes accessed reflectively
-keepclassmembers class * {
    @com.google.firebase.firestore.PropertyName <fields>;
    @com.google.firebase.firestore.PropertyName <methods>;
}
