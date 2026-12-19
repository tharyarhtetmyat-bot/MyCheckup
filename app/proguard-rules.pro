# Keep Room entities/databases
-keep class * extends androidx.room.RoomDatabase
-dontwarn androidx.room.paging.**

# Keep annotations and signatures for reflection/serialization
-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod