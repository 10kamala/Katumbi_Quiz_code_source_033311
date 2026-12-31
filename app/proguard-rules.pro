# kotlinx.serialization: keep generated serializers of the data model
-keepattributes *Annotation*, InnerClasses
-keepclassmembers class cd.ensemble.katumbiquiz.data.** {
    *** Companion;
}
-keepclasseswithmembers class cd.ensemble.katumbiquiz.data.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class cd.ensemble.katumbiquiz.data.**$$serializer { *; }
