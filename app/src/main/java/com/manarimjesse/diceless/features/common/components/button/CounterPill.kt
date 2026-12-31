package com.manarimjesse.diceless.features.common.components.button

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.manarimjesse.diceless.domain.model.CounterData
import com.manarimjesse.diceless.domain.model.CounterIcon
import com.manarimjesse.diceless.domain.model.CounterIconType
import com.manarimjesse.diceless.features.common.theme.InterFont

@Composable
fun CounterPill(
    counterData: CounterData,
    onClick: () -> Unit = {}
) {
    val isActive = counterData.isActive()

    val containerAlpha = if (isActive) 0.5f else 0.15f
    val contentColor = if (isActive) Color.White else Color.Gray

    Card(
        onClick = onClick,
        modifier = Modifier.padding(8.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.Gray.copy(alpha = containerAlpha)
        )
    ) {
        Row (
            modifier = Modifier.padding(8.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            CounterIcon(
                iconType = counterData.iconType,
                modifier = Modifier
                    .padding(2.dp)
                    .size(18.dp),
                tint = contentColor
            )

            if (counterData.isToggle().not() && counterData.hasSomeValue()){
                Spacer(modifier = Modifier.padding(2.dp))
            }

            counterData.value?.let { value ->
                if (value > 0){
                    Text(
                        text = value.toString(),
                        fontFamily = InterFont,
                        fontWeight = if (isActive) FontWeight.Bold else FontWeight.Normal,
                        fontSize = 18.sp,
                        style = androidx.compose.material3.LocalTextStyle.current.copy(
                            fontFeatureSettings = "tnum"
                        ),
                        color = contentColor
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun CounterPillPreview(){
    CounterPill(
        counterData = CounterData(
            iconType = CounterIconType.CITY_BLESS,
            id = "",
            value = 2
        )
    )
}

@Preview(showBackground = true)
@Composable
fun CounterPillInactivePreview(){
    CounterPill(
        counterData = CounterData(
            iconType = CounterIconType.CITY_BLESS,
            id = "",
            toggleValue = false
        )
    )
}

@Preview(showBackground = true)
@Composable
fun CounterPillInactiveValuePreview(){
    CounterPill(
        counterData = CounterData(
            iconType = CounterIconType.CITY_BLESS,
            id = "",
            value = 0
        )
    )
}
