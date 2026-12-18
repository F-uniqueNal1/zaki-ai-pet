# Zaki release rules (R8 full mode on AGP 8+).
# Keep line numbers for crash deobfuscation, hide original source file names.
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# kotlinx.serialization: keep generated serializers for app models.
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.**

# Hilt / Dagger generated components are referenced via generated code only.
-keep class dagger.hilt.** { *; }
