package com.manarimjesse.diceless.features.profile.list.presentation.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.AndroidUiModes.UI_MODE_NIGHT_NO
import androidx.compose.ui.tooling.preview.AndroidUiModes.UI_MODE_NIGHT_YES
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.manarimjesse.diceless.R
import com.manarimjesse.diceless.app.navigation.LocalNavigator
import com.manarimjesse.diceless.app.navigation.RESULT_CARD_SELECTED
import com.manarimjesse.diceless.app.navigation.RESULT_PLAYER_USED
import com.manarimjesse.diceless.app.navigation.ResultStore
import com.manarimjesse.diceless.core.designsystem.dimens.Dimens
import com.manarimjesse.diceless.domain.model.BackgroundProfileData
import com.manarimjesse.diceless.domain.model.PlayerData
import com.manarimjesse.diceless.domain.model.enums.PositionEnum
import com.manarimjesse.diceless.features.common.theme.DicelessTheme
import com.manarimjesse.diceless.features.common.theme.Typography
import com.manarimjesse.diceless.features.profile.list.mvi.ProfileImageListActions
import com.manarimjesse.diceless.features.profile.list.mvi.ProfileImageListResult
import com.manarimjesse.diceless.features.profile.list.mvi.ProfileListState
import com.manarimjesse.diceless.features.profile.list.presentation.viewmodel.ProfileImageListViewModel

