package com.pocketdev.voicecall_reminder.data.database

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.pocketdev.voicecall_reminder.data.model.CallerPersona
import com.pocketdev.voicecall_reminder.data.model.Reminder
import com.pocketdev.voicecall_reminder.data.model.ReminderCategory
import com.pocketdev.voicecall_reminder.data.model.ReminderStatus
import com.pocketdev.voicecall_reminder.data.model.RepeatInterval
import com.pocketdev.voicecall_reminder.data.model.SubTask
import com.pocketdev.voicecall_reminder.data.model.VibrationPattern
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext

interface ReminderDao {
    fun getAllFlow(): Flow<List<Reminder>>
    suspend fun getAll(): List<Reminder>
    suspend fun getById(id: Long): Reminder?
    suspend fun getNextUpcoming(): Reminder?
    suspend fun getActiveScheduled(): List<Reminder>
    suspend fun insert(reminder: Reminder): Long
    suspend fun update(reminder: Reminder)
    suspend fun delete(id: Long)
    suspend fun updateStatus(id: Long, status: ReminderStatus)
    suspend fun snooze(id: Long, newScheduledTimeEpochMillis: Long)
    suspend fun updateSubtasks(id: Long, subtasks: List<SubTask>)
    suspend fun triggerNagSnooze(id: Long, newTime: Long, remainingCount: Int)
    suspend fun exportToJson(): String
    suspend fun importFromJson(jsonString: String): Int
}

