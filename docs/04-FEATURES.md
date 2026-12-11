# 04 — Features and Requirements

## 1. Feature matrix

Legend: ✅ keep as-is · 🔄 keep, improved · 🆕 new in v2 · ⛔ dropped

| # | Feature | v1 | v2 | Notes |
|---|---------|----|----|-------|
| F1 | Multiple records | ✅ | 🔄 | Real IDs, duplicate names allowed |
| F2 | Add / rename / delete record | 🔄 | 🔄 | Rename no longer breaks data |
| F3 | Add deposit (+) entry | ✅ | 🔄 | Typed amount, date, category |
| F4 | Add expense (−) entry | ✅ | 🔄 | Typed amount, date, category |
| F5 | Edit entry fields | 🔄 | 🔄 | Full persistence, all fields |
| F6 | Delete entry | ⛔ | 🆕 | Was missing in v1 |
| F7 | Record deposit/expense totals | ✅ | 🔄 | Live, minor-unit accurate |
| F8 | Remaining balance (=) | ✅ | 🔄 | Shown on detail + dashboard |
| F9 | Quick calculator | ✅ | 🔄 | Bottom sheet, safe parser |
| F10 | Copy/share record text | ✅ | 🔄 | Android share sheet + clipboard |
| F11 | Currency setting | ✅ | 🔄 | 7 currencies + JPY decimals |
| F12 | Light/dark theme | ✅ | 🔄 | + system + accent + dynamic color |
| F13 | Font size setting | ✅ | 🔄 | App font scale |
| F14 | Backup / restore | ✅ | 🔄 | Versioned JSON, validated |
| F15 | Import v1 backup | — | 🆕 | Adapter for old format |
| F16 | CSV export | ⛔ | 🆕 | P2 |
| F17 | Clear all data | ✅ | 🔄 | Strong confirmation + export reminder |
| F18 | About page | ✅ | 🔄 | Version, changelog, links |
| F19 | Onboarding / tutorial | ✅ | 🔄 | First-run pages, skippable |
| F20 | Dashboard | partial | 🆕 | Summary cards, recent, quick add |
| F21 | Statistics | ⛔ | 🆕 | Filters, charts, breakdowns |
| F22 | Search / sort / filter | ⛔ | 🆕 | Records + entries |
| F23 | Categories | ⛔ | 🆕 | Optional, for stats |
| F24 | App lock | declared | ⛔ | Not in v2.0 (needs biometrics design) |
| F25 | Menu + title system | partial | 🆕 | Top app bar, overflow, adaptive nav |

## 2. Detailed requirements

### F1–F2 · Records

**User stories**
- As a user, I can create a record with a name so I can group related money.
- As a user, I can rename a record without losing entries.
- As a user, I can delete a record after confirming; its entries are removed.
- As a user, I can optionally add a note and color tag.

**Acceptance criteria**
- [ ] Creating with empty/whitespace name is blocked with inline error.
- [ ] Names are trimmed and limited to 80 chars.
- [ ] Duplicate names are allowed but show a non-blocking warning.
- [ ] Rename is immediate and survives app restart.
- [ ] Delete shows a confirmation with the record name and entry count.
- [ ] Deleting removes entries via FK cascade in one transaction.
- [ ] Optional undo snackbar restores record + entries.

**Edge cases:** very long names (ellipsis), unicode/emoji, rapid double-tap
create, delete while detail open.

---

### F3–F6 · Entries

**User stories**
- As a user, I can add a deposit or expense with a label and amount.
- As a user, I can backdate an entry.
- As a user, I can assign an optional category.
- As a user, I can edit any field later.
- As a user, I can delete an entry.

**Acceptance criteria**
- [ ] Amount must be > 0 and accepts decimals per currency.
- [ ] Input uses a numeric keypad; comma/period normalized.
- [ ] `+`/`−` type is explicit and color-coded (not color-only).
- [ ] Entry list shows label, signed amount, date, category.
- [ ] Editing updates DB and totals immediately.
- [ ] Delete confirms (or offers undo) and updates totals.
- [ ] Entries are ordered by manual order, then date, then id.
- [ ] Empty state explains how to add the first entry.

