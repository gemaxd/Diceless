package com.manarimjesse.diceless.features.settings.presentation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.manarimjesse.diceless.R
import com.manarimjesse.diceless.app.navigation.LocalNavigator
import com.manarimjesse.diceless.core.designsystem.dimens.Dimens
import com.manarimjesse.diceless.presentation.battlegrid.components.LifeSelectDynamicComponent
import com.manarimjesse.diceless.presentation.battlegrid.components.dialog.GenericDialog
import com.manarimjesse.diceless.presentation.battlegrid.components.life.CustomLifeInputter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val navigator = LocalNavigator.current
    val state by viewModel.state.collectAsState()
    val onAction = viewModel::onAction

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.Transparent
                    ),
                    navigationIcon = {
                        IconButton(
                            onClick = {
                                navigator.pop()
                            }
                        ) {
                            Icon(
                                modifier = Modifier.size(Dimens.IconSizeLarge),
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                                contentDescription = "Back"
                            )
                        }
                    },
                    title = {
                        Text(
                            text = stringResource(R.string.settings_top_bar_title),
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                )
            }
        ) { paddingValues ->
            SettingsContent(
                modifier = Modifier.padding(paddingValues),
                state = state,
                onAction = onAction
            )
        }
    }
}

@Composable
fun SettingsContent(
    modifier: Modifier = Modifier,
    state: SettingsState,
    onAction: (SettingsActions) -> Unit
) {
    var showCustomLifeInputter by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = Dimens.PaddingExtraLarge),
        verticalArrangement = Arrangement.spacedBy(Dimens.SpacingDefault)
    ) {
        if (showCustomLifeInputter) {
            GenericDialog(
                onDismiss = {
                    showCustomLifeInputter = false
                },
                content = {
                    CustomLifeInputter(
                        currentLife = state.startingLife.toString(),
                        onConfirmLife = { life ->
                            if (life.isNotBlank()) {
                                life.toIntOrNull()?.let {
                                    onAction(SettingsActions.OnStartingLifeChanged(it))
                                }
                            }
                            showCustomLifeInputter = false
                        }
                    )
                }
            )
        }

        Spacer(modifier = Modifier.height(Dimens.SpacingExtraSmall))

        Text(
            text = "PREFERÊNCIAS",
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Bold,
                letterSpacing = Dimens.LetterSpacingMedium
            ),
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = "Configurações do Jogo",
            style = MaterialTheme.typography.headlineMedium.copy(
                fontWeight = FontWeight.Bold
            ),
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            text = "Ajuste os valores padrão e regras para suas mesas.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(Dimens.SpacingSmall))

        // Starting Life Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(Dimens.CornerRadiusDefault),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant
            ),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
        ) {
            Column(
                modifier = Modifier.padding(Dimens.PaddingDefault),
                verticalArrangement = Arrangement.spacedBy(Dimens.SpacingMedium)
            ) {
                Text(
                    text = "Valores de vida",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold
                    ),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Escolha o valor de vida inicial padrão",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                LifeSelectDynamicComponent(
                    selectedLife = state.startingLife.toString(),
                    staticLifeClick = { life: String ->
                        life.toIntOrNull()?.let {
                            onAction(SettingsActions.OnStartingLifeChanged(it))
                        }
                    },
                    customLifeClick = {
                        showCustomLifeInputter = true
                    }
                )
            }
        }

        // Allow Self Commander Damage Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(Dimens.CornerRadiusDefault),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant
            ),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(Dimens.PaddingDefault),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Permitir dano a si mesmo",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold
                        ),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(Dimens.SpacingExtraSmall))
                    Text(
                        text = "Permite marcar dano de comandante a si próprio.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(modifier = Modifier.padding(Dimens.PaddingExtraSmall))
                Switch(
                    checked = state.allowSelfCommanderDamage,
                    onCheckedChange = {
                        onAction(SettingsActions.OnAllowSelfCommanderDamageChanged(it))
                    }
                )
            }
        }

        // Link Commander Damage to Life Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(Dimens.CornerRadiusDefault),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant
            ),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(Dimens.PaddingDefault),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Associar dano de commander",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold
                        ),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(Dimens.SpacingExtraSmall))
                    Text(
                        text = "Dano de comandante reduz a vida além de acumular o dano.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(modifier = Modifier.padding(Dimens.PaddingExtraSmall))
                Switch(
                    checked = state.linkCommanderDamageToLife,
                    onCheckedChange = {
                        onAction(SettingsActions.OnLinkCommanderDamageToLifeChanged(it))
                    }
                )
            }
        }
    }
}
