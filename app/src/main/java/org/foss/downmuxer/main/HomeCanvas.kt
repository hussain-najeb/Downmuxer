package org.foss.downmuxer.main

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import org.foss.downmuxer.ui.theme.DownmuxerColors


private data class CanvasInfo(
    val color: Color,
    val transitions: Pair<Dp, Dp>
)

private val circles = listOf(
    CanvasInfo(DownmuxerColors.darkPurple, 161.dp to 189.dp),
    CanvasInfo(DownmuxerColors.warmPurple, 133.dp to 161.dp),
    CanvasInfo(DownmuxerColors.warmBlue,   105.dp to 133.dp),
    CanvasInfo(DownmuxerColors.skyBlue,     77.dp to 105.dp),
    CanvasInfo(DownmuxerColors.white,       49.dp to 77.dp)
)

@Composable
fun HomeCanv(
    ffColor: Boolean? = null,
    ytColor: Boolean? = null
) {
    val anim = rememberInfiniteTransition()

    val sizing = anim.animateFloat(
        initialValue = 0f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = keyframes {
                durationMillis = 10_000
                0f at 0
                0f at 3_000 using FastOutSlowInEasing
                1f at 5_000
                1f at 8_000 using FastOutSlowInEasing
                0f at 10_000
            }
        )
    )

    val ffColorSet = listOf(
        DownmuxerColors.ffCoreGreen,
        DownmuxerColors.ffDarkGreen,
        DownmuxerColors.ffColor,
        DownmuxerColors.ffSemiLight,
        DownmuxerColors.white
    )
    val ytColorSet = listOf(
        DownmuxerColors.downmuxerTextError,
        DownmuxerColors.errDark,
        DownmuxerColors.errMid,
        DownmuxerColors.errSemiLight,
        DownmuxerColors.white,
    )

    val colors = circles.mapIndexed { index, ring ->
        animateColorAsState(
            targetValue = when {
                ffColor == true -> ffColorSet[index]
                ytColor == true -> ytColorSet[index]
                else -> ring.color
            },
            animationSpec = tween(500)
        )
    }

    Canvas(
        Modifier.fillMaxSize()
    ) {
        val radius = 20.dp.toPx()
        val bottomLeft = Offset(radius, size.height - radius)

        circles.forEachIndexed { index, ring ->
            val (normal, grown) = ring.transitions
            drawCircle(
                color = colors[index].value,
                radius = lerp(normal.toPx(), grown.toPx(), sizing.value),
                center = bottomLeft
            )

        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF3d444f, showSystemUi = true)
@Composable
fun test24() {
    Column(
        modifier = Modifier
            .fillMaxSize()
    ) {
        HomeCanv(ffColor = false)
    }
}
