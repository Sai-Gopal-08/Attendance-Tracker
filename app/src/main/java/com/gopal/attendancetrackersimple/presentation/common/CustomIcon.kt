package com.gopal.attendancetrackersimple.presentation.common

import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.gopal.attendancetrackersimple.presentation.model.CustomIconType

@Composable
fun CustomIcon(
    customIconType: CustomIconType,
    modifier: Modifier = Modifier,
    tint: Color = Color.Unspecified
) {
    when (customIconType) {
        is CustomIconType.VectorIcon -> {
            Icon(
                imageVector = customIconType.imageVector,
                contentDescription = stringResource(customIconType.contentDescriptionResource),
                modifier = modifier,
                tint = tint
            )
        }
        is CustomIconType.DrawableResourceIcon -> {
            Icon(
                painter = painterResource(id = customIconType.drawableRes),
                contentDescription = stringResource(customIconType.contentDescriptionResource),
                modifier = modifier,
                tint = tint
            )
        }
    }
}