class ReminderDatabaseHelper(
    context: Context,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION), ReminderDao {

    companion object {
        const val DATABASE_NAME = "voicecall_reminders.db"
        const val DATABASE_VERSION = 4

        const val TABLE_REMINDERS = "reminders"
        const val COL_ID = "id"
        const val COL_TITLE = "title"
        const val COL_DESCRIPTION = "description"
        const val COL_SCHEDULED_TIME = "scheduled_time"
        const val COL_REPEAT_INTERVAL = "repeat_interval"
        const val COL_CUSTOM_DAYS = "custom_days"
        const val COL_IS_VOICE_ENABLED = "is_voice_enabled"
        const val COL_ALERT_SOUND = "alert_sound"
        const val COL_IS_VIBRATION_ENABLED = "is_vibration_enabled"
        const val COL_SNOOZE_DURATION = "snooze_duration"
        const val COL_STATUS = "status"
        const val COL_CATEGORY = "category"
        const val COL_CALLER_PERSONA = "caller_persona"
        const val COL_PRE_REMINDER = "pre_reminder"
        const val COL_SUBTASKS = "subtasks"
        const val COL_IS_NAG_MODE = "is_nag_mode"
        const val COL_NAG_INTERVAL = "nag_interval"
        const val COL_NAG_REMAINING = "nag_remaining"
        const val COL_CUSTOM_RINGTONE_URI = "custom_ringtone_uri"
        const val COL_VIBRATION_PATTERN = "vibration_pattern"
        const val COL_VOICE_MEMO_PATH = "voice_memo_path"
        const val COL_CONTACT_NAME = "contact_name"
        const val COL_CONTACT_PHONE = "contact_phone"
        const val COL_CREATED_AT = "created_at"
        const val COL_LAST_TRIGGERED = "last_triggered"

        @Volatile
        private var INSTANCE: ReminderDatabaseHelper? = null

        fun getInstance(context: Context): ReminderDatabaseHelper {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: ReminderDatabaseHelper(context.applicationContext).also { INSTANCE = it }
            }
        }
    }

    private val gson = Gson()
    private val intListType = object : TypeToken<List<Int>>() {}.type
    private val reminderListType = object : TypeToken<List<Reminder>>() {}.type
    private val subtaskListType = object : TypeToken<List<SubTask>>() {}.type
    private val _remindersFlow = MutableStateFlow<List<Reminder>>(emptyList())

    init {
        refreshCache()
    }

    override fun onCreate(db: SQLiteDatabase) {
        val createSql = """
            CREATE TABLE $TABLE_REMINDERS (
                $COL_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_TITLE TEXT NOT NULL,
                $COL_DESCRIPTION TEXT,
                $COL_SCHEDULED_TIME INTEGER NOT NULL,
                $COL_REPEAT_INTERVAL TEXT NOT NULL,
                $COL_CUSTOM_DAYS TEXT,
                $COL_IS_VOICE_ENABLED INTEGER NOT NULL,
                $COL_ALERT_SOUND TEXT NOT NULL,
                $COL_IS_VIBRATION_ENABLED INTEGER NOT NULL,
                $COL_SNOOZE_DURATION INTEGER NOT NULL,
                $COL_STATUS TEXT NOT NULL,
                $COL_CATEGORY TEXT NOT NULL DEFAULT 'GENERAL',
                $COL_CALLER_PERSONA TEXT NOT NULL DEFAULT 'ASSISTANT',
                $COL_PRE_REMINDER INTEGER NOT NULL DEFAULT 0,
                $COL_SUBTASKS TEXT,
                $COL_IS_NAG_MODE INTEGER NOT NULL DEFAULT 0,
                $COL_NAG_INTERVAL INTEGER NOT NULL DEFAULT 2,
                $COL_NAG_REMAINING INTEGER NOT NULL DEFAULT 3,
                $COL_CUSTOM_RINGTONE_URI TEXT,
                $COL_VIBRATION_PATTERN TEXT NOT NULL DEFAULT 'STANDARD',
                $COL_VOICE_MEMO_PATH TEXT,
                $COL_CONTACT_NAME TEXT,
                $COL_CONTACT_PHONE TEXT,
                $COL_CREATED_AT INTEGER NOT NULL,
                $COL_LAST_TRIGGERED INTEGER
            )
        """.trimIndent()
        db.execSQL(createSql)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        if (oldVersion < 2) {
            try {
                db.execSQL("ALTER TABLE $TABLE_REMINDERS ADD COLUMN $COL_CATEGORY TEXT NOT NULL DEFAULT 'GENERAL'")
                db.execSQL("ALTER TABLE $TABLE_REMINDERS ADD COLUMN $COL_CALLER_PERSONA TEXT NOT NULL DEFAULT 'ASSISTANT'")
                db.execSQL("ALTER TABLE $TABLE_REMINDERS ADD COLUMN $COL_PRE_REMINDER INTEGER NOT NULL DEFAULT 0")
            } catch (_: Exception) {
            }
        }
        if (oldVersion < 3) {
            try {
                db.execSQL("ALTER TABLE $TABLE_REMINDERS ADD COLUMN $COL_SUBTASKS TEXT")
                db.execSQL("ALTER TABLE $TABLE_REMINDERS ADD COLUMN $COL_IS_NAG_MODE INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE $TABLE_REMINDERS ADD COLUMN $COL_NAG_INTERVAL INTEGER NOT NULL DEFAULT 2")
                db.execSQL("ALTER TABLE $TABLE_REMINDERS ADD COLUMN $COL_NAG_REMAINING INTEGER NOT NULL DEFAULT 3")
                db.execSQL("ALTER TABLE $TABLE_REMINDERS ADD COLUMN $COL_CUSTOM_RINGTONE_URI TEXT")
                db.execSQL("ALTER TABLE $TABLE_REMINDERS ADD COLUMN $COL_VIBRATION_PATTERN TEXT NOT NULL DEFAULT 'STANDARD'")
                db.execSQL("ALTER TABLE $TABLE_REMINDERS ADD COLUMN $COL_VOICE_MEMO_PATH TEXT")
            } catch (_: Exception) {
            }
        }
        if (oldVersion < 4) {
            try {
                db.execSQL("ALTER TABLE $TABLE_REMINDERS ADD COLUMN $COL_CONTACT_NAME TEXT")
                db.execSQL("ALTER TABLE $TABLE_REMINDERS ADD COLUMN $COL_CONTACT_PHONE TEXT")
            } catch (_: Exception) {
            }
        }
    }

    private fun refreshCache() {
        try {
            val list = queryAllSync()
            _remindersFlow.value = list
        } catch (_: Exception) {
            // Safe fallback during first-time database creation
        }
    }

    private fun queryAllSync(): List<Reminder> {
        val list = mutableListOf<Reminder>()
        val db = readableDatabase
        val cursor = db.query(
            TABLE_REMINDERS,
            null,
            null,
            null,
            null,
            null,
            "$COL_SCHEDULED_TIME ASC"
        )
        cursor.use {
            while (it.moveToNext()) {
                list.add(cursorToReminder(it))
            }
        }
        return list
    }

    override fun getAllFlow(): Flow<List<Reminder>> = _remindersFlow.asStateFlow()

    override suspend fun getAll(): List<Reminder> = withContext(ioDispatcher) {
        queryAllSync()
    }

    override suspend fun getById(id: Long): Reminder? = withContext(ioDispatcher) {
        val db = readableDatabase
        val cursor = db.query(
            TABLE_REMINDERS,
            null,
            "$COL_ID = ?",
            arrayOf(id.toString()),
            null,
            null,
            null
        )
        cursor.use {
            if (it.moveToFirst()) cursorToReminder(it) else null
        }
    }

    override suspend fun getNextUpcoming(): Reminder? = withContext(ioDispatcher) {
        val now = System.currentTimeMillis() - 60_000L
        val db = readableDatabase
        val cursor = db.query(
            TABLE_REMINDERS,
            null,
            "$COL_STATUS IN (?, ?) AND $COL_SCHEDULED_TIME >= ?",
            arrayOf(ReminderStatus.SCHEDULED.name, ReminderStatus.SNOOZED.name, now.toString()),
            null,
            null,
            "$COL_SCHEDULED_TIME ASC",
            "1"
        )
        cursor.use {
            if (it.moveToFirst()) cursorToReminder(it) else null
        }
    }

    override suspend fun getActiveScheduled(): List<Reminder> = withContext(ioDispatcher) {
        val list = mutableListOf<Reminder>()
        val db = readableDatabase
        val cursor = db.query(
            TABLE_REMINDERS,
            null,
            "$COL_STATUS IN (?, ?)",
            arrayOf(ReminderStatus.SCHEDULED.name, ReminderStatus.SNOOZED.name),
            null,
            null,
            "$COL_SCHEDULED_TIME ASC"
        )
        cursor.use {
            while (it.moveToNext()) {
                list.add(cursorToReminder(it))
            }
        }
        list
    }

    override suspend fun insert(reminder: Reminder): Long = withContext(ioDispatcher) {
        val db = writableDatabase
        val values = reminderToContentValues(reminder)
        val id = db.insert(TABLE_REMINDERS, null, values)
        refreshCache()
        id
    }

    override suspend fun update(reminder: Reminder) = withContext(ioDispatcher) {
        val db = writableDatabase
        val values = reminderToContentValues(reminder)
        db.update(
            TABLE_REMINDERS,
            values,
            "$COL_ID = ?",
            arrayOf(reminder.id.toString())
        )
        refreshCache()
    }

    override suspend fun delete(id: Long) = withContext(ioDispatcher) {
        val db = writableDatabase
        db.delete(
            TABLE_REMINDERS,
            "$COL_ID = ?",
            arrayOf(id.toString())
        )
        refreshCache()
    }

    override suspend fun updateStatus(id: Long, status: ReminderStatus) = withContext(ioDispatcher) {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COL_STATUS, status.name)
            if (status == ReminderStatus.COMPLETED || status == ReminderStatus.MISSED) {
                put(COL_LAST_TRIGGERED, System.currentTimeMillis())
            }
        }
        db.update(
            TABLE_REMINDERS,
            values,
            "$COL_ID = ?",
            arrayOf(id.toString())
        )
        refreshCache()
    }

    override suspend fun snooze(id: Long, newScheduledTimeEpochMillis: Long) = withContext(ioDispatcher) {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COL_SCHEDULED_TIME, newScheduledTimeEpochMillis)
            put(COL_STATUS, ReminderStatus.SNOOZED.name)
        }
        db.update(
            TABLE_REMINDERS,
            values,
            "$COL_ID = ?",
            arrayOf(id.toString())
        )
        refreshCache()
    }

    override suspend fun updateSubtasks(id: Long, subtasks: List<SubTask>) = withContext(ioDispatcher) {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COL_SUBTASKS, gson.toJson(subtasks))
        }
        db.update(
            TABLE_REMINDERS,
            values,
            "$COL_ID = ?",
            arrayOf(id.toString())
        )
        refreshCache()
    }

    override suspend fun triggerNagSnooze(id: Long, newTime: Long, remainingCount: Int) = withContext(ioDispatcher) {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COL_SCHEDULED_TIME, newTime)
            put(COL_STATUS, ReminderStatus.SNOOZED.name)
            put(COL_NAG_REMAINING, remainingCount)
        }
        db.update(
            TABLE_REMINDERS,
            values,
            "$COL_ID = ?",
            arrayOf(id.toString())
        )
        refreshCache()
    }

    override suspend fun exportToJson(): String = withContext(ioDispatcher) {
        val list = queryAllSync()
        gson.toJson(list)
    }

    override suspend fun importFromJson(jsonString: String): Int = withContext(ioDispatcher) {
        try {
            val list: List<Reminder> = gson.fromJson(jsonString, reminderListType)
            val db = writableDatabase
            var count = 0
            db.beginTransaction()
            try {
                for (r in list) {
                    val values = reminderToContentValues(r.copy(id = 0L))
                    db.insert(TABLE_REMINDERS, null, values)
                    count++
                }
                db.setTransactionSuccessful()
            } finally {
                db.endTransaction()
            }
            refreshCache()
            count
        } catch (_: Exception) {
            0
        }
    }

    private fun cursorToReminder(cursor: Cursor): Reminder {
        val id = cursor.getLong(cursor.getColumnIndexOrThrow(COL_ID))
        val title = cursor.getString(cursor.getColumnIndexOrThrow(COL_TITLE))
        val description = cursor.getString(cursor.getColumnIndexOrThrow(COL_DESCRIPTION)) ?: ""
        val scheduledTime = cursor.getLong(cursor.getColumnIndexOrThrow(COL_SCHEDULED_TIME))
        val repeatIntervalStr = cursor.getString(cursor.getColumnIndexOrThrow(COL_REPEAT_INTERVAL))
        val repeatInterval = try {
            RepeatInterval.valueOf(repeatIntervalStr)
        } catch (_: Exception) {
            RepeatInterval.NONE
        }
        val customDaysStr = cursor.getString(cursor.getColumnIndexOrThrow(COL_CUSTOM_DAYS))
        val customDays: List<Int> = if (!customDaysStr.isNullOrBlank()) {
            try {
                gson.fromJson(customDaysStr, intListType)
            } catch (_: Exception) {
                emptyList()
            }
        } else emptyList()

        val isVoiceEnabled = cursor.getInt(cursor.getColumnIndexOrThrow(COL_IS_VOICE_ENABLED)) == 1
        val alertSound = cursor.getString(cursor.getColumnIndexOrThrow(COL_ALERT_SOUND)) ?: "Default"
        val isVibrationEnabled = cursor.getInt(cursor.getColumnIndexOrThrow(COL_IS_VIBRATION_ENABLED)) == 1
        val snoozeDuration = cursor.getInt(cursor.getColumnIndexOrThrow(COL_SNOOZE_DURATION))
        val statusStr = cursor.getString(cursor.getColumnIndexOrThrow(COL_STATUS))
        val status = try {
            ReminderStatus.valueOf(statusStr)
        } catch (_: Exception) {
            ReminderStatus.SCHEDULED
        }

        // Category & Caller Persona & Pre-reminder
        val categoryIdx = cursor.getColumnIndex(COL_CATEGORY)
        val category = if (categoryIdx >= 0 && !cursor.isNull(categoryIdx)) {
            try { ReminderCategory.valueOf(cursor.getString(categoryIdx)) } catch (_: Exception) { ReminderCategory.GENERAL }
        } else ReminderCategory.GENERAL

        val callerIdx = cursor.getColumnIndex(COL_CALLER_PERSONA)
        val callerPersona = if (callerIdx >= 0 && !cursor.isNull(callerIdx)) {
            try { CallerPersona.valueOf(cursor.getString(callerIdx)) } catch (_: Exception) { CallerPersona.ASSISTANT }
        } else CallerPersona.ASSISTANT

        val preReminderIdx = cursor.getColumnIndex(COL_PRE_REMINDER)
        val preReminderMinutes = if (preReminderIdx >= 0 && !cursor.isNull(preReminderIdx)) {
            cursor.getInt(preReminderIdx)
        } else 0

        // Subtasks
        val subtasksIdx = cursor.getColumnIndex(COL_SUBTASKS)
        val subtasks: List<SubTask> = if (subtasksIdx >= 0 && !cursor.isNull(subtasksIdx)) {
            try {
                gson.fromJson(cursor.getString(subtasksIdx), subtaskListType) ?: emptyList()
            } catch (_: Exception) {
                emptyList()
            }
        } else emptyList()

        // Nag mode & Escalation
        val isNagIdx = cursor.getColumnIndex(COL_IS_NAG_MODE)
        val isNagMode = isNagIdx >= 0 && cursor.getInt(isNagIdx) == 1

        val nagIntervalIdx = cursor.getColumnIndex(COL_NAG_INTERVAL)
        val nagIntervalMinutes = if (nagIntervalIdx >= 0 && !cursor.isNull(nagIntervalIdx)) cursor.getInt(nagIntervalIdx) else 2

        val nagRemainingIdx = cursor.getColumnIndex(COL_NAG_REMAINING)
        val nagRemainingCount = if (nagRemainingIdx >= 0 && !cursor.isNull(nagRemainingIdx)) cursor.getInt(nagRemainingIdx) else 3

        // Custom ringtone & Vibration pattern & Voice memo
        val customRingtoneIdx = cursor.getColumnIndex(COL_CUSTOM_RINGTONE_URI)
        val customRingtoneUri = if (customRingtoneIdx >= 0 && !cursor.isNull(customRingtoneIdx)) cursor.getString(customRingtoneIdx) else null

        val vibrationPatternIdx = cursor.getColumnIndex(COL_VIBRATION_PATTERN)
        val vibrationPattern = if (vibrationPatternIdx >= 0 && !cursor.isNull(vibrationPatternIdx)) {
            try {
                VibrationPattern.valueOf(cursor.getString(vibrationPatternIdx))
            } catch (_: Exception) {
                VibrationPattern.STANDARD
            }
        } else VibrationPattern.STANDARD

        val voiceMemoIdx = cursor.getColumnIndex(COL_VOICE_MEMO_PATH)
        val voiceMemoPath = if (voiceMemoIdx >= 0 && !cursor.isNull(voiceMemoIdx)) cursor.getString(voiceMemoIdx) else null

        val contactNameIdx = cursor.getColumnIndex(COL_CONTACT_NAME)
        val contactName = if (contactNameIdx >= 0 && !cursor.isNull(contactNameIdx)) cursor.getString(contactNameIdx) else null

        val contactPhoneIdx = cursor.getColumnIndex(COL_CONTACT_PHONE)
        val contactPhone = if (contactPhoneIdx >= 0 && !cursor.isNull(contactPhoneIdx)) cursor.getString(contactPhoneIdx) else null

        val createdAt = cursor.getLong(cursor.getColumnIndexOrThrow(COL_CREATED_AT))
        val lastTriggeredIndex = cursor.getColumnIndexOrThrow(COL_LAST_TRIGGERED)
        val lastTriggered = if (cursor.isNull(lastTriggeredIndex)) null else cursor.getLong(lastTriggeredIndex)

        return Reminder(
            id = id,
            title = title,
            description = description,
            scheduledTimeEpochMillis = scheduledTime,
            repeatInterval = repeatInterval,
            customDaysOfWeek = customDays,
            isVoiceAnnouncementEnabled = isVoiceEnabled,
            alertSound = alertSound,
            isVibrationEnabled = isVibrationEnabled,
            snoozeDurationMinutes = snoozeDuration,
            status = status,
            category = category,
            callerPersona = callerPersona,
            preReminderMinutes = preReminderMinutes,
            subtasks = subtasks,
            isNagMode = isNagMode,
            nagIntervalMinutes = nagIntervalMinutes,
            nagRemainingCount = nagRemainingCount,
            customRingtoneUri = customRingtoneUri,
            vibrationPattern = vibrationPattern,
            voiceMemoPath = voiceMemoPath,
            contactName = contactName,
            contactPhoneNumber = contactPhone,
            createdAtEpochMillis = createdAt,
            lastTriggeredEpochMillis = lastTriggered
        )
    }

    private fun reminderToContentValues(reminder: Reminder): ContentValues {
        return ContentValues().apply {
            if (reminder.id > 0) {
                put(COL_ID, reminder.id)
            }
            put(COL_TITLE, reminder.title)
            put(COL_DESCRIPTION, reminder.description)
            put(COL_SCHEDULED_TIME, reminder.scheduledTimeEpochMillis)
            put(COL_REPEAT_INTERVAL, reminder.repeatInterval.name)
            put(COL_CUSTOM_DAYS, gson.toJson(reminder.customDaysOfWeek))
            put(COL_IS_VOICE_ENABLED, if (reminder.isVoiceAnnouncementEnabled) 1 else 0)
            put(COL_ALERT_SOUND, reminder.alertSound)
            put(COL_IS_VIBRATION_ENABLED, if (reminder.isVibrationEnabled) 1 else 0)
            put(COL_SNOOZE_DURATION, reminder.snoozeDurationMinutes)
            put(COL_STATUS, reminder.status.name)
            put(COL_CATEGORY, reminder.category.name)
            put(COL_CALLER_PERSONA, reminder.callerPersona.name)
            put(COL_PRE_REMINDER, reminder.preReminderMinutes)
            put(COL_SUBTASKS, gson.toJson(reminder.subtasks))
            put(COL_IS_NAG_MODE, if (reminder.isNagMode) 1 else 0)
            put(COL_NAG_INTERVAL, reminder.nagIntervalMinutes)
            put(COL_NAG_REMAINING, reminder.nagRemainingCount)
            put(COL_CUSTOM_RINGTONE_URI, reminder.customRingtoneUri)
            put(COL_VIBRATION_PATTERN, reminder.vibrationPattern.name)
            put(COL_VOICE_MEMO_PATH, reminder.voiceMemoPath)
            put(COL_CONTACT_NAME, reminder.contactName)
            put(COL_CONTACT_PHONE, reminder.contactPhoneNumber)
            put(COL_CREATED_AT, reminder.createdAtEpochMillis)
            if (reminder.lastTriggeredEpochMillis != null) {
                put(COL_LAST_TRIGGERED, reminder.lastTriggeredEpochMillis)
            } else {
                putNull(COL_LAST_TRIGGERED)
            }
        }
    }
}
