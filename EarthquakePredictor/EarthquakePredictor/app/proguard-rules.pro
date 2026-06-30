# Add project specific ProGuard rules here.
-keepattributes *Annotation*
-keep class com.earthquake.predictor.data.db.** { *; }
-dontwarn com.google.gson.**
