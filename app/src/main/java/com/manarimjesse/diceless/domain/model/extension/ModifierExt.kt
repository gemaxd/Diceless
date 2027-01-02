package com.manarimjesse.diceless.domain.model.extension

import com.manarimjesse.diceless.domain.model.enums.SchemeEnum
import com.manarimjesse.diceless.presentation.battlegrid.components.draggable.RotationZone
import com.manarimjesse.diceless.presentation.battlegrid.components.draggable.toDegrees

fun calculateRotation(
    schemeEnum: SchemeEnum,
    offsetX: Float,
    offsetY: Float,
    isPristine: Boolean,
    maxHeightPx: Float
): Float {
    if (isPristine) return RotationZone.PRISTINE.toDegrees()
    if (schemeEnum == SchemeEnum.SOLO) return RotationZone.PRISTINE.toDegrees()

    val topZoneThreshold = 0f
    val leftZoneThreshold = -5f

    return when (schemeEnum) {
        SchemeEnum.VERSUS_OPPOSITE -> {
            if (offsetY <= -topZoneThreshold) {
                RotationZone.OPPOSITE.toDegrees()
            } else {
                RotationZone.PRISTINE.toDegrees()
            }
        }

        SchemeEnum.TRIPLE_STANDARD -> {
            if (offsetY <= -topZoneThreshold) {
                if (offsetX <= -leftZoneThreshold) {
                    RotationZone.LEFT.toDegrees()
                } else {
                    RotationZone.RIGHT.toDegrees()
                }
            } else {
                RotationZone.PRISTINE.toDegrees()
            }
        }

        SchemeEnum.QUADRA_STANDARD -> {
            if (offsetY <= -topZoneThreshold) {
                if (offsetX <= -leftZoneThreshold) {
                    RotationZone.LEFT.toDegrees()
                } else {
                    RotationZone.RIGHT.toDegrees()
                }
            } else {
                if (offsetX <= -leftZoneThreshold) {
                    RotationZone.LEFT.toDegrees()
                } else {
                    RotationZone.RIGHT.toDegrees()
                }
            }
        }

        else -> RotationZone.PRISTINE.toDegrees()
    }
}
