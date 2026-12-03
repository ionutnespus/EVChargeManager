package com.example.evchargemanager.ui.theme

import androidx.compose.ui.graphics.Color

// Colors picked from the reference screenshots (light theme).
object EvColors {
    val Background = Color(0xFFE9EDF2)     // screen background (matches the car picture)
    val Card = Color(0xFFF7F8FA)           // cards and dialogs
    val TextPrimary = Color(0xFF111111)
    val TextSecondary = Color(0xFF6B7078)
    val Divider = Color(0xFFD9DCE1)
    val ButtonGrey = Color(0xFFD5D8DD)     // "Cancel" / "Stop Charging" button
    val ButtonBlack = Color(0xFF0B0B0C)    // "Save" / "OK" button
    val Green = Color(0xFF12A548)          // switch, day chips, completed tick
    val GreenBright = Color(0xFF22D36B)    // slider track
    val GreenLight = Color(0xFFDDF5E5)     // "Best for battery health" badge
    val Red = Color(0xFFE5323B)            // stop charging icon
    val Scrim = Color(0x73000000)          // see-through black behind dialogs
    val Amber = Color(0xFFF2A516)   // "Charging interrupted" warning
}
