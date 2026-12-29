package com.antcashmanager.android.ui.screen.functionalityList

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Label
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.automirrored.filled.CompareArrows
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.FormatSize
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.SaveAlt
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.ui.graphics.vector.ImageVector
import com.antcashmanager.android.R

/** Una singola funzionalità mostrata dentro una categoria: icona, titolo e descrizione sintetica. */
internal data class FunctionalityItemSpec(
    @StringRes val titleResId: Int,
    @StringRes val descriptionResId: Int,
    val icon: ImageVector,
)

/** Una categoria di funzionalità, espandibile, con la propria lista di [FunctionalityItemSpec]. */
internal data class FunctionalityCategorySpec(
    val id: String,
    @StringRes val titleResId: Int,
    val icon: ImageVector,
    val items: List<FunctionalityItemSpec>,
    @StringRes val exampleResId: Int,
)

/**
 * Contenuto statico della schermata "App functionality": l'elenco reale delle funzioni
 * dell'app, raggruppato per categoria. Solo testo e icone di presentazione, nessuna logica
 * di dominio: per questo vive in `androidApp`, non in `shared`.
 */
internal object FunctionalityListConstant {
    val categories: List<FunctionalityCategorySpec> =
        listOf(
            FunctionalityCategorySpec(
                id = "transactions",
                titleResId = R.string.functionality_category_transactions,
                icon = Icons.AutoMirrored.Filled.List,
                items = listOf(
                    FunctionalityItemSpec(
                        titleResId = R.string.functionality_item_add_edit_transaction_title,
                        descriptionResId = R.string.functionality_item_add_edit_transaction_desc,
                        icon = Icons.Filled.Receipt,
                    ),
                    FunctionalityItemSpec(
                        titleResId = R.string.functionality_item_recurring_title,
                        descriptionResId = R.string.functionality_item_recurring_desc,
                        icon = Icons.Filled.Repeat,
                    ),
                    FunctionalityItemSpec(
                        titleResId = R.string.functionality_item_meal_vouchers_title,
                        descriptionResId = R.string.functionality_item_meal_vouchers_desc,
                        icon = Icons.Filled.Restaurant,
                    ),
                    FunctionalityItemSpec(
                        titleResId = R.string.functionality_item_tags_title,
                        descriptionResId = R.string.functionality_item_tags_desc,
                        icon = Icons.AutoMirrored.Filled.Label,
                    ),
                    FunctionalityItemSpec(
                        titleResId = R.string.functionality_item_receipt_scan_title,
                        descriptionResId = R.string.functionality_item_receipt_scan_desc,
                        icon = Icons.AutoMirrored.Filled.ReceiptLong,
                    ),
                    FunctionalityItemSpec(
                        titleResId = R.string.functionality_item_encrypted_search_title,
                        descriptionResId = R.string.functionality_item_encrypted_search_desc,
                        icon = Icons.Filled.Search,
                    ),
                    FunctionalityItemSpec(
                        titleResId = R.string.functionality_item_ai_import_title,
                        descriptionResId = R.string.functionality_item_ai_import_desc,
                        icon = Icons.Filled.UploadFile,
                    ),
                    FunctionalityItemSpec(
                        titleResId = R.string.functionality_item_suggestions_title,
                        descriptionResId = R.string.functionality_item_suggestions_desc,
                        icon = Icons.Filled.Lightbulb,
                    ),
                ),
                exampleResId = R.string.functionality_example_transactions,
            ),
            FunctionalityCategorySpec(
                id = "categories",
                titleResId = R.string.functionality_category_categories,
                icon = Icons.Filled.Category,
                items = listOf(
                    FunctionalityItemSpec(
                        titleResId = R.string.functionality_item_custom_categories_title,
                        descriptionResId = R.string.functionality_item_custom_categories_desc,
                        icon = Icons.Filled.Category,
                    ),
                    FunctionalityItemSpec(
                        titleResId = R.string.functionality_item_hide_categories_title,
                        descriptionResId = R.string.functionality_item_hide_categories_desc,
                        icon = Icons.Filled.VisibilityOff,
                    ),
                    FunctionalityItemSpec(
                        titleResId = R.string.functionality_item_reorder_categories_title,
                        descriptionResId = R.string.functionality_item_reorder_categories_desc,
                        icon = Icons.AutoMirrored.Filled.List,
                    ),
                    FunctionalityItemSpec(
                        titleResId = R.string.functionality_item_category_budget_title,
                        descriptionResId = R.string.functionality_item_category_budget_desc,
                        icon = Icons.Filled.AccountBalanceWallet,
                    ),
                ),
                exampleResId = R.string.functionality_example_categories,
            ),
            FunctionalityCategorySpec(
                id = "statistics",
                titleResId = R.string.functionality_category_statistics,
                icon = Icons.Filled.BarChart,
                items = listOf(
                    FunctionalityItemSpec(
                        titleResId = R.string.functionality_item_charts_title,
                        descriptionResId = R.string.functionality_item_charts_desc,
                        icon = Icons.Filled.BarChart,
                    ),
                    FunctionalityItemSpec(
                        titleResId = R.string.functionality_item_period_comparison_title,
                        descriptionResId = R.string.functionality_item_period_comparison_desc,
                        icon = Icons.AutoMirrored.Filled.CompareArrows,
                    ),
                    FunctionalityItemSpec(
                        titleResId = R.string.functionality_item_spending_forecast_title,
                        descriptionResId = R.string.functionality_item_spending_forecast_desc,
                        icon = Icons.Filled.Timeline,
                    ),
                    FunctionalityItemSpec(
                        titleResId = R.string.functionality_item_savings_rate_title,
                        descriptionResId = R.string.functionality_item_savings_rate_desc,
                        icon = Icons.Filled.Savings,
                    ),
                    FunctionalityItemSpec(
                        titleResId = R.string.functionality_item_real_balance_title,
                        descriptionResId = R.string.functionality_item_real_balance_desc,
                        icon = Icons.Filled.AccountBalance,
                    ),
                ),
                exampleResId = R.string.functionality_example_statistics,
            ),
            FunctionalityCategorySpec(
                id = "profiles",
                titleResId = R.string.functionality_category_profiles,
                icon = Icons.Filled.People,
                items = listOf(
                    FunctionalityItemSpec(
                        titleResId = R.string.functionality_item_multi_profile_title,
                        descriptionResId = R.string.functionality_item_multi_profile_desc,
                        icon = Icons.Filled.Group,
                    ),
                    FunctionalityItemSpec(
                        titleResId = R.string.functionality_item_shared_transactions_title,
                        descriptionResId = R.string.functionality_item_shared_transactions_desc,
                        icon = Icons.Filled.Share,
                    ),
                ),
                exampleResId = R.string.functionality_example_profiles,
            ),
            FunctionalityCategorySpec(
                id = "backup_security",
                titleResId = R.string.functionality_category_backup_security,
                icon = Icons.Filled.Backup,
                items = listOf(
                    FunctionalityItemSpec(
                        titleResId = R.string.functionality_item_local_backup_title,
                        descriptionResId = R.string.functionality_item_local_backup_desc,
                        icon = Icons.Filled.SaveAlt,
                    ),
                    FunctionalityItemSpec(
                        titleResId = R.string.functionality_item_google_drive_backup_title,
                        descriptionResId = R.string.functionality_item_google_drive_backup_desc,
                        icon = Icons.Filled.CloudUpload,
                    ),
                    FunctionalityItemSpec(
                        titleResId = R.string.functionality_item_encryption_title,
                        descriptionResId = R.string.functionality_item_encryption_desc,
                        icon = Icons.Filled.Lock,
                    ),
                    FunctionalityItemSpec(
                        titleResId = R.string.functionality_item_mask_amounts_title,
                        descriptionResId = R.string.functionality_item_mask_amounts_desc,
                        icon = Icons.Filled.VisibilityOff,
                    ),
                ),
                exampleResId = R.string.functionality_example_backup_security,
            ),
            FunctionalityCategorySpec(
                id = "personalization",
                titleResId = R.string.functionality_category_personalization,
                icon = Icons.Filled.Palette,
                items = listOf(
                    FunctionalityItemSpec(
                        titleResId = R.string.functionality_item_themes_title,
                        descriptionResId = R.string.functionality_item_themes_desc,
                        icon = Icons.Filled.Palette,
                    ),
                    FunctionalityItemSpec(
                        titleResId = R.string.functionality_item_dynamic_colors_title,
                        descriptionResId = R.string.functionality_item_dynamic_colors_desc,
                        icon = Icons.Filled.AutoAwesome,
                    ),
                    FunctionalityItemSpec(
                        titleResId = R.string.functionality_item_language_title,
                        descriptionResId = R.string.functionality_item_language_desc,
                        icon = Icons.Filled.Language,
                    ),
                    FunctionalityItemSpec(
                        titleResId = R.string.functionality_item_accessibility_title,
                        descriptionResId = R.string.functionality_item_accessibility_desc,
                        icon = Icons.Filled.FormatSize,
                    ),
                ),
                exampleResId = R.string.functionality_example_personalization,
            ),
            FunctionalityCategorySpec(
                id = "widget",
                titleResId = R.string.functionality_category_widget,
                icon = Icons.Filled.Widgets,
                items = listOf(
                    FunctionalityItemSpec(
                        titleResId = R.string.functionality_item_recent_transactions_widget_title,
                        descriptionResId = R.string.functionality_item_recent_transactions_widget_desc,
                        icon = Icons.AutoMirrored.Filled.List,
                    ),
                    FunctionalityItemSpec(
                        titleResId = R.string.functionality_item_category_breakdown_widget_title,
                        descriptionResId = R.string.functionality_item_category_breakdown_widget_desc,
                        icon = Icons.Filled.PieChart,
                    ),
                ),
                exampleResId = R.string.functionality_example_widget,
            ),
        )
}
