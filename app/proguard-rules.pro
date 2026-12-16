# Life Quest: rules for the release build (R8 shrinks and renames code to make the app smaller and faster).
#
# The translations are found by class name and field name (StringsKt.ROWS_1 to ROWS_4 and the pack functions).
# Without these rules R8 would rename or remove them, and every language would silently turn into English.
-keep class com.dayx.lifequest.Strings** { *; }
-keepclassmembers class com.dayx.lifequest.** {
    *** pack*(...);
    static *** ROWS_*;
}