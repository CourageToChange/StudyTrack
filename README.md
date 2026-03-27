# StudyTrack

A native Android app for tracking weekly study progress, built with Kotlin and Jetpack Compose.

## Features

- **Paste & Parse** — paste a plain-text weekly plan (from ChatGPT, Claude, or anywhere) and it auto-parses into a day-by-day checklist
- **Task Tracking** — tick off tasks as you complete them; progress updates in real time
- **Today View** — focused view of just today's tasks
- **Weekly Progress** — see completion percentage across the whole week
- **History** — browse past weekly plans
- **Home Screen Widgets** — two resizable widgets:
  - *Today Widget* — shows today's tasks with tappable checkboxes
  - *Week Progress Widget* — shows the week's overall completion percentage
- **Daily Notifications** — morning reminder with today's remaining task count
- **Settings** — configure reminder time, enable/disable notifications

## Tech Stack

| Layer | Technology |
|---|---|
| Language | Kotlin |
| UI | Jetpack Compose + Material 3 |
| Architecture | MVVM |
| DI | Hilt |
| Database | Room |
| Preferences | DataStore |
| Background work | WorkManager |
| Widgets | Jetpack Glance 1.1.0 |

## Requirements

- Android 8.0+ (API 26+)
- Tested on Samsung Galaxy S25+

## Building

### Prerequisites
- JDK 17 or 21
- Android SDK (API 35)
- A connected Android device or emulator with USB debugging enabled

### Build & Install

```bash
# Debug build and install to connected device
.\gradlew.bat installDebug       # Windows (PowerShell)
./gradlew installDebug           # macOS / Linux
```

### Release build

```bash
.\gradlew.bat assembleRelease
```

The APK is output to `app/build/outputs/apk/release/`.

## Project Structure

```
app/src/main/java/com/studytrack/app/
├── data/
│   ├── database/
│   │   ├── dao/            # Room DAOs (WeekPlanDao, DayPlanDao, TaskItemDao)
│   │   ├── entities/       # Room entities (WeekPlanEntity, DayPlanEntity, TaskItemEntity)
│   │   ├── relations/      # @Relation data classes
│   │   └── StudyTrackDatabase.kt
│   ├── datastore/          # DataStore preferences (settings)
│   └── repository/         # StudyRepository — single source of truth
├── di/                     # Hilt modules + WidgetEntryPoint
├── domain/
│   ├── model/              # Domain models
│   └── parser/             # Plain-text weekly plan parser
├── notifications/          # ReminderWorker, BootReceiver, NotificationHelper
├── ui/
│   ├── components/         # Reusable Compose components
│   ├── navigation/         # NavGraph
│   ├── screens/            # home, today, paste, history, settings
│   └── theme/              # Color, Type, Theme
├── widgets/                # Glance widgets (TodayWidget, WeekProgressWidget, ToggleTaskCallback)
├── MainActivity.kt
└── StudyTrackApplication.kt
```

## Widgets

### Adding widgets to your home screen
1. Long-press an empty area of your home screen
2. Tap **Widgets**
3. Find **StudyTrack** in the list
4. Choose either **Today** or **Week Progress** and drag it onto your screen

### Today Widget
- Shows today's date, a progress bar, and all of today's tasks
- Tap a task row to toggle it complete/incomplete (updates the app database instantly)
- Tap anywhere else on the widget to open the app

### Week Progress Widget
- Shows the current week range, a large completion percentage, and task count
- Tap to open the app

## Version History

### v1.0.0
- Initial release
- Weekly plan paste & parse
- Task checklist with real-time progress
- Today / Home / History / Settings screens
- Daily notifications via WorkManager
- Two home screen Glance widgets with interactive task toggling
