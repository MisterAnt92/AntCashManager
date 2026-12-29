package com.antcashmanager.compose.surfaces

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Fastfood
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.antcashmanager.compose.foundation.SpacingSize
import com.antcashmanager.compose.foundation.VerticalSpacer
import com.antcashmanager.compose.foundation.AppText
import com.antcashmanager.compose.theme.AntCashManagerTheme

/**
 * Categoria selezionabile per il wizard di aggiunta transazione.
 * Mostra icona grande, nome categoria (2 righe max), e check se selezionata.
 *
 * @param name Nome della categoria da mostrare
 * @param icon Icona della categoria, già risolta dal chiamante (es. da categoryIconMap);
 * se null viene mostrata l'iniziale di [name]
 * @param colorValue Colore ARGB di sfondo dell'icona (es. [com.antcashmanager.domain.model.Category.color])
 * @param isSelected Se la categoria è selezionata
 * @param onClick Callback al click
 * @param modifier Modifier personalizzato
 */
@Composable
fun AppCategoryCard(
    name: String,
    icon: ImageVector?,
    colorValue: Long,
    isSelected: Boolean,
    onClick: () -> Unit,
    subtitle: String? = null,
    modifier: Modifier = Modifier,
) {
    val backgroundColor =
        if (isSelected) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            MaterialTheme.colorScheme.surface
        }

    val borderColor =
        if (isSelected) {
            MaterialTheme.colorScheme.primary
        } else {
            MaterialTheme.colorScheme.outlineVariant
        }

    Column(
        modifier =
            modifier
                .clip(RoundedCornerShape(16.dp))
                .background(backgroundColor)
                .border(
                    width = if (isSelected) 2.dp else 1.dp,
                    color = borderColor,
                    shape = RoundedCornerShape(16.dp),
                )
                .clickable(onClick = onClick)
                .padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        // Icona della categoria
        Box(
            modifier =
                Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(Color(colorValue))
                    .padding(8.dp),
            contentAlignment = Alignment.Center,
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(24.dp),
                )
            } else {
                AppText(
                    text = name.take(1).uppercase(),
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                )
            }
        }

        VerticalSpacer(SpacingSize.XS)

        // Nome della categoria
        AppText(
            text = name,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 4.dp),
            maxLines = 1,
        )

        if (!subtitle.isNullOrBlank()) {
            VerticalSpacer(SpacingSize.XXXS)
            AppText(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
            )
        }

        // Indicatore di selezione
        if (isSelected) {
            VerticalSpacer(SpacingSize.XXXS)
            Icon(
                imageVector = Icons.Default.Check,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(16.dp),
            )
        }
    }
}

@Preview(showBackground = true, name = "AppCategoryCard - Non-Selected")
@Composable
private fun AppCategoryCardPreviewNonSelected() {
    AntCashManagerTheme {
        AppCategoryCard(
            name = "Food",
            icon = Icons.Filled.Fastfood,
            colorValue = 0xFFFF6B6B,
            isSelected = false,
            onClick = {},
        )
    }
}

@Preview(showBackground = true, name = "AppCategoryCard - Selected")
@Composable
private fun AppCategoryCardPreviewSelected() {
    AntCashManagerTheme {
        AppCategoryCard(
            name = "Salary",
            icon = null,
            colorValue = 0xFF51CF66,
            isSelected = true,
            onClick = {},
        )
    }
}

@Preview(
    showBackground = true,
    name = "AppCategoryCard - Dark",
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun AppCategoryCardPreviewDark() {
    AntCashManagerTheme(darkTheme = true, dynamicColor = false) {
        AppCategoryCard(
            name = "Transport",
            icon = null,
            colorValue = 0xFF4DABF7,
            isSelected = false,
            onClick = {},
        )
    }
}

@Preview(name = "AppCategoryCard - Accessibility", showBackground = true, fontScale = 1.5f)
@Composable
private fun AppCategoryCardPreviewAccessibility() {
    AppCategoryCardPreviewNonSelected()
}
