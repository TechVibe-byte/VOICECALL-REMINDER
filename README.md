# 📞 VoiceCall Reminder (Nomatic Remind) ⏰🗣️

[![Platform](https://img.shields.io/badge/Platform-Android%208.0%2B%20(API%2026%E2%80%9335%2B)-brightgreen.svg?style=flat-square&logo=android)](https://www.android.com/)
[![Language](https://img.shields.io/badge/Kotlin-2.0%2B-purple.svg?style=flat-square&logo=kotlin)](https://kotlinlang.org/)
[![UI](https://img.shields.io/badge/UI-Jetpack%20Compose%20%2B%20Material%203-blue.svg?style=flat-square&logo=jetpackcompose)](https://developer.android.com/jetpack/compose)
[![Style](https://img.shields.io/badge/Design-Nothing%20OS%20%2F%20Ndot%20Aesthetic-black.svg?style=flat-square)](https://nothing.tech)
[![Download APK](https://img.shields.io/badge/Download-APK%20(Direct)-success.svg?style=flat-square&logo=android)](../../releases/latest)
[![CI Build](https://img.shields.io/badge/Build-GitHub%20Actions-blue.svg?style=flat-square&logo=githubactions)](../../actions/workflows/build-apk.yml)
[![License](https://img.shields.io/badge/License-MIT-lightgrey.svg?style=flat-square)](LICENSE)
[![Privacy](https://img.shields.io/badge/Privacy-100%25%20On--Device%20%7C%20No%20Cloud-success.svg?style=flat-square)](https://developer.android.com/reference/android/speech/tts/TextToSpeech)

> **Never miss a crucial moment again.**
> Standard reminder apps send quiet banner notifications that get lost in the noise of dozens of daily alerts. **VoiceCall Reminder** changes the game: when your reminder is due, your phone rings **just like an incoming phone call**, wakes up your screen, and **speaks your task aloud** the moment you answer! 🎙️✨

---

## 📥 How to Download & Install the APK

You can easily download and install the app directly on your Android phone using GitHub Actions:

### Option 1: Direct Download via GitHub Releases (Recommended) 🌟
1. Go to the **[Releases](../../releases/latest)** section of this GitHub repository.
2. Under **Assets**, click on `VoiceCall-Reminder-debug.apk` to download the APK.
3. Open the downloaded file on your Android device to install!

### Option 2: Download the Latest Build Artifact from GitHub Actions 🚀
Every push and update automatically builds a fresh APK:
1. Go to the **[Actions](../../actions/workflows/build-apk.yml)** tab at the top of this repository.
2. Click on the latest workflow run (e.g. *"Build & Release Android APK"*).
3. Scroll down to the bottom of the page to find the **Artifacts** section.
4. Click **`VoiceCall-Reminder-debug-apk`** to download the zip containing the ready-to-install APK!

### Option 3: Trigger a Manual Build with One Click ⚡
1. Go to **Actions ➔ Build & Release Android APK**.
2. Click the **"Run workflow"** button on the right.
3. (Optional) Check *"Publish as a public GitHub Release?"* if you want it published under Releases.
4. Click **Run workflow**. In ~2 minutes, your fresh APK is ready for download!

> [!TIP]
> **Android Installation Note**: If your Android device shows *"Install unknown apps"*, tap **Settings** and allow your browser or file manager to install applications. This is standard for apps downloaded directly outside the Google Play Store.

---

## 📸 Screenshots & Visual Tour

<div align="center">

| 🏠 Smart Dashboard & AI Bot | 📋 Categorized Reminders List | 📅 Interactive Home Screen Widget |
| :---: | :---: | :---: |
| <img src="screenshots/dashboard.jpg" width="260" alt="Nomatic Remind Dashboard Screen" /> | <img src="screenshots/reminders_list.jpg" width="260" alt="Filtered Reminders List Screen" /> | <img src="screenshots/home_widget.jpg" width="260" alt="Interactive Android Home Screen Widget" /> |
| *Hero next call, metrics & AI Bot* | *Completed tasks, categories & actions* | *Live 7-day calendar & 1-tap Done* |

</div>

---

## 📖 Table of Contents

- [📥 How to Download & Install the APK](#-how-to-download--install-the-apk)
- [📸 Screenshots & Visual Tour](#-screenshots--visual-tour)
- [🌟 Why VoiceCall Reminder?](#-why-voicecall-reminder)
- [✨ Key Features at a Glance](#-key-features-at-a-glance)
- [🔍 In-Depth Feature Tour](#-in-depth-feature-tour)
  - [1. 📲 Incoming Call Wake-Up Screen](#1--incoming-call-wake-up-screen)
  - [2. 🗣️ On-Device Text-To-Speech (TTS) Voice Engine](#2-️-on-device-text-to-speech-tts-voice-engine)
  - [3. 🤖 AI Voice Bot & Natural Language Scheduling](#3--ai-voice-bot--natural-language-scheduling)
  - [4. 🎙️ Hands-Free Voice Commands ("Done", "Snooze", "Dismiss")](#4-️-hands-free-voice-commands-done-snooze-dismiss)
  - [5. 📼 Voice Memos & Audio Recordings](#5--voice-memos--audio-recordings)
  - [6. 👤 Contact Actions (Direct Dial & WhatsApp Integration)](#6--contact-actions-direct-dial--whatsapp-integration)
  - [7. 📋 Interactive In-Call Subtask Checklist](#7--interactive-in-call-subtask-checklist)
  - [8. 🚨 Nag Mode (Persistent Anti-Procrastination)](#8--nag-mode-persistent-anti-procrastination)
  - [9. 📱 Interactive Home Screen Widget (Calendar & Upcoming)](#9--interactive-home-screen-widget-calendar--upcoming)
  - [10. ⚡ Quick Settings Tile](#10--quick-settings-tile)
- [🔄 How It Works (Life of a Reminder)](#-how-it-works-life-of-a-reminder)
- [📱 Step-by-Step User Guides](#-step-by-step-user-guides)
  - [How to Create a Reminder Manually](#how-to-create-a-reminder-manually)
  - [How to Use the AI Voice Bot](#how-to-use-the-ai-voice-bot)
  - [How to Answer Calls Hands-Free](#how-to-answer-calls-hands-free)
  - [How to Set Up the Home Screen Widget](#how-to-set-up-the-home-screen-widget)
- [🎭 Caller Personas & Categories](#-caller-personas--categories)
- [🏗️ Technical Architecture](#️-technical-architecture)
- [🛡️ Permissions & Battery Optimization Guide](#️-permissions--battery-optimization-guide)
- [💻 Build & Installation Guide](#-build--installation-guide)
- [❓ Frequently Asked Questions (FAQ)](#-frequently-asked-questions-faq)

---

## 🌟 Why VoiceCall Reminder?

Most reminder apps fail because of **Notification Blindness**:
- 🔕 Banners blend in with emails, news, social media, and chat messages.
- 😴 Silent alerts on the lock screen sit unread for hours.
- ✋ Dismissing an alert with one swipe means you immediately forget what it said.

**VoiceCall Reminder bridges task scheduling with the urgency of a real telephone call:**

| Traditional Reminder Apps 😴 | VoiceCall Reminder 🚀 |
| :--- | :--- |
| Quiet vibration or single ping | Full incoming phone call ringtone & rhythmic vibration |
| Hidden behind lockscreen | High-priority full-screen wake up over lock screen |
| Text-only preview you must read | Clear spoken voice announcement using on-device TTS |
| Requires manual hands-on tap | Hands-free voice recognition ("Done", "Snooze") |
| Single dismiss dismisses forever | Configurable Nag Mode re-rings until completed |
| Static list of tasks | Interactive widget with 7-day calendar & quick-add dialog |

---

## ✨ Key Features at a Glance

- 📞 **Simulated Incoming Call Interface**: Displays caller avatar, persona title, and full-screen pulsing radar animations.
- 🗣️ **100% Private On-Device Voice Engine**: Speaks reminder titles and details aloud without sending data to third-party servers.
- 🤖 **Smart AI Natural Language Parser**: Create reminders by speaking naturally (e.g., *"Take vitamin D tomorrow at 9 AM"* or *"Call team meeting every weekday at 10 AM"*).
- 🎙️ **Hands-Free Voice Recognition**: Speak *"Done"*, *"Snooze"*, or *"Dismiss"* during a call—perfect for cooking, driving, or exercising!
- 📼 **Personal Voice Memo Attachments**: Record your own voice notes to play aloud when the alarm fires.
- 👤 **Contact Quick Actions**: Attach a contact to dial directly or launch a WhatsApp chat with a pre-filled message upon answering.
- 📋 **In-Call Subtasks**: Check off multi-step tasks right from the live call screen.
- 🚨 **Persistent Nag Mode**: Keeps re-ringing at set intervals (e.g., every 2 minutes) until you acknowledge or complete the task.
- ⏰ **Pre-Reminder Alerts**: Get notified 5, 10, 15, or 30 minutes in advance of your major event.
- 📅 **Interactive Home Screen Widget**: Dual-mode widget featuring Upcoming reminders with pagination and a 7-day weekly Calendar with event dot indicators.
- ⚡ **Android Quick Settings Tile**: Add a reminder from anywhere on your device with a single pull from the notification shade.
- 🎨 **Nothing OS & Ndot Aesthetic**: Clean monochrome dark surface typography paired with vibrant crimson (`NothingRed`) and emerald mint (`AccentMint`) highlights.

---

## 🔍 In-Depth Feature Tour

### 1. 📲 Incoming Call Wake-Up Screen
When a reminder triggers:
- **Lock Screen Takeover**: Safely turns on the screen and overlays the lock screen using Android's `USE_FULL_SCREEN_INTENT`, `showWhenLocked`, and `turnScreenOn` APIs.
- **Ringing Animation**: Smooth concentric radar pulse ripples radiate from the avatar.
- **Answer & Dismiss Controls**: 
  - 🟢 **Swipe / Tap to Answer**: Stops the ringtone and immediately starts the voice announcement.
  - 🔴 **Decline / Dismiss**: Silences the alarm or triggers auto-snooze according to your nag settings.
- **Safety Auto-Snooze**: If unanswered after 45 seconds, the call gracefully falls back to an ongoing heads-up notification so your battery is never drained.

```
       ┌───────────────────────────────┐
       │         INCOMING CALL         │
       │                               │
       │             ( 🤖 )            │
       │         (((   |   )))         │
       │                               │
       │      VoiceCall Assistant      │
       │     "Team Sprint Standup"     │
       │                               │
       │   [ 🔴 Decline ]  [ 🟢 Answer ]│
       └───────────────────────────────┘
```

<p align="center">
  <img src="screenshots/dashboard.jpg" width="280" alt="Nomatic Remind Dashboard Screen" />
  <br><em>Dashboard with hero next call alert, quick metrics, and AI Bot</em>
</p>

---

### 2. 🗣️ On-Device Text-To-Speech (TTS) Voice Engine
Once you answer:
- **Audio Announcement**: Your phone speaks: *"Reminder: [Title]. Details: [Description]"*.
- **Waveform Audio Visualizer**: A multi-bar dynamic frequency visualizer animates in real-time as the phone speaks.
- **Playback Controls**: 
  - 🔁 **Replay**: Re-reads the message from the beginning.
  - ⏸️ **Pause / Resume**: Pause playback if you need a moment.
  - ⏹️ **Stop**: Stop speech output instantly.
- **Speed & Pitch Customization**: Adjust speech rate (0.5x to 2.0x) and pitch in Settings to match your preference.
- **100% Offline & Private**: Zero cloud dependency. Works in airplane mode, deep underground, or with data turned off.

---

### 3. 🤖 AI Voice Bot & Natural Language Scheduling
No need to manually fiddle with calendar wheels and clock pickers! Tap the floating **AI Bot** button to speak or type in everyday English:

- *"Remind me to drink water in 45 minutes"* ➔ Schedules reminder for 45 minutes from now.
- *"Call Mom tomorrow at 6 PM"* ➔ Schedules for tomorrow 18:00, category **Personal**, caller persona **Personal Assistant**.
- *"Workout session every weekday at 7 AM"* ➔ Configures recurrence to **Mon–Fri**, category **Daily Habits**, persona **Fitness Coach**.
- *"Dentist appointment on October 15th at 3:30 PM"* ➔ Accurately extracts the target date and time.
- *"Happy Birthday Sarah on June 12th every year"* ➔ Recurrence set to **Yearly**, category **Birthday**, persona **Celebration Host**.

The AI parser automatically identifies:
1. **Title**
2. **Exact Date & Time**
3. **Recurrence Rule** (Once, Daily, Weekdays, Weekly, Yearly)
4. **Contextual Category** (Health, Work, Celebration, Finance, etc.)
5. **Caller Persona** (Dr. Clinic, Fitness Coach, Office Boss, Event Planner, etc.)

---

### 4. 🎙️ Hands-Free Voice Commands ("Done", "Snooze", "Dismiss")
In the middle of cooking dinner, driving, or working out? You don't have to touch your screen:
- When the reminder call is answered, the app listens for spoken commands:
  - 🗣️ **"Done" / "Complete" / "Finished"**: Automatically marks the reminder as completed and finishes the call.
  - 🗣️ **"Snooze" / "Later" / "Wait"**: Postpones the reminder by your default snooze duration (e.g., 5 minutes).
  - 🗣️ **"Dismiss" / "Cancel" / "Stop"**: Closes the call immediately.

---

### 5. 📼 Voice Memos & Audio Recordings
Sometimes written text doesn't capture the tone or urgency:
- Record your own voice directly in the Reminder Editor.
- When the reminder rings and you answer, the app plays your **actual recorded voice memo** through the speaker!
- Perfect for personal motivational messages, study notes, or specific directions.

---

### 6. 👤 Contact Actions (Direct Dial & WhatsApp Integration)
Turn reminders into immediate action:
- **Phone Book Integration**: Attach any contact from your phonebook to a reminder.
- **One-Tap Phone Call**: During or after the reminder alert, tap the **Call** button to launch the system dialer with their number pre-filled.
- **One-Tap WhatsApp Message**: Tap the **WhatsApp** button to open a direct chat with that contact, optionally with your reminder note pre-filled in the text box!

---

### 7. 📋 Interactive In-Call Subtask Checklist
For complex tasks that involve multiple steps (e.g., *"Morning Routine"*, *"Grocery List"*, *"Pack for Flight"*):
- Add numbered subtasks in the editor.
- During the incoming call, review the checklist directly on the call screen.
- Check off subtasks one by one. The progress bar updates in real time!

<p align="center">
  <img src="screenshots/reminders_list.jpg" width="280" alt="Completed and categorized reminders list" />
  <br><em>Filtered Reminders List showing categorized items and quick actions</em>
</p>

---

### 8. 🚨 Nag Mode (Persistent Anti-Procrastination)
For critical, non-negotiable reminders (e.g., *heart medication*, *taking the roast out of the oven*, *catching a flight*):
- Enable **Nag Mode**.
- Set your **Nag Interval** (e.g., every 2 minutes) and **Max Nag Count** (e.g., 3 repetitions).
- If you ignore or snooze the call without marking it done, the phone will repeatedly re-ring with full call intensity until you finish it!

---

### 9. 📱 Interactive Home Screen Widget (Calendar & Upcoming)
Keep your day organized right from your Android Home Screen with the **Nomatic Remind & Calendar** widget:

| Mode | Features |
| :--- | :--- |
| **Upcoming List Tab** | View your upcoming reminders, page through items (◀ / ▶), and check off tasks with the **Done** button directly from your launcher without opening the app! |
| **7-Day Calendar Tab** | Interactive weekly calendar row with day indicator dots showing which days have scheduled reminders. Tap any date to inspect reminders for that day, or tap **Today** to return home. |
| **Quick + Add Button** | Opens a sleek pop-up dialog (`QuickAddReminderActivity`) to schedule a new alert in seconds. |

<p align="center">
  <img src="screenshots/home_widget.jpg" width="300" alt="Nothing OS Interactive Widget on Android Home Screen" />
  <br><em>Interactive Home Screen Widget in action on Android launcher</em>
</p>

---

### 10. ⚡ Quick Settings Tile
Android 7.0+ Quick Settings integration:
- Pull down your notification shade from the top of the screen.
- Tap the **Quick Reminder** tile.
- An instant reminder creation sheet opens over whatever app you were currently using.

---

## 🔄 How It Works (Life of a Reminder)

The following sequence diagram illustrates how VoiceCall Reminder ensures reliable execution even when your phone is asleep:

```mermaid
sequenceDiagram
    autonumber
    actor User
    participant Editor as Reminder Editor / AI Bot
    participant Repo as ReminderRepository
    participant DB as SQLite DB
    participant AM as Android AlarmManager
    participant BR as ReminderAlarmReceiver
    participant Svc as ReminderAlarmService
    participant Call as ReminderCallActivity
    participant TTS as VoiceAnnouncementManager

    User->>Editor: Create reminder ("Take Vitamin at 8:00 AM")
    Editor->>Repo: saveReminder(reminder)
    Repo->>DB: Insert record
    Repo->>AM: setExactAndAllowWhileIdle(8:00 AM)
    Note over AM: Device enters deep sleep (Doze Mode)

    AM->>BR: onReceive() alarm trigger
    BR->>Svc: startForegroundService(ACTION_START_ALARM)
    Svc->>Svc: Start ringtone loop & vibration
    BR->>Call: startActivity(fullScreenIntent)
    Call->>Call: showWhenLocked = true, turnScreenOn = true
    Note over User,Call: Screen turns ON with incoming call UI!

    alt User Answers Call
        User->>Call: Tap Answer or Swipe
        Call->>Svc: silenceRingtone()
        Call->>TTS: speak("Reminder: Take Vitamin...")
        TTS-->>User: Speaks title & description aloud
        User->>Call: Tap "Done" (or voice command "Done")
        Call->>Repo: markCompleted(id)
        Call->>Svc: stopAlarm()
        Call->>Call: finish()
    else User Ignores / Times Out
        Call->>Call: Timeout (45s)
        Call->>Repo: handleAutoSnoozeOrNag()
        Call->>Svc: stopAlarm()
    end
```

---

## 📱 Step-by-Step User Guides

### How to Create a Reminder Manually
1. Open **VoiceCall Reminder**.
2. Tap the **+** (Add) button in the bottom right corner.
3. Enter your **Title** (e.g., *"Meeting with David"*) and optional **Description**.
4. Choose the **Date** and **Time**.
5. Select a **Category** (e.g., *Work & Tasks* 💼) and **Caller Persona** (e.g., *Work Boss* 🏢).
6. Customize alert options:
   - Toggle **Voice Announcement** ON/OFF.
   - Choose a **Ringtone** (Default, Gentle Chime, Radar, Classic Ring, or custom audio).
   - Choose a **Vibration Pattern** (Standard, Heartbeat, Urgent Pulse, Gentle Wave, SOS).
   - Optionally add **Subtasks** or attach a **Contact**.
7. Tap **Save Reminder** 💾.

---

### How to Use the AI Voice Bot
1. Tap the floating **AI Bot** button (with the glowing border) on the Dashboard.
2. Either:
   - Tap the **Microphone** icon 🎙️ and speak: *"Doctor appointment this Friday at 4 PM"*.
   - Or type your sentence in the text box.
3. Watch the AI parse your phrase in real time! A preview card will display:
   - Parsed Title
   - Scheduled Date & Time
   - Detected Recurrence
   - Recommended Category & Persona
4. Tap **Confirm & Save** to schedule the reminder immediately.

---

### How to Answer Calls Hands-Free
1. When your phone rings and displays the incoming call screen, tap or swipe **Answer**.
2. Listen to the reminder announcement.
3. When the announcement completes, the microphone listening indicator activates.
4. Simply say aloud:
   - *"Done"* ➔ The reminder is completed.
   - *"Snooze"* ➔ The reminder is snoozed for 5 minutes.
   - *"Dismiss"* ➔ The call closes.

---

### How to Set Up the Home Screen Widget
1. Go to your Android device's **Home Screen**.
2. Long-press on any empty space and tap **Widgets**.
3. Scroll down to **Nomatic Remind** (or **VoiceCall Reminder**).
4. Drag and drop the **Nomatic Remind & Calendar** widget onto your home screen.
5. Resize the widget horizontally and vertically to enjoy full dual-tab functionality!

---

## 🎭 Caller Personas & Categories

Each reminder can have a distinct persona and category to make alarms recognizable at a glance:

### 🎭 Caller Personas
| Persona | Title Displayed on Screen | Avatar | Best Used For |
| :--- | :--- | :---: | :--- |
| **Personal Assistant** | VoiceCall Assistant | 🤖 | Daily to-dos, errands, general reminders |
| **Dr. Clinic** | Health & Wellness Clinic | 🩺 | Medications, doctor appointments, water intake |
| **Fitness Coach** | Fitness & Workout Trainer | 🏋️ | Gym sessions, stretches, running, cardio |
| **Work Boss** | Office Operations | 🏢 | Standups, deadlines, client calls, emails |
| **Celebration Host** | Party & Celebration Host | 🎉 | Birthdays, parties, anniversaries, social events |
| **Event Planner** | Wedding & Event Coordinator | 🎩 | Formal gatherings, ceremonies, venues |
| **Future Self** | Your Future Self | 🚀 | Goals, journaling, habits, reflections |

### 🏷️ Reminder Categories
- 📝 **General**: Day-to-day miscellaneous tasks
- 🎂 **Birthday**: Never miss a friend or family member's special day
- 💍 **Wedding**: Rehearsals, ceremonies, RSVPs
- 🥂 **Anniversary**: Yearly celebrations and milestones
- 🎉 **Celebration**: Festivals, holidays, gatherings
- 💊 **Health & Meds**: Prescriptions, vitamins, hydration, therapy
- 💼 **Work & Tasks**: Project milestones, meetings, presentations
- 🏡 **Personal**: Groceries, laundry, home maintenance
- ⚡ **Daily Habits**: Reading, meditating, walking, studying
- 💳 **Bills & Finance**: Rent, utility bills, credit card payments

---

## 🏗️ Technical Architecture

### Directory Tree & Module Structure

```
com.pocketdev.voicecall_reminder
│
├── VoiceCallReminderApplication.kt    # App startup, notification channel registration
├── MainActivity.kt                    # Single Activity Compose navigation host
├── ReminderCallActivity.kt            # Dedicated full-screen lock-screen alert Activity
│
├── data
│   ├── model
│   │   ├── Reminder.kt                # Domain data model, enums (Category, Persona, etc.)
│   │   └── AppSettings.kt             # User preferences (theme, speech rate, defaults)
│   ├── database
│   │   ├── ReminderDao.kt             # Database operations contract
│   │   └── ReminderDatabaseHelper.kt  # Thread-safe SQLite persistence with StateFlow updates
│   └── repository
│       ├── ReminderRepository.kt      # Central business logic coordinating DB & scheduler
│       └── SettingsRepository.kt      # SharedPreferences management
│
├── alarm
│   ├── ReminderScheduler.kt           # AlarmManager exact scheduling & recurrence calculations
│   ├── ReminderAlarmReceiver.kt       # BroadcastReceiver triggered on exact alarm alarms
│   ├── ReminderActionReceiver.kt      # BroadcastReceiver for notification actions (Done, Snooze)
│   ├── ReminderAlarmService.kt        # Foreground service for media playback & ongoing alerts
│   └── BootReceiver.kt                # Restores all alarms after device reboot or time change
│
├── notification
│   └── NotificationHelper.kt          # High-priority call channels & heads-up notifications
│
├── tts
│   └── VoiceAnnouncementManager.kt    # Lifecycle-safe Android TextToSpeech engine
│
├── ringtone
│   └── ReminderRingtonePlayer.kt      # Multi-sound audio looper & rhythmic vibration engine
│
├── util
│   ├── NaturalLanguageParser.kt       # Regex-based offline NLP time and date extractor
│   ├── VoiceCommandRecognizer.kt      # SpeechRecognizer engine for hands-free voice control
│   ├── AudioRecordingHelper.kt        # AAC (.m4a) microphone voice memo recording & playback
│   └── ContactActionHelper.kt         # System Contacts picker, ACTION_DIAL & WhatsApp integration
│
├── quicksettings
│   └── QuickReminderTileService.kt    # Android Quick Settings notification shade tile
│
├── widget
│   ├── ReminderAppWidgetProvider.kt   # RemoteViews interactive home screen widget provider
│   ├── QuickAddReminderActivity.kt    # Floating quick-add pop-up activity
│   └── QuickReminderDetailActivity.kt # Floating quick-detail view pop-up activity
│
└── ui
    ├── MainViewModel.kt               # Central ViewModel maintaining reactive UI StateFlow
    ├── theme
    │   ├── Color.kt                   # Nothing OS monochrome tokens & vibrant accents
    │   ├── Type.kt                    # Ndot dot-matrix typography scale
    │   ├── Shape.kt                   # Rounded cards and pill buttons
    │   └── Theme.kt                   # Dynamic Material 3 dark/light theming
    ├── components
    │   ├── WaveformVisualizer.kt      # Animated multi-bar speech frequency wave
    │   ├── AiVoiceBotDialog.kt        # Floating pulsing AI assistant voice dialog
    │   ├── NothingComponents.kt       # Pill buttons, dot-matrix badges, styled cards
    │   ├── ReminderCard.kt            # Rich reminder list card with actions
    │   ├── MetricCard.kt              # Top summary statistics chips
    │   └── EmptyStateView.kt          # Empty state illustrations
    ├── navigation
    │   └── Screen.kt                  # Sealed classes for screen navigation routing
    └── screens
        ├── dashboard                  # Hero next reminder, metrics & upcoming list
        ├── editor                     # Comprehensive reminder creator & editor
        ├── reminders                  # Filterable tabbed list (All, Today, Upcoming, Done, Missed)
        ├── details                    # Full reminder inspection, audio playback & test call
        ├── call                       # Incoming ringing screen & active call player
        ├── settings                   # Speech settings, sound selection & diagnostic tests
        └── onboarding                 # 3-step feature walkthrough & permission setup
```

---

## 🛡️ Permissions & Battery Optimization Guide

Android incorporates aggressive power-saving modes (Doze Mode and vendor battery managers) that can delay or silence alarms. VoiceCall Reminder is designed to overcome these challenges using official Android APIs:

### Required Android Permissions
| Permission | Why VoiceCall Reminder Uses It |
| :--- | :--- |
| `SCHEDULE_EXACT_ALARM` | Guarantees alarms ring at the **exact second** specified, not batched. |
| `USE_EXACT_ALARM` | Provides exact alarm scheduling on Android 13+ (API 33+). |
| `USE_FULL_SCREEN_INTENT` | Allows the incoming call screen to wake up and appear over the lock screen. |
| `POST_NOTIFICATIONS` | Required on Android 13+ to display notification alerts and action buttons. |
| `RECEIVE_BOOT_COMPLETED` | Reschedules all active alarms whenever the device is restarted. |
| `WAKE_LOCK` | Briefly prevents the CPU from sleeping while initiating the call activity. |
| `VIBRATE` | Drives rhythmic pulsing vibration patterns during calls. |
| `RECORD_AUDIO` | Enables voice commands ("Done", "Snooze") and personal voice memo recordings. |
| `FOREGROUND_SERVICE` & `FOREGROUND_SERVICE_MEDIA_PLAYBACK` | Keeps the alarm ringtone playing steadily until the user responds. |

### 🔋 OEM Battery Optimization Advice
Some device manufacturers (e.g., Xiaomi, Samsung, OnePlus, Huawei) enforce non-standard battery killers. For 100% reliable alarms:
1. **Samsung**: Go to *Settings ➔ Apps ➔ VoiceCall Reminder ➔ Battery ➔ Select "Unrestricted"*.
2. **Xiaomi / Redmi (MIUI / HyperOS)**: Go to *App Info ➔ Autostart ➔ Enable*. Set *Battery Saver ➔ No Restrictions*.
3. **OnePlus / Oppo / Realme (ColorOS / OxygenOS)**: Go to *App Info ➔ Battery Usage ➔ Enable "Allow background activity"*.
4. **Stock Android / Pixel**: Works out of the box with standard permissions!

---

## 💻 Build & Installation Guide

You can either build the application locally or let **GitHub Actions** build it automatically in the cloud.

### ☁️ Automated Cloud Build (GitHub Actions)
Every commit to `main` and every version tag automatically compiles the APK using GitHub's cloud runners. See [📥 How to Download & Install the APK](#-how-to-download--install-the-apk) for instructions on downloading pre-compiled APKs.

### 🛠️ Local Build Instructions
- **JDK**: Version 17
- **Android SDK**: Build-Tools `35.0.0`
- **Gradle**: 8.14.3+

### Building the Debug APK

#### 1. Initial Build (Online Dependency Resolution)
If compiling for the first time or fetching dependencies:
```bash
timeout 15m gradle -Dorg.gradle.jvmargs= --no-daemon --max-workers=2 \
  --init-script /root/.gradle/init.d/pocketdev-android.gradle \
  -Pandroid.aapt2FromMavenOverride=/root/android-sdk/build-tools/35.0.0/aapt2 \
  assembleDebug --console=plain --stacktrace
```

#### 2. Cached Fast-Path Build (Offline)
For subsequent builds where dependencies are already cached locally:
```bash
timeout 5m gradle -Dorg.gradle.jvmargs= --no-daemon --max-workers=2 --offline \
  --init-script /root/.gradle/init.d/pocketdev-android.gradle \
  -Pandroid.aapt2FromMavenOverride=/root/android-sdk/build-tools/35.0.0/aapt2 \
  assembleDebug --console=plain --stacktrace
```

### Output Binary
The compiled debug APK is located at:
```
app/build/outputs/apk/debug/app-debug.apk
```

---

## ❓ Frequently Asked Questions (FAQ)

### 🔹 Does VoiceCall Reminder make real phone calls or cost money?
**No.** VoiceCall Reminder does **not** make actual cellular or VoIP calls. It simulates an incoming telephone call entirely on your device using native Android UI and audio frameworks. It requires **no SIM card, no call minutes, no carrier connection, and no subscription fees**.

### 🔹 Does it require an active Internet connection?
**No.** The application is **100% offline**. Text-to-Speech synthesis and Natural Language Parsing run locally on your device. Your reminders and data never leave your phone.

### 🔹 What happens if my phone is locked when a reminder rings?
The app uses `showWhenLocked` and `turnScreenOn` along with `USE_FULL_SCREEN_INTENT` to turn on your screen and display the incoming call interface directly over the lock screen. You do not need to unlock your phone to answer and hear your reminder.

### 🔹 What if I don't answer the call?
If the call is not answered within 45 seconds, the full-screen interface automatically closes to preserve battery. It creates a high-priority heads-up notification with **Answer & Listen** and **Snooze** action buttons. If **Nag Mode** is enabled, it will ring again after your designated interval.

### 🔹 Can I change the voice or language?
**Yes!** Go to the in-app **Settings** screen:
- Adjust the **Speech Rate** slider (slower or faster).
- Adjust the **Pitch** slider (lower or higher).
- In your device's system settings under *System ➔ Language & Input ➔ Text-to-Speech Output*, you can download and select different voices and accents provided by Google TTS or your device manufacturer.

---

<p align="center">
  <b>Built with ❤️ for productivity, reliability, and peace of mind.</b><br>
  Never let an important task slip away again! 🚀
</p>
