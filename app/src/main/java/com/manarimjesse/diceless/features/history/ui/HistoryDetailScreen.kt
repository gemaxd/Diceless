package com.manarimjesse.diceless.features.history.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.hilt.navigation.compose.hiltViewModel
import com.manarimjesse.diceless.R
import com.manarimjesse.diceless.core.designsystem.dimens.Dimens
import com.manarimjesse.diceless.features.history.components.MatchHistoryContent
import com.manarimjesse.diceless.features.history.components.MatchHistorySkeleton
import com.manarimjesse.diceless.features.history.mvi.MatchHistoryActions
import com.manarimjesse.diceless.features.history.mvi.MatchHistoryState
import com.manarimjesse.diceless.app.navigation.LocalNavigator

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryDetailScreen(
    matchId: Long,
    matchHistoryViewModel: MatchHistoryViewModel = hiltViewModel()
) {
    val navigator = LocalNavigator.current
    val state by matchHistoryViewModel.state.collectAsState()
    val onUiEvent = matchHistoryViewModel::onAction

    LaunchedEffect(Unit) {
        onUiEvent(MatchHistoryActions.OnLoadHistoryById(matchId))
    }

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
                            text = stringResource(R.string.history_detail_top_bar_title),
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                )
            }
        ) { paddingValues ->
            HistoryDetailContent(
                modifier = Modifier.padding(paddingValues = paddingValues),
                state = state
            )
        }
    }
}

@Composable
fun HistoryDetailContent(
    modifier: Modifier = Modifier,
    state: MatchHistoryState
){
    when {
        state.isLoading -> {
            MatchHistorySkeleton()
        }

        state.matchData != null -> {
            MatchHistoryContent(
                modifier = modifier,
                matchData = state.matchData,
                histories = state.currentHistories
            )
        }
    }
}
