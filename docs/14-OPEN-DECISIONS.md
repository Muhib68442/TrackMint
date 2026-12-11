# 14 — Open Decisions (needs your confirmation)

The planning agent is not making final design/product decisions. Each item below
has a **recommended default**; confirm or change it before implementation.

## Confirmed for implementation (2026-12-11)

| Item | Decision |
|------|----------|
| Stack | Kotlin 2.0 + Jetpack Compose + Room + Hilt |
| Package / applicationId | `com.muhib68442.trackmint` |
| Display name | `TrackMint` |
| Min SDK | 24 |
| Target / compile SDK | 35 |
| DI | Hilt |
| Version name/code | `2.0.0-alpha01` / `1` |
| Archive | Remove `Trackmint V1/` from V2; keep it on the `V1` branch |
| Default accent | Mint; dynamic color exists as an opt-in toggle (off by default) |

Remaining rows below are still open unless marked confirmed.

## A. Product identity

| # | Decision | Options | Recommended |
|---|----------|---------|-------------|
| A0 | **Implementation stack** | Kotlin + Compose + Room / Capacitor (web wrapper) / Flutter | **Kotlin** — see [15-TECH-STACK-DECISION.md](./15-TECH-STACK-DECISION.md) |

| # | Decision | Options | Recommended |
|---|----------|---------|-------------|
| A1 | App display name | `TrackMint` / `Trackmint` / other | **TrackMint** (matches v1) |
| A2 | Package / application ID | `com.trackmint.app`, `io.trackmint.app`, `com.muhib68442.trackmint` | **`com.muhib68442.trackmint`** (confirmed) |
| A3 | Version scheme | `2.0.0` starting | **2.0.0** |
| A4 | Tagline | "Your Expense, Your Control" | **keep** |
| A5 | License / open source | Private / MIT / other | **private** unless you choose |

> The package ID is permanent once published. Changing it later creates a new
> app on the store.

## B. Platform target

| # | Decision | Options | Recommended |
|---|----------|---------|-------------|
| B1 | Min SDK | 24 (Android 7.0), 26, 21 | **24** |
| B2 | Target/compile SDK | 34 / 35 / 36 | **35** |
| B3 | Java/Kotlin target | 17 | **17** |
| B4 | Orientation | Portrait only / all | **all** |
| B5 | Tablet support | Yes / phone only | **yes (adaptive)** |

## C. Navigation and information architecture

| # | Decision | Options | Recommended |
|---|----------|---------|-------------|
| C1 | Top-level nav | Bottom bar (4) / drawer / both adaptive | **adaptive (bottom → rail → drawer)** |
| C2 | Destination count | 4 (Dashboard, Records, Stats, Settings) | **4** |
| C3 | About location | Settings child / top-level | **Settings child** |
| C4 | Statistics location | Top-level / Dashboard child | **top-level** |
| C5 | Menu style | Top app bar + overflow | **top app bar + overflow** |
| C6 | Entry creation | Bottom sheet / full screen | **dialog in M2, bottom sheet later** |

## D. Visual design (not finalized)

| # | Decision | Options | Recommended |
|---|----------|---------|-------------|
| D1 | Design system | Material 3 | **M3** |
| D2 | Typography | System Roboto / Poppins / hybrid | **hybrid (Poppins titles)** — confirm |
| D3 | Default accent | Mint / Blue / other | **Mint #3CA855** (v1 brand) |
| D4 | Accent set | Mint, Blue, Purple, Orange, Rose, Slate | **as listed** |
| D5 | Dynamic color | On / off / optional setting | **optional, on by default** |
| D6 | Light/dark default | Follow system | **system** |
| D7 | Corner radius | 8 / 12 / 16 dp cards | **16 dp cards** |
| D8 | Density | Comfortable / compact | **comfortable** |
| D9 | Logo/icon | Reuse v1 / new adaptive icon | **new adaptive icon based on v1** |
| D10 | Dark palette | True dark / green-tinted | **green-tinted dark** (v1 feel) |

## E. Data and behavior

