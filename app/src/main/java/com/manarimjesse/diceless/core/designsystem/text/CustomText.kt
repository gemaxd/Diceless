package com.manarimjesse.diceless.core.designsystem.text


import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString

@Composable
fun SplitStyleText(
    mainText: String,
    highlightText: String,
    mainStyle: TextStyle = MaterialTheme.typography.titleMedium,
    highlightStyle: TextStyle = MaterialTheme.typography.titleMedium
) {
    val annotatedText = buildAnnotatedString {
        val startIndex = mainText.indexOf(highlightText)

        append(mainText)

        if (startIndex != -1) {
            addStyle(
                style = highlightStyle.toSpanStyle(),
                start = startIndex,
                end = startIndex + highlightText.length
            )
        }
    }

    Text(
        text = annotatedText,
        style = mainStyle
    )
}