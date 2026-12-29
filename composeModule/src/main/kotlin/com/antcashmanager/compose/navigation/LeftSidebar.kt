package com.antcashmanager.compose.navigation

import android.content.res.Configuration
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.Image
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.ui.res.painterResource
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.antcashmanager.compose.R
import com.antcashmanager.compose.display.ProfileAvatar
import com.antcashmanager.compose.foundation.AppText
import com.antcashmanager.compose.theme.AntCashManagerTheme

/**
 * Voce di navigazione della sidebar, già risolta dal chiamante (label, icona, route e callback).
 *
 * @param showDividerBefore Se true, disegna un separatore sopra questa voce (es. per isolare
 * voci "extra" come quella delle funzionalità dell'app)
 */
data class NavItemUi(
    val route: String,
    val label: String,
    val icon: ImageVector,
    val onClick: () -> Unit,
    val showDividerBefore: Boolean = false,
)

/**
 * Sidebar di navigazione laterale sinistra con profilo utente in header.
 *
 * Mostra:
 * - Card profilo attivo (avatar circolare + nome) cliccabile → ProfilesScreen
 * - Voci di navigazione con hover effects e animazioni
 * - Indicatore animato della schermata attiva
 * - Version badge stylizzato
 *
 * @param photoBitmap Foto profilo già caricata dal chiamante, o null
 * @param avatarEmoji Emoji dell'avatar del profilo attivo (vuota se nessuna)
 * @param colorArgb Colore ARGB del profilo attivo
 * @param hasActiveProfile Se true, mostra [ProfileAvatar]; altrimenti un'icona placeholder
 * @param profileName Nome del profilo da mostrare, già risolto dal chiamante (con eventuale fallback)
 * @param appVersionLabel Etichetta versione da mostrare nel footer (es. "v1.2.3")
 * @param onFooterTap Invocato a ogni tap sul footer; il chiamante decide se e quando sbloccare
 * la sezione segreta (es. contando i tap con un proprio [com.antcashmanager.android.ui.secret.SecretTapCounter])
 */
@Composable
fun LeftSidebar(
    selectedRoute: String?,
    navItems: List<NavItemUi>,
    photoBitmap: ImageBitmap?,
    avatarEmoji: String,
    colorArgb: Long,
    hasActiveProfile: Boolean,
    profileName: String,
    appVersionLabel: String,
    onProfileClick: () -> Unit = {},
    modifier: Modifier = Modifier,
    onFooterTap: () -> Unit = {},
) {
    Surface(
        modifier = modifier
            .width(280.dp)
            .fillMaxHeight()
            .clickable(
                enabled = true,
                indication = null,
                interactionSource = remember { MutableInteractionSource() },
                onClick = {
                    // Block click propagation to parent (dimming overlay)
                },
            ),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 6.dp,
        shadowElevation = 8.dp,
        shape = RoundedCornerShape(topEnd = 24.dp, bottomEnd = 24.dp),
    ) {
        Column(modifier = Modifier.fillMaxHeight()) {
            // ── Profile Hero Header (edge-to-edge) ──
            ProfileSidebarHeader(
                photoBitmap = photoBitmap,
                avatarEmoji = avatarEmoji,
                colorArgb = colorArgb,
                hasActiveProfile = hasActiveProfile,
                profileName = profileName,
                onProfileClick = onProfileClick,
            )

            // ── Navigation Items — scrollabile su schermi piccoli ──
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(vertical = 8.dp),
            ) {
                items(navItems) { item ->
                    if (item.showDividerBefore) {
                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                        )
                    }
                    SidebarMenuItem(
                        icon = item.icon,
                        label = item.label,
                        isSelected = selectedRoute == item.route,
                        onClick = item.onClick,
                    )
                }
            }

            // ── Footer — sempre ancorato in fondo ──
            SidebarFooter(appVersionLabel = appVersionLabel, onFooterTap = onFooterTap)
        }
    }
}

/**
 * Header della sidebar: banner colorato con avatar che sfora il bordo inferiore.
 */
@Composable
private fun ProfileSidebarHeader(
    photoBitmap: ImageBitmap?,
    avatarEmoji: String,
    colorArgb: Long,
    hasActiveProfile: Boolean,
    profileName: String,
    onProfileClick: () -> Unit,
) {
    val bannerColor = MaterialTheme.colorScheme.primary
    // Costanti banner: cambia bannerHeight per ridimensionare tutto il banner
    val ringSize = 99.dp
    val ringOverflow = 33.dp
    val bannerHeight = 230.dp
    // contentAreaHeight: area visibile del banner sopra il bordo superiore dell'avatar ring
    val contentAreaHeight = bannerHeight - ringSize

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onProfileClick,
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // ── Banner + avatar in overflow ──
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(bannerHeight),
        ) {
            // Sfondo colorato (tema app)
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(bannerColor),
            )
            // Formichina + nome app centrati nella contentAreaHeight (area sopra avatar)
            // Centratura verticale garantita: Box(height=contentAreaHeight) con contentAlignment=Center
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 24.dp)
                    .height(contentAreaHeight)
                    .align(Alignment.TopCenter),
                contentAlignment = Alignment.Center,
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Image(
                        painter = painterResource(R.drawable.ic_ant_mascot),
                        contentDescription = null,
                        modifier = Modifier.size(38.dp),
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                        AppText(
                            text = stringResource(R.string.app_name),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimary,
                        )
                        AppText(
                            text = stringResource(R.string.app_description),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f),
                        )
                    }
                }
            }
            // Avatar centrato, sfora di ringOverflow verso il basso
            Box(
                modifier = Modifier
                    .size(ringSize)
                    .align(Alignment.BottomCenter)
                    .offset(y = ringOverflow)
                    .background(MaterialTheme.colorScheme.surface, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                if (hasActiveProfile) {
                    ProfileAvatar(
                        photoBitmap = photoBitmap,
                        avatarEmoji = avatarEmoji,
                        colorArgb = colorArgb,
                        isActive = true,
                        size = 90.dp,
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .size(60.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceVariant),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Person,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(28.dp),
                        )
                    }
                }
            }
        }

        // ── Testo profilo (sotto l'avatar) ──
        Spacer(modifier = Modifier.height(40.dp)) // 33dp overflow + 7dp gap
        AppText(
            text = stringResource(R.string.profiles_section_title),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(2.dp))
        AppText(
            text = profileName,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
        )
        Spacer(modifier = Modifier.height(14.dp))
        HorizontalDivider(
            modifier = Modifier.padding(horizontal = 16.dp),
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
        )
        Spacer(modifier = Modifier.height(8.dp))
    }
}

