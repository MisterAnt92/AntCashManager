package com.antcashmanager.android.di

import com.antcashmanager.android.data.storage.EncryptedGoogleDriveStorage
import com.antcashmanager.android.drive.DriveAuthManager
import com.antcashmanager.android.drive.DriveBackupGateway
import com.antcashmanager.android.drive.DriveUploadManager
import com.antcashmanager.domain.repository.SettingsRepository
import org.koin.android.ext.koin.androidApplication
import org.koin.dsl.module

/** Backup Google Drive: disponibile solo nel flavor `full`. */
val driveBackupModule =
    module {
        single { EncryptedGoogleDriveStorage(androidApplication()) }
        single { DriveAuthManager(androidApplication(), get()) }
        single<DriveBackupGateway> { DriveUploadManager(androidApplication(), get(), get<SettingsRepository>()) }
    }
