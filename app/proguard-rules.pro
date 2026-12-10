-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt
-keep,includedescriptorclasses class com.wusper.downloader.model.**$$serializer { *; }
-keepclassmembers class com.wusper.downloader.model.** {
    *** Companion;
}
-keepclasseswithmembers class com.wusper.downloader.model.** {
    kotlinx.serialization.KSerializer serializer(...);
}
