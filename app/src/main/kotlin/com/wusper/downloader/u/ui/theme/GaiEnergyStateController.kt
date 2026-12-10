package com.wusper.downloader.u.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

enum class GaiEnergyState(val value: String) {
    Idle("idle"),
    Listening("listening"),
    Thinking("thinking"),
    Responding("responding"),
}

@Stable
class GaiWorkspaceController(
    initialTheme: GaiThemeMode = GaiThemeMode.Light,
    initialState: GaiEnergyState = GaiEnergyState.Idle,
    private val scope: CoroutineScope,
) {
    var themeMode: GaiThemeMode by mutableStateOf(initialTheme)
        private set

    var energyState: GaiEnergyState by mutableStateOf(initialState)
        private set

    private var cadenceJob: Job? = null

    fun setTheme(theme: GaiThemeMode) {
        themeMode = theme
    }

    fun setState(state: GaiEnergyState) {
        cadenceJob?.cancel()
        cadenceJob = null
        energyState = state
    }

    fun runCadence(
        thinkMs: Long = 1800L,
        respondMs: Long = 1200L,
    ): () -> Unit {
        cadenceJob?.cancel()
        energyState = GaiEnergyState.Thinking
        val job = scope.launch {
            delay(thinkMs)
            energyState = GaiEnergyState.Responding
            delay(respondMs)
            energyState = GaiEnergyState.Idle
        }
        cadenceJob = job
        return {
            job.cancel()
            if (cadenceJob === job) {
                cadenceJob = null
            }
            energyState = GaiEnergyState.Idle
        }
    }
}

@Composable
fun rememberGaiWorkspaceController(
    initialTheme: GaiThemeMode = GaiThemeMode.Light,
    initialState: GaiEnergyState = GaiEnergyState.Idle,
): GaiWorkspaceController {
    val scope = rememberCoroutineScope()
    return remember(scope) {
        GaiWorkspaceController(
            initialTheme = initialTheme,
            initialState = initialState,
            scope = scope,
        )
    }
}