@Composable
fun ProfileImageListScreen(
    resultStore: ResultStore,
    viewModel: ProfileImageListViewModel = hiltViewModel(),
    playerData: PlayerData
) {
    val navigator = LocalNavigator.current

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                is ProfileImageListResult.OnImageSelect -> {
                    resultStore.setResult(RESULT_CARD_SELECTED, event.backgroundProfile)
                    resultStore.setResult(RESULT_PLAYER_USED, event.playerData)
                    navigator.pop()
                }
            }
        }
    }

    ProfileImageListContent(
        state = viewModel.state,
        playerData = playerData,
        onUiEvent = viewModel::onAction,
        onBackClick = { navigator.pop() }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ProfileImageListContent(
    state: ProfileListState,
    playerData: PlayerData,
    onUiEvent: (ProfileImageListActions) -> Unit,
    onBackClick: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent
                ),
                navigationIcon = {
                    IconButton(
                        onClick = onBackClick
                    ) {
                        Icon(
                            modifier = Modifier.size(36.dp),
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                            contentDescription = "Back"
                        )
                    }
                },
                title = {
                    Text(
                        modifier = Modifier.padding(start = 24.dp),
                        text = "Escolha um Avatar",
                        style = Typography.titleLarge.copy(
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                }
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(paddingValues)
        ) {
            ProfileImageListBody(
                state = state,
                playerData = playerData,
                onUiEvent = onUiEvent,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

@Composable
private fun ProfileImageListBody(
    state: ProfileListState,
    playerData: PlayerData,
    onUiEvent: (ProfileImageListActions) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier) {
        when (state) {
            is ProfileListState.Idle -> {
                ProfileImageListIdleState(
                    modifier = Modifier.align(Alignment.Center)
                )
            }

            is ProfileListState.Loading -> {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center)
                )
            }

            is ProfileListState.Success -> {
                if (state.cards.isEmpty()) {
                    ProfileImageListEmptyState(
                        modifier = Modifier.align(Alignment.Center)
                    )
                } else {
                    ProfileImageListSuccessState(
                        state = state,
                        playerData = playerData,
                        onUiEvent = onUiEvent,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }

            is ProfileListState.Error -> {
                ProfileImageListErrorState(
                    message = state.message,
                    modifier = Modifier.align(Alignment.Center)
                )
            }
        }
    }
}

@Composable
private fun ProfileImageListIdleState(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Default.AccountCircle,
            contentDescription = null,
            modifier = Modifier.size(64.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
        )
        Spacer(modifier = Modifier.size(12.dp))
        Text(
            text = "Loading saved profile images...",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun ProfileImageListEmptyState(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Default.AccountCircle,
            contentDescription = null,
            modifier = Modifier.size(64.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
        )
        Spacer(modifier = Modifier.size(12.dp))
        Text(
            text = "No saved profile images found",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun ProfileImageListErrorState(
    message: String,
    modifier: Modifier = Modifier
) {
    Text(
        text = message,
        color = MaterialTheme.colorScheme.error,
        style = MaterialTheme.typography.bodyLarge,
        textAlign = TextAlign.Center,
        modifier = modifier.padding(24.dp)
    )
}

@Composable
private fun ProfileImageListSuccessState(
    state: ProfileListState.Success,
    playerData: PlayerData,
    onUiEvent: (ProfileImageListActions) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(state.cards) { profile ->
                ProfileImageListItem(
                    playerData = playerData,
                    profile = profile,
                    onUiEvent = onUiEvent
                )
            }
        }

        // Top and bottom gradient overlay for smooth visual blending
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    brush = Brush.verticalGradient(
                        colorStops = arrayOf(
                            0f to MaterialTheme.colorScheme.background,
                            0.1f to Color.Transparent,
                            0.9f to Color.Transparent,
                            1.0f to MaterialTheme.colorScheme.background
                        ),
                        startY = 0f,
                        endY = Float.POSITIVE_INFINITY
                    )
                )
        )
    }
}

@Composable
private fun ProfileImageListItem(
    playerData: PlayerData,
    profile: BackgroundProfileData,
    onUiEvent: (ProfileImageListActions) -> Unit
) {
    val imageUrl = profile.imageUri

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        val isSimpleAvatar : Boolean = profile.cardName == "NONE"
        val aspect = if(isSimpleAvatar) 10f else 1.4f
        val avatarName = if (isSimpleAvatar) "colored" else profile.cardName

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .clip(RoundedCornerShape(16.dp))
        ) {
            AsyncImage(
                model = imageUrl,
                contentDescription = avatarName,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(aspect)
                    .clickable {
                        onUiEvent(
                            ProfileImageListActions.OnProfileImageSelected(
                                playerData = playerData,
                                backgroundProfileData = profile
                            )
                        )
                    },
                contentScale = ContentScale.Crop
            )

            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                if (!isSimpleAvatar) MaterialTheme.colorScheme.background.copy(alpha = 0.7f) else Color(profile.backgroundColor),
                                Color(profile.backgroundColor),
                                if (!isSimpleAvatar) MaterialTheme.colorScheme.background.copy(alpha = 0.7f) else Color(profile.backgroundColor)
                            ),
                            startY = 0f,
                            endY = Float.POSITIVE_INFINITY
                        )
                    )
            )

            Text(
                text = avatarName,
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(all = 12.dp)
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewProfileImageListContent() {
    DicelessTheme(darkTheme = false) {
        ProfileImageListContent(
            state = ProfileListState.Success(
                cards = listOf(
                    BackgroundProfileData(
                        id = "1",
                        imageUri = ""
                    ),
                    BackgroundProfileData(
                        id = "2",
                        cardName = "Black Lotus",
                        imageUri = ""
                    )
                )
            ),
            playerData = PlayerData(
                playerPosition = PositionEnum.PLAYER_ONE,
                name = "Teste"
            ),
            onUiEvent = {},
            onBackClick = {}
        )
    }
}

@Preview(name = "Loading Light", uiMode = UI_MODE_NIGHT_NO, showBackground = true)
@Composable
fun PreviewProfileImageListContentLoading() {
    DicelessTheme(darkTheme = false) {
        ProfileImageListContent(
            state = ProfileListState.Loading,
            playerData = PlayerData(
                playerPosition = PositionEnum.PLAYER_ONE,
                name = "Teste"
            ),
            onUiEvent = {},
            onBackClick = {}
        )
    }
}

@Preview(name = "Error Dark", uiMode = UI_MODE_NIGHT_YES, showBackground = true)
@Composable
fun PreviewProfileImageListContentError() {
    DicelessTheme(darkTheme = true) {
        ProfileImageListContent(
            state = ProfileListState.Error("Erro ao carregar imagens salvas"),
            playerData = PlayerData(
                playerPosition = PositionEnum.PLAYER_ONE,
                name = "Teste"
            ),
            onUiEvent = {},
            onBackClick = {}
        )
    }
}
