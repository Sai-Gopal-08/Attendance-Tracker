package com.gopal.attendancetrackersimple.presentation.common

import android.content.res.Configuration
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.gopal.attendancetrackersimple.R
import com.gopal.attendancetrackersimple.util.SIZE_16
import com.gopal.attendancetrackersimple.util.SIZE_4
import kotlinx.coroutines.delay

@Composable
fun ProgressAwareLoadingButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    colors: ButtonColors = ButtonDefaults.buttonColors(
        containerColor = colorResource(id = R.color.progress_button_container),
        contentColor = colorResource(id = R.color.progress_button_content)
    ),
    enabled: Boolean = true,
    loading: Boolean = false,
    horizontalPadding: PaddingValues = PaddingValues(SIZE_16),
    content: @Composable RowScope.() -> Unit
) {
    Button(
        modifier = modifier,
        onClick = {
            if (!loading) {
                onClick()
            }
        },
        shape = RoundedCornerShape(SIZE_4),
        border = null,
        enabled = enabled,
        contentPadding = horizontalPadding,
        colors = colors
    ) {
        Box(contentAlignment = Alignment.Center) {
            androidx.compose.animation.AnimatedVisibility(
                visible = loading,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                ButtonLoadingIndicator()
            }

            Row {
                content()
            }
        }
    }
}

@Composable
private fun ButtonLoadingIndicator(
    color: Color = LocalTextStyle.current.color.copy(alpha = 1f),
    size: Dp? = null
) {
    val sz = size ?: with(LocalDensity.current) { LocalTextStyle.current.fontSize.toDp() }
    CircularProgressIndicator(
        color = color,
        strokeWidth = 1.dp,
        modifier = Modifier.size(sz)
    )
}

@Preview(name = "Light Mode - Enabled", showBackground = true)
@Composable
private fun PreviewProgressAwareLoadingButton_Light_Enabled() {
    ProgressAwareLoadingButton(
        onClick = {},
        enabled = true,
        loading = false
    ) {
        Text("Submit")
    }
}

@Preview(name = "Light Mode - Loading", showBackground = true)
@Composable
private fun PreviewProgressAwareLoadingButton_Light_Loading() {
    ProgressAwareLoadingButton(
        onClick = {},
        enabled = true,
        loading = true
    ) {
        Text("Loading...")
    }

}

@Preview(name = "Light Mode - Disabled", showBackground = true)
@Composable
private fun PreviewProgressAwareLoadingButton_Light_Disabled() {
    ProgressAwareLoadingButton(
        onClick = {},
        enabled = false,
        loading = false
    ) {
        Text("Disabled")
    }

}

@Preview(
    name = "Dark Mode - Enabled",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
private fun PreviewProgressAwareLoadingButton_Dark_Enabled() {
    ProgressAwareLoadingButton(
        onClick = {},
        enabled = true,
        loading = false
    ) {
        Text("Submit")
    }

}

@Preview(
    name = "Dark Mode - Loading",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
private fun PreviewProgressAwareLoadingButton_Dark_Loading() {
    var isLoading by remember { mutableStateOf(true) }
    LaunchedEffect(Unit) {
        delay(5000L)
        isLoading = false
    }
    ProgressAwareLoadingButton(
        onClick = {},
        enabled = true,
        loading = isLoading
    ) {
        Text("Loading...")
    }

}

@Preview(
    name = "Dark Mode - Disabled",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
private fun PreviewProgressAwareLoadingButton_Dark_Disabled() {
    ProgressAwareLoadingButton(
        onClick = {},
        enabled = false,
        loading = false
    ) {
        Text("Disabled")
    }
}