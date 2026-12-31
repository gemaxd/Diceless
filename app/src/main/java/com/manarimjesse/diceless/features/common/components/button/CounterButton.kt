package com.manarimjesse.diceless.presentation.battlegrid.components.button

import android.content.res.Configuration
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.manarimjesse.diceless.R
import com.manarimjesse.diceless.core.designsystem.dimens.Dimens
import com.manarimjesse.diceless.core.designsystem.text.DiceLessTextStyle.CellValue
import com.manarimjesse.diceless.domain.model.CounterData
import com.manarimjesse.diceless.domain.model.CounterIcon
import com.manarimjesse.diceless.domain.model.CounterIconType
import com.manarimjesse.diceless.domain.model.enums.RotationEnum
import com.manarimjesse.diceless.features.common.theme.DicelessTheme

@Composable
fun CounterControlButton(
    modifier: Modifier = Modifier,
    rotationEnum: RotationEnum = RotationEnum.NONE,
    counter: CounterData,
    onToggle: () -> Unit = {},
    onIncrement: () -> Unit = {},
    onDecrement: () -> Unit = {}
) {
    if (counter.isToggle().not()) {
        CounterControlForm(
            modifier = modifier,
            rotationEnum = rotationEnum,
            counter = counter,
            onIncrement = onIncrement,
            onDecrement = onDecrement
        )
    } else {
        CounterToggleForm(
            modifier = modifier,
            rotationEnum = rotationEnum,
            counter = counter,
            onToggle = onToggle
        )
    }
}

@Composable
fun CounterControlForm(
    modifier: Modifier = Modifier,
    rotationEnum: RotationEnum = RotationEnum.NONE,
    counter: CounterData,
    onIncrement: () -> Unit = {},
    onDecrement: () -> Unit = {}
) {
    val value = counter.value ?: 0
    val isActive = value > 0

    val borderColor = if (isActive) {
        MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)
    } else {
        MaterialTheme.colorScheme.outline.copy(alpha = 0.14f)
    }

    val iconTint = if (isActive) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }

    val valueColor = if (isActive) {
        MaterialTheme.colorScheme.onSurface
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }

    val buttonColors = IconButtonDefaults.iconButtonColors(
        containerColor = MaterialTheme.colorScheme.primaryContainer,
        contentColor = MaterialTheme.colorScheme.primary
    )

    Card(
        modifier = modifier.rotate(rotationEnum.degrees),
        shape = RoundedCornerShape(Dimens.CornerRadiusMedium),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        ),
        border = BorderStroke(1.dp, borderColor)
    ) {
        Row(
            modifier = Modifier.padding(
                horizontal = Dimens.PaddingSmall,
                vertical = Dimens.PaddingExtraSmall
            ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Dimens.SpacingExtraSmall)
        ) {
            IconButton(
                modifier = Modifier.size(28.dp),
                colors = buttonColors,
                onClick = onDecrement
            ) {
                Icon(
                    modifier = Modifier.size(Dimens.IconSizeDefault),
                    imageVector = Icons.Default.KeyboardArrowDown,
                    contentDescription = stringResource(R.string.counters_decrease_cd)
                )
            }

            CounterIcon(
                iconType = counter.iconType,
                modifier = Modifier.size(Dimens.IconSizeDefault),
                tint = iconTint
            )

            Text(
                modifier = Modifier.widthIn(min = 24.dp),
                text = value.toString(),
                style = CellValue,
                color = valueColor,
                textAlign = TextAlign.Center,
                maxLines = 1
            )

            IconButton(
                modifier = Modifier.size(28.dp),
                colors = buttonColors,
                onClick = onIncrement
            ) {
                Icon(
                    modifier = Modifier.size(Dimens.IconSizeDefault),
                    imageVector = Icons.Default.KeyboardArrowUp,
                    contentDescription = stringResource(R.string.counters_increase_cd)
                )
            }
        }
    }
}

@Composable
fun CounterToggleForm(
    modifier: Modifier = Modifier,
    rotationEnum: RotationEnum = RotationEnum.NONE,
    counter: CounterData,
    onToggle: () -> Unit = {}
) {
    val isToggled = counter.toggleValue == true

    val containerColor = if (isToggled) {
        MaterialTheme.colorScheme.primaryContainer
    } else {
        MaterialTheme.colorScheme.surfaceVariant
    }

    val borderColor = if (isToggled) {
        MaterialTheme.colorScheme.primary.copy(alpha = 0.65f)
    } else {
        MaterialTheme.colorScheme.outline.copy(alpha = 0.14f)
    }

    val iconTint = if (isToggled) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }

    Card(
        modifier = modifier.rotate(rotationEnum.degrees),
        onClick = onToggle,
        shape = RoundedCornerShape(Dimens.CornerRadiusMedium),
        colors = CardDefaults.cardColors(
            containerColor = containerColor
        ),
        border = BorderStroke(1.dp, borderColor)
    ) {
        Row(
            modifier = Modifier.padding(
                horizontal = Dimens.PaddingMedium,
                vertical = Dimens.PaddingSmall
            ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            CounterIcon(
                iconType = counter.iconType,
                modifier = Modifier.size(Dimens.IconSizeDefault),
                tint = iconTint
            )
        }
    }
}

@Preview(name = "Counter Control Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun PreviewCounterControlButton() {
    DicelessTheme(darkTheme = true) {
        CounterControlButton(
            counter = CounterData(
                id = "first",
                iconType = CounterIconType.EXPERIENCE,
                value = 10
            )
        )
    }
}

@Preview(name = "Counter Control Light", uiMode = Configuration.UI_MODE_NIGHT_NO)
@Composable
fun PreviewCounterControlButtonInverted() {
    DicelessTheme(darkTheme = false) {
        CounterControlButton(
            counter = CounterData(
                id = "first",
                iconType = CounterIconType.EXPERIENCE,
                value = 0
            )
        )
    }
}

@Preview(name = "Counter Toggle Active (Dark)", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun PreviewCounterToggleButton() {
    DicelessTheme(darkTheme = true) {
        CounterControlButton(
            counter = CounterData(
                id = "first",
                iconType = CounterIconType.CITY_BLESS,
                toggleValue = true
            )
        )
    }
}

@Preview(name = "Counter Toggle Inactive (Light)", uiMode = Configuration.UI_MODE_NIGHT_NO)
@Composable
fun PreviewCounterToggleButtonInverted() {
    DicelessTheme(darkTheme = false) {
        CounterControlButton(
            counter = CounterData(
                id = "first",
                iconType = CounterIconType.CITY_BLESS,
                toggleValue = false
            )
        )
    }
}
