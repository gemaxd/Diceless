package com.manarimjesse.diceless.features.about.presentation

import android.content.res.Configuration
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.manarimjesse.diceless.R
import com.manarimjesse.diceless.app.navigation.LocalNavigator
import com.manarimjesse.diceless.core.designsystem.components.Accordion
import com.manarimjesse.diceless.core.designsystem.dimens.Dimens
import com.manarimjesse.diceless.domain.model.EvergreenRule
import com.manarimjesse.diceless.domain.model.RuleCategory
import com.manarimjesse.diceless.features.about.mvi.AboutActions
import com.manarimjesse.diceless.features.about.mvi.AboutState
import com.manarimjesse.diceless.features.about.viewmodel.AboutViewModel
import com.manarimjesse.diceless.features.common.theme.DicelessTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AboutScreen(
    viewModel: AboutViewModel = hiltViewModel()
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
                            text = stringResource(R.string.about_top_bar_title),
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                )
            },
            bottomBar = {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    tonalElevation = 8.dp
                ) {
                    NavigationBarItem(
                        selected = state.selectedTab == 0,
                        onClick = { onAction(AboutActions.SelectTab(0)) },
                        icon = { Icon(Icons.Default.Info, contentDescription = "Sobre nós") },
                        label = { Text("Sobre nós") }
                    )
                    NavigationBarItem(
                        selected = state.selectedTab == 1,
                        onClick = { onAction(AboutActions.SelectTab(1)) },
                        icon = { Icon(Icons.Default.Favorite, contentDescription = "Sobre o App") },
                        label = { Text("Sobre o App") }
                    )
                    NavigationBarItem(
                        selected = state.selectedTab == 2,
                        onClick = { onAction(AboutActions.SelectTab(2)) },
                        icon = { Icon(Icons.Default.Star, contentDescription = "Sobre o Jogo") },
                        label = { Text("Sobre o Jogo") }
                    )
                }
            }
        ) { paddingValues ->
            AboutContent(
                modifier = Modifier.padding(paddingValues),
                state = state
            )
        }
    }
}

@Composable
fun AboutContent(
    modifier: Modifier = Modifier,
    state: AboutState
) {
    AnimatedContent(
        targetState = state.selectedTab,
        transitionSpec = {
            fadeIn(animationSpec = tween(200)) togetherWith fadeOut(animationSpec = tween(200))
        },
        label = "aboutTabTransition",
        modifier = modifier.fillMaxSize()
    ) { tab ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Dimens.PaddingExtraLarge, vertical = Dimens.PaddingDefault),
            verticalArrangement = Arrangement.spacedBy(Dimens.SpacingDefault)
        ) {
            when (tab) {
                0 -> AboutUsTab()
                1 -> AboutAppTab()
                2 -> AboutGameTab(state.ruleCategories)
            }
        }
    }
}

@Composable
fun AboutUsTab() {
    Text(
        text = "SOBRE NÓS",
        style = MaterialTheme.typography.labelSmall.copy(
            fontWeight = FontWeight.Bold,
            letterSpacing = Dimens.LetterSpacingMedium
        ),
        color = MaterialTheme.colorScheme.primary
    )
    Text(
        text = "Quem somos e direitos",
        style = MaterialTheme.typography.headlineMedium.copy(
            fontWeight = FontWeight.Bold
        ),
        color = MaterialTheme.colorScheme.onBackground
    )

    Spacer(modifier = Modifier.height(Dimens.SpacingSmall))

    Text(
        text = "O Diceless é um projeto independente desenvolvido por entusiastas e jogadores apaixonados por Card Games. Nosso objetivo é criar ferramentas digitais limpas, fluidas e sem distrações para melhorar a experiência de mesa.",
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurface
    )

    Text(
        text = "Desenvolvemos este aplicativo de forma aberta e gratuita para a comunidade. Se você deseja apoiar o projeto financeiramente para nos ajudar com custos de manutenção, servidores e tempo de desenvolvimento, você pode contribuir através de doações voluntárias via PIX ou campanhas de apoio.",
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )

    Button(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(Dimens.CornerRadiusMedium),
        onClick = { /* TODO: PIX / Donation link */ },
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary
        )
    ) {
        Icon(
            imageVector = Icons.Default.Favorite,
            contentDescription = null,
            modifier = Modifier.size(Dimens.IconSizeDefault)
        )
        Spacer(modifier = Modifier.padding(horizontal = 4.dp))
        Text(
            text = stringResource(R.string.about_button_donate),
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Bold
            )
        )
    }

    Spacer(modifier = Modifier.height(Dimens.SpacingSmall))

    Text(
        text = "Avisos Legais & Direitos Autorais",
        style = MaterialTheme.typography.titleMedium.copy(
            fontWeight = FontWeight.Bold
        ),
        color = MaterialTheme.colorScheme.onBackground
    )

    Text(
        text = "Magic: The Gathering é uma marca registrada e detida pela Wizards of the Coast LLC, uma subsidiária da Hasbro, Inc. Este aplicativo é um utilitário independente criado por fãs e não possui qualquer afiliação, endosso, patrocínio ou aprovação oficial por parte da Wizards of the Coast.",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}

