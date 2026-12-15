package com.example.evchargemanager.ui.components

import androidx.compose.material3.VerticalDivider
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.evchargemanager.ui.theme.EvColors

@Composable
fun StatItem(value: String, label: String, modifier: Modifier = Modifier.Companion, showInfo: Boolean = false, onInfoClick: () -> Unit = {}) {
    Column(modifier = modifier) {
        Text(value, fontSize = 34.sp, fontWeight = FontWeight.Bold, color = EvColors.TextPrimary)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(label, fontSize = 20.sp, color = EvColors.TextSecondary)
            if (showInfo) {
                Spacer(Modifier.width(12.dp))
                Icon(
                    Icons.Outlined.Info,
                    contentDescription = "Info",
                    tint = EvColors.TextSecondary,
                    modifier = Modifier.size(24.dp).clickable { onInfoClick() }
                )
            }
        }
    }
}

/** Thin vertical line between two stats, like in the mockup. */
@Composable
fun StatDivider() {
    VerticalDivider(
        color = EvColors.Divider,
        thickness = 1.dp,
        modifier = Modifier.fillMaxHeight().padding(vertical = 6.dp)
    )
}
