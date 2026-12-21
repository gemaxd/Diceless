package com.manarimjesse.diceless.features.common.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import com.manarimjesse.diceless.core.extensions.vertical
import com.manarimjesse.diceless.domain.model.enums.RotationEnum

@Composable
fun RotatableCell(
    modifier: Modifier = Modifier,
    rotation: RotationEnum = RotationEnum.NONE,
    contentAlignment: Alignment = Alignment.Center,
    content: @Composable BoxScope.(isVertical: Boolean) -> Unit
) {
    val isVertical = rotation.isVerticalRotated()

    Box(
        modifier = modifier
            .fillMaxSize()
            .then(
                if (isVertical) {
                    Modifier.vertical()
                } else {
                    Modifier
                }
            )
            .rotate(rotation.degrees),
        contentAlignment = contentAlignment
    ) {
        content(isVertical)
    }
}
