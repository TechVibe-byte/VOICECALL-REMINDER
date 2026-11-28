package com.pocketdev.voicecall_reminder.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import android.view.View
import android.widget.RemoteViews
import android.widget.Toast
import com.pocketdev.voicecall_reminder.MainActivity
import com.pocketdev.voicecall_reminder.R
import com.pocketdev.voicecall_reminder.data.database.ReminderDatabaseHelper
import com.pocketdev.voicecall_reminder.data.model.Reminder
import com.pocketdev.voicecall_reminder.data.repository.ReminderRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class ReminderAppWidgetProvider : AppWidgetProvider() {

    companion object {
        const val PREFS_NAME = "com.pocketdev.voicecall_reminder.widget.PREFS"
        const val PREF_VIEW_MODE = "pref_view_mode_"
        const val PREF_UPCOMING_PAGE = "pref_upcoming_page_"
        const val PREF_CAL_WEEK_OFFSET = "pref_cal_week_offset_"
        const val PREF_CAL_SELECTED_DAY = "pref_cal_selected_day_"

        const val MODE_UPCOMING = "UPCOMING"
        const val MODE_CALENDAR = "CALENDAR"

        const val ACTION_TAB_UPCOMING = "com.pocketdev.voicecall_reminder.widget.ACTION_TAB_UPCOMING"
        const val ACTION_TAB_CALENDAR = "com.pocketdev.voicecall_reminder.widget.ACTION_TAB_CALENDAR"
        const val ACTION_PREV_PAGE = "com.pocketdev.voicecall_reminder.widget.ACTION_PREV_PAGE"
        const val ACTION_NEXT_PAGE = "com.pocketdev.voicecall_reminder.widget.ACTION_NEXT_PAGE"
        const val ACTION_PREV_WEEK = "com.pocketdev.voicecall_reminder.widget.ACTION_PREV_WEEK"
        const val ACTION_NEXT_WEEK = "com.pocketdev.voicecall_reminder.widget.ACTION_NEXT_WEEK"
        const val ACTION_JUMP_TODAY = "com.pocketdev.voicecall_reminder.widget.ACTION_JUMP_TODAY"
        const val ACTION_SELECT_DAY = "com.pocketdev.voicecall_reminder.widget.ACTION_SELECT_DAY"
        const val ACTION_REFRESH = "com.pocketdev.voicecall_reminder.widget.ACTION_REFRESH"
        const val ACTION_MARK_DONE = "com.pocketdev.voicecall_reminder.widget.ACTION_MARK_DONE"
        const val ACTION_WIDGET_PINNED = "com.pocketdev.voicecall_reminder.widget.ACTION_WIDGET_PINNED"

        const val EXTRA_WIDGET_ID = "extra_widget_id"
        const val EXTRA_DAY_MILLIS = "extra_day_millis"
        const val EXTRA_REMINDER_ID = "extra_reminder_id"

        fun updateAllWidgets(context: Context) {
            val appWidgetManager = AppWidgetManager.getInstance(context) ?: return
            val componentName = ComponentName(context, ReminderAppWidgetProvider::class.java)
            val appWidgetIds = appWidgetManager.getAppWidgetIds(componentName)
            if (appWidgetIds.isNotEmpty()) {
                val intent = Intent(context, ReminderAppWidgetProvider::class.java).apply {
                    action = AppWidgetManager.ACTION_APPWIDGET_UPDATE
                    putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, appWidgetIds)
                }
                context.sendBroadcast(intent)
            }
        }

        fun requestPinWidget(context: Context) {
            val appWidgetManager = context.getSystemService(AppWidgetManager::class.java) ?: return
            val provider = ComponentName(context, ReminderAppWidgetProvider::class.java)

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && appWidgetManager.isRequestPinAppWidgetSupported) {
                val successIntent = Intent(context, ReminderAppWidgetProvider::class.java).apply {
                    action = ACTION_WIDGET_PINNED
                }
                val successPendingIntent = PendingIntent.getBroadcast(
                    context,
                    9988,
                    successIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                appWidgetManager.requestPinAppWidget(provider, null, successPendingIntent)
            } else {
                Toast.makeText(
                    context,
                    "Touch & hold an empty area on your Home Screen, tap 'Widgets', and select 'Nomatic Remind'.",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val dbHelper = ReminderDatabaseHelper.getInstance(context)
                val allReminders = dbHelper.getAll()

                for (appWidgetId in appWidgetIds) {
                    renderWidget(context, appWidgetManager, appWidgetId, allReminders)
                }
            } finally {
                pendingResult.finish()
            }
        }
    }

    override fun onAppWidgetOptionsChanged(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        newOptions: android.os.Bundle
    ) {
        super.onAppWidgetOptionsChanged(context, appWidgetManager, appWidgetId, newOptions)
        updateSingleWidgetAsync(context, appWidgetId)
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        val action = intent.action ?: return
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

        when (action) {
            ACTION_TAB_UPCOMING -> {
                val widgetId = intent.getIntExtra(EXTRA_WIDGET_ID, AppWidgetManager.INVALID_APPWIDGET_ID)
                if (widgetId != AppWidgetManager.INVALID_APPWIDGET_ID) {
                    prefs.edit().putString(PREF_VIEW_MODE + widgetId, MODE_UPCOMING).apply()
                    updateSingleWidgetAsync(context, widgetId)
                }
            }

            ACTION_TAB_CALENDAR -> {
                val widgetId = intent.getIntExtra(EXTRA_WIDGET_ID, AppWidgetManager.INVALID_APPWIDGET_ID)
                if (widgetId != AppWidgetManager.INVALID_APPWIDGET_ID) {
                    prefs.edit().putString(PREF_VIEW_MODE + widgetId, MODE_CALENDAR).apply()
                    updateSingleWidgetAsync(context, widgetId)
                }
            }

            ACTION_PREV_PAGE -> {
                val widgetId = intent.getIntExtra(EXTRA_WIDGET_ID, AppWidgetManager.INVALID_APPWIDGET_ID)
                if (widgetId != AppWidgetManager.INVALID_APPWIDGET_ID) {
                    val currentPage = prefs.getInt(PREF_UPCOMING_PAGE + widgetId, 0)
                    if (currentPage > 0) {
                        prefs.edit().putInt(PREF_UPCOMING_PAGE + widgetId, currentPage - 1).apply()
                        updateSingleWidgetAsync(context, widgetId)
                    }
                }
            }

            ACTION_NEXT_PAGE -> {
                val widgetId = intent.getIntExtra(EXTRA_WIDGET_ID, AppWidgetManager.INVALID_APPWIDGET_ID)
                if (widgetId != AppWidgetManager.INVALID_APPWIDGET_ID) {
                    val currentPage = prefs.getInt(PREF_UPCOMING_PAGE + widgetId, 0)
                    prefs.edit().putInt(PREF_UPCOMING_PAGE + widgetId, currentPage + 1).apply()
                    updateSingleWidgetAsync(context, widgetId)
                }
            }

            ACTION_PREV_WEEK -> {
                val widgetId = intent.getIntExtra(EXTRA_WIDGET_ID, AppWidgetManager.INVALID_APPWIDGET_ID)
                if (widgetId != AppWidgetManager.INVALID_APPWIDGET_ID) {
                    val currentOffset = prefs.getInt(PREF_CAL_WEEK_OFFSET + widgetId, 0)
                    prefs.edit().putInt(PREF_CAL_WEEK_OFFSET + widgetId, currentOffset - 1).apply()
                    updateSingleWidgetAsync(context, widgetId)
                }
            }

            ACTION_NEXT_WEEK -> {
                val widgetId = intent.getIntExtra(EXTRA_WIDGET_ID, AppWidgetManager.INVALID_APPWIDGET_ID)
                if (widgetId != AppWidgetManager.INVALID_APPWIDGET_ID) {
                    val currentOffset = prefs.getInt(PREF_CAL_WEEK_OFFSET + widgetId, 0)
                    prefs.edit().putInt(PREF_CAL_WEEK_OFFSET + widgetId, currentOffset + 1).apply()
                    updateSingleWidgetAsync(context, widgetId)
                }
            }

            ACTION_JUMP_TODAY -> {
                val widgetId = intent.getIntExtra(EXTRA_WIDGET_ID, AppWidgetManager.INVALID_APPWIDGET_ID)
                if (widgetId != AppWidgetManager.INVALID_APPWIDGET_ID) {
                    val todayStart = getStartOfDay(Calendar.getInstance().timeInMillis)
                    prefs.edit()
                        .putInt(PREF_CAL_WEEK_OFFSET + widgetId, 0)
                        .putLong(PREF_CAL_SELECTED_DAY + widgetId, todayStart)
                        .apply()
                    updateSingleWidgetAsync(context, widgetId)
                }
            }

            ACTION_SELECT_DAY -> {
                val widgetId = intent.getIntExtra(EXTRA_WIDGET_ID, AppWidgetManager.INVALID_APPWIDGET_ID)
                val dayMillis = intent.getLongExtra(EXTRA_DAY_MILLIS, -1L)
                if (widgetId != AppWidgetManager.INVALID_APPWIDGET_ID && dayMillis > 0) {
                    prefs.edit().putLong(PREF_CAL_SELECTED_DAY + widgetId, dayMillis).apply()
                    updateSingleWidgetAsync(context, widgetId)
                }
            }

            ACTION_REFRESH -> {
                updateAllWidgets(context)
                Toast.makeText(context, "Nomatic Remind widget refreshed", Toast.LENGTH_SHORT).show()
            }

            ACTION_MARK_DONE -> {
                val reminderId = intent.getLongExtra(EXTRA_REMINDER_ID, -1L)
                if (reminderId != -1L) {
                    val pendingResult = goAsync()
                    CoroutineScope(Dispatchers.IO).launch {
                        try {
                            val repo = ReminderRepository.getInstance(context)
                            repo.markCompleted(reminderId)
                            updateAllWidgets(context)
                        } finally {
                            pendingResult.finish()
                        }
                    }
                    Toast.makeText(context, "✅ Reminder marked complete!", Toast.LENGTH_SHORT).show()
                }
            }

            ACTION_WIDGET_PINNED -> {
                Toast.makeText(context, "Nomatic Remind widget pinned to Home Screen!", Toast.LENGTH_SHORT).show()
                updateAllWidgets(context)
            }
        }
    }

    private fun updateSingleWidgetAsync(context: Context, widgetId: Int) {
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val appWidgetManager = AppWidgetManager.getInstance(context) ?: return@launch
                val dbHelper = ReminderDatabaseHelper.getInstance(context)
                val allReminders = dbHelper.getAll()
                renderWidget(context, appWidgetManager, widgetId, allReminders)
            } finally {
                pendingResult.finish()
            }
        }
    }

    private fun renderWidget(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        allReminders: List<Reminder>
    ) {
        val views = RemoteViews(context.packageName, R.layout.widget_reminder_layout)
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

        val options = appWidgetManager.getAppWidgetOptions(appWidgetId)
        val minHeight = options?.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, 0) ?: 0
        val minWidth = options?.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 0) ?: 0

        // 1. Top bar: Date & Branding (adjusts to width so it never crowds buttons)
        val dateFormat = SimpleDateFormat("EEE, MMM d", Locale.getDefault())
        views.setTextViewText(R.id.widget_current_date_badge, "// " + dateFormat.format(Date()).uppercase())
        if (minWidth in 1..240) {
            views.setViewVisibility(R.id.widget_current_date_badge, View.GONE)
        } else {
            views.setViewVisibility(R.id.widget_current_date_badge, View.VISIBLE)
        }

        // Clicking App Brand opens MainActivity
        val mainIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val mainPendingIntent = PendingIntent.getActivity(
            context,
            appWidgetId * 100 + 1,
            mainIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        views.setOnClickPendingIntent(R.id.widget_root, mainPendingIntent)

        // Refresh Button
        val refreshIntent = Intent(context, ReminderAppWidgetProvider::class.java).apply {
            action = ACTION_REFRESH
        }
        val refreshPendingIntent = PendingIntent.getBroadcast(
            context,
            appWidgetId * 100 + 2,
            refreshIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        views.setOnClickPendingIntent(R.id.widget_btn_refresh, refreshPendingIntent)

        // Tab Pending Intents
        val upcomingTabIntent = Intent(context, ReminderAppWidgetProvider::class.java).apply {
            action = ACTION_TAB_UPCOMING
            putExtra(EXTRA_WIDGET_ID, appWidgetId)
        }
        val upcomingPendingIntent = PendingIntent.getBroadcast(
            context,
            appWidgetId * 100 + 3,
            upcomingTabIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        views.setOnClickPendingIntent(R.id.widget_tab_upcoming_group, upcomingPendingIntent)
        views.setOnClickPendingIntent(R.id.widget_tab_upcoming_active, upcomingPendingIntent)
        views.setOnClickPendingIntent(R.id.widget_tab_upcoming_inactive, upcomingPendingIntent)

        val calendarTabIntent = Intent(context, ReminderAppWidgetProvider::class.java).apply {
            action = ACTION_TAB_CALENDAR
            putExtra(EXTRA_WIDGET_ID, appWidgetId)
        }
        val calendarPendingIntent = PendingIntent.getBroadcast(
            context,
            appWidgetId * 100 + 4,
            calendarTabIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        views.setOnClickPendingIntent(R.id.widget_tab_calendar_group, calendarPendingIntent)
        views.setOnClickPendingIntent(R.id.widget_tab_calendar_active, calendarPendingIntent)
        views.setOnClickPendingIntent(R.id.widget_tab_calendar_inactive, calendarPendingIntent)

        // Today Jump Button in Row 2
        val topTodayIntent = Intent(context, ReminderAppWidgetProvider::class.java).apply {
            action = ACTION_JUMP_TODAY
            putExtra(EXTRA_WIDGET_ID, appWidgetId)
        }
        views.setOnClickPendingIntent(
            R.id.widget_cal_top_today_btn,
            PendingIntent.getBroadcast(
                context,
                appWidgetId * 100 + 43,
                topTodayIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
        )

        // Read view mode state
        val viewMode = prefs.getString(PREF_VIEW_MODE + appWidgetId, MODE_UPCOMING) ?: MODE_UPCOMING

        if (viewMode == MODE_UPCOMING) {
            views.setViewVisibility(R.id.widget_upcoming_container, View.VISIBLE)
            views.setViewVisibility(R.id.widget_calendar_container, View.GONE)
            views.setViewVisibility(R.id.widget_upcoming_nav_controls, View.VISIBLE)
            views.setViewVisibility(R.id.widget_cal_top_today_btn, View.GONE)
            views.setViewVisibility(R.id.widget_tab_upcoming_active, View.VISIBLE)
            views.setViewVisibility(R.id.widget_tab_upcoming_inactive, View.GONE)
            views.setViewVisibility(R.id.widget_tab_calendar_active, View.GONE)
            views.setViewVisibility(R.id.widget_tab_calendar_inactive, View.VISIBLE)

            renderUpcomingView(context, views, appWidgetId, allReminders, prefs, minWidth, minHeight)
        } else {
            views.setViewVisibility(R.id.widget_upcoming_container, View.GONE)
            views.setViewVisibility(R.id.widget_calendar_container, View.VISIBLE)
            views.setViewVisibility(R.id.widget_upcoming_nav_controls, View.GONE)
            views.setViewVisibility(R.id.widget_cal_top_today_btn, View.VISIBLE)
            views.setViewVisibility(R.id.widget_tab_upcoming_active, View.GONE)
            views.setViewVisibility(R.id.widget_tab_upcoming_inactive, View.VISIBLE)
            views.setViewVisibility(R.id.widget_tab_calendar_active, View.VISIBLE)
            views.setViewVisibility(R.id.widget_tab_calendar_inactive, View.GONE)

            renderCalendarView(context, views, appWidgetId, allReminders, prefs, minWidth, minHeight)
        }

        // Quick Add Button Intent (Material 3 Pill in top row)
        val selectedDay = prefs.getLong(
            PREF_CAL_SELECTED_DAY + appWidgetId,
            getStartOfDay(Calendar.getInstance().timeInMillis)
        )
        val quickAddIntent = Intent(context, QuickAddReminderActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(QuickAddReminderActivity.EXTRA_INITIAL_DATE_MILLIS, selectedDay)
        }
        val quickAddPendingIntent = PendingIntent.getActivity(
            context,
            appWidgetId * 100 + 5,
            quickAddIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        views.setOnClickPendingIntent(R.id.widget_btn_quick_add, quickAddPendingIntent)

        appWidgetManager.updateAppWidget(appWidgetId, views)
    }

    private fun renderUpcomingView(
        context: Context,
        views: RemoteViews,
        appWidgetId: Int,
        allReminders: List<Reminder>,
        prefs: android.content.SharedPreferences,
        minWidth: Int = 0,
        minHeight: Int = 0
    ) {
        val now = System.currentTimeMillis() - 60_000L
        val upcomingList = allReminders
            .filter { it.isUpcoming && it.scheduledTimeEpochMillis >= now }
            .sortedBy { it.scheduledTimeEpochMillis }

        views.setTextViewText(
            R.id.widget_upcoming_count_badge,
            "// ${upcomingList.size} SCHEDULED"
        )
        if (minWidth in 1..240) {
            views.setViewVisibility(R.id.widget_upcoming_count_badge, View.GONE)
        } else {
            views.setViewVisibility(R.id.widget_upcoming_count_badge, View.VISIBLE)
        }

        if (upcomingList.isEmpty()) {
            views.setViewVisibility(R.id.widget_item1_card, View.GONE)
            views.setViewVisibility(R.id.widget_item2_card, View.GONE)
            views.setViewVisibility(R.id.widget_item3_card, View.GONE)
            views.setViewVisibility(R.id.widget_upcoming_empty, View.VISIBLE)
            views.setTextViewText(R.id.widget_upcoming_page_label, "00/00")

            val emptyAddIntent = Intent(context, QuickAddReminderActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            views.setOnClickPendingIntent(
                R.id.widget_upcoming_empty_btn_add,
                PendingIntent.getActivity(
                    context,
                    appWidgetId * 100 + 10,
                    emptyAddIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
            )
            return
        }

        views.setViewVisibility(R.id.widget_upcoming_empty, View.GONE)

        val pageSize = when {
            minHeight in 1..140 -> 1
            minHeight in 141..220 -> 2
            minHeight > 220 -> 3
            else -> 2
        }

        val totalPages = (upcomingList.size + pageSize - 1) / pageSize
        var currentPage = prefs.getInt(PREF_UPCOMING_PAGE + appWidgetId, 0)
        if (currentPage >= totalPages) {
            currentPage = totalPages - 1
            prefs.edit().putInt(PREF_UPCOMING_PAGE + appWidgetId, currentPage).apply()
        }
        if (currentPage < 0) currentPage = 0

        views.setTextViewText(R.id.widget_upcoming_page_label, String.format("%02d/%02d", currentPage + 1, totalPages))

        // Prev & Next page buttons
        val prevIntent = Intent(context, ReminderAppWidgetProvider::class.java).apply {
            action = ACTION_PREV_PAGE
            putExtra(EXTRA_WIDGET_ID, appWidgetId)
        }
        views.setOnClickPendingIntent(
            R.id.widget_upcoming_btn_prev,
            PendingIntent.getBroadcast(
                context,
                appWidgetId * 100 + 11,
                prevIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
        )

        val nextIntent = Intent(context, ReminderAppWidgetProvider::class.java).apply {
            action = ACTION_NEXT_PAGE
            putExtra(EXTRA_WIDGET_ID, appWidgetId)
        }
        views.setOnClickPendingIntent(
            R.id.widget_upcoming_btn_next,
            PendingIntent.getBroadcast(
                context,
                appWidgetId * 100 + 12,
                nextIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
        )

        val firstIdx = currentPage * pageSize
        val item1 = upcomingList.getOrNull(firstIdx)
        val item2 = if (pageSize >= 2) upcomingList.getOrNull(firstIdx + 1) else null
        val item3 = if (pageSize >= 3) upcomingList.getOrNull(firstIdx + 2) else null

        // Item 1
        if (item1 != null) {
            views.setViewVisibility(R.id.widget_item1_card, View.VISIBLE)
            views.setTextViewText(R.id.widget_item1_time, "${item1.formattedDate.uppercase()} • ${item1.formattedTime}")
            views.setTextViewText(R.id.widget_item1_badge, "// ${item1.category.emoji} ${item1.category.displayName.uppercase()}")
            views.setTextViewText(R.id.widget_item1_title, item1.title)
            val descText = if (item1.description.isNotBlank()) item1.description else "Voice call announcement enabled"
            views.setTextViewText(R.id.widget_item1_desc, descText)

            // Click detail dialog
            val detailIntent1 = Intent(context, QuickReminderDetailActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                putExtra(QuickReminderDetailActivity.EXTRA_REMINDER_ID, item1.id)
            }
            views.setOnClickPendingIntent(
                R.id.widget_item1_click_area,
                PendingIntent.getActivity(
                    context,
                    (appWidgetId * 1000 + 20).toInt(),
                    detailIntent1,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
            )

            // Done action
            val doneIntent1 = Intent(context, ReminderAppWidgetProvider::class.java).apply {
                action = ACTION_MARK_DONE
                putExtra(EXTRA_REMINDER_ID, item1.id)
            }
            views.setOnClickPendingIntent(
                R.id.widget_item1_btn_done,
                PendingIntent.getBroadcast(
                    context,
                    (appWidgetId * 1000 + 21).toInt(),
                    doneIntent1,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
            )
        } else {
            views.setViewVisibility(R.id.widget_item1_card, View.GONE)
        }

        // Item 2
        if (item2 != null) {
            views.setViewVisibility(R.id.widget_item2_card, View.VISIBLE)
            views.setTextViewText(R.id.widget_item2_time, "${item2.formattedDate.uppercase()} • ${item2.formattedTime}")
            views.setTextViewText(R.id.widget_item2_badge, "// ${item2.category.emoji} ${item2.category.displayName.uppercase()}")
            views.setTextViewText(R.id.widget_item2_title, item2.title)
            val descText = if (item2.description.isNotBlank()) item2.description else "Voice call announcement enabled"
            views.setTextViewText(R.id.widget_item2_desc, descText)

            val detailIntent2 = Intent(context, QuickReminderDetailActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                putExtra(QuickReminderDetailActivity.EXTRA_REMINDER_ID, item2.id)
            }
            views.setOnClickPendingIntent(
                R.id.widget_item2_click_area,
                PendingIntent.getActivity(
                    context,
                    (appWidgetId * 1000 + 30).toInt(),
                    detailIntent2,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
            )

            val doneIntent2 = Intent(context, ReminderAppWidgetProvider::class.java).apply {
                action = ACTION_MARK_DONE
                putExtra(EXTRA_REMINDER_ID, item2.id)
            }
            views.setOnClickPendingIntent(
                R.id.widget_item2_btn_done,
                PendingIntent.getBroadcast(
                    context,
                    (appWidgetId * 1000 + 31).toInt(),
                    doneIntent2,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
            )
        } else {
            views.setViewVisibility(R.id.widget_item2_card, View.GONE)
        }

        // Item 3 (Shown on taller widgets)
        if (item3 != null) {
            views.setViewVisibility(R.id.widget_item3_card, View.VISIBLE)
            views.setTextViewText(R.id.widget_item3_time, "${item3.formattedDate.uppercase()} • ${item3.formattedTime}")
            views.setTextViewText(R.id.widget_item3_badge, "// ${item3.category.emoji} ${item3.category.displayName.uppercase()}")
            views.setTextViewText(R.id.widget_item3_title, item3.title)
            val descText = if (item3.description.isNotBlank()) item3.description else "Voice call announcement enabled"
            views.setTextViewText(R.id.widget_item3_desc, descText)

            val detailIntent3 = Intent(context, QuickReminderDetailActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                putExtra(QuickReminderDetailActivity.EXTRA_REMINDER_ID, item3.id)
            }
            views.setOnClickPendingIntent(
                R.id.widget_item3_click_area,
                PendingIntent.getActivity(
                    context,
                    (appWidgetId * 1000 + 32).toInt(),
                    detailIntent3,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
            )

            val doneIntent3 = Intent(context, ReminderAppWidgetProvider::class.java).apply {
                action = ACTION_MARK_DONE
                putExtra(EXTRA_REMINDER_ID, item3.id)
            }
            views.setOnClickPendingIntent(
                R.id.widget_item3_btn_done,
                PendingIntent.getBroadcast(
                    context,
                    (appWidgetId * 1000 + 33).toInt(),
                    doneIntent3,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
            )
        } else {
            views.setViewVisibility(R.id.widget_item3_card, View.GONE)
        }
    }

    private fun renderCalendarView(
        context: Context,
        views: RemoteViews,
        appWidgetId: Int,
        allReminders: List<Reminder>,
        prefs: android.content.SharedPreferences,
        minWidth: Int = 0,
        minHeight: Int = 0
    ) {
        val weekOffset = prefs.getInt(PREF_CAL_WEEK_OFFSET + appWidgetId, 0)
        val selectedDayMillis = prefs.getLong(
            PREF_CAL_SELECTED_DAY + appWidgetId,
            getStartOfDay(Calendar.getInstance().timeInMillis)
        )

        // Prev & Next week buttons
        val prevWeekIntent = Intent(context, ReminderAppWidgetProvider::class.java).apply {
            action = ACTION_PREV_WEEK
            putExtra(EXTRA_WIDGET_ID, appWidgetId)
        }
        views.setOnClickPendingIntent(
            R.id.widget_cal_btn_prev_week,
            PendingIntent.getBroadcast(
                context,
                appWidgetId * 100 + 40,
                prevWeekIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
        )

        val nextWeekIntent = Intent(context, ReminderAppWidgetProvider::class.java).apply {
            action = ACTION_NEXT_WEEK
            putExtra(EXTRA_WIDGET_ID, appWidgetId)
        }
        views.setOnClickPendingIntent(
            R.id.widget_cal_btn_next_week,
            PendingIntent.getBroadcast(
                context,
                appWidgetId * 100 + 41,
                nextWeekIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
        )

        // Today jump button
        val todayIntent = Intent(context, ReminderAppWidgetProvider::class.java).apply {
            action = ACTION_JUMP_TODAY
            putExtra(EXTRA_WIDGET_ID, appWidgetId)
        }
        views.setOnClickPendingIntent(
            R.id.widget_cal_btn_today,
            PendingIntent.getBroadcast(
                context,
                appWidgetId * 100 + 42,
                todayIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
        )

        // Calculate 7 days for the displayed week (Sunday through Saturday)
        val baseCal = Calendar.getInstance().apply {
            add(Calendar.WEEK_OF_YEAR, weekOffset)
            set(Calendar.DAY_OF_WEEK, Calendar.SUNDAY)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        // Month & Year title
        val monthYearFormat = SimpleDateFormat("MMMM yyyy", Locale.getDefault())
        views.setTextViewText(R.id.widget_cal_month_year, "// " + monthYearFormat.format(baseCal.time).uppercase())

        val dayNames = listOf("S", "M", "T", "W", "T", "F", "S")
        val cellIds = listOf(
            R.id.widget_day_cell_0, R.id.widget_day_cell_1, R.id.widget_day_cell_2,
            R.id.widget_day_cell_3, R.id.widget_day_cell_4, R.id.widget_day_cell_5,
            R.id.widget_day_cell_6
        )
        val nameIds = listOf(
            R.id.widget_day_name_0, R.id.widget_day_name_1, R.id.widget_day_name_2,
            R.id.widget_day_name_3, R.id.widget_day_name_4, R.id.widget_day_name_5,
            R.id.widget_day_name_6
        )
        val numIds = listOf(
            R.id.widget_day_num_0, R.id.widget_day_num_1, R.id.widget_day_num_2,
            R.id.widget_day_num_3, R.id.widget_day_num_4, R.id.widget_day_num_5,
            R.id.widget_day_num_6
        )
        val dotIds = listOf(
            R.id.widget_day_dot_0, R.id.widget_day_dot_1, R.id.widget_day_dot_2,
            R.id.widget_day_dot_3, R.id.widget_day_dot_4, R.id.widget_day_dot_5,
            R.id.widget_day_dot_6
        )
        val bgSelectedIds = listOf(
            R.id.widget_day_bg_selected_0, R.id.widget_day_bg_selected_1, R.id.widget_day_bg_selected_2,
            R.id.widget_day_bg_selected_3, R.id.widget_day_bg_selected_4, R.id.widget_day_bg_selected_5,
            R.id.widget_day_bg_selected_6
        )
        val bgTodayIds = listOf(
            R.id.widget_day_bg_today_0, R.id.widget_day_bg_today_1, R.id.widget_day_bg_today_2,
            R.id.widget_day_bg_today_3, R.id.widget_day_bg_today_4, R.id.widget_day_bg_today_5,
            R.id.widget_day_bg_today_6
        )

        val loopCal = baseCal.clone() as Calendar
        val todayMillis = getStartOfDay(Calendar.getInstance().timeInMillis)

        for (i in 0..6) {
            val cellDayMillis = loopCal.timeInMillis
            val dayNum = loopCal.get(Calendar.DAY_OF_MONTH)
            val isToday = isSameDay(cellDayMillis, todayMillis)
            val isSelected = isSameDay(cellDayMillis, selectedDayMillis)
            val hasReminders = allReminders.any {
                isSameDay(it.scheduledTimeEpochMillis, cellDayMillis) && !it.isCompleted
            }

            views.setTextViewText(nameIds[i], dayNames[i])
            views.setTextViewText(numIds[i], dayNum.toString())

            // Dot indicator
            views.setViewVisibility(dotIds[i], if (hasReminders) View.VISIBLE else View.INVISIBLE)

            // Day cell styling (uses safe View.VISIBLE/GONE on layered backgrounds)
            if (isSelected) {
                views.setViewVisibility(bgSelectedIds[i], View.VISIBLE)
                views.setViewVisibility(bgTodayIds[i], View.GONE)
                views.setTextColor(nameIds[i], context.getColor(R.color.nothing_widget_black))
                views.setTextColor(numIds[i], context.getColor(R.color.nothing_widget_black))
            } else if (isToday) {
                views.setViewVisibility(bgSelectedIds[i], View.GONE)
                views.setViewVisibility(bgTodayIds[i], View.VISIBLE)
                views.setTextColor(nameIds[i], context.getColor(R.color.nothing_widget_red))
                views.setTextColor(numIds[i], context.getColor(R.color.nothing_widget_red))
            } else {
                views.setViewVisibility(bgSelectedIds[i], View.GONE)
                views.setViewVisibility(bgTodayIds[i], View.GONE)
                views.setTextColor(nameIds[i], context.getColor(R.color.nothing_widget_text_secondary))
                views.setTextColor(numIds[i], context.getColor(R.color.nothing_widget_white))
            }

            // Cell click intent
            val selectDayIntent = Intent(context, ReminderAppWidgetProvider::class.java).apply {
                action = ACTION_SELECT_DAY
                putExtra(EXTRA_WIDGET_ID, appWidgetId)
                putExtra(EXTRA_DAY_MILLIS, cellDayMillis)
            }
            views.setOnClickPendingIntent(
                cellIds[i],
                PendingIntent.getBroadcast(
                    context,
                    (appWidgetId * 1000 + 50 + i).toInt(),
                    selectDayIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
            )

            loopCal.add(Calendar.DAY_OF_YEAR, 1)
        }

        // Render Selected Date Reminders Section
        val dateTitleFormat = SimpleDateFormat("EEEE, MMM d", Locale.getDefault())
        val selectedDateTitle = dateTitleFormat.format(Date(selectedDayMillis)).uppercase()
        val dayReminders = allReminders
            .filter { isSameDay(it.scheduledTimeEpochMillis, selectedDayMillis) }
            .sortedBy { it.scheduledTimeEpochMillis }

        views.setTextViewText(
            R.id.widget_cal_selected_date_title,
            "// $selectedDateTitle • ${dayReminders.size} ALARM${if (dayReminders.size == 1) "" else "S"}"
        )

        // View All / Details button for selected date
        val dateDetailsIntent = Intent(context, QuickReminderDetailActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(QuickReminderDetailActivity.EXTRA_DATE_MILLIS, selectedDayMillis)
        }
        views.setOnClickPendingIntent(
            R.id.widget_cal_btn_view_date,
            PendingIntent.getActivity(
                context,
                appWidgetId * 100 + 60,
                dateDetailsIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
        )

        if (dayReminders.isEmpty()) {
            views.setViewVisibility(R.id.widget_cal_reminder_row_1, View.GONE)
            views.setViewVisibility(R.id.widget_cal_reminder_row_2, View.GONE)
            views.setViewVisibility(R.id.widget_cal_reminder_row_3, View.GONE)
            views.setViewVisibility(R.id.widget_cal_date_empty, View.VISIBLE)

            val addDateIntent = Intent(context, QuickAddReminderActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                putExtra(QuickAddReminderActivity.EXTRA_INITIAL_DATE_MILLIS, selectedDayMillis)
            }
            views.setOnClickPendingIntent(
                R.id.widget_cal_btn_add_date,
                PendingIntent.getActivity(
                    context,
                    appWidgetId * 100 + 61,
                    addDateIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
            )
        } else {
            views.setViewVisibility(R.id.widget_cal_date_empty, View.GONE)

            val row1 = dayReminders.getOrNull(0)
            if (row1 != null) {
                views.setViewVisibility(R.id.widget_cal_reminder_row_1, View.VISIBLE)
                views.setTextViewText(R.id.widget_cal_row1_time, row1.formattedTime)
                views.setTextViewText(R.id.widget_cal_row1_title, row1.title)
                views.setTextViewText(R.id.widget_cal_row1_emoji, row1.category.emoji)

                val detailIntentRow1 = Intent(context, QuickReminderDetailActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                    putExtra(QuickReminderDetailActivity.EXTRA_REMINDER_ID, row1.id)
                }
                views.setOnClickPendingIntent(
                    R.id.widget_cal_reminder_row_1,
                    PendingIntent.getActivity(
                        context,
                        (appWidgetId * 1000 + 70).toInt(),
                        detailIntentRow1,
                        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                    )
                )
            } else {
                views.setViewVisibility(R.id.widget_cal_reminder_row_1, View.GONE)
            }

            val row2 = dayReminders.getOrNull(1)
            if (row2 != null) {
                views.setViewVisibility(R.id.widget_cal_reminder_row_2, View.VISIBLE)
                views.setTextViewText(R.id.widget_cal_row2_time, row2.formattedTime)
                views.setTextViewText(R.id.widget_cal_row2_title, row2.title)
                views.setTextViewText(R.id.widget_cal_row2_emoji, row2.category.emoji)

                val detailIntentRow2 = Intent(context, QuickReminderDetailActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                    putExtra(QuickReminderDetailActivity.EXTRA_REMINDER_ID, row2.id)
                }
                views.setOnClickPendingIntent(
                    R.id.widget_cal_reminder_row_2,
                    PendingIntent.getActivity(
                        context,
                        (appWidgetId * 1000 + 71).toInt(),
                        detailIntentRow2,
                        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                    )
                )
            } else {
                views.setViewVisibility(R.id.widget_cal_reminder_row_2, View.GONE)
            }

            val row3 = dayReminders.getOrNull(2)
            if (row3 != null && (minHeight == 0 || minHeight >= 180)) {
                views.setViewVisibility(R.id.widget_cal_reminder_row_3, View.VISIBLE)
                views.setTextViewText(R.id.widget_cal_row3_time, row3.formattedTime)
                views.setTextViewText(R.id.widget_cal_row3_title, row3.title)
                views.setTextViewText(R.id.widget_cal_row3_emoji, row3.category.emoji)

                val detailIntentRow3 = Intent(context, QuickReminderDetailActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                    putExtra(QuickReminderDetailActivity.EXTRA_REMINDER_ID, row3.id)
                }
                views.setOnClickPendingIntent(
                    R.id.widget_cal_reminder_row_3,
                    PendingIntent.getActivity(
                        context,
                        (appWidgetId * 1000 + 72).toInt(),
                        detailIntentRow3,
                        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                    )
                )
            } else {
                views.setViewVisibility(R.id.widget_cal_reminder_row_3, View.GONE)
            }
        }
    }

    private fun getStartOfDay(timeMillis: Long): Long {
        return Calendar.getInstance().apply {
            timeInMillis = timeMillis
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }

    private fun isSameDay(t1: Long, t2: Long): Boolean {
        val c1 = Calendar.getInstance().apply { timeInMillis = t1 }
        val c2 = Calendar.getInstance().apply { timeInMillis = t2 }
        return c1.get(Calendar.YEAR) == c2.get(Calendar.YEAR) &&
                c1.get(Calendar.DAY_OF_YEAR) == c2.get(Calendar.DAY_OF_YEAR)
    }
}