**Edge cases:** amount `0`, huge amounts, 3+ decimal input, leading zeros,
paste with currency symbol, rapid add, duplicate labels.

---

### F7–F9 · Totals, balance, calculator

**Acceptance criteria**
- [ ] Deposit total, expense total, remaining shown on record detail.
- [ ] Remaining = deposits − expenses; negative shown in danger color.
- [ ] Dashboard shows global remaining, deposits, expenses.
- [ ] Calculator supports `+ − × ÷ ( )` and decimals.
- [ ] Calculator result can be inserted into the amount field.
- [ ] Malformed expressions show `Invalid` rather than crashing.

**Rule:** all arithmetic uses `Long` minor units; division results are rounded
to the currency's smallest unit with documented rounding (half-up).

---

### F10 · Share/copy

- Build a plain-text summary with aligned labels, totals, and currency.
- Offer Android share sheet (`Intent.ACTION_SEND`) and "copy" fallback.
- Do not leak data to any network; share is user-initiated only.

---

### F11 · Currency

Supported: **BDT ৳, INR ₹, USD $, EUR €, CAD $, GBP £, JPY ¥**.

- Symbol + code shown in settings.
- Change applies app-wide instantly.
- Existing amounts are reinterpreted in the new currency (no conversion);
  show a warning when currency changes.
- JPY has 0 decimals; others 2.

---

### F12–F13 · Theme and font size

See [07-THEMES.md](./07-THEMES.md).

---

### F14–F16 · Import / export

See [08-IMPORT-EXPORT.md](./08-IMPORT-EXPORT.md).

---

### F17 · Clear all data

- Requires typing/confirming a destructive dialog.
- Offers "Export first" shortcut.
- Clears records, entries, categories, settings; returns to onboarding.
- Cannot be undone.

---

### F18 · About

- App name, logo, tagline ("Your Expense, Your Control").
- Version + build, changelog ("What's new").
- Links: app site, developer portfolio, report/feedback (email), share app.
- Open-source/license note if applicable.
- Copyright with current year.

---

### F19 · Onboarding

- Shown once on first launch (`first_run_completed`).
- 3 steps: Welcome → How it works → Set up (currency/theme).
- Skippable; re-runnable from Settings → "Get Started".

---

### F20 · Dashboard

**User stories**
- As a user, I can see my overall balance and recent activity at a glance.
- As a user, I can jump to a record or add one quickly.

**Content**
- Hero balance card (remaining), deposits, expenses.
- Record count + entry count.
- Recent records (top 3–5) with remaining.
- Quick actions: Add record, Add entry, Statistics.
- Empty state when no records exist.

---

### F21 · Statistics

See [06-STATISTICS.md](./06-STATISTICS.md).

---

### F22 · Search / sort / filter

- Records: search by name/note; sort by updated, name, balance, created.
- Entries: filter by type, category, date range; sort by date/amount.
- Search is debounced and case-insensitive.

---

### F23 · Categories

- Default set seeded; user can add/edit/delete custom categories.
- Category is optional on entries.
- Used for statistics breakdown.
- Deleting a category sets entries' `categoryId` to null (uncategorized).

---

### F25 · Menu and title design

- Persistent top app bar per screen with title + contextual actions.
- Overflow menu for secondary actions (About, Import, Export, Settings).
- Adaptive navigation: bottom bar (compact), navigation rail (medium),
  permanent drawer (expanded).
- Titles reflect the current screen/record; long titles ellipsize.
- Back navigation is always visible on child screens.

See [05-UI-UX.md](./05-UI-UX.md) and [09-NAVIGATION.md](./09-NAVIGATION.md).

## 3. Prioritized backlog

| Priority | Items |
|----------|-------|
| P0 (MVP) | F1–F8, F11–F14, F17–F20, F25 |
| P1 | F9, F10, F15, F19, F21, F22, F23 |
| P2 | F16, soft delete/undo, widgets, recurring entries, biometric lock |

## 4. Definition of done (feature)

A feature is done when:
1. Requirements + acceptance criteria met.
2. Empty, loading, error, and success states implemented.
3. Unit/instrumented tests added where meaningful.
4. Strings externalized; accessible labels present.
5. Works in light, dark, and at large font scale.
6. No regression in existing flows.
