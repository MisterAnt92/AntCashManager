package com.antcashmanager.android.ui.components.text

import android.content.res.Configuration
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.isSpecified
import androidx.compose.ui.unit.sp
import com.antcashmanager.android.R
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import kotlin.random.Random
import androidx.compose.runtime.setValue
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.text.TextLayoutResult
import com.antcashmanager.android.ui.components.festive.drawSantaHat
import com.antcashmanager.android.ui.festive.festiveHatLetterIndex

/**
 * AppText - composable testuale riutilizzabile con valori di default coerenti al tema.
 *
 * Usa AppStyles.text per scegliere lo stile appropriato al contesto:
 * - Titoli di sezione screen   → AppStyles.text.sectionTitle
 * - Titoli di screen           → AppStyles.text.screenTitle
 * - Titoli di card             → AppStyles.text.cardTitle
 * - Sotto-titoli di card       → AppStyles.text.cardSubtitle
 * - Corpo testo                → AppStyles.text.body (default)
 * - Corpo secondario           → AppStyles.text.bodySecondary
 * - Label / etichette          → AppStyles.text.label
 * - Label piccole / note       → AppStyles.text.labelSmall
 * - Testo pulsante             → AppStyles.text.button
 * - Messaggi di errore         → AppStyles.text.error
 *
 * Parametri principali:
 * - text: il testo da visualizzare
 * - style: TextStyle di base (default MaterialTheme.typography.bodyMedium)
 * - color: colore del testo (default prende il LocalContentColor se non specificato)
 * - fontWeight: opzionale per sovrascrivere il peso
 * - textAlign: opzionale per l'allineamento
 * - maxLines, overflow, modifier
 * - icon: icona opzionale da mostrare accanto al testo
 * - iconPosition: posizione dell'icona (Left o Right, default Left)
 * - iconSize: dimensione opzionale dell'icona (default 24.dp)
 * - iconPadding: padding opzionale tra icona e testo (default 8.dp)
 * - onClick: callback opzionale per rendere il testo cliccabile
 * - allCaps: se true, trasforma il testo in maiuscolo
 */
enum class IconPosition {
    Left,
    Right,
}

@Composable
fun AppText(
    text: String,
    modifier: Modifier = Modifier,
    style: TextStyle = MaterialTheme.typography.bodyMedium,
    color: Color? = null,
    fontWeight: FontWeight? = null,
    textAlign: TextAlign? = null,
    maxLines: Int = Int.MAX_VALUE,
    overflow: TextOverflow = TextOverflow.Clip,
    icon: Painter? = null,
    iconPosition: IconPosition = IconPosition.Left,
    iconSize: Dp? = null,
    iconPadding: Dp? = null,
    onClick: (() -> Unit)? = null,
    allCaps: Boolean = false,
    // Demo only (secret animations section): draws the Santa hat on the first letter regardless of date/probability.
    forceFestiveHat: Boolean = false,
) {
    val finalText = if (allCaps) text.uppercase() else text
    val finalStyle = if (fontWeight != null) style.copy(fontWeight = fontWeight) else style
    val finalColor = color ?: LocalContentColor.current
    val defaultIconSize = 24.dp
    val defaultIconPadding = 8.dp

    // Festive trick (December only): a Santa hat on one letter of a sparse subset of labels.
    // Decided once per text value; null means no hat.
    // Seeded from the text, so a label keeps the same hat when a lazy list recycles it while scrolling.
    // Titles are the preferred spot: the Material title/headline styles are 18 sp or larger, body text is not.
    val isTitle = style.fontSize.isSpecified && style.fontSize >= 18.sp
    val festiveLetterIndex =
        remember(finalText, isTitle, forceFestiveHat) {
            if (forceFestiveHat) {
                0
            } else {
                festiveHatLetterIndex(finalText, isTitle = isTitle, random = Random(finalText.hashCode()))
            }
        }
    var textLayout by remember { mutableStateOf<TextLayoutResult?>(null) }

    if (icon != null) {
        Row(
            modifier = modifier.then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (iconPosition == IconPosition.Left) {
                Icon(
                    painter = icon,
                    contentDescription = null,
                    tint = finalColor,
                    modifier =
                        Modifier
                            .size(iconSize ?: defaultIconSize),
                )
                Spacer(modifier = Modifier.width(iconPadding ?: defaultIconPadding))
                Text(
                    text = finalText,
                    style = finalStyle,
                    color = finalColor,
                    textAlign = textAlign,
                    maxLines = maxLines,
                    overflow = overflow,
                )
            } else {
                Text(
                    text = finalText,
                    style = finalStyle,
                    color = finalColor,
                    textAlign = textAlign,
                    maxLines = maxLines,
                    overflow = overflow,
                )
                Spacer(modifier = Modifier.width(iconPadding ?: 0.dp))
                Icon(
                    painter = icon,
                    contentDescription = null,
                    tint = finalColor,
                    modifier = Modifier.size(iconSize ?: defaultIconSize),
                )
            }
        }
    } else {
        val hatLetter = festiveLetterIndex
        Text(
            text = finalText,
            modifier =
                modifier
                    .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
                    .then(
                        if (hatLetter != null) {
                            Modifier.drawWithContent {
                                drawContent()
                                // Guard: a stale layout (text changed) may be shorter than the hat index.
                                textLayout?.takeIf { hatLetter < it.layoutInput.text.length }?.let { layout ->
                                    val box = layout.getBoundingBox(hatLetter)
                                    drawSantaHat(letterTopLeft = box.topLeft, letterWidth = box.width)
                                }
                            }
                        } else {
                            Modifier
                        },
                    ),
            style = finalStyle,
            color = finalColor,
            textAlign = textAlign,
            maxLines = maxLines,
            overflow = overflow,
            // Only observe layout when a hat is drawn, so ordinary labels pay nothing.
            onTextLayout = if (hatLetter != null) { layout -> textLayout = layout } else null,
        )
    }
}

