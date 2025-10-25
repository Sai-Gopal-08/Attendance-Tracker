package com.gopal.attendancetrackersimple.presentation.attendance_history_screen.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.tooling.preview.Preview
import com.gopal.attendancetrackersimple.R
import com.gopal.attendancetrackersimple.presentation.common.CustomIcon
import com.gopal.attendancetrackersimple.presentation.model.CustomIconType
import com.gopal.attendancetrackersimple.util.CARD_SHAPE
import com.gopal.attendancetrackersimple.util.EMPTY_STATE_ICON_SIZE
import com.gopal.attendancetrackersimple.util.SIZE_1
import com.gopal.attendancetrackersimple.util.SIZE_16
import com.gopal.attendancetrackersimple.util.SIZE_4

@Composable
fun EmptyStateScreen(
    customIconType: CustomIconType,
    mainTitle: String,
    tipText: String?,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .background(color = colorResource(R.color.screen_bg))
            .padding(all = SIZE_16),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(SIZE_16, Alignment.CenterVertically)
    ) {
        CustomIcon(
            customIconType = customIconType,
            modifier = Modifier.size(EMPTY_STATE_ICON_SIZE),
            tint = colorResource(R.color.primary_text)
        )

        Text(
            text = mainTitle,
            style = MaterialTheme.typography.headlineSmall.copy(color = colorResource(R.color.primary_text))
        )

        tipText?.let {
            TipComponent(
                tipText = "Tip: $it",
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun TipComponent(
    tipText: String,
    modifier: Modifier = Modifier,
    customIconType: CustomIconType = CustomIconType.DrawableResourceIcon(
        drawableRes = R.drawable.info_tip,
        contentDescriptionResource = R.string.info_icon
    )
) {
    Row(
        modifier = modifier
            .background(colorResource(R.color.screen_bg))
            .clip(CARD_SHAPE)
            .border(SIZE_1, colorResource(R.color.info_border), CARD_SHAPE)
            .padding(SIZE_16),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(SIZE_4, Alignment.Start)
    ) {
        CustomIcon(
            customIconType = customIconType,
            tint = colorResource(R.color.primary_text)
        )

        Text(
            text = tipText,
            style = MaterialTheme.typography.bodyMedium.copy(color = colorResource(R.color.primary_text))
        )
    }
}

@Composable
@Preview(showBackground = true)
private fun EmptyStateScreenPreview() {
    EmptyStateScreen(
        modifier = Modifier.fillMaxSize(),
        customIconType = CustomIconType.DrawableResourceIcon(
            drawableRes = R.drawable.info_tip,
            contentDescriptionResource = R.string.info_icon
        ),
        mainTitle = "No attendance records found",
        tipText = "Tip: Mark your attendance daily to keep track! Some very long long text here. Some very long long text here. " +
                "Some very long long text here. Some very long long text here."
    )
}

@Composable
@Preview(showBackground = true, name = "No Tip")
private fun EmptyStateScreenPreviewNoTip() {
    EmptyStateScreen(
        customIconType = CustomIconType.DrawableResourceIcon(
            drawableRes = R.drawable.info_tip,
            contentDescriptionResource = R.string.info_icon
        ),
        mainTitle = "No attendance records found",
        tipText = null
    )
}

@Composable
@Preview(showBackground = true, name = "TipComponent Only")
private fun TipComponentPreview() {
    TipComponent(
        tipText = "This is a helpful tip for users!"
    )
}

@Composable
@Preview(showBackground = true, name = "TipComponent Only - Dark", uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES)
private fun TipComponentDarkPreview() {
    TipComponent(
        tipText = "This is a helpful tip for users!"
    )
}
