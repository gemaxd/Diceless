package com.manarimjesse.diceless.presentation.battlegrid.components.bottomsheet.containers

import android.content.res.Configuration
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.manarimjesse.diceless.presentation.battlegrid.components.LifeSelectDynamicComponent
import com.manarimjesse.diceless.presentation.battlegrid.components.dialog.GenericDialog
import com.manarimjesse.diceless.presentation.battlegrid.components.groupcomponent.settings.SettingsOption
import com.manarimjesse.diceless.presentation.battlegrid.components.groupcomponent.settings.SettingsOptionFreeContent
import com.manarimjesse.diceless.presentation.battlegrid.components.groupcomponent.settings.SettingsOptionHeader
import com.manarimjesse.diceless.presentation.battlegrid.components.groupcomponent.settings.SettingsOptionToggleControl
import com.manarimjesse.diceless.presentation.battlegrid.components.life.CustomLifeInputter
import com.manarimjesse.diceless.features.battlegrid.mvi.BattleGridActions
import com.manarimjesse.diceless.features.battlegrid.mvi.BattleGridState
import com.manarimjesse.diceless.features.battlegrid.viewmodel.BattleGridViewModel
import com.manarimjesse.diceless.features.common.theme.DicelessTheme

@Composable
fun SettingsContainer(
    viewModel: BattleGridViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    val onAction = viewModel::onAction

    SettingsContent(
        state = state,
        onAction = onAction
    )
}

@Composable
fun SettingsContent(
    state: BattleGridState,
    onAction: (BattleGridActions) -> Unit
) {
    var showCustomLifeInputter by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(max = 500.dp)
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        if (showCustomLifeInputter) {
            GenericDialog(
                onDismiss = {
                    showCustomLifeInputter = false
                },
                content = {
                    CustomLifeInputter(
                        currentLife = state.selectedStartingLife.toString(),
                        onConfirmLife = { life ->
                            onAction(BattleGridActions.OnStartingLifeChanged(life.toInt()))
                            showCustomLifeInputter = false
                        }
                    )
                }
            )
        }

        SettingsOption(
            header = {
                SettingsOptionHeader("Valores de vida")
            },
            content = {
                SettingsOptionFreeContent(
                    text = "Escolha um valor de vida padrão",
                    content = {
                        LifeSelectDynamicComponent(
                            selectedLife = state.selectedStartingLife.toString(),
                            staticLifeClick = { life ->
                                onAction(BattleGridActions.OnStartingLifeChanged(life.toInt()))
                            },
                            customLifeClick = {
                                showCustomLifeInputter = true
                            }
                        )
                    }
                )
            }
        )

        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

        SettingsOption(
            header = {
                SettingsOptionHeader("Permitir dano a si mesmo")
            },
            content = {
                SettingsOptionToggleControl(
                    isToggled = state.allowSelfCommanderDamage,
                    text = "Esse toggle permite que você marque dano a si mesmo",
                    onClick = {
                        onAction(
                            BattleGridActions.OnAllowSelfCommanderDamageChanged(
                                it
                            )
                        )
                    }
                )
            }
        )

        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

        SettingsOption(
            header = {
                SettingsOptionHeader("Associar dano de commander")
            },
            content = {
                SettingsOptionToggleControl(
                    isToggled = state.linkCommanderDamageToLife,
                    text = "Dano Commander reduz vida, alem de acumular o dano comum.",
                    onClick = {
                        onAction(
                            BattleGridActions.OnLinkCommanderDamageToLifeChanged(
                                it
                            )
                        )
                    }
                )
            }
        )
    }
}

@Preview(name = "Settings Container Light", uiMode = Configuration.UI_MODE_NIGHT_NO)
@Preview(name = "Settings Container Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun PreviewSettingsContainer() {
    DicelessTheme {
        Surface {
            SettingsContent(
                state = BattleGridState(),
                onAction = {}
            )
        }
    }
}