@Composable
fun AppText(
    text: AnnotatedString,
    modifier: Modifier = Modifier,
    style: TextStyle = MaterialTheme.typography.bodyMedium,
    color: Color? = null,
    fontWeight: FontWeight? = null,
    textAlign: TextAlign? = null,
    maxLines: Int = Int.MAX_VALUE,
    overflow: TextOverflow = TextOverflow.Clip,
    onClick: (() -> Unit)? = null,
) {
    val finalStyle = if (fontWeight != null) style.copy(fontWeight = fontWeight) else style
    val finalColor = color ?: LocalContentColor.current

    Text(
        text = text,
        modifier = modifier.then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        style = finalStyle,
        color = finalColor,
        textAlign = textAlign,
        maxLines = maxLines,
        overflow = overflow,
    )
}

@Preview(name = "AppText - Light", showBackground = true)
@Composable
private fun AppTextPreviewLight() {
    AppText(
        text = stringResource(R.string.preview_app_text_title),
        modifier = Modifier.fillMaxWidth(),
        style = MaterialTheme.typography.titleMedium,
        textAlign = TextAlign.Center,
    )
}

@Preview(name = "AppText - Dark", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun AppTextPreviewDark() {
    AppText(
        text = stringResource(R.string.preview_app_text_dark),
        modifier = Modifier.fillMaxWidth(),
        style = MaterialTheme.typography.titleMedium,
        textAlign = TextAlign.Center,
        color = MaterialTheme.colorScheme.onBackground,
    )
}

@Preview(name = "AppText Clickable", showBackground = true)
@Composable
private fun AppTextPreviewClickable() {
    AppText(
        text = stringResource(R.string.preview_app_text_clickable),
        modifier = Modifier.fillMaxWidth(),
        style = MaterialTheme.typography.bodyLarge,
        onClick = { /* Do something */ },
    )
}

@Preview(name = "AppText All Caps", showBackground = true)
@Composable
private fun AppTextPreviewAllCaps() {
    AppText(
        text = stringResource(R.string.preview_app_text_all_caps),
        modifier = Modifier.fillMaxWidth(),
        style = MaterialTheme.typography.bodyLarge,
        allCaps = true,
    )
}

@Preview(name = "AppText - Accessibility", showBackground = true, fontScale = 1.5f)
@Composable
private fun AppTextPreviewAccessibility() {
    AppTextPreviewLight()
}
