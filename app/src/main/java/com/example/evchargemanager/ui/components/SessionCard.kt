package com.example.evchargemanager.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.ShowChart
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.evchargemanager.ui.theme.EvColors

@Composable
fun SessionCard(modifier: Modifier = Modifier.Companion) {
    Surface(modifier = modifier, shape = RoundedCornerShape(16.dp), color = EvColors.Card) {
        Column(modifier = Modifier.padding(horizontal = 32.dp, vertical = 16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.AutoMirrored.Filled.ShowChart, contentDescription = null)
                Spacer(Modifier.width(24.dp))
                Text(
                    "Charging Session",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Medium,
                    color = EvColors.TextPrimary,
                    modifier = Modifier.weight(1f)
                )
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null)
            }
            HorizontalDivider(
                color = EvColors.Divider,
                modifier = Modifier.padding(vertical = 12.dp)
            )
            SessionLine("Session Started", "9:50 AM")
            SessionLine("Duration", "34 min")
            SessionLine("Energy Added", "28 kWh")
            SessionLine("Average Power", "122 kW")
        }
    }
}

@Composable
fun SessionLine(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth()) {
        Text(
            label,
            fontSize = 17.sp,
            color = EvColors.TextSecondary,
            modifier = Modifier.weight(1f)
        )
        Text(value, fontSize = 17.sp, color = EvColors.TextSecondary)
    }
}