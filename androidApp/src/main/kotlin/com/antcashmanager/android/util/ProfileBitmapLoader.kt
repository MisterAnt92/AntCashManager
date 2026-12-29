package com.antcashmanager.android.util

import android.content.Context
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Decodifica le foto profilo fuori dal thread UI. I composable chiamano queste funzioni
 * da `produceState` e non eseguono I/O direttamente. Restituisce `null` se il file o l'URI
 * non sono leggibili, così il chiamante mostra il fallback (emoji o iniziale).
 */
suspend fun loadProfileBitmap(path: String): ImageBitmap? =
    withContext(Dispatchers.IO) {
        try {
            BitmapFactory.decodeFile(path)?.asImageBitmap()
        } catch (_: Exception) {
            null
        }
    }

/** Variante per una foto scelta dalla galleria tramite [uri]. */
suspend fun loadProfileBitmap(
    context: Context,
    uri: Uri,
): ImageBitmap? =
    withContext(Dispatchers.IO) {
        try {
            context.contentResolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it)?.asImageBitmap()
            }
        } catch (_: Exception) {
            null
        }
    }

/** Carica in modo reattivo la foto profilo da [path] (es. per [com.antcashmanager.compose.display.ProfileAvatar]). */
@Composable
fun rememberProfilePhotoBitmap(path: String?): ImageBitmap? {
    val bitmap by produceState<ImageBitmap?>(null, path) {
        value = path?.let { loadProfileBitmap(it) }
    }
    return bitmap
}
