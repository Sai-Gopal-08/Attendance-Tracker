package com.gopal.attendancetrackersimple.presentation.common

import com.gopal.attendancetrackersimple.presentation.model.SnackBarEvent
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow

object SnackBarController {
    private val _events = Channel<SnackBarEvent>()

    val events = _events.receiveAsFlow()

    suspend fun sendEvent(event: SnackBarEvent) {
        _events.send(event)
    }
}