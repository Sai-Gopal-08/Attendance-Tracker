package com.gopal.attendancetrackersimple.presentation.model

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.ui.graphics.vector.ImageVector

/**
 * Represents a type-safe abstraction for icons used in attendance filters and other UI elements.
 *
 * This sealed interface allows for two types of icons:
 * - [VectorIcon]: Uses a Compose [ImageVector] for scalable vector graphics.
 * - [DrawableResourceIcon]: Uses an Android drawable resource ID for bitmap-based icons.
 *
 * @property contentDescriptionResource The string resource ID for the icon's content description, used for accessibility.
 *
 * @see VectorIcon
 * @see DrawableResourceIcon
 */
sealed interface CustomIconType {
    @get:StringRes
    val contentDescriptionResource: Int

    /**
     * Icon represented by an [ImageVector].
     *
     * @property imageVector The vector image to use for the icon.
     * @property contentDescriptionResource The string resource ID for the icon's content description.
     */
    data class VectorIcon(
        val imageVector: ImageVector,
        override val contentDescriptionResource: Int
    ) : CustomIconType

    /**
     * Icon represented by a drawable resource ID.
     *
     * @property drawableRes The drawable resource ID to use for the icon.
     * @property contentDescriptionResource The string resource ID for the icon's content description.
     */
    data class DrawableResourceIcon(
        @DrawableRes val drawableRes: Int,
        override val contentDescriptionResource: Int
    ) : CustomIconType
}