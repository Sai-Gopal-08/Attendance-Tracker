package com.gopal.attendancetrackersimple.util

import android.content.Context
import androidx.annotation.StringRes

class StringResolver(
    private val context: Context
) {
    fun getString(@StringRes resourceId: Int, vararg params: Any) =
        context.getString(resourceId, *params)
}