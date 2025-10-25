package com.gopal.attendancetrackersimple.presentation.model

import com.gopal.attendancetrackersimple.R
import com.gopal.attendancetrackersimple.util.StringResolver

sealed class SnackBarAction(
    val name: String,
    open val action: suspend () -> Unit
) {
    data class Undo(val stringResolver: StringResolver, override val action: suspend () -> Unit) :
        SnackBarAction(stringResolver.getString(R.string.snackBar_action_label_undo), action)

    data class Retry(val stringResolver: StringResolver, override val action: suspend () -> Unit) :
        SnackBarAction(stringResolver.getString(R.string.snackBar_action_label_retry), action)

    data class Ok(val stringResolver: StringResolver, override val action: suspend () -> Unit) :
        SnackBarAction(stringResolver.getString(R.string.snackBar_action_label_ok), action)
}
