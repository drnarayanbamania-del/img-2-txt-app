# Model classes are named by the JSON payloads, so their field names must survive.
-keep class com.handwritingtotext.aitricker.core.network.model.** { *; }

-keepattributes Signature
-keepattributes *Annotation*

# Retrofit
-keep,allowobfuscation,allowshrinking interface retrofit2.Call
-keep,allowobfuscation,allowshrinking class retrofit2.Response
-keep,allowobfuscation,allowshrinking class kotlin.coroutines.Continuation
