package com.example.util

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri

object ShamCashLauncher {
    const val ACCOUNT_ID = "472ace5ed878adfbe3d90b30ff690c7c"

    private val candidatePackages = listOf(
        "com.shamcash.app",
        "com.shamcash",
        "com.sy.shamcash",
        "sy.shamcash.app"
    )

    fun copyAccountId(context: Context) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText("ShamCash Account ID", ACCOUNT_ID))
    }

    /**
     * Copies account ID first, then attempts to open ShamCash via deep link or launch intent.
     * Returns true if an installed ShamCash activity was launched.
     */
    fun copyAndTryOpen(context: Context): Boolean {
        copyAccountId(context)

        // 1. Try deep link
        val deepLinkIntent = Intent(
            Intent.ACTION_VIEW,
            Uri.parse("shamcash://transfer?account=$ACCOUNT_ID")
        ).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        if (deepLinkIntent.resolveActivity(context.packageManager) != null) {
            return try {
                context.startActivity(deepLinkIntent)
                true
            } catch (_: Exception) {
                false
            }
        }

        // 2. Try known package launch intents
        for (pkg in candidatePackages) {
            val launchIntent = context.packageManager.getLaunchIntentForPackage(pkg)
            if (launchIntent != null) {
                launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                return try {
                    context.startActivity(launchIntent)
                    true
                } catch (_: Exception) {
                    false
                }
            }
        }

        return false
    }

    fun openPlayStoreSearch(context: Context) {
        val marketIntent = Intent(
            Intent.ACTION_VIEW,
            Uri.parse("market://search?q=ShamCash")
        ).apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }

        val webIntent = Intent(
            Intent.ACTION_VIEW,
            Uri.parse("https://play.google.com/store/search?q=ShamCash&c=apps")
        ).apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }

        try {
            if (marketIntent.resolveActivity(context.packageManager) != null) {
                context.startActivity(marketIntent)
            } else {
                context.startActivity(webIntent)
            }
        } catch (_: Exception) {
            // Safe no-op if no browser/store handler exists
        }
    }
}