@Composable
fun AboutAppTab() {
    Text(
        text = "SOBRE O APLICATIVO",
        style = MaterialTheme.typography.labelSmall.copy(
            fontWeight = FontWeight.Bold,
            letterSpacing = Dimens.LetterSpacingMedium
        ),
        color = MaterialTheme.colorScheme.primary
    )
    Text(
        text = "Como o Diceless funciona",
        style = MaterialTheme.typography.headlineMedium.copy(
            fontWeight = FontWeight.Bold
        ),
        color = MaterialTheme.colorScheme.onBackground
    )

    Spacer(modifier = Modifier.height(Dimens.SpacingSmall))

    Text(
        text = "O Diceless foi concebido para ser o companheiro definitivo em mesas de Commander e outros formatos de Card Games. Ele substitui os marcadores de papel e dados soltos por uma interface digital intuitiva, responsiva e altamente personalizável.",
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurface
    )

    Text(
        text = "Entre os recursos principais, destacam-se o rastreamento individual de pontos de vida, marcadores dinâmicos, contagem de dano de comandante (com suporte a associações automáticas), histórico detalhado de todas as alterações da partida e a possibilidade de customizar o fundo de cada jogador com artes oficiais de cartas buscadas diretamente do Scryfall.",
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )

    Text(
        text = "O aplicativo conta com suporte a rotação de tela flexível (perfeito para mesas redondas ou retangulares), modos solo e multiplayer, além de uma arquitetura otimizada para consumir o mínimo de bateria e garantir máxima fluidez durante jogadas intensas.",
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}

@Composable
fun AboutGameTab(categories: List<RuleCategory>) {
    Text(
        text = "SOBRE O JOGO",
        style = MaterialTheme.typography.labelSmall.copy(
            fontWeight = FontWeight.Bold,
            letterSpacing = Dimens.LetterSpacingMedium
        ),
        color = MaterialTheme.colorScheme.primary
    )
    Text(
        text = "Magic: The Gathering & Regras",
        style = MaterialTheme.typography.headlineMedium.copy(
            fontWeight = FontWeight.Bold
        ),
        color = MaterialTheme.colorScheme.onBackground
    )

    Spacer(modifier = Modifier.height(Dimens.SpacingSmall))

    Text(
        text = "Magic: The Gathering é o primeiro e mais popular jogo de cartas colecionáveis (TCG) do mundo, criado por Richard Garfield e publicado pela Wizards of the Coast em 1993. Os jogadores assumem o papel de planeswalkers, lançando feitiços, invocando criaturas e usando artefatos para derrotar seus oponentes.",
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurface
    )

    Text(
        text = "O formato Commander (EDH) é um dos modos de jogo mais populares de Magic. Nele, cada jogador constrói um deck de 100 cartas liderado por uma criatura lendária específica chamada Comandante. O formato é conhecido por partidas multiplayer dinâmicas, políticas de mesa e jogadas épicas de grande escala.",
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )

    Spacer(modifier = Modifier.height(Dimens.SpacingDefault))

    // Render rule categories (parents) and their nested accordions
    categories.forEach { category ->
        Spacer(modifier = Modifier.height(Dimens.SpacingSmall))

        // Parent Title (Bold, larger font)
        Text(
            text = category.title,
            style = MaterialTheme.typography.titleLarge.copy(
                fontWeight = FontWeight.Bold
            ),
            color = MaterialTheme.colorScheme.onBackground
        )

        Spacer(modifier = Modifier.height(Dimens.SpacingExtraSmall))

        // Parent Description
        Text(
            text = category.description,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(Dimens.SpacingMedium))

        // Nested Accordions list
        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            category.rules.forEach { rule ->
                Accordion(title = rule.keyword) {
                    Text(
                        text = rule.explanation,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(Dimens.SpacingDefault))
    }
}

@Preview(name = "About Screen Light", uiMode = Configuration.UI_MODE_NIGHT_NO)
@Preview(name = "About Screen Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun PreviewAboutScreen() {
    DicelessTheme {
        Surface {
            AboutContent(
                state = AboutState(
                    selectedTab = 2,
                    ruleCategories = listOf(
                        RuleCategory(
                            title = "Evergreen",
                            description = "Mecânicas fundamentais.",
                            rules = listOf(
                                EvergreenRule("Flying", "Esta criatura só pode ser bloqueada por criaturas com voar ou alcance.")
                            )
                        )
                    )
                )
            )
        }
    }
}
