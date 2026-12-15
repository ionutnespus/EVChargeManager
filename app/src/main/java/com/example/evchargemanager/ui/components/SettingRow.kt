package com.example.evchargemanager.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.evchargemanager.ui.theme.EvColors

@Composable
fun SettingRow(icon: ImageVector, title: String, subtitle: String, value: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 16.dp, horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(36.dp))
        Spacer(Modifier.width(24.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                title,
                fontSize = 21.sp,
                fontWeight = FontWeight.SemiBold,
                color = EvColors.TextPrimary
            )
            Text(subtitle, fontSize = 17.sp, color = EvColors.TextSecondary, modifier = Modifier.padding(top = 2.dp))
        }
        Text(value, fontSize = 21.sp, fontWeight = FontWeight.SemiBold, color = EvColors.TextPrimary)
        Spacer(Modifier.width(8.dp))
        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null)
    }
}

@Composable
fun SettingsCard(
    chargeLimit: Int,
    scheduleText: String,
    onChargeLimitClick: () -> Unit,
    onScheduleClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(modifier = modifier, shape = RoundedCornerShape(16.dp), color = EvColors.Card) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
            SettingRow(
                icon = Icons.Outlined.Schedule,
                title = "Charge Limit",
                subtitle = "Set the maximum charge level",
                value = "$chargeLimit%",
                onClick = onChargeLimitClick
            )
            HorizontalDivider(color = EvColors.Divider)
            SettingRow(
                icon = Icons.Outlined.CalendarMonth,
                title = "Scheduled Charging",
                subtitle = "Charge during off-peak hours",
                value = scheduleText,
                onClick = onScheduleClick
            )
        }
    }
}