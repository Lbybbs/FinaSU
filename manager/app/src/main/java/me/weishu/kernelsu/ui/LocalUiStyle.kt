package me.weishu.kernelsu.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import me.weishu.kernelsu.data.model.UiStyle

/**
 * The UI style selected by the user, provided by the app root.
 *
 * Widgets read this instead of branching on the raw preference string, so the switch is a single
 * value that every component layer agrees on.
 */
val LocalUiStyle = staticCompositionLocalOf { UiStyle.M3E }

/** True when the COUI component set should be painted. */
val isCouiStyle: Boolean
    @Composable
    @ReadOnlyComposable
    get() = UiStyle.isCoui(LocalUiStyle.current)
