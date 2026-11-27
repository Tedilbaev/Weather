# Keep Retrofit service method annotations and generic signatures for Gson conversion.
-keepattributes Signature,InnerClasses,EnclosingMethod,RuntimeVisibleAnnotations,RuntimeVisibleParameterAnnotations,AnnotationDefault
-keep interface com.example.weather.lab13.WeatherApiService { *; }

# Preserve OpenWeatherMap DTO fields used by Gson reflection.
-keep class com.example.weather.lab13.** { *; }

# MapKit accesses some SDK classes reflectively.
-keep class com.yandex.mapkit.** { *; }
-dontwarn com.yandex.mapkit.**
