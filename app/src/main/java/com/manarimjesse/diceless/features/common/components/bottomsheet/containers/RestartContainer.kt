package com.manarimjesse.diceless.features.common.components.bottomsheet.containers

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.manarimjesse.diceless.features.battlegrid.mvi.BattleGridActions
import com.manarimjesse.diceless.features.battlegrid.viewmodel.BattleGridViewModel
import com.manarimjesse.diceless.features.common.theme.DicelessTheme

@Composable
fun RestartContainer(
    viewModel: BattleGridViewModel = hiltViewModel(),
    onDismiss: () -> Unit
){
    val onAction = viewModel::onAction

    RestartContent(
        onAction = onAction,
        onDismiss = onDismiss
    )
}

@Composable
fun RestartContent(
    onAction: (BattleGridActions) -> Unit,
    onDismiss: () -> Unit
){
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        RestartContentBody(
            onConfirm = {
                onDismiss.invoke()
                onAction(BattleGridActions.OnRestart)
            }
        )
    }
}

@Composable
fun RestartContentBody(
    onConfirm: () -> Unit
){
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            modifier = Modifier
                .weight(1f)
                .padding(8.dp),
            imageVector = Icons.Default.Refresh,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary
        )

        Column(
            modifier = Modifier.weight(5f),
        ) {
            Text(
                text = "Reiniciar Partida",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.padding(2.dp))
            Text(
                text = "Reiniciar a partida apaga todo o progresso atual!",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        TextButton(
            modifier = Modifier.weight(1.5f),
            onClick = {
                onConfirm.invoke()
            }
        ) {
            Text("OK", color = MaterialTheme.colorScheme.primary)
        }
    }
}

@Preview(name = "Restart Container Light", uiMode = Configuration.UI_MODE_NIGHT_NO)
@Preview(name = "Restart Container Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun PreviewRestartContent(){
    DicelessTheme {
        Surface {
            RestartContent(
                onAction = {},
                onDismiss = {}
            )
        }
    }
}