| # | Decision | Options | Recommended |
|---|----------|---------|-------------|
| E1 | Amount storage | Integer minor units | **integer minor units** (strongly recommended) |
| E2 | Currency scope | App-wide / per record | **app-wide** for v2.0 |
| E3 | Categories | Include / skip in v2.0 | **include, optional** |
| E4 | Default categories | Seeded list / custom only | **seed 8 defaults** |
| E5 | Entry dates | Always required / optional | **default today, editable** |
| E6 | Record uniqueness | Allow duplicates / enforce | **allow with warning** |
| E7 | Delete behavior | Hard delete + undo / soft delete | **hard delete + snackbar undo** |
| E8 | Record archive | Add `isArchived` in v2.0 | **keep column, UI in P2** |
| E9 | Currency change | Reinterpret / convert | **reinterpret + warning** |
| E10 | Default entry type | Expense / deposit | **expense** |

## F. Import / export

| # | Decision | Options | Recommended |
|---|----------|---------|-------------|
| F1 | Primary format | JSON only / JSON + CSV | **JSON (CSV export P2)** |
| F2 | Default import mode | Merge / replace | **merge** |
| F3 | v1 backup import | Yes / no | **yes** |
| F4 | Encryption | None / password | **none in v2.0** |
| F5 | Auto-backup | Yes / no | **no** (manual) |
| F6 | File size limit | 25 MB / other | **25 MB** |

## G. Statistics

| # | Decision | Options | Recommended |
|---|----------|---------|-------------|
| G1 | Chart library | Vico / Canvas / MPAndroidChart | **Vico** |
| G2 | Default range | This month / all time | **this month** |
| G3 | Charts in v2.0 | Monthly + category / minimal | **monthly + category** |
| G4 | Balance line chart | v2.0 / P1 | **P1** |
| G5 | Top expenses list | v2.0 / P1 | **P1** |
| G6 | Large-number labels | Full numbers / compact | **full numbers** |

## H. Technical

| # | Decision | Options | Recommended |
|---|----------|---------|-------------|
| H1 | DI | Hilt / manual | **Hilt** |
| H2 | Module structure | Single `:app` / multi-module | **single `:app`** for v2.0 |
| H3 | Serialization | kotlinx / Moshi | **kotlinx.serialization** |
| H4 | Settings store | DataStore / SQLite | **DataStore** |
| H5 | Package structure | Feature-based (`ui/feature`) | **feature-based** |
| H6 | Testing depth | Core flows / exhaustive | **core flows + import/export** |
| H7 | CI | None / GitHub Actions | **optional, later** |
| H8 | Analytics/crash | None | **none** (privacy) |

## I. Features to defer

| Feature | Recommended |
|---------|-------------|
| App lock / biometrics | defer (v2.1) |
| Cloud sync | defer (out of scope) |
| Recurring entries | defer |
| Notifications / budget alerts | defer |
| Widgets | defer (P2) |
| CSV import | defer |
| Encrypted backups | defer |
| Multi-currency conversion | never (out of scope) |

## J. Archive / branch handling

| # | Decision | Options | Recommended |
|---|----------|---------|-------------|
| J1 | Keep `Trackmint V1/` on V2 | Keep / remove | **currently kept** (committed as reference) |
| J2 | Archive method | Branch + folder / branch only / tag | **V1 branch exists + pushed**; tag optional |
| J3 | Docs on V1 | Yes / V2 only | **V2 only** (optional on V1) |
| J4 | Sample backup with personal data | Keep / remove before push | **remove before public push** |
| J5 | Master branch | Keep / rename | **keep, merge V2 when accepted** |
| J6 | V2 upstream | Push now / later | **push `V2` to `origin` now** |

## 11. How to answer

You can reply with a compact list, for example:

```
A0 Kotlin, A1 TrackMint, A2 com.trackmint.app
C1 adaptive, C6 bottom sheet
D3 Mint, D2 Poppins titles, D5 on
E3 include categories, E7 hard delete + undo
F2 merge, F4 no encryption
G1 Vico, G3 monthly + category
H1 Hilt, H2 single app
J1 remove from V2, J2 branch + tag
```

Unanswered items will use the **Recommended** defaults.

## 12. Decisions already implicit (safe assumptions)

These were taken from the requirements and v1 behavior; flag if any is wrong:

- Single user, offline, no login.
- SQLite (Room) is the only primary store.
- Import/export via system file picker (no storage permission).
- Material 3 UI.
- Light/dark plus accent themes.
- Keep all v1 data concepts: records, deposits, expenses, totals, remaining.
- English-only UI for v2.0 (localization later).
