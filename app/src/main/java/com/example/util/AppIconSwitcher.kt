package com.example.util

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import com.example.domain.AppIconCatalog

/**
 * Switches the real Android launcher icon via activity-alias components in AndroidManifest.xml.
 */
object AppIconSwitcher {

    fun applyIcon(context: Context, iconId: String): Boolean {
        val target = AppIconCatalog.findById(iconId)
        val pm = context.packageManager
        return try {
            AppIconCatalog.options.forEach { option ->
                val state = if (option.id == target.id) {
                    PackageManager.COMPONENT_ENABLED_STATE_ENABLED
                } else {
                    PackageManager.COMPONENT_ENABLED_STATE_DISABLED
                }
                pm.setComponentEnabledSetting(
                    ComponentName(context.packageName, option.aliasClassName),
                    state,
                    PackageManager.DONT_KILL_APP
                )
            }
            true
        } catch (_: Exception) {
            false
        }
    }
}
