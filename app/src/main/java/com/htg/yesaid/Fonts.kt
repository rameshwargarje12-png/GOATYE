package com.htg.yesaid

import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight

// App-wide typeface. The quoted line itself stays in the serif face.
val AppFont = FontFamily(
    Font(R.font.iosevka_regular, FontWeight.Normal),
    Font(R.font.iosevka_medium, FontWeight.Medium),
    Font(R.font.iosevka_semibold, FontWeight.SemiBold),
    Font(R.font.iosevka_bold, FontWeight.Bold)
)
