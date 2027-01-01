package com.manarimjesse.diceless.features.common.components.bottomsheet

import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp


@ExperimentalMaterial3Api
@Composable
fun GenericBottomSheet(
    sheetState: SheetState,
    onDismiss: () -> Unit,
    content: @Composable (dismiss: () -> Unit) -> Unit,
    indicators: @Composable () -> Unit = {}
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        tonalElevation = 8.dp,
        containerColor = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurface,
        dragHandle = {
            BottomSheetDefaults.DragHandle()
        }
    ) {
        indicators.invoke()

        content { onDismiss() }
    }
}