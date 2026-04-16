# ============================================================
# MerviTchop — ProGuard Rules
# ============================================================

# Règles générales Android
-keepattributes *Annotation*
-keepattributes SourceFile,LineNumberTable
-keep public class * extends java.lang.Exception

# ============================================================
# Firebase
# ============================================================
-keep class com.google.firebase.** { *; }
-keep class com.google.android.gms.** { *; }
-dontwarn com.google.firebase.**
-dontwarn com.google.android.gms.**

# Firestore — Conserver les modèles POJO pour la désérialisation
-keep class com.mervitchop.app.models.** { *; }
-keepclassmembers class com.mervitchop.app.models.** {
    public <init>();
    public <fields>;
    public <methods>;
}

# ============================================================
# Glide
# ============================================================
-keep public class * implements com.bumptech.glide.module.GlideModule
-keep class * extends com.bumptech.glide.module.AppGlideModule {
    <init>(...);
}
-keep public enum com.bumptech.glide.load.ImageHeaderParser$** {
    **[] $VALUES;
    public *;
}
-keep class com.bumptech.glide.load.data.ParcelFileDescriptorRewinder$InternalRewinder {
    *** rewind();
}

# ============================================================
# Lottie
# ============================================================
-keep class com.airbnb.lottie.** { *; }
-dontwarn com.airbnb.lottie.**

# ============================================================
# CircleImageView
# ============================================================
-keep class de.hdodenhof.circleimageview.** { *; }

# ============================================================
# Material Components
# ============================================================
-keep class com.google.android.material.** { *; }
-dontwarn com.google.android.material.**

# ============================================================
# AndroidX
# ============================================================
-keep class androidx.lifecycle.** { *; }
-keep class androidx.navigation.** { *; }
-dontwarn androidx.**

# ============================================================
# ViewBinding
# ============================================================
-keep class **.databinding.** { *; }
-keep class **.BR { *; }

# ============================================================
# Suppression des logs en release
# ============================================================
-assumenosideeffects class android.util.Log {
    public static boolean isLoggable(java.lang.String, int);
    public static int v(...);
    public static int d(...);
    public static int i(...);
}

# ============================================================
# Optimisations
# ============================================================
-optimizationpasses 5
-dontusemixedcaseclassnames
-dontskipnonpubliclibraryclasses
-dontpreverify
-verbose
-optimizations !code/simplification/arithmetic,!field/*,!class/merging/*