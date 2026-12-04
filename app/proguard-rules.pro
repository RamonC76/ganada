# Modelos del plan de estudios deserializados con kotlinx.serialization.
-keepclassmembers class com.ganada.hangeul.data.** { *; }

# Credential Manager carga el proveedor de Play Services por reflexión.
-if class androidx.credentials.CredentialManager
-keep class androidx.credentials.playservices.** { *; }
