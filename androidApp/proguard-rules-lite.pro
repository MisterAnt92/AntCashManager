# ==============================================================================
# ProGuard Rules for LITE Variant (No Google Drive Backup)
# ==============================================================================
# These rules apply ONLY to the 'lite' build variant.
# The lite flavor has no Drive sources (DriveBackupModule binds UnavailableDriveBackupGateway)
# and does not declare the Drive dependencies, so these are only -dontwarn guards.

# ── LITE Variant: No Google Drive API ──
# R8 removes unreferenced Drive classes during shrinking; these rules only silence
# warnings from transitive references:

# Silence warnings for Drive API classes (not referenced in lite variant)
-dontwarn com.google.api.services.drive.**
-dontwarn com.google.api.client.**
-dontwarn com.google.oauth.client.**

# Remove unused HTTP client classes
-dontwarn com.google.http.client.**
-dontwarn org.apache.http.**

# Remove Jackson dependencies (pulled by google-http-client)
-dontwarn com.fasterxml.jackson.**

# Remove Guava (pulled by google-api-client)
-dontwarn com.google.common.**

# ── Keep only essential classes ──
# Keep everything from main proguard-rules.pro
# These rules will be merged with base rules
