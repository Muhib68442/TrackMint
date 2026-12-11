# 01 — Project Overview

## 1. One-line summary

TrackMint is a **private, offline, single-user Android app** for tracking money
in (deposits) and money out (expenses) across multiple named records, with a
dashboard, statistics, themes, and import/export.

## 2. Problem

v1 proved the concept but was constrained by the browser:

- Data lived only in one browser's `localStorage`.
- No installable app, no native look and feel.
- No reliable statistics, categories, or date-based reporting.
- Renaming a record could collide because the record name *was* the storage key.
- Amounts were stored as strings and mixed `parseInt`/`parseFloat`, causing
  precision and formatting bugs.
- No real backup integrity, validation, or migration.
- Editing some entry fields did not persist.

## 3. Goal

Deliver a polished, installable Android app that:

1. Preserves every useful v1 feature.
2. Replaces `localStorage` with a **normalized SQLite database**.
3. Adds **Dashboard** and **Statistics** views.
4. Adds **Import/Export** with validation and v1-backup compatibility.
5. Introduces a **new Material 3 UI**, app-wide **menu/title** system, and
   **light/dark/accent themes**.
6. Works fully offline with no account, login, or network requirement.

## 4. Target user

- **Single user** owning one device.
- Wants quick manual entry (no bank sync, no cloud).
- Values privacy and offline availability.
- Tracks trips, events, projects, monthly budgets, shared group costs.

## 5. Goals

| Goal | Description |
|------|-------------|
| G1 | Installable Android app (APK/AAB) |
| G2 | Reliable local SQLite persistence |
| G3 | Fast record + entry creation and editing |
| G4 | Clear balance (deposit − expense) at record and global level |
| G5 | Statistics with date filters and charts |
| G6 | Safe JSON import/export + v1 backup import |
| G7 | Modern, accessible, themeable UI |
| G8 | No network permission required |

## 6. Non-goals (v2.0)

- Multi-user accounts, cloud sync, or collaborative editing.
- Bank/API integrations or automatic transaction import.
- Budget alerts, recurring transactions, or notifications (candidate for v2.1).
- Web/desktop clients.
- Ads, analytics, or telemetry.

## 7. v1 → v2 comparison

| Area | v1 | v2 |
|------|----|----|
| Platform | Web page (SPA) | Native Android |
| Language | HTML/CSS/JS + jQuery | Kotlin |
| UI | Custom CSS, Poppins | Jetpack Compose, Material 3 |
| Storage | `localStorage` (name = key) | SQLite via Room (stable IDs) |
| Records | String-keyed objects | `records` table |
| Entries | `{name, sign, amount:string}` | `entries` table, typed + minor units |
| Dates | None | `entryDate`, `createdAt`, `updatedAt` |
| Categories | None | Optional `categories` table |
| Dashboard | Record count + total spent | Balance, income, expense, trends |
| Statistics | None | Monthly flow, category split, top expenses |
| Themes | Light/Dark | Light/Dark/System + accent seeds + dynamic color |
| Import/Export | Raw localStorage dump | Versioned JSON + CSV, validated |
| Backup compat | N/A | Imports v1 backups |
| Editing | Partial, some bugs | Full CRUD, transactional |
| Name collisions | Possible | Prevented (IDs, optional uniqueness) |
| Permissions | N/A | No storage/network permissions |

## 8. Scope and priority

### MVP (must ship)
- Records CRUD
- Entries CRUD (deposit/expense)
- Record totals + remaining balance
- Dashboard summary
- Settings: currency, theme, font size
- Import/Export (JSON) + v1 import
- About screen
- Light/Dark themes

### P1 (should ship)
- Statistics (totals + monthly + category)
- Accent themes / dynamic color
- Search, sort, filter
- Share record as text
- Quick calculator
- Onboarding

### P2 (nice to have)
- CSV export
- Archive/soft-delete records
- Category management UI
- Home-screen widget
- Recurring entries

## 9. Success criteria

- App installs and runs offline on Android 7.0+ (API 24+).
- All v1 features are reachable and at least as usable.
- No data loss when adding/editing/deleting entries.
- Importing a v1 backup reproduces its records and entries correctly.
- Export → clear data → import round-trip is lossless.
- Themes apply instantly and persist across restarts.
- Core flows work one-handed on a 5–6" phone and scale to tablets.

## 10. Constraints

- Single user, single device, offline.
- No backend, no login.
- User owns backups; app must make export obvious.
- No secrets or cloud credentials in the repository.
- The agent that produced this plan cannot commit, push, or build.

## 11. Glossary

| Term | Meaning |
|------|---------|
| Record | A named container (trip, event, project, month) |
| Entry | A single money movement inside a record |
| Deposit | Money in (`+`) |
| Expense | Money out (`−`) |
| Remaining | Deposits − Expenses |
| Minor units | Integer amount in the currency's smallest unit (e.g., cents) |
| SAF | Android Storage Access Framework |
