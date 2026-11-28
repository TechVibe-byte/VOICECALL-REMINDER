package com.pocketdev.voicecall_reminder.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.pocketdev.voicecall_reminder.data.repository.ReminderRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class BootReceiver : BroadcastReceiver() {

    companion object {
        private const val TAG = "BootReceiver"
    }

    override fun onReceive(context: Context, intent: Intent) {
        Log.d(TAG, "Received broadcast: ${intent.action}")

        val validActions = listOf(
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_MY_PACKAGE_REPLACED,
            Intent.ACTION_TIME_CHANGED,
            Intent.ACTION_TIMEZONE_CHANGED,
            "android.app.action.SCHEDULE_EXACT_ALARM_PERMISSION_STATE_CHANGED"
        )

        if (intent.action in validActions) {
            val pendingResult = goAsync()
            val repository = ReminderRepository.getInstance(context)

            CoroutineScope(Dispatchers.IO).launch {
                try {
                    repository.rescheduleAllActive()
                    Log.d(TAG, "Successfully restored and rescheduled active alarms")
                } catch (e: Exception) {
                    Log.e(TAG, "Error restoring alarms on boot/time change", e)
                } finally {
                    pendingResult.finish()
                }
            }
        }
    }
}
