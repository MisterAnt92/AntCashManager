package com.antcashmanager.android.ui.screen.transactions.addImport.view

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.antcashmanager.android.R
import com.antcashmanager.android.ui.screen.categories.view.categoryIconMap
import com.antcashmanager.compose.lists.AppCategoryListItem
import com.antcashmanager.compose.foundation.AppText
import com.antcashmanager.compose.theme.AntCashManagerTheme
import com.antcashmanager.domain.model.Category
import com.antcashmanager.domain.model.PaymentType
import com.antcashmanager.domain.model.TransactionType
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun CategorySelectionStep(
    categories: List<Category>,
    selectedCategory: Category?,
    onSelectCategory: (Category) -> Unit,
    onCancel: () -> Unit,
) {
    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            TopAppBar(
                windowInsets = WindowInsets(0, 0, 0, 0),
                title = {
                    AppText(
                        stringResource(R.string.add_transaction_select_category),
                        fontWeight = FontWeight.Bold,
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onCancel) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            stringResource(R.string.common_back),
                        )
                    }
                },
            )
        },
    ) { innerPadding ->
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(
                        start = innerPadding.calculateStartPadding(LayoutDirection.Ltr) + 16.dp,
                        top = innerPadding.calculateTopPadding() + 12.dp,
                        end = innerPadding.calculateEndPadding(LayoutDirection.Ltr) + 16.dp,
                        bottom = innerPadding.calculateBottomPadding(),
                    ),
        ) {
            AppText(
                stringResource(R.string.add_transaction_choose_category),
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(bottom = 24.dp),
            )

            if (categories.isEmpty()) {
                Box(
                    modifier =
                        Modifier
                            .fillMaxSize()
                            .fillMaxWidth(),
                    contentAlignment = Alignment.Center,
                ) {
                    AppText(
                        stringResource(R.string.add_transaction_no_categories_available),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(bottom = 16.dp),
                ) {
                    items(categories) { category ->
                        val typeLabel =
                            when (category.type.uppercase(Locale.ROOT)) {
                                "INCOME" -> stringResource(R.string.add_transaction_income_label)
                                else -> stringResource(R.string.add_transaction_expense_label)
                            }

                        AppCategoryListItem(
                            name = category.name,
                            icon = categoryIconMap[category.icon],
                            colorValue = category.color,
                            isSelected = selectedCategory?.id == category.id,
                            onClick = { onSelectCategory(category) },
                            subtitle = typeLabel,
                        )
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true, name = "CategorySelectionStep - Light")
@Composable
private fun CategorySelectionStepLightPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        CategorySelectionStep(categories = listOf(Category(id = 1L, name = "Spesa", icon = "🛒", color = 0xFF4CAF50L, type = "EXPENSE", isDefault = true, sortOrder = 1, isHidden = false), Category(id = 2L, name = "Casa", icon = "🏠", color = 0xFF1E88E5L, type = "EXPENSE", isDefault = true, sortOrder = 2, isHidden = false)), selectedCategory = Category(id = 1L, name = "Spesa", icon = "🛒", color = 0xFF4CAF50L, type = "EXPENSE", isDefault = true, sortOrder = 1, isHidden = false), onSelectCategory = {}, onCancel = {})
    }
}

@Preview(showBackground = true, name = "CategorySelectionStep - Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun CategorySelectionStepDarkPreview() {
    AntCashManagerTheme(darkTheme = true, dynamicColor = false) {
        CategorySelectionStep(categories = listOf(Category(id = 1L, name = "Spesa", icon = "🛒", color = 0xFF4CAF50L, type = "EXPENSE", isDefault = true, sortOrder = 1, isHidden = false), Category(id = 2L, name = "Casa", icon = "🏠", color = 0xFF1E88E5L, type = "EXPENSE", isDefault = true, sortOrder = 2, isHidden = false)), selectedCategory = Category(id = 1L, name = "Spesa", icon = "🛒", color = 0xFF4CAF50L, type = "EXPENSE", isDefault = true, sortOrder = 1, isHidden = false), onSelectCategory = {}, onCancel = {})
    }
}

@Preview(showBackground = true, name = "CategorySelectionStep - 2x", fontScale = 2.0f)
@Composable
private fun CategorySelectionStepLargeTextPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        CategorySelectionStep(categories = listOf(Category(id = 1L, name = "Spesa", icon = "🛒", color = 0xFF4CAF50L, type = "EXPENSE", isDefault = true, sortOrder = 1, isHidden = false), Category(id = 2L, name = "Casa", icon = "🏠", color = 0xFF1E88E5L, type = "EXPENSE", isDefault = true, sortOrder = 2, isHidden = false)), selectedCategory = Category(id = 1L, name = "Spesa", icon = "🛒", color = 0xFF4CAF50L, type = "EXPENSE", isDefault = true, sortOrder = 1, isHidden = false), onSelectCategory = {}, onCancel = {})
    }
}
