package com.example.evchargemanager.ui.charging.dialogs

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.PriorityHigh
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
fun ChargingInterruptedDialog(onClose: () -> Unit, onRetry: () -> Unit) {
    DialogShell(width = 560) {
        DialogHeader("", onClose, closeOnRight = true)

        // Amber ring with a bolt, plus a small amber "!" badge on its bottom-right corner
        Box(modifier = Modifier.align(Alignment.CenterHorizontally)) {
            Box(
                modifier = Modifier.size(80.dp).border(2.dp, EvColors.Amber, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Filled.Bolt,
                    contentDescription = null,
                    tint = EvColors.Amber,
                    modifier = Modifier.size(40.dp)
                )
            }
            Box(
                modifier = Modifier.align(Alignment.BottomEnd).size(30.dp)
                    .background(EvColors.Amber, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Filled.PriorityHigh,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
        Spacer(Modifier.height(20.dp))
        Text(
            "Charging interrupted",
            fontSize = 28.sp,
            fontWeight = FontWeight.SemiBold,
            color = EvColors.TextPrimary,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(12.dp))
        Text(
            "Unable to continue charging.\nPlease check the charging cable and power supply.",
            fontSize = 19.sp,
            color = EvColors.TextSecondary,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(32.dp))
        DialogButtons("Close", "Retry", onCancel = onClose, onConfirm = onRetry)
    }
}

@Preview(widthDp = 1408, heightDp = 792)
@Composable
fun ChargingInterruptedDialogPreview() = ChargingInterruptedDialog(
    onClose = {},  onRetry = {}
)