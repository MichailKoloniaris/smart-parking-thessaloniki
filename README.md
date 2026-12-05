<h1 align="center">Smart Parking Thessaloniki</h1>

<p align="center">
  Individual assignment for the course <b>Human–Computer Interaction</b><br>
  Winter semester 2026–2027
</p>

<p align="center">
  <img alt="Java 21" src="https://img.shields.io/badge/Java-21-1B4F8A?logo=openjdk&logoColor=white">
  <img alt="JavaFX 21" src="https://img.shields.io/badge/JavaFX-21.0.5-1B4F8A">
  <img alt="Maven" src="https://img.shields.io/badge/Maven-build-1B4F8A?logo=apachemaven&logoColor=white">
  <img alt="JUnit 5" src="https://img.shields.io/badge/JUnit-5-1B4F8A?logo=junit5&logoColor=white">
  <img alt="Figma" src="https://img.shields.io/badge/Figma-prototype-1B4F8A?logo=figma&logoColor=white">
  <img alt="Status" src="https://img.shields.io/badge/status-academic%20prototype-1E7D32">
</p>

<p align="center">
  <a href="https://www.figma.com/proto/MHDBBrVatQD6RU9RyiPA3w/Smart-Parking-%CE%98%CE%B5%CF%83%CF%83%CE%B1%CE%BB%CE%BF%CE%BD%CE%AF%CE%BA%CE%B7?node-id=1-2"><b>Interactive Figma prototype</b></a> ·
  <a href="https://www.figma.com/design/MHDBBrVatQD6RU9RyiPA3w/"><b>Figma design file</b></a>
</p>

<p align="center">
  <img src="docs/screenshots/search.png" width="200" alt="Search screen with occupancy forecast">
  <img src="docs/screenshots/booking.png" width="200" alt="Booking screen">
  <img src="docs/screenshots/active.png" width="200" alt="Active parking screen with countdown">
  <img src="docs/screenshots/wallet.png" width="200" alt="Wallet screen">
</p>
<p align="center"><sub>Search with occupancy forecast · Booking · Active parking · Wallet</sub></p>

---

A desktop prototype of a mobile application for finding, paying for and managing on-street parking in the centre of Thessaloniki, Greece. The application is built with **JavaFX** and runs in a phone-sized window (390 × 844 px) so that it matches the accompanying Figma prototype one-to-one.

The project was developed as the individual assignment for the course **Human–Computer Interaction** (academic year 2026–27). The user interface is in Greek; the source code, documentation and commit history are in English and Greek.

---

## Table of contents

