package com.antcashmanager.android.ui.screen.settings.model

data class LibraryInfo(
    val name: String,
    val url: String,
)

val thirdPartyLibraries =
    listOf(
        LibraryInfo("Jetpack Compose", "https://developer.android.com/jetpack/compose"),
        LibraryInfo("Room Database", "https://developer.android.com/training/data-storage/room"),
        LibraryInfo("Navigation Compose", "https://developer.android.com/jetpack/compose/navigation"),
        LibraryInfo(
            "DataStore Preferences",
            "https://developer.android.com/topic/libraries/architecture/datastore",
        ),
        LibraryInfo("Material Icons Extended", "https://fonts.google.com/icons"),
        LibraryInfo("Kotlinx Coroutines", "https://github.com/Kotlin/kotlinx.coroutines"),
        LibraryInfo("Kermit Logger", "https://github.com/touchlab/Kermit"),
        LibraryInfo("Koin", "https://insert-koin.io/"),
        LibraryInfo("Kotlinx Serialization", "https://github.com/Kotlin/kotlinx.serialization"),
        LibraryInfo("Kotlinx DateTime", "https://github.com/Kotlin/kotlinx-datetime"),
        LibraryInfo("AndroidX WorkManager", "https://developer.android.com/topic/libraries/architecture/workmanager"),
        LibraryInfo("AndroidX Glance", "https://developer.android.com/jetpack/androidx/releases/glance"),
        LibraryInfo("AndroidX Window", "https://developer.android.com/jetpack/androidx/releases/window"),
        LibraryInfo(
            "AndroidX Google Fonts",
            "https://developer.android.com/develop/ui/compose/text/fonts#downloadable-fonts",
        ),
        LibraryInfo("Firebase Analytics", "https://firebase.google.com/docs/analytics"),
        LibraryInfo("Firebase Crashlytics", "https://firebase.google.com/docs/crashlytics"),
        LibraryInfo("ML Kit Text Recognition", "https://developers.google.com/ml-kit/vision/text-recognition"),
        LibraryInfo("Google Play Services Auth", "https://developers.google.com/identity"),
        LibraryInfo("Google API Client (Drive)", "https://developers.google.com/drive/api"),
    )
