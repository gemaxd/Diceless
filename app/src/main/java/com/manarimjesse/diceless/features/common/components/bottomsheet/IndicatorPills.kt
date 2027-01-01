package com.manarimjesse.diceless.features.common.components.bottomsheet

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.manarimjesse.diceless.R
import com.manarimjesse.diceless.features.common.theme.DicelessTheme

@Composable
fun IndicatorPill(
    text: String,
    icon: ImageVector
) {
    Surface(
        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f),
        shape = RoundedCornerShape(12.dp),
        border = CardDefaults.outlinedCardBorder(enabled = true),
        tonalElevation = 2.dp
    ) {
        Row(
            modifier = Modifier.padding(vertical = 6.dp, horizontal = 12.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                modifier = Modifier.size(16.dp),
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.inverseSurface
            )

            Spacer(modifier = Modifier.padding(horizontal = 4.dp))

            Text(
                text = text,
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun RestartIndicatorPill() {
    IndicatorPill(
        text = "REINICIAR",
        icon = Icons.Default.Refresh
    )
}

@Composable
fun LifeValuesIndicatorPill() {
    IndicatorPill(
        text = "DADOS DO JOGO",
        icon = Icons.Default.Favorite
    )
}

@Composable
fun HistoryIndicatorPill() {
    IndicatorPill(
        text = "HISTÓRICO",
        icon = Icons.Default.DateRange
    )
}

@Composable
fun SettingsIndicatorPill() {
    IndicatorPill(
        text = "CONFIGURAÇÕES",
        icon = Icons.Default.Settings
    )
}

@Composable
fun InfoIndicatorPill() {
    IndicatorPill(
        text = "INFORMAÇÕES",
        icon = Icons.Default.Info
    )
}

@Composable
fun UserIndicatorPill() {
    IndicatorPill(
        text = "USUÁRIOS",
        icon = Icons.Default.AccountCircle
    )
}

@Composable
fun DiceRollIndicatorPill() {
    val dice = ImageVector.vectorResource(id = R.drawable.d6_icon)

    IndicatorPill(
        text = "ROLAGEM",
        icon = dice
    )
}

@Preview(name = "Indicator Pill Light", uiMode = Configuration.UI_MODE_NIGHT_NO)
@Preview(name = "Indicator Pill Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun PreviewIndicatorPill(){
    DicelessTheme {
        Surface {
            Column(modifier = Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                RestartIndicatorPill()
                HistoryIndicatorPill()
                DiceRollIndicatorPill()
            }
        }
    }
}
