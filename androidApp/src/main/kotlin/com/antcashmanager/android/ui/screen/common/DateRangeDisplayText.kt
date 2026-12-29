package com.antcashmanager.android.ui.screen.common

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.res.stringResource
import com.antcashmanager.android.R
import java.text.SimpleDateFormat
import java.util.Date
import kotlin.math.abs

/**
 * Testo da mostrare per il filtro data, in base al preset selezionato e all'intervallo
 * effettivo (usato dalla [com.antcashmanager.compose.inputs.DateRangeFilter], che è
 * puramente di presentazione e non conosce [DateRangePreset]).
 */
@Composable
fun getRangeDisplayText(
    selectedPresetIndex: Int,
    dateRangeFrom: Long,
    dateRangeTo: Long,
): String {
    val currentTime = System.currentTimeMillis()
    val dayInMillis = 24 * 60 * 60 * 1000L

    // Il periodo corrisponde al preset se from/to coincidono con il calcolo del preset,
    // con tolleranza di un giorno (il preset è riferito al momento della selezione).
    val isMatchingPreset =
        selectedPresetIndex in 0..DateRangePreset.PRESETS.lastIndex &&
            abs(dateRangeFrom - DateRangePreset.dateFromForPreset(selectedPresetIndex, currentTime)) < dayInMillis &&
            abs(dateRangeTo - currentTime) < dayInMillis

    return if (isMatchingPreset) {
        // Add detailed date info to preset labels
        val dateFormat = SimpleDateFormat("dd MMM", LocalLocale.current.platformLocale)
        val monthYearFormat = SimpleDateFormat("MMMM yyyy", LocalLocale.current.platformLocale)
        val yearFormat = SimpleDateFormat("yyyy", LocalLocale.current.platformLocale)
        val toDateFormatted = dateFormat.format(Date(dateRangeTo))
        val monthYear = monthYearFormat.format(Date(dateRangeTo))
        val year = yearFormat.format(Date(dateRangeTo))

        when (selectedPresetIndex) {
            0 -> "${stringResource(R.string.range_label_today)} $toDateFormatted"
            1 -> {
                val fromDateFormatted = dateFormat.format(Date(dateRangeFrom))
                "${stringResource(R.string.range_label_this_week)} $fromDateFormatted-$toDateFormatted"
            }

            2 -> "${stringResource(R.string.range_label_this_month)} $monthYear"
            3 -> "${stringResource(R.string.range_three_months)} $toDateFormatted"
            4 -> "${stringResource(R.string.range_six_months)} $toDateFormatted"
            5 -> "${stringResource(R.string.range_label_this_year)} $year"
            6 -> "${stringResource(R.string.range_two_years)} $year"
            7 -> "${stringResource(R.string.range_three_years)} $year"
            8 -> "${stringResource(R.string.range_five_years)} $year"
            9 -> "${stringResource(R.string.range_six_years)} $year"
            10 -> stringResource(R.string.range_all)
            else -> stringResource(R.string.charts_period)
        }
    } else {
        // Custom range - format dates
        val shortDateFormat = SimpleDateFormat("dd MMM", LocalLocale.current.platformLocale)
        val fromDate = shortDateFormat.format(Date(dateRangeFrom))
        val toDate = shortDateFormat.format(Date(dateRangeTo))
        stringResource(R.string.range_label_custom, fromDate, toDate)
    }
}
