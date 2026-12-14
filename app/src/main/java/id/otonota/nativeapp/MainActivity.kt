package id.otonota.nativeapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import id.otonota.nativeapp.ui.cashier.CashierRoute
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
                NavHost(navController = navController, startDestination = "cashier") {
                    composable("cashier") {
                        CashierRoute()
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
                // Ticket #9 navigates to success?total=... only after printing succeeds.
            }
        }
    }
}
