package com.example.evchargemanager.ui.charging.dialogs

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.evchargemanager.ui.theme.EvColors

@Composable
fun StopChargingDialog(onDismiss: () -> Unit, onConfirm: () -> Unit) {
    DialogShell(width = 640) {
        DialogHeader("Stop Charging", onDismiss)
        Spacer(Modifier.height(16.dp))

        // Red circle with a bolt, and a small "pause" badge in the corner
        Box(Modifier.align(Alignment.CenterHorizontally)) {
            Box(
                modifier = Modifier
                    .size(110.dp)
                    .border(3.dp, EvColors.Red, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Filled.Bolt,
                    contentDescription = null,
                    tint = EvColors.Red,
                    modifier = Modifier.size(56.dp)
                )
            }
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size(44.dp)
                    .background(EvColors.Red, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Filled.Pause,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(28.dp)
                )
            }
        }
        Spacer(Modifier.height(24.dp))
        Text(
            "Are you sure you want to stop charging?",
            fontSize = 24.sp, fontWeight = FontWeight.SemiBold, color = EvColors.TextPrimary,
            textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(12.dp))
        Text(
            "Charging will stop now. You can resume charging at any time by tapping Start Charging.",
            fontSize = 19.sp,
            color = EvColors.TextSecondary,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp)
        )
        Spacer(Modifier.height(32.dp))
        DialogButtons("Cancel", "Stop Charging", onCancel = onDismiss, onConfirm = onConfirm)
    }
}

@Preview(widthDp = 1408, heightDp = 792)
@Composable
fun StopChargingDialogPreview() = StopChargingDialog(
    onDismiss = {},
    onConfirm = {}
)