/**
 * Voce di menu della sidebar con trattino verticale sinistro e formichina come indicatori di selezione.
 */
@Composable
private fun SidebarMenuItem(
    icon: ImageVector,
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    val barColor = animateColorAsState(
        targetValue = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
        animationSpec = tween(durationMillis = 150),
        label = "menuItemBarColor",
    )
    val contentColor = animateColorAsState(
        targetValue = if (isSelected) MaterialTheme.colorScheme.primary
        else MaterialTheme.colorScheme.onSurface,
        animationSpec = tween(durationMillis = 150),
        label = "menuItemContentColor",
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
            .clickable(
                enabled = true,
                onClick = onClick,
                interactionSource = remember { MutableInteractionSource() },
            )
            .padding(end = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // Trattino verticale sinistro
        Box(
            modifier = Modifier
                .width(4.dp)
                .height(24.dp)
                .background(
                    color = barColor.value,
                    shape = RoundedCornerShape(topEnd = 4.dp, bottomEnd = 4.dp),
                ),
        )
        Spacer(modifier = Modifier.width(14.dp))
        Icon(
            imageVector = icon,
            contentDescription = label,
            modifier = Modifier.size(22.dp),
            tint = contentColor.value,
        )
        Spacer(modifier = Modifier.width(14.dp))
        AppText(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
            color = contentColor.value,
        )
        Spacer(modifier = Modifier.weight(1f))
        if (isSelected) {
            Icon(
                painter = painterResource(R.drawable.ic_ant_mascot),
                contentDescription = null,
                modifier = Modifier.size(20.dp),
                tint = contentColor.value,
            )
        }
    }
}

/**
 * Footer della sidebar: versione centrata. Ogni tap invoca [onFooterTap]; il conteggio dei tap
 * per sbloccare la sezione segreta è responsabilità del chiamante.
 */
@Composable
private fun SidebarFooter(
    appVersionLabel: String,
    onFooterTap: () -> Unit,
) {
    Box(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp)
                .clickable(
                    indication = null,
                    interactionSource = remember { MutableInteractionSource() },
                    onClick = onFooterTap,
                ),
        contentAlignment = Alignment.Center,
    ) {
        AppText(
            text = appVersionLabel,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
            fontWeight = FontWeight.Medium,
        )
    }
}

private val previewNavItems = listOf(
    NavItemUi(route = "home", label = "Home", icon = Icons.Filled.Person, onClick = {}),
    NavItemUi(route = "charts", label = "Charts", icon = Icons.Filled.Person, onClick = {}),
    NavItemUi(route = "transactions", label = "Transactions", icon = Icons.Filled.Person, onClick = {}),
    NavItemUi(route = "categories", label = "Categories", icon = Icons.Filled.Person, onClick = {}),
    NavItemUi(route = "settings", label = "Settings", icon = Icons.Filled.Person, onClick = {}),
)

@Preview(showBackground = true, name = "LeftSidebar - Light")
@Composable
private fun LeftSidebarLightPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        LeftSidebar(
            selectedRoute = "home",
            navItems = previewNavItems,
            photoBitmap = null,
            avatarEmoji = "👤",
            colorArgb = 0xFF6650A4L,
            hasActiveProfile = true,
            profileName = "Mario Rossi",
            appVersionLabel = "v1.0.0",
        )
    }
}

@Preview(showBackground = true, name = "LeftSidebar - Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun LeftSidebarDarkPreview() {
    AntCashManagerTheme(darkTheme = true, dynamicColor = false) {
        LeftSidebar(
            selectedRoute = "home",
            navItems = previewNavItems,
            photoBitmap = null,
            avatarEmoji = "👤",
            colorArgb = 0xFF6650A4L,
            hasActiveProfile = true,
            profileName = "Mario Rossi",
            appVersionLabel = "v1.0.0",
        )
    }
}

@Preview(showBackground = true, name = "LeftSidebar - 2x", fontScale = 2.0f)
@Composable
private fun LeftSidebarLargeTextPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        LeftSidebar(
            selectedRoute = "home",
            navItems = previewNavItems,
            photoBitmap = null,
            avatarEmoji = "👤",
            colorArgb = 0xFF6650A4L,
            hasActiveProfile = true,
            profileName = "Mario Rossi",
            appVersionLabel = "v1.0.0",
        )
    }
}
