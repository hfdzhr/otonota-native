package id.otonota.nativeapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import id.otonota.nativeapp.domain.ShopProfile
import id.otonota.nativeapp.ui.cashier.AllServicesRoute
import id.otonota.nativeapp.ui.cashier.CashierPicksRoute
import id.otonota.nativeapp.ui.cashier.CashierRoute
import id.otonota.nativeapp.ui.cashier.PaymentRoute
import id.otonota.nativeapp.ui.cashier.rememberCashierViewModel
import id.otonota.nativeapp.ui.history.HistoryRoute
import id.otonota.nativeapp.ui.settings.PrinterSettingsRoute
import id.otonota.nativeapp.ui.splash.SplashRoute
import id.otonota.nativeapp.ui.success.SuccessRoute
import id.otonota.nativeapp.ui.success.parseSuccessTotal
import id.otonota.nativeapp.ui.theme.OtoNotaTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(
                android.graphics.Color.TRANSPARENT,
                android.graphics.Color.TRANSPARENT,
            ),
            navigationBarStyle = SystemBarStyle.light(
                android.graphics.Color.TRANSPARENT,
                android.graphics.Color.BLACK,
            ),
        )
        super.onCreate(savedInstanceState)
        val app = applicationContext as OtoNotaApplication
        setContent {
            val profile by app.shopProfileStore.profile.collectAsStateWithLifecycle(
                initialValue = ShopProfile("Bengkel OtoNota"),
            )
            OtoNotaTheme(displayScale = profile.displayScale) {
                val navController = rememberNavController()
                NavHost(navController = navController, startDestination = "splash") {
                    composable("splash") {
                        SplashRoute(
                            onFinished = {
                                navController.navigate("cashier_flow") {
                                    popUpTo("splash") { inclusive = true }
                                    launchSingleTop = true
                                }
                            },
                        )
                    }
                    navigation(startDestination = "cashier", route = "cashier_flow") {
                        composable("cashier") { entry ->
                            val flowEntry = remember(entry) {
                                navController.getBackStackEntry("cashier_flow")
                            }
                            CashierRoute(
                                viewModel = rememberCashierViewModel(flowEntry),
                                onOpenHistory = {
                                    navController.navigate("history") {
                                        launchSingleTop = true
                                    }
                                },
                                onOpenPrinterSettings = {
                                    navController.navigate("printer_settings") {
                                        launchSingleTop = true
                                    }
                                },
                                onOpenAllServices = {
                                    navController.navigate("all_services") {
                                        launchSingleTop = true
                                    }
                                },
                                onOpenManagePicks = {
                                    navController.navigate("cashier_picks") {
                                        launchSingleTop = true
                                    }
                                },
                                onOpenPayment = {
                                    navController.navigate("payment") {
                                        launchSingleTop = true
                                    }
                                },
                                onPrinted = { total ->
                                    navController.navigate("success?total=$total") {
                                        launchSingleTop = true
                                    }
                                },
                            )
                        }
                        composable("payment") { entry ->
                            val flowEntry = remember(entry) {
                                navController.getBackStackEntry("cashier_flow")
                            }
                            PaymentRoute(
                                viewModel = rememberCashierViewModel(flowEntry),
                                onBack = {
                                    if (navController.currentDestination?.route == "payment") {
                                        navController.popBackStack()
                                    }
                                },
                                onOpenSettings = {
                                    navController.navigate("printer_settings") {
                                        launchSingleTop = true
                                    }
                                },
                                onPrinted = { total ->
                                    navController.navigate("success?total=$total") {
                                        launchSingleTop = true
                                    }
                                },
                            )
                        }
                        composable("all_services") { entry ->
                            val flowEntry = remember(entry) {
                                navController.getBackStackEntry("cashier_flow")
                            }
                            AllServicesRoute(
                                viewModel = rememberCashierViewModel(flowEntry),
                                onDone = {
                                    if (navController.currentDestination?.route == "all_services") {
                                        navController.popBackStack()
                                    }
                                },
                            )
                        }
                        composable("cashier_picks") { entry ->
                            val flowEntry = remember(entry) {
                                navController.getBackStackEntry("cashier_flow")
                            }
                            CashierPicksRoute(
                                viewModel = rememberCashierViewModel(flowEntry),
                                onDone = {
                                    if (navController.currentDestination?.route == "cashier_picks") {
                                        navController.popBackStack()
                                    }
                                },
                            )
                        }
                    }
                    composable("history") {
                        HistoryRoute(
                            onBack = {
                                if (navController.currentDestination?.route == "history") {
                                    navController.popBackStack()
                                }
                            },
                            repository = app.receiptRepository,
                            printer = app.receiptPrinter,
                        )
                    }
                    composable("printer_settings") {
                        PrinterSettingsRoute(
                            onBack = {
                                if (navController.currentDestination?.route == "printer_settings") {
                                    navController.popBackStack()
                                }
                            },
                        )
                    }
                    composable(
                        route = "success?total={total}",
                        arguments = listOf(navArgument("total") {
                            type = NavType.StringType
                            defaultValue = "0"
                        }),
                    ) { entry ->
                        val total = parseSuccessTotal(entry.arguments?.getString("total"))
                        val cashierEntry = remember(entry) {
                            runCatching { navController.getBackStackEntry("cashier_flow") }.getOrNull()
                        }
                        val cashierState = cashierEntry?.let { rememberCashierViewModel(it).uiState.collectAsStateWithLifecycle().value }
                        SuccessRoute(
                            total = total,
                            receipt = cashierState?.lastPrintedReceipt,
                            shopName = profile.shopName,
                            shopAddress = profile.shopAddress,
                            onNewTransaction = {
                                navController.navigate("cashier_flow") {
                                    popUpTo("cashier_flow") { inclusive = true }
                                    launchSingleTop = true
                                }
                            },
                            onViewHistory = {
                                navController.navigate("history") {
                                    launchSingleTop = true
                                }
                            },
                        )
                    }
                }
            }
        }
    }
}
