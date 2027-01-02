package com.manarimjesse.diceless.app.navigation

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import androidx.savedstate.serialization.SavedStateConfiguration
import com.manarimjesse.diceless.features.about.presentation.AboutScreen
import com.manarimjesse.diceless.features.battlegrid.presentation.BattleGridScreen
import com.manarimjesse.diceless.features.history.ui.HistoryDetailScreen
import com.manarimjesse.diceless.features.history.ui.HistoryScreen
import com.manarimjesse.diceless.features.profile.list.presentation.screen.ProfileImageListScreen
import com.manarimjesse.diceless.features.search.screens.ProfileImageSearchScreen
import com.manarimjesse.diceless.features.settings.presentation.SettingsScreen
import com.manarimjesse.diceless.features.startarea.presentation.StartingAreaScreen
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic

@ExperimentalMaterial3Api
@Composable
fun NavigationRoot(modifier: Modifier = Modifier) {
    val backStack: NavBackStack<NavKey> = rememberNavBackStack(
        configuration = SavedStateConfiguration {
            serializersModule = SerializersModule {
                polymorphic(NavKey::class) {
                    subclass(Route.StartingArea::class, Route.StartingArea.serializer())
                    subclass(Route.BattleGrid::class, Route.BattleGrid.serializer())
                    subclass(Route.HistoryArea::class, Route.HistoryArea.serializer())
                    subclass(Route.HistoryDetail::class, Route.HistoryDetail.serializer())
                    subclass(Route.ProfileImageSearch::class, Route.ProfileImageSearch.serializer())
                    subclass(Route.ProfileImageList::class, Route.ProfileImageList.serializer())
                    subclass(Route.SettingsArea::class, Route.SettingsArea.serializer())
                    subclass(Route.AboutArea::class, Route.AboutArea.serializer())
                }
            }

        },
         Route.StartingArea
    )

    val navigator = remember {
        Navigator(backStack)
    }
    val resultStore = rememberResultStore()

    CompositionLocalProvider(
        LocalNavigator provides navigator
    ) {
        NavDisplay(
            modifier = modifier,
            backStack = backStack,
            entryDecorators = listOf(
                rememberSaveableStateHolderNavEntryDecorator(),
                rememberViewModelStoreNavEntryDecorator()
            ),
            entryProvider = { key ->
                when(key) {
                    is Route.StartingArea -> {
                        NavEntry(key) {
                            StartingAreaScreen()
                        }
                    }
                    is Route.BattleGrid -> {
                        NavEntry(key) {
                            BattleGridScreen(
                                resultStore = resultStore
                            )
                        }
                    }
                    is Route.HistoryArea -> {
                        NavEntry(key) {
                            HistoryScreen()
                        }
                    }
                    is Route.HistoryDetail -> {
                        NavEntry(key) {
                            HistoryDetailScreen(
                                matchId = key.matchId
                            )
                        }
                    }
                    is Route.ProfileImageSearch -> {
                        NavEntry(key) {
                            ProfileImageSearchScreen(
                                resultStore = resultStore,
                                playerData = key.playerData,
                            )
                        }
                    }
                    is Route.ProfileImageList -> {
                        NavEntry(key) {
                            ProfileImageListScreen(
                                resultStore = resultStore,
                                playerData = key.playerData,
                            )
                        }
                    }
                    is Route.SettingsArea -> {
                        NavEntry(key) {
                            SettingsScreen()
                        }
                    }
                    is Route.AboutArea -> {
                        NavEntry(key) {
                            AboutScreen()
                        }
                    }
                    else -> error("Unknown NavKey: $key")
                }
            }
        )
    }
}
