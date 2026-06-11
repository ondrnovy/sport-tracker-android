# Sport Tracker

A small Android app for recording sport activities and storing them either **locally**
(Room) or in the **cloud** (Cloud Firestore) — the user decides per record. Built with
Jetpack Compose, Clean Architecture and an MVI presentation layer.

<p>
  <img alt="minSdk" src="https://img.shields.io/badge/minSdk-26-3DDC84">
  <img alt="Kotlin" src="https://img.shields.io/badge/Kotlin-2.0-7F52FF">
  <img alt="Compose" src="https://img.shields.io/badge/UI-Jetpack%20Compose-4285F4">
</p>

## What it does

| Requirement | Where |
| --- | --- |
| Enter name, location, date and duration of an activity | **New activity** screen |
| Choose local DB **or** backend per record | `Save to` segmented selector |
| Persist to the selected storage | Room / Firestore behind one repository |
| List saved records filtered by `All / Local / Remote` | **Sport Tracker** (home) screen |
| Colour-code records by storage type | Amber = local, blue = remote |
| Works in portrait and landscape | Scrollable, responsive Compose layouts |

Extras on top of the brief: a date picker with the list grouped into sticky
`Today / Yesterday / date` sections, swipe-to-delete, real-time cloud sync (Firestore
snapshot listeners), input validation, empty/loading states, Material 3 with dynamic
colour and dark mode, a Room migration, and unit tests for the domain and data layers.

## Navigation flow — and why

```
┌──────────────────────────┐        FAB "Add"        ┌──────────────────────────┐
│   Activity list        │  ───────────────────▶  │   New activity         │
│   (start destination)     │                         │   (entry form)            │
│   All · Local · Remote    │  ◀───────────────────  │   save → back to list     │
└──────────────────────────┘     back / after save   └──────────────────────────┘
```

The brief lists the **entry** screen first and the **list** second, but the most natural
*flow* is the other way around, so the app **opens on the list**:

- **You land on your data.** A tracking app's home is the history you've built — opening
  straight onto it is more useful than opening onto an empty form every launch.
- **Adding is a deliberate, focused task.** It lives behind the list's floating action
  button (the standard Material pattern for "create"), so the form is a self-contained
  step you opt into, complete, and leave.
- **Saving returns you to the updated list**, closing the loop and giving immediate
  feedback that the record landed — and, for local records, you literally see it appear.

Two destinations, plain string routes, no nested graphs — the smallest structure that
models this flow honestly without over-engineering it.

## Architecture

Clean Architecture in a single module, three layers, dependencies pointing inward:

```
presentation (Compose + MVI)
        │  depends on
        ▼
     domain  ◀── pure Kotlin: models, repository contract, use cases, validation
        ▲  implemented by
        │
      data  (Room • Firestore • repository that merges them)
```

- **domain** — framework-free. `Activity`, `StorageType`, `StorageFilter`, the
  `ActivityRepository` contract, use cases and form validation. Knows nothing about
  Room, Firestore or Android.
- **data** — `RoomActivityDataSource` and `FirestoreActivityDataSource` sit behind
  data-source interfaces; `ActivityRepositoryImpl` is the only place that knows there
  are *two* stores. For `All` it `combine`s both reactive streams and sorts by recency.
- **presentation** — one `MviViewModel` base gives every screen the same shape: a single
  immutable `State`, an `onEvent` intent funnel, and a one-shot `Effect` stream for
  navigation/snackbars. State lives in the ViewModel, so **rotation never loses input**.

### Why MVI here

Each screen has exactly one source of truth (`StateFlow<State>`) that Compose renders.
Inputs flow in as `Event`s and are reduced to new state; side effects (navigate back,
show a snackbar) go out through a separate one-shot channel so they fire once and survive
configuration changes. It's a uniform, predictable contract across the whole app — the
same three types on every screen — without pulling in a heavyweight framework.

## Tech stack

Kotlin · Jetpack Compose + Material 3 · Navigation Compose · Hilt · Room · Cloud
Firestore · Coroutines & Flow · JUnit + Turbine.

## Running it

Local storage works out of the box — just open in Android Studio and run.

### Enabling the remote backend (Firebase)

Firebase is **optional and gracefully degraded**: with no configuration the app runs on
local storage only, the *Remote* option is disabled, and a hint explains why. To turn it
on:

1. Create a project in the [Firebase console](https://console.firebase.google.com/) and
   add an Android app with the package name `com.ondrnovy.sporttracker`.
2. Enable **Cloud Firestore** (test mode is fine for evaluation).
3. Download the generated **`google-services.json`** into the `app/` directory.
4. Rebuild. The Google Services Gradle plugin is applied automatically once the file is
   present, and the *Remote* option becomes available.

`google-services.json` is intentionally git-ignored so credentials stay out of the repo.

## Tests

```bash
./gradlew testDebugUnitTest
```

Covers form validation rules and the repository's store-routing / merge logic (Turbine
for the Flow assertions).

## Project layout

```
core/         MVI base, theme, navigation, formatters, shared UI
domain/       models, repository contract, use cases, validation
data/         local (Room), remote (Firestore), repository impl
feature/
  list/       home screen — filter, list, swipe-to-delete (MVI)
  add/         entry form (MVI)
di/           Hilt modules
```
