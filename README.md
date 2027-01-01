# HydroTracker

<p align="center">
  <img src="screenshots/icon.png" alt="HydroTracker Logo" width="240" height="240">
</p>

<p align="center">
  <strong>A modern, privacy-first hydration tracker for Android</strong><br>
  Free and open source. No ads, subscriptions, or usage tracking.
</p>

<p align="center">
  <a href="#features">Features</a> •
  <a href="#screenshots">Screenshots</a> •
  <a href="#installation">Installation</a> •
  <a href="#contributing">Contributing</a> •
  <a href="#license">License</a>
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Android-API%2026+-green.svg" alt="API Level">
  <img src="https://img.shields.io/badge/dynamic/toml?url=https://raw.githubusercontent.com/Econ01/HydroTracker/master/gradle/libs.versions.toml&query=$.versions.kotlin&label=Kotlin&color=blue" alt="Kotlin Version">
  <img src="https://img.shields.io/badge/License-GPL%20v3-orange.svg" alt="License">
  <img src="https://img.shields.io/badge/dynamic/toml?url=https://raw.githubusercontent.com/Econ01/HydroTracker/master/gradle/libs.versions.toml&query=$.versions.composeBom&label=Compose%20BOM&color=purple" alt="Compose Version">
</p>

<p align="center">
  <a href="https://github.com/Econ01/HydroTracker/actions/workflows/unit-tests.yml"><img src="https://github.com/Econ01/HydroTracker/actions/workflows/unit-tests.yml/badge.svg" alt="Unit Tests"></a>
  <img src="https://img.shields.io/github/downloads/Econ01/HydroTracker/total?color=blue&label=GitHub%20Downloads" alt="GitHub Downloads"/>
  <a href="https://crowdin.com/project/hydrotracker"><img src="https://badges.crowdin.net/hydrotracker/localized.svg" alt="Localisation"></a>
</p>


---

## Features

### Hydration Tracking & Goals
- **Quick Logging:** Record pre-set containers or custom amounts with real-time progress towards your daily goal
- **Custom Beverages & Containers:** Create custom beverages with hydration multipliers and manage reusable container presets
- **Smart Goal Calculation:** Personalised daily targets based on your profile, activity level, and preferred hydration standard

### History & Statistics
- **Comprehensive Statistics:** Daily totals, averages, largest intakes, and time-based insights
- **Interactive History:** Weekly bar charts, monthly heatmaps, and yearly activity calendars with navigation through past periods
- **Streaks & Success Metrics:** Track consecutive goal days, total litres consumed, success rates, and goals met
- **Detailed Breakdowns:** Explore beverage and container usage, goal achievement, and daily details

### Health Connect Integration
- **Two-Way Sync:** Read and write hydration records through Android Health Connect
- **Multi-App Import:** Import compatible records from other Health Connect apps while distinguishing external entries from HydroTracker data
- **Restore Support:** Restore HydroTracker entries from Health Connect after reinstalling the app

### Home Screen Widgets
- **Adaptive Hydration Widget:** Progress ring for 1×1, linear progress for short sizes, and ring plus quick-add cards for larger sizes
- **Quick Add Widget:** One to three resizable quick-action buttons using your pinned or most-used combinations
- **HydroTracker Immersive:** A resizable widget with horizontal and vertical progress layouts, quick add, and optional beverage colours
- Dynamic theming, transparent/pure-colour backgrounds, and real-time updates shared by all widgets

### Smart Notifications
- **Context-Aware Reminders:** Intelligent notifications that respect your sleep schedule
- **Adaptive Scheduling:** Automatic reminder intervals based on your wake/sleep times and remaining hydration needs
- **Goal & Pause Controls:** Stop reminders when your goal is reached, optionally pause after two consecutive missed reminders, and manually pause or resume at any time
- **Boot Persistence:** Notifications automatically resume after device restart

### Personalisation & Display
- **Adaptive Layouts:** Material 3 Expressive design optimised for phones, tablets, and foldables
- **Themes & Colours:** Material You dynamic colours, and pure-black AMOLED option
- **Fonts & Interaction:** Custom fonts, navigation preferences, animation options, and haptic feedback
- **Locale & Units:** Language selection, metric/British Imperial/US Customary units, date formats, and week-start preferences

### Privacy & Data Control
- **Local-First Storage:** Keep hydration data on your device, with no accounts or usage tracking
- **CSV & JSON Support:** Export and import entries with automatic duplicate detection
- **Selective Deletion:** Remove entries before a chosen date, local data only, Health Connect data only, or everything

