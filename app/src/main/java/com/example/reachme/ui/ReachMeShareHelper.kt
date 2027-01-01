package com.example.reachme.ui

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent

object ReachMeShareHelper {
    const val WEBSITE_URL = "https://reachme-safety.example"

    const val INVITE_MESSAGE =
        "Join me on ReachMe—it's free for everyone with no ads or subscription. " +
            "Download & learn more at $WEBSITE_URL — just create your ReachMe profile to stay " +
            "connected with trusted contacts, fallback alerts, situation modes, heartbeats, and check-ins. " +
            "(Note: ReachMe is not a replacement for official emergency services.)"

    fun shareInvite(context: Context): Result<Unit> {
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "Join me on ReachMe")
            putExtra(Intent.EXTRA_TEXT, INVITE_MESSAGE)
        }
        val chooser = Intent.createChooser(sendIntent, "Invite to ReachMe")
        return try {
            context.startActivity(chooser)
            Result.success(Unit)
        } catch (e: ActivityNotFoundException) {
            Result.failure(IllegalStateException("No sharing app found on this device.", e))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
