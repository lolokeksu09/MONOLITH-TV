package dev.monolith.tv

import android.provider.Settings

/** Open the OS selection UI; never change the selected HOME ourselves. */
internal fun openHomeSelection(tryOpen: (String) -> Boolean): Boolean =
    tryOpen(Settings.ACTION_HOME_SETTINGS) || tryOpen(Settings.ACTION_SETTINGS)
