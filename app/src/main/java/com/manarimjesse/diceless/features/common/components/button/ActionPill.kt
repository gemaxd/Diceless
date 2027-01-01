package com.manarimjesse.diceless.features.common.components.button

import android.content.res.Configuration
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.manarimjesse.diceless.core.designsystem.dimens.Dimens
import com.manarimjesse.diceless.features.common.theme.DicelessTheme

@Composable
fun ActionPill(
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    icon: @Composable () -> Unit,
    text: String
) {
    Surface(
        modifier = modifier
            .clickable { onClick.invoke() },
        shape = RoundedCornerShape(Dimens.CornerRadiusMedium),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
        shadowElevation = 4.dp,
        tonalElevation = 2.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            icon()
            Spacer(modifier = Modifier.padding(4.dp))

            Text(
                text = text,
                color = MaterialTheme.colorScheme.onSurface,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium)
            )
        }
    }
}

@Composable
fun ActionPill(
    onClick: () -> Unit,
    icon: ImageVector,
    text: String
) {
    ActionPill(
        onClick = onClick,
        icon = {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
        },
        text = text
    )
}

@Preview(name = "Action Pill Light", uiMode = Configuration.UI_MODE_NIGHT_NO)
@Preview(name = "Action Pill Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun PreviewActionPill() {
    DicelessTheme {
        Surface {
            Column(modifier = Modifier.padding(16.dp)) {
                ActionPill(
                    onClick = {},
                    text = "Card Search",
                    icon = Icons.Default.Search
                )
            }
        }
    }
}
