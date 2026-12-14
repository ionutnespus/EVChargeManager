package com.example.evchargemanager.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.evchargemanager.ui.charging.ChargingContent
import com.example.evchargemanager.ui.charging.ChargingRoute
import com.example.evchargemanager.ui.charging.ChargingUiState
import com.example.evchargemanager.ui.theme.EVChargeManagerTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            EVChargeManagerTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    ChargingRoute(
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}


@Preview(widthDp = 1408, heightDp = 792)
@Composable
fun GreetingPreview() {
    EVChargeManagerTheme {
        ChargingContent(state = ChargingUiState())
    }
}