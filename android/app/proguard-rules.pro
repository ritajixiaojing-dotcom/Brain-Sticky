# Preserve annotations, generic signatures, and line numbers for Play Console deobfuscation.
-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# Preserve kotlinx.serialization metadata, companions, and generated serializers.
-if @kotlinx.serialization.Serializable class **
-keepclassmembers class <1> {
    static <1>$Companion Companion;
}

-if @kotlinx.serialization.Serializable class ** {
    static **$* *;
}
-keepclassmembers class <2>$<3> {
    kotlinx.serialization.KSerializer serializer(...);
}

-keep,includedescriptorclasses class com.example.brainsticky.model.**$$serializer { *; }
-keepclassmembers class com.example.brainsticky.model.** {
    *** Companion;
}
-keepclasseswithmembers class com.example.brainsticky.model.** {
    kotlinx.serialization.KSerializer serializer(...);
}

# Preserve enum lookups used in persistence and UI filters.
-keepclassmembers enum com.example.brainsticky.model.** {
    public static **[] values();
    public static ** valueOf(java.lang.String);
    public static kotlin.enums.EnumEntries getEntries();
}

# Preserve AndroidManifest entry points (Activity, AlarmReceiver, AppWidgetProvider).
-keep class com.example.brainsticky.MainActivity { *; }
-keep class com.example.brainsticky.notifications.TodoAlarmReceiver { *; }
-keep class com.example.brainsticky.widget.BrainStickyWidgetProvider { *; }
