package com.manarimjesse.diceless.features.common.components.bottomsheet.containers

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.manarimjesse.diceless.domain.model.enums.SchemeEnum
import com.manarimjesse.diceless.features.battlegrid.mvi.BattleGridActions
import com.manarimjesse.diceless.features.battlegrid.viewmodel.BattleGridViewModel
import com.manarimjesse.diceless.features.common.theme.DicelessTheme
import com.manarimjesse.diceless.presentation.battlegrid.components.groupcomponent.scheme.SchemeView

@Composable
fun SchemeContainer(
    viewModel: BattleGridViewModel = hiltViewModel(),
    onDismiss: () -> Unit
){
    val uiState by viewModel.uiState.collectAsState()
    val selectedScheme = uiState.selectedScheme ?: SchemeEnum.SOLO
    val onAction = viewModel::onAction

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(max = 500.dp)
            .padding(24.dp),
        verticalArrangement = Arrangement.Top,
        horizontalAlignment = Alignment.Start
    ) {
        Text(
            text = "Selecione um esquema",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        Text(
            text = "Escolha um esquema entre os disponíveis para jogar",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        Spacer(modifier = Modifier.padding(4.dp))

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                SchemeView(
                    selectedScheme = selectedScheme,
                    schemeEnum = SchemeEnum.SOLO,
                    onSelectScheme = { scheme ->
                        onAction(BattleGridActions.OnUpdateScheme(scheme))
                        onDismiss.invoke()
                    }
                )
            }

            item {
                SchemeView(
                    selectedScheme = selectedScheme,
                    schemeEnum = SchemeEnum.VERSUS_OPPOSITE,
                    onSelectScheme = { scheme ->
                        onAction(BattleGridActions.OnUpdateScheme(scheme))
                        onDismiss.invoke()
                    }
                )
            }

            item {
                SchemeView(
                    selectedScheme = selectedScheme,
                    schemeEnum = SchemeEnum.TRIPLE_STANDARD,
                    onSelectScheme = { scheme ->
                        onAction(BattleGridActions.OnUpdateScheme(scheme))
                        onDismiss.invoke()
                    }
                )
            }

            item {
                SchemeView(
                    selectedScheme = selectedScheme,
                    schemeEnum = SchemeEnum.QUADRA_STANDARD,
                    onSelectScheme = { scheme ->
                        onAction(BattleGridActions.OnUpdateScheme(scheme))
                        onDismiss.invoke()
                    }
                )
            }
        }
    }
}

@Preview(name = "Scheme Container Light", uiMode = Configuration.UI_MODE_NIGHT_NO)
@Preview(name = "Scheme Container Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun PreviewSchemeContainer() {
    DicelessTheme {
        Surface {
            SchemeContainer(
                onDismiss = {}
            )
        }
    }
}
