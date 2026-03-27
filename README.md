# StudyTrack

> A clean, native Android app for turning your weekly study plans into actionable daily checklists — with home screen widgets, progress tracking, and morning reminders.

---

## What it does

You paste a plain-text weekly plan (from ChatGPT, Claude, Notion, or anywhere), and StudyTrack parses it automatically into a structured day-by-day checklist. Tick off tasks as you go, track your weekly completion rate, and get a morning reminder with how many tasks are left for the day.

No accounts. No syncing. Everything stays on your device.

---

## Features

- **Paste & Parse** — paste any plain-text weekly plan and it auto-detects days and tasks
- **Task Checklist** — tap to complete tasks; progress updates instantly
- **Today View** — focused view showing only today's tasks
- **Weekly Progress** — percentage completion across the whole week
- **History** — browse and review past weekly plans
- **Home Screen Widgets** — two resizable widgets you can place on your home screen:
  - *Today Widget* — shows tasks with tappable checkboxes, right from your home screen
  - *Week Progress Widget* — shows your weekly completion at a glance
- **Daily Reminders** — morning notification with today's remaining task count
- **Settings** — configure reminder time, toggle notifications on/off

---

## Screenshots

> Coming soon

---

## Tech Stack

| Layer | Technology |
|---|---|
| Language | Kotlin |
| UI | Jetpack Compose + Material 3 |
| Architecture | MVVM + Repository pattern |
| Dependency Injection | Hilt |
| Database | Room (SQLite) |
| Preferences | DataStore |
| Background work | WorkManager |
| Home screen widgets | Jetpack Glance 1.1.0 |

**Min SDK:** Android 8.0 (API 26)
**Target SDK:** Android 15 (API 35)
**Tested on:** Samsung Galaxy S25+

---

## Project Structure

```
app/src/main/java/com/studytrack/app/
├── data/
│   ├── database/
│   │   ├── dao/              # Room DAOs — queries for Week, Day, Task
│   │   ├── entities/         # Room entities (WeekPlan, DayPlan, TaskItem)
│   │   ├── relations/        # @Relation data classes for nested queries
│   │   └── StudyTrackDatabase.kt
│   ├── datastore/            # DataStore — persists user settings
│   └── repository/           # StudyRepository — single source of truth
├── di/                       # Hilt modules + WidgetEntryPoint
├── domain/
│   ├── model/                # Domain models used across layers
│   └── parser/               # Regex-based plain-text plan parser
├── notifications/            # WorkManager worker, BootReceiver, NotificationHelper
├── ui/
│   ├── components/           # Reusable Compose UI components
│   ├── navigation/           # NavGraph
│   ├── screens/              # home, today, paste, history, settings
│   └── theme/                # Color palette, typography, Material 3 theme
├── widgets/                  # Glance widgets + ToggleTaskCallback
├── MainActivity.kt
└── StudyTrackApplication.kt
```

---

## Getting Started

### Prerequisites

- JDK 17 or 21
- Android SDK (API 35)
- Android device or emulator (API 26+) with USB debugging enabled

### Clone & Build

```bash
git clone https://github.com/CourageToChange/StudyTrack.git
cd StudyTrack
```

```powershell
# Windows (PowerShell)
.\gradlew.bat installDebug
```

```bash
# macOS / Linux
./gradlew installDebug
```

The app will be built and installed directly to your connected device.

### Release Build

```powershell
.\gradlew.bat assembleRelease
```

Output: `app/build/outputs/apk/release/app-release-unsigned.apk`

---

## How to Use

### Pasting a weekly plan

1. Open the app and tap **Paste Plan**
2. Paste your plain-text weekly plan — any format works:
   ```
   Monday
   - Review lecture notes
   - Complete problem set 3

   Tuesday
   - Read chapters 4–6
   - Watch tutorial videos
   ```
3. Tap **Parse** — StudyTrack detects the days and tasks automatically
4. Tap **Save** to confirm

### Home screen widgets

1. Long-press an empty area of your home screen
2. Tap **Widgets** and find **StudyTrack**
3. Choose **Today** or **Week Progress** and drag it onto your screen
4. On the Today widget, tap individual task rows to check them off directly

---

## Architecture

StudyTrack follows standard Android MVVM:

```
UI (Compose Screens)
    ↕
ViewModels (StateFlow)
    ↕
Repository (StudyRepository)
    ↕
Room Database ←→ DataStore
```

Widgets use Jetpack Glance with a Hilt `@EntryPoint` to access the repository without a ViewModel. Task toggles from the widget go through an `ActionCallback` that writes to Room and calls `updateAll()` to refresh all widget instances.

Notifications use a self-rescheduling `OneTimeWorkRequest` pattern via WorkManager, which fires each morning and schedules the next one before finishing.

---

## License

MIT License — free to use, modify, and distribute.
