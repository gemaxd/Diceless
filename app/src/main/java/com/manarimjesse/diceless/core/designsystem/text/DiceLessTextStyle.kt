package com.manarimjesse.diceless.core.designsystem.text

import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.manarimjesse.diceless.features.common.theme.BarlowFont
import com.manarimjesse.diceless.features.common.theme.InterFont

object DiceLessTextStyle {
    val CellLabel = TextStyle(
        fontFamily = BarlowFont,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        letterSpacing = (-0.5).sp
    )

    val CellValue = TextStyle(
        fontFamily = InterFont,
        fontWeight = FontWeight.Bold,
        fontSize = 18.sp,
        letterSpacing = 0.sp,
        fontFeatureSettings = "tnum"
    )

    val CellLargeValue = TextStyle(
        fontFamily = InterFont,
        fontWeight = FontWeight.Bold,
        fontSize = 36.sp,
        letterSpacing = 0.sp,
        fontFeatureSettings = "tnum"
    )

    val ButtonText = TextStyle(
        fontFamily = BarlowFont,
        fontWeight = FontWeight.Bold,
        fontSize = 18.sp,
        letterSpacing = (0).sp
    )

    val TitleText = TextStyle(
        fontFamily = BarlowFont,
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp,
        letterSpacing = (-0.5).sp
    )

    val LogoText = TextStyle(
        fontFamily = BarlowFont,
        fontWeight = FontWeight.Bold,
        fontSize = 45.sp,
        letterSpacing = (-0.25).sp
    )

    val BodyText = TextStyle(
        fontFamily = BarlowFont,
        fontSize = 16.sp,
        letterSpacing = (-0.5).sp
    )

}