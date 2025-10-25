package com.gopal.attendancetrackersimple.util

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.launch

/**
 * Utility object to launch coroutines in a supervisor scope with exception handling.
 */
object CoroutineSupervisor {
    /**
     * Launches a coroutine in a supervisor scope with the provided exception handler.
     *
     * @param scope The CoroutineScope to launch from (e.g., lifecycleScope, viewModelScope, or custom scope).
     * @param handler Optional CoroutineExceptionHandler. If not provided, logs the exception.
     * @param dispatcher The CoroutineDispatcher to run the coroutine on. Defaults to Dispatchers.IO.
     * @param block The suspending block to execute.
     */
    fun launch(
        scope: CoroutineScope,
        handler: CoroutineExceptionHandler? = null,
        dispatcher: CoroutineDispatcher = Dispatchers.IO,
        onException: ((Throwable) -> Unit)? = null,
        block: suspend CoroutineScope.() -> Unit,
    ): Job {
        val exceptionHandler = handler ?: CoroutineExceptionHandler { _, throwable ->
            println("CoroutineSupervisor caught exception: $throwable")
            onException?.invoke(throwable)
        }
        return scope.launch(SupervisorJob() + dispatcher + exceptionHandler) {
            block()
        }
    }

    /**
     * Launches an async coroutine in a supervisor scope with the provided exception handler and returns the result.
     *
     * @param scope The CoroutineScope to launch from (e.g., lifecycleScope, viewModelScope, or custom scope).
     * @param handler Optional CoroutineExceptionHandler. If not provided, logs the exception.
     * @param dispatcher The CoroutineDispatcher to run the coroutine on. Defaults to Dispatchers.Default.
     * @param block The suspending block to execute.
     * @return The result of the computation.
     */
    suspend fun <T> asyncCompute(
        scope: CoroutineScope,
        handler: CoroutineExceptionHandler? = null,
        dispatcher: CoroutineDispatcher = Dispatchers.Default,
        onException: ((Throwable) -> Unit)? = null,
        block: suspend CoroutineScope.() -> T,
    ): T {
        val exceptionHandler = handler ?: CoroutineExceptionHandler { _, throwable ->
            println("CoroutineSupervisor caught exception: $throwable")
            onException?.invoke(throwable)
        }
        return scope.async(SupervisorJob() + dispatcher + exceptionHandler) {
            block()
        }.await()
    }

    /**
     * Launches an async coroutine in a supervisor scope with the provided exception handler and returns a Deferred<T>.
     *
     * @param scope The CoroutineScope to launch from (e.g., lifecycleScope, viewModelScope, or custom scope).
     * @param handler Optional CoroutineExceptionHandler. If not provided, logs the exception.
     * @param dispatcher The CoroutineDispatcher to run the coroutine on. Defaults to Dispatchers.Default.
     * @param block The suspending block to execute.
     * @return Deferred<T> representing the result of the computation.
     */
    fun <T> asyncDeferred(
        scope: CoroutineScope,
        handler: CoroutineExceptionHandler? = null,
        dispatcher: CoroutineDispatcher = Dispatchers.Default,
        onException: ((Throwable) -> Unit)? = null,
        block: suspend CoroutineScope.() -> T,
    ) = scope.async(SupervisorJob() + dispatcher + (handler ?: CoroutineExceptionHandler { _, throwable ->
        println("CoroutineSupervisor caught exception: $throwable")
        onException?.invoke(throwable)
    })) {
        block()
    }
}