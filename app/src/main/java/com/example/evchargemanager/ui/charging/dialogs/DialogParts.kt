package com.example.evchargemanager.ui.charging.dialogs

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.evchargemanager.ui.theme.EvColors

/**
 * Dark overlay over the whole screen + a white card in the middle.
 * The overlay swallows taps so the screen behind cannot be clicked.
 */
@Composable
fun DialogShell(width: Int = 640, content: @Composable ColumnScope.() -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(EvColors.Scrim)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) { },
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier
                .width(width.dp)
                .padding(vertical = 24.dp),
            shape = RoundedCornerShape(20.dp),
            color = EvColors.Card
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState()) // in case the screen is short
                    .padding(32.dp),
                content = content
            )
        }
    }
}

/** Title in the middle, X button on the left (or right). */
@Composable
fun DialogHeader(title: String, onClose: () -> Unit, closeOnRight: Boolean = false) {
    Box(Modifier.fillMaxWidth()) {
        IconButton(
            onClick = onClose,
            modifier = Modifier.align(if (closeOnRight) Alignment.CenterEnd else Alignment.CenterStart)
        ) {
            Icon(
                Icons.Filled.Close,
                contentDescription = "Close",
                tint = EvColors.TextPrimary,
                modifier = Modifier.size(32.dp)
            )
        }
        if (title.isNotEmpty()) {
            Text(
                title,
                fontSize = 28.sp,
                fontWeight = FontWeight.SemiBold,
                color = EvColors.TextPrimary,
                modifier = Modifier.align(Alignment.Center)
            )
        }
    }
}

/** Grey or black rounded button, used on the main screen and in every dialog. */
@Composable
fun EvButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier.Companion, dark: Boolean, enabled: Boolean = true) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.height(60.dp),
        shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (dark) EvColors.ButtonBlack else EvColors.ButtonGrey,
            contentColor = if (dark) Color.White else EvColors.TextPrimary
        )
    ) {
        Text(text, fontSize = 20.sp, fontWeight = FontWeight.Medium)
    }
}

/** Grey button on the left, black button on the right. */
@Composable
fun DialogButtons(cancelText: String, confirmText: String, onCancel: () -> Unit, onConfirm: () -> Unit) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(24.dp)) {
        EvButton(cancelText, onCancel, Modifier.weight(1f), dark = false)
        EvButton(confirmText, onConfirm, Modifier.weight(1f), dark = true)
    }
}

/** (i) icon + text, used at the bottom of the settings dialogs. */
@Composable
internal fun InfoNote(title: String?, text: String) {
    Row(Modifier.padding(horizontal = 16.dp)) {
        Icon(
            Icons.Outlined.Info,
            contentDescription = null,
            tint = EvColors.TextSecondary,
            modifier = Modifier.size(28.dp)
        )
        Spacer(Modifier.width(20.dp))
        Column {
            if (title != null) Text(
                title,
                fontSize = 19.sp,
                fontWeight = FontWeight.Medium,
                color = EvColors.TextPrimary
            )
            Text(text, fontSize = 17.sp, color = EvColors.TextSecondary)
        }
    }
}