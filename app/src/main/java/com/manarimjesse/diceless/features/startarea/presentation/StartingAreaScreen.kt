package com.manarimjesse.diceless.features.startarea.presentation

import android.content.res.Configuration
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.manarimjesse.diceless.R
import com.manarimjesse.diceless.app.navigation.LocalNavigator
import com.manarimjesse.diceless.app.navigation.ResultStore
import com.manarimjesse.diceless.app.navigation.Route
import com.manarimjesse.diceless.core.designsystem.dimens.Dimens
import com.manarimjesse.diceless.core.designsystem.text.SplitStyleText
import com.manarimjesse.diceless.features.common.theme.DicelessTheme

@Composable
fun StartingAreaScreen(
    resultStore: ResultStore,
    viewModel: StartingAreaViewModel = hiltViewModel()
){
    val navigator = LocalNavigator.current

    StartingAreaContent(
        onContinue = {
            navigator.navigate(
                route = Route.BattleGrid
            )
        },
        onStartNewGame = {
            viewModel.startNewGame {
                navigator.navigate(
                    route = Route.BattleGrid
                )
            }
        },
        onHistory = {
            navigator.navigate(
                route = Route.HistoryArea
            )
        },
        onOptions = {
            navigator.navigate(
                route = Route.SettingsArea
            )
        }
    )
}

@Composable
fun StartingAreaContent(
    onContinue: () -> Unit = {},
    onStartNewGame: () -> Unit = {},
    onHistory: () -> Unit = {},
    onOptions: () -> Unit = {}
){
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(Dimens.PaddingExtraLarge),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier.fillMaxWidth()
            ) {
                // Top Logo Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(
                        modifier = Modifier.size(Dimens.IconSizeMedium),
                        painter = if (isSystemInDarkTheme()) {
                            painterResource(id = R.drawable.diceless_light_icon)
                        } else {
                            painterResource(id = R.drawable.diceless_dark_icon)
                        },
                        contentDescription = "DiceLess Logo",
                        contentScale = ContentScale.Fit
                    )
                    Spacer(modifier = Modifier.width(Dimens.SpacingSmall))
                    SplitStyleText(
                        mainText = "DICELESS",
                        highlightText = "LESS",
                        mainStyle = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Light,
                            letterSpacing = Dimens.LetterSpacingHigh,
                            fontSize = 22.sp
                        ),
                        highlightStyle = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = Dimens.LetterSpacingHigh,
                            fontSize = 22.sp
                        ),
                    )
                }

                Spacer(modifier = Modifier.height(Dimens.SpacingExtraLarge))

                // Header Info
                Text(
                    text = stringResource(R.string.start_area_subtitle_life_marker),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = Dimens.LetterSpacingMedium
                    ),
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(Dimens.SpacingExtraSmall))
                Text(
                    text = stringResource(R.string.start_area_title_ready_to_play),
                    style = MaterialTheme.typography.headlineLarge.copy(
                        fontWeight = FontWeight.Bold
                    ),
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(modifier = Modifier.height(Dimens.SpacingExtraSmall))
                Text(
                    text = stringResource(R.string.start_area_description_mark_life),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(Dimens.SpacingExtraLarge))

                // Continue Game Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(Dimens.CornerRadiusLarge),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSystemInDarkTheme()) {
                            Color(0xFF2A2820)
                        } else {
                            Color(0xFFFFFAED)
                        }
                    ),
                    border = BorderStroke(
                        width = 1.dp,
                        color = if (isSystemInDarkTheme()) {
                            Color(0xFF4A4530)
                        } else {
                            Color(0xFFF3E5AB)
                        }
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(Dimens.PaddingLarge)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                // Badge
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (isSystemInDarkTheme()) {
                                        Color(0xFF4A4530)
                                    } else {
                                        Color(0xFFFDF0CD)
                                    }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(6.dp)
                                                .clip(RoundedCornerShape(3.dp))
                                                .background(MaterialTheme.colorScheme.primary)
                                        )
                                        Spacer(modifier = Modifier.width(Dimens.SpacingSmall))
                                        Text(
                                            text = stringResource(R.string.start_area_badge_in_progress),
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 10.sp
                                            ),
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(Dimens.SpacingMedium))

                                Text(
                                    text = stringResource(R.string.start_area_card_title_resume_match),
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = MaterialTheme.colorScheme.onBackground
                                )

                                Spacer(modifier = Modifier.height(Dimens.SpacingExtraSmall))

                                Text(
                                    text = stringResource(R.string.start_area_card_desc_resume_match),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            // Decorative circle / icon
                            Box(
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(RoundedCornerShape(32.dp))
                                    .background(
                                        if (isSystemInDarkTheme()) Color(0xFF3A3525) else Color(0xFFF4E8C1)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Favorite,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(Dimens.IconSizeMedium)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(Dimens.SpacingLarge))

                        // Continue Button
                        Button(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(Dimens.CornerRadiusMedium),
                            onClick = onContinue,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(vertical = Dimens.PaddingExtraSmall),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.PlayArrow,
                                    contentDescription = null,
                                    modifier = Modifier.size(Dimens.IconSizeDefault)
                                )
                                Spacer(modifier = Modifier.width(Dimens.SpacingSmall))
                                Text(
                                    text = stringResource(R.string.start_area_button_continue_match),
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                                Spacer(modifier = Modifier.weight(1f))
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                    contentDescription = null,
                                    modifier = Modifier.size(Dimens.IconSizeDefault)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(Dimens.SpacingSmall))

                // New Game Outlined Button / Card
                OutlinedButton(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(Dimens.CornerRadiusDefault),
                    onClick = onStartNewGame,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = MaterialTheme.colorScheme.onBackground
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = Dimens.PaddingMedium),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.start_area_button_new_match),
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(Dimens.SpacingExtraLarge))

                // Shortcuts Section
                Text(
                    text = stringResource(R.string.start_area_header_shortcuts),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = Dimens.LetterSpacingMedium
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(Dimens.SpacingMedium))

                // Shortcut Item: History
                ShortcutItem(
                    icon = Icons.AutoMirrored.Filled.List,
                    title = stringResource(R.string.start_area_shortcut_history),
                    onClick = onHistory
                )

                Spacer(modifier = Modifier.height(Dimens.SpacingSmall))

                // Shortcut Item: Settings
                ShortcutItem(
                    icon = Icons.Default.Settings,
                    title = stringResource(R.string.start_area_shortcut_settings),
                    onClick = onOptions
                )
            }

            // Bottom indicator
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = Dimens.PaddingSmall),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .width(100.dp)
                        .height(4.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f))
                )
            }
        }
    }
}

@Composable
fun ShortcutItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(Dimens.CornerRadiusMedium),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.background.copy(alpha = 0.5f)
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.1f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Dimens.PaddingDefault),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(Dimens.CornerRadiusSmall))
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(Dimens.IconSizeDefault)
                )
            }
            Spacer(modifier = Modifier.width(Dimens.SpacingDefault))
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontWeight = FontWeight.Medium
                ),
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.weight(1f)
            )
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(Dimens.IconSizeDefault)
            )
        }
    }
}

@Preview(name = "Light", showBackground = true)
@Composable
fun PreviewStartingAreaScreenLight() {
    DicelessTheme(darkTheme = false) {
        StartingAreaContent()
    }
}

@Preview(name = "Dark", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun PreviewStartingAreaScreenDark() {
    DicelessTheme(darkTheme = true) {
        StartingAreaContent()
    }
}
