package com.antcashmanager.android.navigation

/**
 * Centralized route definitions for type-safe navigation.
 * All string-literal navigations should reference these sealed class routes.
 *
 * Pattern:
 * ```
 * navController?.navigate(AppRoute.TransactionRoute.Add.route)
 * navController?.navigate(AppRoute.TransactionRoute.Edit.createRoute(id))
 * ```
 */
sealed class AppRoute(
    val route: String,
) {
    // Bottom navigation routes
    sealed class BottomRoute(
        route: String,
    ) : AppRoute(route) {
        object Home : BottomRoute("home")

        object Charts : BottomRoute("charts")

        object Transactions : BottomRoute("transactions")

        object Categories : BottomRoute("categories")

        object Settings : BottomRoute("settings")
    }

    // Transaction routes
    sealed class TransactionRoute(
        route: String,
    ) : AppRoute(route) {
        object List : TransactionRoute("transactions")

        object Add : TransactionRoute("add_transaction")

        object Edit : TransactionRoute("add_transaction") {
            fun createRoute(transactionId: Long) = "add_transaction?transactionId=$transactionId"
        }

        object ReceiptScan : TransactionRoute("receipt_scan")
    }

    // Settings routes
    sealed class SettingsRoute(
        route: String,
    ) : AppRoute(route) {
        object Main : SettingsRoute("settings")

        object Display : SettingsRoute("display")

        object DataManagement : SettingsRoute("settings_data")

        object Profiles : SettingsRoute("profiles")

        object ImportWithAI : SettingsRoute("settings_import_with_ai")

        object Graph : SettingsRoute("settings_graph")
    }

    // Chart routes
    sealed class ChartRoute(
        route: String,
    ) : AppRoute(route) {
        object Charts : ChartRoute("charts")
    }

    // Category routes
    sealed class CategoryRoute(
        route: String,
    ) : AppRoute(route) {
        object Categories : CategoryRoute("categories")
    }

    // Home routes
    sealed class HomeRoute(
        route: String,
    ) : AppRoute(route) {
        object Home : HomeRoute("home")

        object TotalAmount : HomeRoute("home_total_amount")
    }

    // Receipt Scan routes
    sealed class ReceiptRoute(
        route: String,
    ) : AppRoute(route) {
        object ReceiptScan : ReceiptRoute("receipt_scan")
    }

    // Hidden section reached by 7 taps on the drawer version (not a bottom/settings destination)
    sealed class SecretRoute(
        route: String,
    ) : AppRoute(route) {
        object Animations : SecretRoute("secret_animations")
    }

    // App functionality overview, reached from the sidebar (not a bottom/settings destination)
    sealed class FunctionalityRoute(
        route: String,
    ) : AppRoute(route) {
        object List : FunctionalityRoute("app_functionality")
    }

    companion object {
        fun isSettingsRoute(route: String?): Boolean =
            when (route) {
                SettingsRoute.Main.route,
                SettingsRoute.Display.route,
                SettingsRoute.DataManagement.route,
                SettingsRoute.Profiles.route,
                SettingsRoute.ImportWithAI.route,
                    -> true

                else -> false
            }

        /**
         * Returns true for sub-screens that provide their own navigation header and
         * should not show the global top bar (hamburger, filter, search, helper) nor
         * the bottom navigation bar.
         *
         * Note: uses startsWith for add_transaction to cover both the bare route and
         * the optional-argument pattern ("add_transaction?transactionId={transactionId}").
         */
        fun isSubScreen(route: String?): Boolean {
            return route != null && (route.startsWith(TransactionRoute.Add.route) ||
                route == TransactionRoute.ReceiptScan.route ||
                route == SettingsRoute.Display.route ||
                route == SettingsRoute.DataManagement.route ||
                route == SettingsRoute.Profiles.route ||
                route == SettingsRoute.ImportWithAI.route ||
                route == SecretRoute.Animations.route ||
                route == FunctionalityRoute.List.route ||
                route == HomeRoute.TotalAmount.route)
        }
    }
}
