package id.otonota.nativeapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import id.otonota.nativeapp.ui.cashier.CashierRoute
import id.otonota.nativeapp.ui.theme.OtoNotaTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            OtoNotaTheme {
                CashierRoute()
            }
        }
    }
}
