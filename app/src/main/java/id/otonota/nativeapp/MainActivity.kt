package id.otonota.nativeapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import id.otonota.nativeapp.ui.cashier.CashierRoute
import id.otonota.nativeapp.ui.history.HistoryRoute
import id.otonota.nativeapp.ui.settings.PrinterSettingsRoute
import id.otonota.nativeapp.ui.splash.SplashRoute
import id.otonota.nativeapp.ui.success.SuccessRoute
import id.otonota.nativeapp.ui.success.parseSuccessTotal
import id.otonota.nativeapp.ui.theme.OtoNotaTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            OtoNotaTheme {
                val navController = rememberNavController()
                NavHost(navController = navController, startDestination = "splash") {
                    composable("splash") {
                        SplashRoute(
                            onFinished = {
                                navController.navigate("cashier") {
                                    popUpTo("splash") { inclusive = true }
                                    launchSingleTop = true
                                }
                            },
                        )
                    }
                    composable("cashier") {
                        CashierRoute(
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
                            onPrinted = { total ->
                                navController.navigate("success?total=$total") {
                                    launchSingleTop = true
                                }
                            },
                        )
                    }
                    composable("history") {
                        val app = LocalContext.current.applicationContext as OtoNotaApplication
                        app.receiptRepository?.let { repository ->
                            HistoryRoute(
                                onBack = {
                                    if (navController.currentDestination?.route == "history") {
                                        navController.popBackStack()
                                    }
                                },
                                repository = repository,
                                printer = app.receiptPrinter,
                            )
                        }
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
                        SuccessRoute(
                            total = total,
                            onNewTransaction = {
                                navController.navigate("cashier") {
                                    popUpTo("cashier") { inclusive = true }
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
