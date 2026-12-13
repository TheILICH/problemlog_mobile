# ProblemLog (Android)

ProblemLog is an Android app for tracking my Codeforces practice. I save problems i tried, log every attempt with verdict and minutes, and the app shows what to redo and which topics are weak. It can also load new problems straight from the Codeforces API.

Built with Kotlin, Jetpack Compose, Room and Retrofit.

## Features

- **Problems**: list, detail, add, edit and delete (with confirm dialog). form checks id like `4A`, no duplicates, rating 800-3500, at least one tag
- **Attempt history**: log verdict + minutes. AC marks a problem solved, a fail on a todo problem moves it to attempted. **Undo** removes the last attempt and status goes back
- **Review**: problems whose last attempt failed or that were solved more than 14 days ago
- **Stats**: solved count, AC rate, time spent, progress per tag and rating, weak spot tag
- **Search, filters, sorting** on the problem list
- **Browse Codeforces**: pick a topic and rating range, see real problems from the API (most solved first) and add them to your log with one tap

All data is saved in a local database, so it stays after closing the app. A change on one screen shows on all other screens right away.

## Architecture

MVVM, data goes **Room / API → Repository → ViewModel → screens**.

```
data/local/    Room: entities, DAO, database
data/remote/   Retrofit: CodeforcesApi + json data classes
data/          ProblemRepository (only class that uses Room and the API), models
logic/         plain Kotlin rules: status, review, filters, stats, browse
ui/            ProblemsViewModel, navigation, screens, reusable components
```

- **Room**: two tables, `problems` and `attempts` (foreign key, delete cascades). the DAO returns a `Flow`, so the UI updates by itself after every change
- **Retrofit**: `GET problemset.problems?tags=...` as a `suspend` function. the browse screen has 3 states: loading, success, error with Retry
- **ViewModel** exposes `StateFlow`s, screens collect them with `collectAsStateWithLifecycle()`. user actions go through ViewModel methods, never straight to the database

## How to run

1. Clone the repo and open the folder in Android Studio, wait for Gradle sync
2. Run on an emulator or phone with Android 7.0 (API 24) or newer
3. On first launch tap **Load sample problems** or add your own with **+**
4. The Browse tab needs internet

## Screenshots

| Problem list | Detail | Stats | Browse |
|---|---|---|---|
| ![Problem list](screenshots/problems.png) | ![Detail](screenshots/detail.png) | ![Stats](screenshots/stats.png) | ![Browse](screenshots/browse.png) |
