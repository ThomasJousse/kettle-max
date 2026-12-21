# Kettle Max ProGuard rules
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt
-keep,includedescriptorclasses class com.kettlemax.app.**$$serializer { *; }
-keepclassmembers class com.kettlemax.app.** {
    *** Companion;
}
