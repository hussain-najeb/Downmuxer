package org.foss.downmuxer.components.generalComponents

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import org.foss.downmuxer.ui.theme.DownmuxerColors

@Composable
fun <T> ModularSegmentedButtons(
    enabled: Boolean = true,
    optionsList: List<Pair<T, String>>,
    selectedOption: T,
    onSelected: (T) -> Unit
) {
    SingleChoiceSegmentedButtonRow(
        modifier = Modifier
            .fillMaxWidth()
    ) {
        optionsList.forEachIndexed { index, (value, name) ->
            SegmentedButton(
                selected = selectedOption == value,
                onClick = { onSelected(value) },
                shape = SegmentedButtonDefaults.itemShape(
                    index = index,
                    count = optionsList.size,
                    baseShape = RoundedCornerShape(6.dp)
                ),
                icon = {},
                enabled = enabled,
                colors = SegmentedButtonDefaults.colors(
                    activeContainerColor = DownmuxerColors.skyBlue,
                    activeContentColor = DownmuxerColors.downriver,
                    inactiveContainerColor = DownmuxerColors.mutedBlue,
                    inactiveContentColor = DownmuxerColors.white,
                    activeBorderColor = DownmuxerColors.downmuxerSecondaryBorder,
                    inactiveBorderColor = DownmuxerColors.downmuxerHelperBorder,
                    disabledActiveContainerColor = DownmuxerColors.skyBlue.copy(alpha = 0.4f),
                    disabledActiveContentColor = DownmuxerColors.downriver.copy(alpha = 0.4f),
                    disabledActiveBorderColor = DownmuxerColors.downmuxerSecondaryBorder.copy(alpha = 0.4f),
                    disabledInactiveContainerColor = DownmuxerColors.inActiveContainer.copy(alpha = 0.4f),
                    disabledInactiveContentColor = DownmuxerColors.white.copy(alpha = 0.4f),
                    disabledInactiveBorderColor = DownmuxerColors.downmuxerGenericBorder.copy(alpha = 0.4f)
                )
            ) {
                Text(name)
            }
        }
    }
}