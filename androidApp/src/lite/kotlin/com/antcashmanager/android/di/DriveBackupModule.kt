package com.antcashmanager.android.di

import com.antcashmanager.android.drive.DriveBackupGateway
import com.antcashmanager.android.drive.UnavailableDriveBackupGateway
import org.koin.dsl.module

/** Flavor `lite`: il backup Google Drive non è incluso. */
val driveBackupModule =
    module {
        single<DriveBackupGateway> { UnavailableDriveBackupGateway() }
    }
