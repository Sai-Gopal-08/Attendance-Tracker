package com.gopal.attendancetrackersimple.presentation.model

data class SnackBarEvent(
    val message: String,
    val snackBarAction: SnackBarAction? = null
)
