# Firestore maps documents onto data classes via reflection; keep DTO field names.
-keepclassmembers class com.ondrnovy.sporttracker.data.remote.dto.** {
    <fields>;
    <init>(...);
}
