package com.manarimjesse.diceless.features.search.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.AndroidUiModes.UI_MODE_NIGHT_NO
import androidx.compose.ui.tooling.preview.AndroidUiModes.UI_MODE_NIGHT_YES
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.manarimjesse.diceless.app.navigation.LocalNavigator
import com.manarimjesse.diceless.app.navigation.Navigator
import com.manarimjesse.diceless.app.navigation.RESULT_CARD_SELECTED
import com.manarimjesse.diceless.app.navigation.RESULT_PLAYER_USED
import com.manarimjesse.diceless.app.navigation.ResultStore
import com.manarimjesse.diceless.core.designsystem.text.DiceLessTextStyle.TitleText
import com.manarimjesse.diceless.domain.model.ImageUris
import com.manarimjesse.diceless.domain.model.PlayerData
import com.manarimjesse.diceless.domain.model.ScryfallCard
import com.manarimjesse.diceless.domain.model.enums.PositionEnum
import com.manarimjesse.diceless.domain.model.getBestImageUrl
import com.manarimjesse.diceless.domain.model.toBackgroundProfile
import com.manarimjesse.diceless.features.common.theme.DicelessTheme
import com.manarimjesse.diceless.features.common.theme.Typography
import com.manarimjesse.diceless.features.search.mvi.ProfileImageSearchActions
import com.manarimjesse.diceless.features.search.mvi.ProfileImageSearchListState
import com.manarimjesse.diceless.features.search.mvi.ProfileImageSearchListStatus
import com.manarimjesse.diceless.features.search.viewmodel.ProfileImageSearchViewModel

