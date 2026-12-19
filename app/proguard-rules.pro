# Zaki release rules (R8 full mode on AGP 8+).
# Keep line numbers for crash deobfuscation and hide original source file names.
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# Preserve reflection and serialization metadata.
-keepattributes RuntimeVisibleAnnotations,RuntimeVisibleParameterAnnotations,RuntimeVisibleTypeAnnotations,AnnotationDefault,Signature,InnerClasses,EnclosingMethod

# --- Android entry points declared in AndroidManifest.xml ---
-keep class app.zaki.pet.ZakiApplication { *; }
-keep class app.zaki.pet.MainActivity { *; }

# --- Hilt / Dagger ---
-keep class dagger.hilt.** { *; }
-keep class javax.inject.** { *; }
-keep @interface dagger.hilt.android.HiltAndroidApp
-keep @interface dagger.hilt.android.AndroidEntryPoint
-keep @interface dagger.hilt.android.lifecycle.HiltViewModel
-keep @interface dagger.hilt.EntryPoint
-keep @interface dagger.hilt.android.EarlyEntryPoint
-keep @dagger.hilt.android.HiltAndroidApp class * { *; }
-keep @dagger.hilt.android.AndroidEntryPoint class * { *; }
-keep @dagger.hilt.android.lifecycle.HiltViewModel class * { *; }
-keep @dagger.hilt.EntryPoint class * { *; }
-keep @dagger.hilt.android.EarlyEntryPoint class * { *; }
-keep class **.Hilt_* { *; }
-keep class **.Dagger*_HiltComponents* { *; }
-keep class **_HiltComponents** { *; }
-keepclassmembers class * {
    @javax.inject.Inject <init>(...);
    @javax.inject.Inject <fields>;
    @javax.inject.Inject <methods>;
}
-keepclassmembers class * extends androidx.lifecycle.ViewModel {
    <init>(...);
}

# --- Room databases, DAOs, entities, and generated implementations ---
-keep class * extends androidx.room.RoomDatabase { *; }
-keep @androidx.room.Database class * { *; }
-keep @androidx.room.Entity class * { *; }
-keep @androidx.room.Dao class * { *; }
-keep class app.zaki.pet.feature.game.data.**_Impl { *; }
-keep class app.zaki.pet.feature.chat.data.**_Impl { *; }
-keepclassmembers class * extends androidx.room.RoomDatabase {
    <init>(...);
}

# --- kotlinx.serialization (Moshi and Gson are not dependencies of Zaki) ---
-keep @kotlinx.serialization.Serializable class * { *; }
-keep class app.zaki.pet.**$$serializer { *; }
-keepclassmembers @kotlinx.serialization.Serializable class ** {
    static ** Companion;
    static ** INSTANCE;
    kotlinx.serialization.KSerializer serializer(...);
}
-keepclassmembers class **$$serializer {
    private ** descriptor;
}
-dontnote kotlinx.serialization.**

# --- Jetpack Compose runtime and composable functions ---
-keep class androidx.compose.runtime.** { *; }
-keepclassmembers class * {
    @androidx.compose.runtime.Composable <methods>;
}

# --- DataStore (Preferences) ---
-keep class androidx.datastore.core.** { *; }
-keep class androidx.datastore.preferences.core.** { *; }
-keepclassmembers class * extends androidx.datastore.preferences.protobuf.GeneratedMessageLite {
    <fields>;
}
