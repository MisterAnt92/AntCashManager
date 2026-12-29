package com.antcashmanager.compose.display

import android.content.res.Configuration
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.antcashmanager.compose.foundation.AppText
import com.antcashmanager.compose.theme.AntCashManagerTheme

/**
 * @param photoBitmap Foto profilo già caricata dal chiamante (es. con `rememberProfilePhotoBitmap`);
 * se null viene mostrata l'emoji dell'avatar o, in assenza di quella, un'icona di default
 * @param avatarEmoji Emoji dell'avatar, mostrata se [photoBitmap] è null e non è vuota
 * @param colorArgb Colore ARGB di sfondo quando l'avatar non è attivo (0 = usa il colore di default del tema)
 */
@Composable
fun ProfileAvatar(
    photoBitmap: ImageBitmap?,
    avatarEmoji: String,
    colorArgb: Long,
    isActive: Boolean,
    size: Dp,
    modifier: Modifier = Modifier,
) {
    val bgColor = when {
        isActive -> MaterialTheme.colorScheme.primary
        colorArgb != 0xFF6650A4L -> Color(colorArgb)
        else -> MaterialTheme.colorScheme.surfaceVariant
    }
    val contentTint = if (isActive) {
        MaterialTheme.colorScheme.onPrimary
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }

    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(bgColor),
        contentAlignment = Alignment.Center,
    ) {
        if (photoBitmap != null) {
            Image(
                bitmap = photoBitmap!!,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        } else if (avatarEmoji.isNotEmpty()) {
            AppText(
                text = avatarEmoji,
                style = MaterialTheme.typography.titleLarge.copy(fontSize = (size.value * 0.50f).sp),
            )
        } else {
            Icon(
                imageVector = Icons.Filled.Person,
                contentDescription = null,
                tint = contentTint,
                modifier = Modifier.size(if (size >= 56.dp) 32.dp else 26.dp),
            )
        }
    }
}

@Composable
private fun ProfileAvatarPreviewContent() {
    Row(
        modifier = Modifier.padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ProfileAvatar(
            photoBitmap = null,
            avatarEmoji = "",
            colorArgb = 0xFF6650A4L,
            isActive = true,
            size = 40.dp,
        )
        ProfileAvatar(
            photoBitmap = null,
            avatarEmoji = "",
            colorArgb = 0xFF6650A4L,
            isActive = false,
            size = 40.dp,
        )
        ProfileAvatar(
            photoBitmap = null,
            avatarEmoji = "🦊",
            colorArgb = 0xFF6650A4L,
            isActive = true,
            size = 40.dp,
        )
        ProfileAvatar(
            photoBitmap = null,
            avatarEmoji = "💼",
            colorArgb = 0xFF6650A4L,
            isActive = false,
            size = 40.dp,
        )
        ProfileAvatar(
            photoBitmap = null,
            avatarEmoji = "",
            colorArgb = 0xFF4CAF50L,
            isActive = false,
            size = 56.dp,
        )
    }
}

@Preview(name = "ProfileAvatar - Light", showBackground = true)
@Composable
private fun ProfileAvatarPreviewLight() {
    AntCashManagerTheme(dynamicColor = false) {
        ProfileAvatarPreviewContent()
    }
}

@Preview(
    name = "ProfileAvatar - Dark",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun ProfileAvatarPreviewDark() {
    AntCashManagerTheme(darkTheme = true, dynamicColor = false) {
        ProfileAvatarPreviewContent()
    }
}

@Preview(name = "ProfileAvatar - Accessibility", showBackground = true, fontScale = 1.5f)
@Composable
private fun ProfileAvatarPreviewAccessibility() {
    AntCashManagerTheme(dynamicColor = false) {
        ProfileAvatarPreviewContent()
    }
}