@Composable
fun ProfileImageSearchScreen(
    resultStore: ResultStore,
    viewModel: ProfileImageSearchViewModel = hiltViewModel(),
    playerData: PlayerData
) {
    val listState by viewModel.uiState.collectAsStateWithLifecycle()
    val navigator = LocalNavigator.current

    ProfileImageSearchContent(
        resultStore = resultStore,
        listState = listState,
        onUiEvent = viewModel::onAction,
        playerData = playerData,
        onBackClick = {
            navigator.pop()
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ProfileImageSearchContent(
    resultStore: ResultStore,
    listState: ProfileImageSearchListState,
    onUiEvent: (ProfileImageSearchActions) -> Unit,
    playerData: PlayerData,
    onBackClick: () -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }

    BackHandler(enabled = listState.isFocusedSearch) {
        onUiEvent(ProfileImageSearchActions.OnSearchQueryChanged(searchQuery))
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent
                ),
                navigationIcon = {
                    IconButton(
                        onClick = {
                            if (listState.isFocusedSearch) {
                                onUiEvent(ProfileImageSearchActions.OnSearchQueryChanged(searchQuery))
                            } else {
                                onBackClick.invoke()
                            }
                        }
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
                        text = "Procure uma imagem",
                        style = Typography.titleLarge.copy(
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(paddingValues)
        ) {
            ProfileImageSearchTextField(
                searchQuery = searchQuery,
                onQueryChanged = { query ->
                    searchQuery = query
                    onUiEvent(ProfileImageSearchActions.OnSearchQueryChanged(query))
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 8.dp)
            )

            if (listState.listStatus == ProfileImageSearchListStatus.Success && listState.cards.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 36.dp, vertical = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Resultados",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "${listState.cards.size} imagens",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                ProfileImageSearchBody(
                    resultStore = resultStore,
                    listState = listState,
                    onUiEvent = onUiEvent,
                    playerData = playerData,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}

@Composable
private fun ProfileImageSearchBody(
    resultStore: ResultStore,
    listState: ProfileImageSearchListState,
    onUiEvent: (ProfileImageSearchActions) -> Unit,
    playerData: PlayerData,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier) {
        when (listState.listStatus) {
            ProfileImageSearchListStatus.Idle -> {
                ProfileImageSearchIdleState(
                    modifier = Modifier.align(Alignment.Center)
                )
            }

            ProfileImageSearchListStatus.Loading -> {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center)
                )
            }

            ProfileImageSearchListStatus.Success -> {
                ProfileImageSearchSuccessState(
                    resultStore = resultStore,
                    listState = listState,
                    onUiEvent = onUiEvent,
                    playerData = playerData,
                    modifier = Modifier.fillMaxSize()
                )
            }

            ProfileImageSearchListStatus.Error -> {
                ProfileImageSearchErrorState(
                    message = listState.message ?: "An unexpected error occurred",
                    modifier = Modifier.align(Alignment.Center)
                )
            }
        }
    }
}

@Composable
private fun ProfileImageSearchIdleState(modifier: Modifier = Modifier) {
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
            text = "Search for a card to select a profile image",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun ProfileImageSearchErrorState(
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
private fun ProfileImageSearchSuccessState(
    resultStore: ResultStore,
    listState: ProfileImageSearchListState,
    onUiEvent: (ProfileImageSearchActions) -> Unit,
    playerData: PlayerData,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            itemsIndexed(
                items = listState.cards,
                key = { _, card -> card.cardId }
            ) { _, card ->
                ProfileImageCardItem(
                    resultStore = resultStore,
                    playerData = playerData,
                    card = card,
                    onUiEvent = onUiEvent,
                    isFocusedSearch = listState.isFocusedSearch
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
private fun ProfileImageCardItem(
    resultStore: ResultStore,
    playerData: PlayerData,
    card: ScryfallCard,
    onUiEvent: (ProfileImageSearchActions) -> Unit,
    isFocusedSearch: Boolean
) {
    val navigator = LocalNavigator.current
    val imageUrl = card.getBestImageUrl().takeIf { it.isNotBlank() }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (imageUrl != null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .border(
                        width = 1.dp,
                        color = MaterialTheme.colorScheme.surfaceDim,
                        shape = RoundedCornerShape(16.dp)
                    ),
                contentAlignment = Alignment.BottomCenter
            ) {
                AsyncImage(
                    model = imageUrl,
                    contentDescription = card.name,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1.4f)
                        .clickable {
                            resultStore.setResult(RESULT_CARD_SELECTED, card.toBackgroundProfile())
                            resultStore.setResult(RESULT_PLAYER_USED, playerData)
                            navigator.pop()
                        },
                    contentScale = ContentScale.Crop
                )

                // Gradient overlay over card image
                Column(
                    modifier = Modifier
                        .background(
                            color = MaterialTheme.colorScheme.surface
                        )
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Row {
                        //nome da carta
                        Text(
                            text = card.name,
                            style = TitleText,
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ){
                        //nome do artista
                        Row {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = "Artist Icon",
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.size(4.dp))
                            Text(
                                text = card.artistName ?: "Unknown artist",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                        //ação
                        if (!isFocusedSearch) {
                            TextButton (
                                shape = RoundedCornerShape(10.dp),
                                onClick = {
                                    onUiEvent(ProfileImageSearchActions.OnLoadAllPrints(card.printsSearchUri))
                                }
                            ) {
                                Text(
                                    text = "Mais impressões",
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }
        } else {
            Box(
                modifier = Modifier
                    .size(120.dp)
                    .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.AccountCircle,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun ProfileImageSearchTextField(
    searchQuery: String,
    onQueryChanged: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    TextField(
        modifier = modifier,
        value = searchQuery,
        onValueChange = onQueryChanged,
        placeholder = { Text("Nome do card") },
        leadingIcon = {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        },
        singleLine = true,
        shape = RoundedCornerShape(12.dp),
        colors = TextFieldDefaults.colors(
            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
            focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
            unfocusedIndicatorColor = Color.Transparent,
            focusedIndicatorColor = Color.Transparent,
            unfocusedPlaceholderColor = MaterialTheme.colorScheme.onSurfaceVariant,
            focusedTextColor = MaterialTheme.colorScheme.onSurface,
            unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
            focusedPlaceholderColor = MaterialTheme.colorScheme.primary
        ),
        textStyle = TextStyle(
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium
        )
    )
}

@Preview(showBackground = true)
@Composable
fun PreviewProfileImageSearchContent() {
    DicelessTheme(darkTheme = false) {
        CompositionLocalProvider(
            LocalNavigator provides Navigator(mutableListOf())
        ) {
            ProfileImageSearchContent(
                resultStore = ResultStore(),
                listState = ProfileImageSearchListState(),
                onUiEvent = {},
                playerData = PlayerData(
                    playerPosition = PositionEnum.PLAYER_ONE,
                    name = "Teste"
                ),
                onBackClick = {}
            )
        }
    }
}

@Preview(name = "Loading Light", uiMode = UI_MODE_NIGHT_NO, showBackground = true)
@Composable
fun PreviewProfileImageSearchContentLoading() {
    DicelessTheme(darkTheme = false) {
        CompositionLocalProvider(
            LocalNavigator provides Navigator(mutableListOf())
        ) {
            ProfileImageSearchContent(
                resultStore = ResultStore(),
                listState = ProfileImageSearchListState(
                    listStatus = ProfileImageSearchListStatus.Loading
                ),
                onUiEvent = {},
                playerData = PlayerData(
                    playerPosition = PositionEnum.PLAYER_ONE,
                    name = "Teste"
                ),
                onBackClick = {}
            )
        }
    }
}

@Preview(name = "Error Dark", uiMode = UI_MODE_NIGHT_YES, showBackground = true)
@Composable
fun PreviewProfileImageSearchContentError() {
    DicelessTheme(darkTheme = true) {
        CompositionLocalProvider(
            LocalNavigator provides Navigator(mutableListOf())
        ) {
            ProfileImageSearchContent(
                resultStore = ResultStore(),
                listState = ProfileImageSearchListState(
                    listStatus = ProfileImageSearchListStatus.Error,
                    message = "Erro ao buscar imagem"
                ),
                onUiEvent = {},
                playerData = PlayerData(
                    playerPosition = PositionEnum.PLAYER_ONE,
                    name = "Teste"
                ),
                onBackClick = {}
            )
        }
    }
}

@Preview(name = "Loading Light", uiMode = UI_MODE_NIGHT_NO, showBackground = true)
@Composable
private fun PreviewProfileImageCardItem(){
    DicelessTheme {
        CompositionLocalProvider(
            LocalNavigator provides Navigator(mutableListOf())
        ) {
            ProfileImageCardItem(
                resultStore = ResultStore(),
                playerData = PlayerData(
                    playerPosition = PositionEnum.PLAYER_ONE,
                    name = "Teste"
                ),
                card = ScryfallCard(
                    name = "Teste name",
                    cardId = "1",
                    artistName = "Jessé Manarim",
                    imageUris = ImageUris(
                        artCrop = "teste",
                        small = "",
                        normal = "",
                        large = "",
                        png = "",
                        borderCrop = "",
                    ),
                    cardFaces = emptyList()
                ),
                onUiEvent = {},
                isFocusedSearch = false
            )
        }
    }
}
