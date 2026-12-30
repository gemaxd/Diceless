package com.manarimjesse.diceless.domain.model

import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import com.manarimjesse.diceless.R
import kotlinx.serialization.Serializable

@Serializable
data class CounterData(
    val id: String,
    @Serializable val iconType: CounterIconType,
    var toggleValue: Boolean? = null,
    var value: Int? = null,
    var isSelected: Boolean = false,
    var isCritical: Boolean = false
){
    fun isToggle() = this.toggleValue != null
    fun hasSomeValue() = this.value?.let { it > 1 } ?: false
}

enum class CounterIconType {
    BLACK,
    BLUE,
    CITY_BLESS,
    EXPERIENCE,
    GREEN,
    RAD,
    RED,
    STORM,
    UNCOLLORED,
    WHITE
}

@Composable
fun CounterIcon(
    iconType: CounterIconType,
    modifier: Modifier = Modifier,
    tint: Color = Color.Unspecified
) {
    val drawableRes = when (iconType) {
        CounterIconType.BLACK -> R.drawable.black
        CounterIconType.BLUE -> R.drawable.blue
        CounterIconType.CITY_BLESS -> R.drawable.city_bless
        CounterIconType.EXPERIENCE -> R.drawable.experience
        CounterIconType.GREEN -> R.drawable.green
        CounterIconType.RAD -> R.drawable.rad
        CounterIconType.RED -> R.drawable.red
        CounterIconType.STORM -> R.drawable.storm
        CounterIconType.UNCOLLORED -> R.drawable.uncollored
        CounterIconType.WHITE -> R.drawable.white
    }

    Icon(
        painter = painterResource(id = drawableRes),
        contentDescription = null,
        modifier = modifier,
        tint = tint
    )
}

fun getDefaultCounterData() =
    mutableStateListOf(
        CounterData(id = "city_bless", iconType = CounterIconType.CITY_BLESS, toggleValue = true, isSelected = true),
        CounterData(id = "experience", iconType = CounterIconType.EXPERIENCE, value = 1),
        CounterData(id = "rad", iconType = CounterIconType.RAD, toggleValue = true, value = 1),
        CounterData(id = "storm", iconType = CounterIconType.STORM, value = 1),
        CounterData(id = "black", iconType = CounterIconType.BLACK, toggleValue = true, value = 1),
        CounterData(id = "blue", iconType = CounterIconType.BLUE, value = 1),
        CounterData(id = "uncollored", iconType = CounterIconType.UNCOLLORED, toggleValue = true, value = 1),
        CounterData(id = "green", iconType = CounterIconType.GREEN, value = 1),
        CounterData(id = "red", iconType = CounterIconType.RED, value = 1),
        CounterData(id = "white", iconType = CounterIconType.WHITE, value = 1),
    )
