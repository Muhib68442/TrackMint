# 01 — Project Overview

## 1. One-line summary

TrackMint is a private, offline, single-user Android app for tracking money in
(deposits) and money out (expenses) across multiple named records, with a
dashboard, statistics, themes, and explicit JSON/CSV export.

## 2. Problem

The earlier v1 web app was limited by browser storage:

- Data lived only in one browser's `localStorage`.
- There was no installable app or native look and feel.
- Renaming a record could collide because the record name was the storage key.
- Amounts were stored as strings and mixed integer/parsing behavior.
- Backup integrity, validation, and migration were weak.

v2 keeps the useful concepts (records, deposits, expenses, totals) but rebuilds
the data layer and UI natively. It does **not** import v1 backup files.

## 3. Goal

Deliver an installable Android app that:

1. Uses normalized SQLite storage with stable IDs.
2. Provides fast record and entry creation, editing, and deletion.
3. Shows clear balances at record and global level.
4. Adds Dashboard and Statistics views.
5. Provides validated versioned JSON backup/restore and CSV export.
6. Uses a modern Material 3 UI with light/dark/system themes.
7. Works fully offline with no account, login, or network permission.

## 4. Target user

- Single user with one primary device.
- Wants quick manual entry; no bank sync and no cloud.
- Values privacy and offline availability.
- Trips, events, projects, and other named money pools are the main use case.

Recurring transactions and monthly budget limits are intentionally out of
scope for this event-based accounting app.

## 5. Implemented scope

| Area | Implemented behavior |
|------|----------------------|
| Records | Create, rename, note, delete, list, detail, search, sort, undo delete |
| Entries | Deposit/expense, label, amount, date, category, note, edit, delete, undo delete |
| Totals | Deposits, expenses, remaining balance; dashboard global totals |
| Dashboard | Total remaining, income/expense, record count, recent records, quick actions |
| Statistics | Preset ranges, totals, savings rate, monthly bars, category donut |
| Categories | CRUD, type, color, icon key, persisted manual order and reorder controls |
| Settings | System/light/dark theme, dynamic color on Android 12+, currency, font scale |
| Backup | Versioned JSON export/import with merge or replace, CSV export, clear data |
| Polish | Poppins typography, mint palette, fixed-on tap sounds, launcher logo, shortcut |

## 6. Not implemented / deferred

- v1 backup import
- Onboarding or first-run tutorial
- Adaptive navigation rail/drawer or tablet list-detail layouts
- Selectable accent themes (a default `accent_theme` preference exists but the
  theme uses the mint palette)
- Custom statistics date range, balance-over-time chart, top-expense list
- CSV import or per-range CSV export
- Android auto backup/device transfer (disabled)
- App lock, biometrics, notifications, widgets, recurring entries, budgets

## 7. v1 → v2 comparison

| Area | v1 | v2 |
|------|----|----|
| Platform | Web page (SPA) | Native Android |
| Language | HTML/CSS/JS + jQuery | Kotlin |
| UI | Custom CSS, Poppins | Jetpack Compose, Material 3, Poppins |
| Storage | `localStorage` with name as key | SQLite via Room with stable IDs |
| Records | String-keyed objects | `records` table |
| Entries | `{name, sign, amount:string}` | `entries` table, typed integer minor units |
| Dates | None | `entryDate`, `createdAt`, `updatedAt` |
| Categories | None | `categories` table with persisted sort order |
| Dashboard | Record count + total spent | Balance, income, expense, recent records |
| Statistics | None | Monthly flow and category expense breakdown |
| Themes | Light/Dark | System/Light/Dark, dynamic color opt-in, font scale |
| Import/Export | Raw localStorage dump | Versioned JSON v2 backup, CSV export |
| Backup compat | N/A | No v1 backup import |
| Permissions | N/A | No storage/network permissions |

## 8. Success criteria

- App installs and runs offline on Android 7.0+ (API 24+).
- Debug build and 91 JUnit tests pass.
- R8-minified signed release build passes with `versionCode = 2`, `versionName = 2.0.0`.
- Export JSON → clear data → restore round-trip works in manual QC.
- Records, entries, totals, search, filters, sort, undo, and categories work.
- Light/dark/large-font and tap-sound behavior are confirmed on device.
- No `INTERNET` permission and no automatic cloud backup.

Release verification on a physical device is the remaining step.

## 9. Constraints

- Single user, single device, offline.
- No backend, no login, no analytics, no telemetry.
- User owns backups; export remains visible and explicit.
- No secrets or real passwords in the repository.

## 10. Glossary

| Term | Meaning |
|------|---------|
| Record | A named container (trip, event, project, month) |
| Entry | A single money movement inside a record |
| Deposit | Money in (`+`) |
| Expense | Money out (`−`) |
| Remaining | Deposits − Expenses |
| Minor units | Integer amount in the currency's smallest unit (e.g., cents) |
| SAF | Android Storage Access Framework |
