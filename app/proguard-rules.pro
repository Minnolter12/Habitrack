# Room Keep Rules
-keep class * extends androidx.room.RoomDatabase
-dontwarn androidx.room.paging.**

# Kotlinx Serialization
-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod
-keepclassmembers class * {
    *** Companion;
}
-keepclasseswithmembers class * {
    kotlinx.serialization.KSerializer serializer();
}

# Glance AppWidget Keep Rules
-keep class * extends androidx.glance.appwidget.GlanceAppWidgetReceiver { public <init>(); }
-keep class * extends androidx.glance.appwidget.GlanceAppWidget { public <init>(); }
-keep class * implements androidx.glance.appwidget.action.ActionCallback { public <init>(); }
