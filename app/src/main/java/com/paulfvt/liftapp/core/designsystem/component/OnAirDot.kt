package com.paulfvt.liftapp.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.produceState
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.MotionDurationScale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay

private const val BLINK_MILLIS = 800L
private const val DIMMED_ALPHA = 0.35f

// Point « EN DIRECT » qui clignote. Allumé puis atténué, sans fondu : un fondu redessine l'écran 60 fois par seconde
// pendant toute la séance, alors que ce clignotement ne demande qu'une image à chaque changement.
@Composable
internal fun OnAirDot(color: Color, modifier: Modifier = Modifier) {
    val isLit = produceState(initialValue = true) {
        while (true) {
            delay(BLINK_MILLIS)
            // Attend la prochaine image : le clignotement s'arrête ainsi quand l'app n'est plus à l'écran.
            withFrameNanos { }
            // Animations désactivées dans les réglages d'Android : le point reste allumé.
            val areAnimationsOff = currentCoroutineContext()[MotionDurationScale]?.scaleFactor == 0f
            value = areAnimationsOff || !value
        }
    }
    // L'état est lu dans graphicsLayer : seul le dessin est refait, pas la composition.
    Box(
        modifier
            .size(8.dp)
            .graphicsLayer { alpha = if (isLit.value) 1f else DIMMED_ALPHA }
            .background(color, CircleShape)
    )
}