### Scientific Foundation
- **Evidence-Based Multipliers:** Hydration effectiveness based on peer-reviewed Beverage Hydration Index (BHI) research
- **International Standards:** Support for EFSA (European) and IOM (US) hydration guidelines
- **Activity-Based Adjustments:** Add 0–800 ml based on activity level, with optional weight-based goal calculation
- **Beverage Science:** Hydration estimates for different beverage types (Sports Drinks 1.1x, Milk 1.5x, ORS 1.5x, Juice 1.3x)

You can find the scientific sources in the app's **Sources & Research** screen or in [sources.md](app/src/main/assets/sources.md).

---

## Screenshots

### Phone

<p align="center">
  <img src="screenshots/home-light.jpg" alt="Home screen in light mode" width="160">
  <img src="screenshots/history.jpg" alt="Weekly hydration history" width="160">
  <img src="screenshots/statistics.jpg" alt="Hydration statistics" width="160">
  <img src="screenshots/hydration_and_health.jpg" alt="Hydration and Health Connect settings" width="160">
  <img src="screenshots/home-dark.jpg" alt="Home screen in dark mode" width="160">
</p>

### Foldable Layouts

<p align="center">
  <img src="screenshots/history-fold.png" alt="Monthly history on a foldable device" width="400">
  <img src="screenshots/statistics-fold.png" alt="Statistics overview on a foldable device" width="400">
</p>

*Current visuals of the app might differ from these screenshots.*

---

## Installation

<p align="center">
  <a href="https://play.google.com/store/apps/details?id=com.cemcakmak.hydrotracker">
    <img src="https://play.google.com/intl/en_us/badges/static/images/badges/en_badge_web_generic.png" alt="Get it on Google Play" height="80">
  </a>
  <a href="https://f-droid.org/packages/com.cemcakmak.hydrotracker/">
    <img src="https://fdroid.gitlab.io/artwork/badge/get-it-on.png" alt="Get it on F-Droid" height="80">
  </a>
</p>

<p align="center">
  Or download the APK directly from the releases page:<br>
  <a href="https://github.com/Econ01/HydroTracker/releases">
    <img src="https://img.shields.io/github/v/release/Econ01/HydroTracker?label=Download&style=for-the-badge&logo=github&color=blue" alt="GitHub Release">
  </a>
</p>

### Distribution-specific updates
- **Google Play:** Updates and reviews are handled through Google Play.
- **GitHub:** The app can check releases and, after your explicit approval, download and install an update through Android's package installer.
- **F-Droid:** Updates are handled by F-Droid. This flavour has no self-updater or Internet permission.

---

## Support

### Get Help
- **Questions & Discussion** — [GitHub Discussions](https://github.com/Econ01/HydroTracker/discussions)
- **Bug Reports & Feature Requests** — [GitHub Issues](https://github.com/Econ01/HydroTracker/issues)

<div align="center">
  <h3>Support this Project</h3>
  <a href="https://github.com/sponsors/Econ01">
    <img src="https://img.shields.io/badge/Sponsor-EA4AAA?style=for-the-badge&logo=githubsponsors&logoColor=white" alt="Sponsor on GitHub" />
  </a>
  &nbsp;
  <a href="https://www.paypal.me/cmckmk">
    <img src="https://img.shields.io/badge/PayPal-00457C?style=for-the-badge&logo=paypal&logoColor=white" alt="PayPal" />
  </a>
  &nbsp;
  <a href="https://www.buymeacoffee.com/thegadgetgeek">
    <img src="https://img.shields.io/badge/Buy%20Me%20A%20Coffee-FFDD00?style=for-the-badge&logo=buy-me-a-coffee&logoColor=black" alt="Buy Me A Coffee" />
  </a>
</div>

---

## Localisation

Help translate HydroTracker into your language. We use [Crowdin](https://crowdin.com/project/hydrotracker) to manage translations. See [TRANSLATIONS.md](TRANSLATIONS.md) for details, or join the [translation discussion](https://github.com/Econ01/HydroTracker/discussions/54) to request a new language.

---

## Contributing

We welcome contributions! Please read our [CONTRIBUTING.md](CONTRIBUTING.md) guide before opening an issue or pull request.

---

## Project Statistics

GitHub release downloads and repository stars, automatically updated daily. Google Play and F-Droid figures are not included.

<p align="center">
  <img src="stats/overview.png" alt="GitHub release downloads and star history" width="800">
</p>


## License

This project is licensed under the **GNU General Public License v3.0** - see the [LICENSE.md](app/src/main/assets/LICENSE.md) file for details.

### What this means:
- **Use:** Use this code for any purpose
- **Study:** Examine how it works
- **Share:** Distribute the app
- **Modify:** Make changes and improvements
- **Copyleft:** Derivative works **must** also be GPL v3.0

<p align="center">
  <strong>HydroTracker - Stay hydrated, stay healthy!</strong><br>
  <em>Developed by Ali Cem Çakmak</em>
</p>