# ProblemLog: Codeforces API (Retrofit)

ProblemLog is my Android app for tracking Codeforces practice. In this update i connected it to the **Codeforces REST API** with Retrofit, so i can find new problems to practice right inside the app and add them to my log.

## What was added

**Browse tab**
- new 4th tab in the bottom bar: **Browse**
- loads real problems from `https://codeforces.com/api/problemset.problems?tags=...`
- pick a topic (dp, greedy, math, graphs, binary search...) and a rating range (800-1199, 1200-1599, 1600-1999, 2000+)
- changing the topic sends a new request, changing the rating only filters what is already loaded
- problems are shown in a `LazyColumn` with stable keys, most solved first: id, title, rating, tags and how many people solved it
- **Add** saves the problem to my local database as todo. the button then turns into **In log** and opens the problem detail. the new problem also shows up on the Problems and Stats tabs right away

**Loading, success and error states**
- **loading**: spinner with "Loading dp problems from Codeforces..."
- **success**: the list, or "No problems here" if nothing is in that rating range
- **error**: readable message and a **Retry** button (no internet, server error, or Codeforces call limit)

## How it works

Data goes **Codeforces API → Repository → ViewModel → Browse screen**. The screen never calls Retrofit itself.

| Part | File | What it does |
|---|---|---|
| API interface | `data/remote/CodeforcesApi.kt` | Retrofit interface, one `suspend` function `getProblems(tags)` = `GET problemset.problems?tags=...`, Gson converter |
| Data classes | `data/remote/CodeforcesDto.kt` | same shape as the json: `CfResponse<T>` (status, comment, result), `CfProblemset`, `CfProblem`, `CfProblemStat` |
| Repository | `data/ProblemRepository.kt` | `fetchCodeforcesProblems(tag)`: calls the api, checks `status == "OK"`, joins solved counts, drops unrated problems, sorts. network and http errors become one `BrowseException` with a message. results are cached per topic |
| Rules | `logic/Browse.kt` | topic list, rating ranges, `inBucket` filter, `toProblem()` for saving |
| ViewModel | `ui/ProblemsViewModel.kt` | screen state as sealed interface `BrowseResult` = `Loading` / `Success` / `Error`. request runs in `viewModelScope.launch` (coroutine), old request is cancelled when topic changes |
| Screen | `ui/screens/BrowseScreen.kt` | collects state with `collectAsStateWithLifecycle()`, draws chips, list and the 3 states |

- Retrofit `suspend` functions do the network call off the main thread, so the UI never freezes
- the result lives in the ViewModel, so rotating the phone does not send a new request
- Codeforces allows 1 request per 2 seconds, the cache helps to not hit that limit when switching topics back
- the app needs the `INTERNET` permission in `AndroidManifest.xml`

## Libraries added

- `com.squareup.retrofit2:retrofit:3.0.0`
- `com.squareup.retrofit2:converter-gson:3.0.0`

## How to run

1. Clone the repo and open the folder in Android Studio, wait for Gradle sync
2. Run on an emulator or phone with Android 7.0 (API 24) or newer, with internet
3. Open the **Browse** tab

## Screenshots

| Browse list | Error state with Retry |
|---|---|
| ![Browse](screenshots/browse.png) | ![Error](screenshots/browse_error.png) |
