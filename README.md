# StudyTrack

A native Android app that turns a weekly study plan into a daily checklist.

## What it does

I kept writing out weekly study plans and then never looking at them again, so I built
something that takes the plan and puts today's bit in front of me.

You paste in a plain-text plan — wherever you wrote it, whatever shape it's in — and the
app works out the days and the tasks by itself. Then you tick things off, it tracks how
much of the week you've actually done, and it sends you a reminder each morning with what's
left for the day.

No accounts, no syncing, nothing leaves the phone.

## Features

- Paste any plain-text weekly plan; it detects the days and tasks automatically
- Tap to complete a task, with progress updating straight away
- A Today view that shows only what's due now
- Weekly completion percentage, and a history of past weeks
- Two resizable home-screen widgets: **Today**, where you can tick tasks off without
  opening the app, and **Week Progress** for an at-a-glance percentage
- A morning notification with the number of tasks still outstanding
- Settings for the reminder time, or turning notifications off entirely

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
