# Braspag Silent Order Post
-keepclasseswithmembers class br.com.braspag.silentorder.model.** { *; }
-keepclasseswithmembers interface br.com.braspag.silentorder.model.** { *; }

# Public API
-keep class br.com.braspag.silentorder.SilentOrderPost { *; }

# Enums
-keepclassmembers enum br.com.braspag.silentorder.enums.** {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}
