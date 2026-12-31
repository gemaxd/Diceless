package com.manarimjesse.diceless.domain.model.extension

import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.manarimjesse.diceless.R
import com.manarimjesse.diceless.domain.model.MenuItem
import com.manarimjesse.diceless.domain.model.enums.MenuItemEnum

fun MenuItem.getIconButton(): MenuItem = apply {
    icon = {
        MiddleMenuActionIcon(menuItem = this)
    }
}

@Composable
private fun MiddleMenuActionIcon(menuItem: MenuItem) {
    val iconColor = MaterialTheme.colorScheme.onSurface
    val iconModifier = Modifier.size(22.dp)

    IconButton(
        modifier = Modifier.size(40.dp),
        onClick = { menuItem.action.invoke() }
    ) {
        when (menuItem.menuItemEnum) {
            MenuItemEnum.HISTORY -> {
                Icon(
                    modifier = iconModifier,
                    imageVector = Icons.AutoMirrored.Filled.List,
                    contentDescription = stringResource(R.string.middle_menu_history_cd),
                    tint = iconColor
                )
            }

            MenuItemEnum.SETTINGS -> {
                Icon(
                    modifier = iconModifier,
                    imageVector = Icons.Outlined.Settings,
                    contentDescription = stringResource(R.string.middle_menu_settings_cd),
                    tint = iconColor
                )
            }

            MenuItemEnum.RESTART -> {
                Icon(
                    modifier = iconModifier,
                    imageVector = Icons.Outlined.Refresh,
                    contentDescription = stringResource(R.string.middle_menu_restart_cd),
                    tint = iconColor
                )
            }

            MenuItemEnum.SCHEMES -> {
                Icon(
                    modifier = iconModifier,
                    painter = painterResource(R.drawable.ic_layout_grid),
                    contentDescription = stringResource(R.string.middle_menu_schemes_cd),
                    tint = iconColor
                )
            }
        }
    }
}