1. [Overview](#overview)
2. [Highlights](#highlights)
3. [Main scenario](#main-scenario)
4. [Screens](#screens)
5. [Smart feature: occupancy forecast](#smart-feature-occupancy-forecast)
6. [Input validation and error handling](#input-validation-and-error-handling)
7. [Usability and design principles](#usability-and-design-principles)
8. [Design prototype](#design-prototype)
9. [Data persistence](#data-persistence)
10. [Requirements](#requirements)
11. [Building and running](#building-and-running)
12. [Running the tests](#running-the-tests)
13. [Project structure](#project-structure)
14. [Architecture](#architecture)
15. [Scope and limitations](#scope-and-limitations)

---

## Overview

Drivers in the centre of Thessaloniki often circle for several minutes before finding a free space, and the municipal controlled-parking system (THESi) requires them to pay for, track and extend their parking time. Smart Parking Thessaloniki addresses both problems in a single flow:

- it **predicts** how likely it is to find a free space in each zone at the planned arrival time, before the driver sets off;
- it lets the driver **book and pay** for a parking session in a few steps, with immediate validation of the licence plate;
- it shows the **remaining time** of the active session with a live countdown, and allows the session to be **extended** or **ended early**;
- it keeps a **history** of past sessions and a **wallet** with an in-app balance and saved payment cards.

The application contains 28 real THESi visitor-parking streets and areas, with the actual tariff of **€1.70 per hour** and the **4-hour maximum** per zone.

## Highlights

- **Occupancy forecast** – every zone shows the probability of finding a free space at the chosen day and arrival time, and results are ranked from the best to the worst chance.
- **28 real THESi zones** – actual visitor-parking streets and areas of the municipal controlled-parking system, with the real tariff (€1.70 per hour) and the 4-hour limit.
- **Validation with instant feedback** – licence plates and payment cards are checked as the user types or continues, with specific error messages and examples; costs, balances and forecasts update live.
- **Persistence across restarts** – the active session, the history and the wallet are saved locally, and the countdown remains correct after the application is closed and reopened.
- **Wallet** – in-app balance with top-up, saved payment cards (Visa, Mastercard, American Express) and a transaction list; payment from the balance, a card or Apple Pay (simulated).

## Main scenario

The main scenario, as defined in the personas, scenarios and user journey of the report, is implemented end-to-end:

1. **Search** – the driver selects the day and arrival time and optionally filters by street name, disabled-parking spaces or EV charging. Zones are ranked by the forecast probability of finding a free space.
2. **Booking** – the driver selects a zone, enters the licence plate, chooses a duration (1, 2 or 3 hours) and a payment method. The total cost updates immediately.
3. **Summary** – all booking details are shown for review before payment.
4. **Active parking** – after payment, a live countdown shows the remaining time and the exact end time. The session can be extended by one hour (within the zone limit) or ended after confirmation.
5. **History** – the completed session appears in the history, together with the number of sessions and the total amount spent for the selected period.

## Screens

| # | Screen | Purpose | Key interactions |
|---|--------|---------|------------------|
| 1 | **Search** (Αναζήτηση) | Find a zone with a good chance of a free space | Free-text search (case- and accent-insensitive), day, arrival time (07:00–23:00), disabled-parking and EV-charging filters; results update live with every change, no "Search" button required. Wallet balance shown at the top right. |
| 2 | **Booking** (Κράτηση θέσης) | Enter the details of the parking session | Licence plate with inline validation, duration toggle (1/2/3 hours), payment method (balance, saved card or Apple Pay), live cost, balance check before continuing, shortcut to top up the balance without losing the form. |
| 3 | **Summary** (Έλεγξε την κράτηση) | Review before paying | Zone, plate, start and end time, duration, payment method, remaining balance after payment (when paying from the balance) and total; "Change" returns to the form, "Confirm and pay" starts the session. |
| 4 | **Active parking** (Ενεργή στάθμευση) | Monitor and manage the running session | Live countdown (h:mm:ss), end time, status banner, "Extend +1 hour" (charged with the same payment method), "End parking now" with a confirmation dialog. Shows a clear empty state when no session is active. |
| 5 | **History** (Ιστορικό) | Review past parking sessions | Period filter (last 7 days, last 30 days, all), session count, total cost, list ordered from most recent. |
| 6 | **Wallet** (Πορτοφόλι) | Manage balance and cards | Current balance, top-up with preset amounts (€5, €10, €20, €50) from Apple Pay or a saved card after confirmation, list of saved cards with removal, recent transactions. |
| 7 | **Add card** (Νέα κάρτα) | Save a new payment card | Card number with automatic grouping and brand detection (Visa, Mastercard, American Express), expiry (MM/YY), CVV and cardholder name, each with its own error message. |

The bottom navigation bar (Search / Active / History) is shown on the three main screens. Booking, Summary, Wallet and Add card are focused tasks without a bottom bar; they are left only through an explicit "← Back" action, as in the Figma prototype.

## Smart feature: occupancy forecast

For every zone, day of the week and hour, the application estimates the **probability of finding a free space** and presents it on each zone card as:

- a percentage (3–97 %),
- a level with both colour and text: **High** (≥ 60 %), **Medium** (35–59 %) or **Low** (< 35 %).

The results list is sorted from the best to the worst chance, so the most promising zone is always first.

The forecast is based on **simulated historical data** (`OccupancyData`). Each zone follows one of three traffic profiles observed in the city:

| Profile | Typical behaviour |
|---------|-------------------|
| Commercial | Busy on weekday mornings and on Tuesday, Thursday and Friday evenings (extended shop hours), very busy on Saturday mornings, quiet on Sundays. |
| Nightlife | Very busy in the evening and at night, especially on Friday and Saturday. |
| Waterfront | Very busy on weekends during the day and on weekday evenings. |

A small, deterministic per-zone variation is added, so that zones with the same profile differ from each other while the same query always returns the same result. In a production system the same interface would be fed by on-street sensors or by the municipality's payment records.

## Input validation and error handling

**Licence plate** (`PlateValidator`)

- Greek plates consist of three letters and four digits (e.g. `ΝΖΚ-1234`); only the 14 letters shared with the Latin alphabet are valid (Α Β Ε Ζ Η Ι Κ Μ Ν Ο Ρ Τ Υ Χ).
- Input is normalised before validation: lowercase letters, spaces, a missing dash and Latin keyboard input are all accepted (`nzk 1234` → `ΝΖΚ-1234`).
- Each error message states what is wrong and gives a correct example; the field is highlighted and receives focus.

**Payment card** (`CardValidator`)

- The card number is checked for length per brand and with the **Luhn checksum**; expiry must be a valid, non-expired month; the CVV length depends on the brand (4 digits for American Express, 3 otherwise).
- Fields accept only digits and insert separators automatically, preventing format errors before they happen.
- Test card number: `4242 4242 4242 4242`.

**Business rules**

- A session cannot be extended beyond the maximum duration of its zone.
- A payment from the balance is refused if the balance is insufficient; the Booking screen shows the missing amount before the user continues, and offers a direct link to top up.
- Ending a session and topping up the balance both require explicit confirmation through an in-app dialog.

## Usability and design principles

The interface applies the principles taught in the course (Nielsen's heuristics, Shneiderman's golden rules, Norman's design principles):

- **Visibility of system status** – live forecast, live cost, live countdown, status banners and success messages after every action.
- **Error prevention** – a review step before payment, confirmation before irreversible actions, input masks, and preset top-up amounts instead of free typing.
- **Help users recover from errors** – specific, constructive messages next to the field that caused them.
- **Consistency** – the same layout, colours, typography and back navigation on every screen, consistent with the Figma prototype.
- **Accessibility** – forecast levels are conveyed by text and percentage as well as colour; large text and touch targets of at least 48 px; disabled-parking filter.
- **Recognition rather than recall** – the last search filters and the last entered plate are remembered.

Visual style: primary colour `#1B4F8A`, text `#1A1A1A`, success `#1E7D32`, warning `#A15C00`; all styles are defined in a single stylesheet (`app.css`).

## Design prototype

The JavaFX application implements the screens and flow of the high-fidelity Figma prototype, using the same frame size, colours and text styles.

- [Interactive prototype](https://www.figma.com/proto/MHDBBrVatQD6RU9RyiPA3w/Smart-Parking-%CE%98%CE%B5%CF%83%CF%83%CE%B1%CE%BB%CE%BF%CE%BD%CE%AF%CE%BA%CE%B7?node-id=1-2) – click-through of the main scenario, including the plate-error flow.
- [Design file](https://www.figma.com/design/MHDBBrVatQD6RU9RyiPA3w/) – frames, components and styles.

## Data persistence

The application has no server. State is kept in memory and written to plain-text (tab-separated) files in the user's home directory, so that it survives a restart:

| File | Contents |
|------|----------|
| `~/.smartparking/parkings.tsv` | The active session (with its payment method) and the parking history. |
| `~/.smartparking/wallet.tsv` | Balance, saved cards and wallet transactions. |

On Windows, `~` corresponds to `C:\Users\<username>`.

- On the first run, the history is populated with a few sample sessions and the wallet starts with one sample card and a €5.00 balance, so that every screen can be demonstrated immediately.
- Because the countdown is computed from the stored start time, the remaining time remains correct after the application is closed and reopened. A session that expired while the application was closed is moved to the history automatically.
- For security, **only the last four digits, the expiry date and the cardholder name** of a card are stored. The full card number and the CVV are never written to disk.
- To reset the application to its initial demo state, close it and delete the `~/.smartparking` folder.

## Requirements

- **JDK 21** or later
- **Maven 3.8+** (bundled with IntelliJ IDEA)
- JavaFX 21 and JUnit 5 are downloaded automatically by Maven; no separate installation is needed.

## Building and running

### IntelliJ IDEA (recommended)

1. Open the project folder. IntelliJ detects `pom.xml`; select **Load Maven Project** if prompted.
2. Make sure the project SDK is set to JDK 21 (*File → Project Structure → Project*).
3. Open the **Maven** tool window and run **SmartParking → Plugins → javafx → `javafx:run`**.

### Command line

```bash
mvn clean javafx:run
```

## Running the tests

The project includes **30 JUnit 5 tests** covering the model and persistence layers:

| Test class | Covers |
|------------|--------|
| `PlateValidatorTest` | Plate normalisation and all validation messages |
| `ParkingSessionTest` | Cost, end time, extension within and beyond the zone limit, ending a session |
| `ZoneTest` | Zone properties and description |
| `CardValidatorTest` | Card number (length and Luhn), expiry, CVV and cardholder validation |
| `WalletTest` | Top-up, payment, insufficient balance, duplicate cards |
| `WalletFileTest` | Saving and loading the wallet file |
| `ParkingFileTest` | Saving and loading the active session and history |

From the command line:

```bash
mvn test
```

In IntelliJ IDEA, right-click `src/test/java` and select *Run 'All Tests'*. Because the project is a Java module (`module-info.java`), enable *Settings → Build, Execution, Deployment → Build Tools → Maven → Runner → **Delegate IDE build/run actions to Maven*** so that the tests run with the correct module configuration.

## Project structure

```
smart-parking-thessaloniki/
├── pom.xml                              Maven build (JDK 21, JavaFX 21, JUnit 5)
├── docs/screenshots/                    Screenshots used in this README
└── src/
    ├── main/
    │   ├── java/
    │   │   ├── module-info.java
    │   │   └── gr/smartparking/
    │   │       ├── App.java             JavaFX entry point (390 × 844 window)
    │   │       ├── nav/
    │   │       │   ├── Navigator.java   Screen switching and bottom navigation bar
    │   │       │   └── Screen.java      List of screens and their properties
    │   │       ├── data/
    │   │       │   ├── DataStore.java   Zones, flow state, history, wallet, payments
    │   │       │   ├── OccupancyData.java   Simulated occupancy forecast
    │   │       │   ├── ForecastLevel.java   High / Medium / Low levels
    │   │       │   ├── ParkingFile.java     Persistence of sessions and history
    │   │       │   └── WalletFile.java      Persistence of the wallet
    │   │       ├── model/
    │   │       │   ├── Zone.java, ParkingSession.java, PlateValidator.java
    │   │       │   ├── Wallet.java, WalletTransaction.java, Money.java
    │   │       │   └── PaymentCard.java, PaymentMethod.java, CardBrand.java, CardValidator.java
    │   │       └── ui/
    │   │           ├── SearchView.java, SummaryView.java, HistoryView.java,
    │   │           │   WalletView.java, AddCardView.java     Screens built in code
    │   │           ├── BookingController.java, ActiveController.java   FXML controllers
    │   │           ├── ConfirmDialog.java   In-app modal confirmation dialog
    │   │           └── Placeholders.java    Fallback screen if an FXML file fails to load
    │   └── resources/gr/smartparking/ui/
    │       ├── booking.fxml             Booking screen layout
    │       ├── active.fxml              Active parking screen layout
    │       └── app.css                  Stylesheet based on the Figma design
    └── test/java/gr/smartparking/
        ├── model/                       Model and validator tests
        └── data/                        Persistence tests
```

## Architecture

- **Single window, multiple screens.** `Navigator` owns one `Scene` whose root is a `BorderPane`: the centre holds the current screen and the bottom holds the navigation bar. Each call to `Navigator.goTo(Screen)` rebuilds the target screen, so it always shows current data.
- **FXML and code-built views.** Screens with a fixed layout (Booking, Active parking) are defined in FXML with a controller. Screens whose content is dynamic (zone cards, history entries, saved cards, transactions) are built in Java code.
- **Separation of concerns.** The `model` package contains the domain classes and validation rules with no JavaFX dependency, which keeps them fully unit-testable. The `data` package provides a single `DataStore` that holds application state and coordinates persistence. The `ui` package contains presentation logic only.
- **Monetary values** in the wallet are stored as integer cents (`Money`) to avoid floating-point rounding errors.

## Scope and limitations

This is an academic prototype and intentionally simulates the external systems a real service would depend on:

- **No real payments are made.** Card payments, Apple Pay and balance top-ups are simulated.
- **Occupancy data is simulated**, as described above; no live sensor or municipal data is used.
- Walking times and the availability of disabled-parking spaces and EV chargers per zone are indicative.
- There are no user accounts; data is stored per operating-system user on the local machine.

---

*Human–Computer Interaction, 2026–27 · Michail Koloniaris*
