# Keep Room entities, database, and DAOs
-keep class * extends androidx.room.RoomDatabase
-keep class com.maya.callguardian.data.database.** { *; }
-dontwarn androidx.room.paging.**

# Keep domain models & enums used in Room/DataStore persistence and state store
-keep class com.maya.callguardian.domain.models.** { *; }

# Keep Android manifest entry points
-keep class com.maya.callguardian.MayaApplication { *; }
-keep class com.maya.callguardian.MainActivity { *; }
-keep class com.maya.callguardian.call.integration.CallStateReceiver { *; }
-keep class com.maya.callguardian.call.service.MayaCallGuardianService { *; }

# Keep Kotlin metadata / coroutines compatibility
-dontwarn kotlin.jvm.internal.**
-dontwarn org.slf4j.**
