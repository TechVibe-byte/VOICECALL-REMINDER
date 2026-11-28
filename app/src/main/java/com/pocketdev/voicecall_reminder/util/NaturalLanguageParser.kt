package com.pocketdev.voicecall_reminder.util

import com.pocketdev.voicecall_reminder.data.model.CallerPersona
import com.pocketdev.voicecall_reminder.data.model.ReminderCategory
import com.pocketdev.voicecall_reminder.data.model.RepeatInterval
import java.util.Calendar
import java.util.regex.Pattern

data class ParsedReminderInput(
    val title: String,
    val targetEpochMillis: Long,
    val repeatInterval: RepeatInterval = RepeatInterval.NONE,
    val category: ReminderCategory = ReminderCategory.GENERAL,
    val callerPersona: CallerPersona = CallerPersona.ASSISTANT
)

object NaturalLanguageParser {

    fun parse(input: String): ParsedReminderInput? {
        val raw = input.trim()
        if (raw.isBlank()) return null

        var text = raw
        val calendar = Calendar.getInstance().apply {
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        var detectedRepeat = RepeatInterval.NONE
        val lower = text.lowercase()

        // 1. Detect recurrence
        when {
            lower.contains("every year") || lower.contains("yearly") || lower.contains("annually") || lower.contains("annual") -> {
                detectedRepeat = RepeatInterval.YEARLY
                text = text.replace(Regex("(?i)\\b(every year|yearly|annually|annual)\\b"), "")
            }
            lower.contains("every day") || lower.contains("daily") -> {
                detectedRepeat = RepeatInterval.DAILY
                text = text.replace(Regex("(?i)\\b(every day|daily)\\b"), "")
            }
            lower.contains("every weekday") || lower.contains("weekdays") -> {
                detectedRepeat = RepeatInterval.WEEKDAYS
                text = text.replace(Regex("(?i)\\b(every weekday|weekdays)\\b"), "")
            }
            lower.contains("every week") || lower.contains("weekly") -> {
                detectedRepeat = RepeatInterval.WEEKLY
                text = text.replace(Regex("(?i)\\b(every week|weekly)\\b"), "")
            }
        }

        // 2. Relative offset ("in 15 minutes", "in 2 hours")
        val inMinutesMatch = Regex("(?i)\\bin (\\d+)\\s*(min|minute|minutes)\\b").find(text)
        val inHoursMatch = Regex("(?i)\\bin (\\d+)\\s*(hour|hours|hr|hrs)\\b").find(text)
        var timeSet = false

        if (inMinutesMatch != null) {
            val mins = inMinutesMatch.groupValues[1].toIntOrNull() ?: 10
            calendar.add(Calendar.MINUTE, mins)
            text = text.replace(inMinutesMatch.value, "")
            timeSet = true
        } else if (inHoursMatch != null) {
            val hrs = inHoursMatch.groupValues[1].toIntOrNull() ?: 1
            calendar.add(Calendar.HOUR_OF_DAY, hrs)
            text = text.replace(inHoursMatch.value, "")
            timeSet = true
        }

        // 3. Date detection ("November 20", "March 15th", "tomorrow", "tonight", "today", "next monday", etc.)
        var dateExplicitlySet = false
        if (!timeSet) {
            // Month and Day detection (e.g., "on November 20", "Nov 20th", "20th November", "March 5")
            val monthMap = mapOf(
                "january" to 0, "jan" to 0,
                "february" to 1, "feb" to 1,
                "march" to 2, "mar" to 2,
                "april" to 3, "apr" to 3,
                "may" to 4,
                "june" to 5, "jun" to 5,
                "july" to 6, "jul" to 6,
                "august" to 7, "aug" to 7,
                "september" to 8, "sep" to 8, "sept" to 8,
                "october" to 9, "oct" to 9,
                "november" to 10, "nov" to 10,
                "december" to 11, "dec" to 11
            )
            val monthNamesPattern = "january|jan|february|feb|march|mar|april|apr|may|june|jun|july|jul|august|aug|september|sep|sept|october|oct|november|nov|december|dec"
            
            // Format A: "November 20th" or "on Nov 20, 2026"
            val monthDayRegex = Regex("(?i)\\b(?:on\\s+)?($monthNamesPattern)\\s+(\\d{1,2})(?:st|nd|rd|th)?(?:\\s*,?\\s*(\\d{4}))?\\b")
            // Format B: "20th of November" or "20 Nov 2026"
            val dayMonthRegex = Regex("(?i)\\b(?:on\\s+)?(\\d{1,2})(?:st|nd|rd|th)?\\s+(?:of\\s+)?($monthNamesPattern)(?:\\s*,?\\s*(\\d{4}))?\\b")

            val matchA = monthDayRegex.find(text)
            val matchB = if (matchA == null) dayMonthRegex.find(text) else null

            if (matchA != null) {
                val monthStr = matchA.groupValues[1].lowercase()
                val day = matchA.groupValues[2].toIntOrNull() ?: 1
                val yearStr = matchA.groupValues[3]
                val month = monthMap[monthStr] ?: 0

                calendar.set(Calendar.MONTH, month)
                calendar.set(Calendar.DAY_OF_MONTH, day)
                if (yearStr.isNotBlank()) {
                    calendar.set(Calendar.YEAR, yearStr.toInt())
                } else {
                    val nowCal = Calendar.getInstance()
                    if (calendar.get(Calendar.MONTH) < nowCal.get(Calendar.MONTH) ||
                        (calendar.get(Calendar.MONTH) == nowCal.get(Calendar.MONTH) && calendar.get(Calendar.DAY_OF_MONTH) < nowCal.get(Calendar.DAY_OF_MONTH))) {
                        calendar.add(Calendar.YEAR, 1)
                    }
                }
                text = text.replace(matchA.value, "")
                dateExplicitlySet = true
            } else if (matchB != null) {
                val day = matchB.groupValues[1].toIntOrNull() ?: 1
                val monthStr = matchB.groupValues[2].lowercase()
                val yearStr = matchB.groupValues[3]
                val month = monthMap[monthStr] ?: 0

                calendar.set(Calendar.MONTH, month)
                calendar.set(Calendar.DAY_OF_MONTH, day)
                if (yearStr.isNotBlank()) {
                    calendar.set(Calendar.YEAR, yearStr.toInt())
                } else {
                    val nowCal = Calendar.getInstance()
                    if (calendar.get(Calendar.MONTH) < nowCal.get(Calendar.MONTH) ||
                        (calendar.get(Calendar.MONTH) == nowCal.get(Calendar.MONTH) && calendar.get(Calendar.DAY_OF_MONTH) < nowCal.get(Calendar.DAY_OF_MONTH))) {
                        calendar.add(Calendar.YEAR, 1)
                    }
                }
                text = text.replace(matchB.value, "")
                dateExplicitlySet = true
            } else if (Regex("(?i)\\btomorrow\\b").containsMatchIn(text)) {
                calendar.add(Calendar.DAY_OF_YEAR, 1)
                text = text.replace(Regex("(?i)\\btomorrow\\b"), "")
                dateExplicitlySet = true
            } else if (Regex("(?i)\\btonight\\b").containsMatchIn(text)) {
                calendar.set(Calendar.HOUR_OF_DAY, 20)
                calendar.set(Calendar.MINUTE, 0)
                text = text.replace(Regex("(?i)\\btonight\\b"), "")
                timeSet = true
                dateExplicitlySet = true
            } else if (Regex("(?i)\\btoday\\b").containsMatchIn(text)) {
                text = text.replace(Regex("(?i)\\btoday\\b"), "")
                dateExplicitlySet = true
            }

            // Days of the week (e.g. "on Friday", "next Monday")
            if (!dateExplicitlySet) {
                val dayOfWeekMap = mapOf(
                    "sunday" to Calendar.SUNDAY,
                    "monday" to Calendar.MONDAY,
                    "tuesday" to Calendar.TUESDAY,
                    "wednesday" to Calendar.WEDNESDAY,
                    "thursday" to Calendar.THURSDAY,
                    "friday" to Calendar.FRIDAY,
                    "saturday" to Calendar.SATURDAY
                )
                for ((dayName, dayConstant) in dayOfWeekMap) {
                    val match = Regex("(?i)\\b(on|next)?\\s*" + dayName + "\\b").find(text)
                    if (match != null) {
                        val currentDay = calendar.get(Calendar.DAY_OF_WEEK)
                        var daysUntil = (dayConstant - currentDay + 7) % 7
                        if (daysUntil == 0) daysUntil = 7
                        calendar.add(Calendar.DAY_OF_YEAR, daysUntil)
                        text = text.replace(match.value, "")
                        dateExplicitlySet = true
                        break
                    }
                }
            }
        }

        // 4. Exact time detection ("at 3pm", "at 4:30 PM", "at 10 am", "3:30pm", "14:00")
        if (!timeSet) {
            val timeRegex = Regex("(?i)\\b(?:at\\s+)?(\\d{1,2})(?::(\\d{2}))?\\s*(am|pm)?\\b")
            val timeMatch = timeRegex.findAll(text).lastOrNull()
            if (timeMatch != null) {
                val hourRaw = timeMatch.groupValues[1].toIntOrNull() ?: 9
                val minRaw = timeMatch.groupValues[2].toIntOrNull() ?: 0
                val ampm = timeMatch.groupValues[3].lowercase()

                var finalHour = hourRaw
                if (ampm == "pm" && finalHour < 12) finalHour += 12
                if (ampm == "am" && finalHour == 12) finalHour = 0

                // If no am/pm specified and hour < 8, assume afternoon (e.g. "at 4" -> 4 PM)
                if (ampm.isEmpty() && finalHour in 1..7) finalHour += 12

                calendar.set(Calendar.HOUR_OF_DAY, finalHour)
                calendar.set(Calendar.MINUTE, minRaw)
                text = text.replace(timeMatch.value, "")
                timeSet = true
            } else {
                // If a date was explicitly specified (like birthday or wedding), default time to 9:00 AM instead of now + 1hr
                if (dateExplicitlySet) {
                    calendar.set(Calendar.HOUR_OF_DAY, 9)
                    calendar.set(Calendar.MINUTE, 0)
                } else {
                    calendar.add(Calendar.HOUR_OF_DAY, 1)
                    calendar.set(Calendar.MINUTE, 0)
                }
            }
        }

        // If time is in the past and no explicit future date was given, move to tomorrow
        if (!dateExplicitlySet && calendar.timeInMillis <= System.currentTimeMillis()) {
            calendar.add(Calendar.DAY_OF_YEAR, 1)
        }

        // 5. Clean up remaining title text
        var cleanedTitle = text
            .replace(Regex("(?i)\\b(at|on|every|in|reminder for|remind me to|remind me)\\b"), " ")
            .replace(Regex("\\s+"), " ")
            .trim()

        if (cleanedTitle.isBlank()) {
            cleanedTitle = raw
        } else {
            cleanedTitle = cleanedTitle.replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }
        }

        val lTitle = cleanedTitle.lowercase()

        // Default birthday & anniversary recurrence to YEARLY if not already set and not explicitly one-time
        if (detectedRepeat == RepeatInterval.NONE && !lower.contains("one-time") && !lower.contains("once")) {
            if (lTitle.contains("birthday") || lTitle.contains("bday") || lTitle.contains("anniversary")) {
                detectedRepeat = RepeatInterval.YEARLY
            }
        }

        // 6. Infer category and persona
        val (category, persona) = when {
            lTitle.contains("birthday") || lTitle.contains("bday") -> {
                ReminderCategory.BIRTHDAY to CallerPersona.CELEBRATION_HOST
            }
            lTitle.contains("wedding") || lTitle.contains("marriage") -> {
                ReminderCategory.WEDDING to CallerPersona.EVENT_PLANNER
            }
            lTitle.contains("anniversary") -> {
                ReminderCategory.ANNIVERSARY to CallerPersona.CELEBRATION_HOST
            }
            lTitle.contains("party") || lTitle.contains("celebration") || lTitle.contains("ceremony") -> {
                ReminderCategory.CELEBRATION to CallerPersona.CELEBRATION_HOST
            }
            lTitle.contains("med") || lTitle.contains("pill") || lTitle.contains("doctor") ||
            lTitle.contains("clinic") || lTitle.contains("dentist") || lTitle.contains("health") ||
            lTitle.contains("blood pressure") || lTitle.contains("vitamin") -> {
                ReminderCategory.HEALTH to CallerPersona.HEALTH_COACH
            }
            lTitle.contains("gym") || lTitle.contains("workout") || lTitle.contains("run") ||
            lTitle.contains("yoga") || lTitle.contains("exercise") || lTitle.contains("walk") -> {
                ReminderCategory.HABITS to CallerPersona.FITNESS_COACH
            }
            lTitle.contains("bill") || lTitle.contains("pay") || lTitle.contains("rent") ||
            lTitle.contains("tax") || lTitle.contains("bank") || lTitle.contains("invoice") -> {
                ReminderCategory.FINANCE to CallerPersona.ASSISTANT
            }
            lTitle.contains("meeting") || lTitle.contains("sync") || lTitle.contains("report") ||
            lTitle.contains("client") || lTitle.contains("office") || lTitle.contains("deadline") ||
            lTitle.contains("project") -> {
                ReminderCategory.WORK to CallerPersona.WORK_OFFICE
            }
            else -> ReminderCategory.GENERAL to CallerPersona.ASSISTANT
        }

        return ParsedReminderInput(
            title = cleanedTitle,
            targetEpochMillis = calendar.timeInMillis,
            repeatInterval = detectedRepeat,
            category = category,
            callerPersona = persona
        )
    }
}
