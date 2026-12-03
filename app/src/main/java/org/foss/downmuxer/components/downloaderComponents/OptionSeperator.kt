package org.foss.downmuxer.components.downloaderComponents

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import org.foss.downmuxer.ui.theme.DownmuxerColors


@Composable
fun FormatTiles(
    modifier: Modifier = Modifier,
    title: String,
    shape: Shape = RoundedCornerShape(8.dp),
    selected: Boolean = false,
    onClick: () -> Unit,
) {

    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val isHighlighted = isPressed || selected

    val surfaceColor by animateColorAsState(
        targetValue = if (isHighlighted) DownmuxerColors.downmuxerActiveButton else DownmuxerColors.downmuxerInActiveButton,
        animationSpec = tween(200)
    )
    val contentColor by animateColorAsState(
        targetValue = if (isHighlighted) DownmuxerColors.downriver else DownmuxerColors.white,
        animationSpec = tween(200)
    )


    Surface(
        modifier = modifier
            .width(160.dp)
            .padding(2.dp),
        shape = shape,
        contentColor = contentColor,
        interactionSource = interactionSource,
        onClick = onClick,
        color = surfaceColor,

        ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.align(Alignment.Center)
            )
        }
    }
}

@Preview
@Composable
fun test26() {
    Column(
        modifier = Modifier
            .padding(5.dp)
            .fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            FormatTiles(
                title = "something",
                shape = RoundedCornerShape(8.dp),
                onClick = {}
            )

            FormatTiles(
                title = "something",
                shape = RoundedCornerShape(8.dp),
                onClick = {}
            )

        }
    }
}