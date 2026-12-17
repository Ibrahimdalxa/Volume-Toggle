package com.ibrahimdalxa.volumetoggle

import android.app.NotificationManager
import android.content.Context
import android.media.AudioManager

object RingerControl {

    fun isSilent(context: Context): Boolean {
        val audio = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
        return audio.ringerMode == AudioManager.RINGER_MODE_SILENT
    }

    fun hasPolicyAccess(context: Context): Boolean {
        val notifications =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        return notifications.isNotificationPolicyAccessGranted
    }

    /** Returns true if the ringer mode was changed. */
    fun setSilent(context: Context, silent: Boolean): Boolean {
        if (!hasPolicyAccess(context)) return false
        val audio = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
        audio.ringerMode =
            if (silent) AudioManager.RINGER_MODE_SILENT else AudioManager.RINGER_MODE_NORMAL
        return true
    }

    /** Returns true if the ringer mode was toggled. */
    fun toggle(context: Context): Boolean = setSilent(context, !isSilent(context))
}
