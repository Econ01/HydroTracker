[2.3]
Added
- Launcher icon background now follows your device's light and dark themes
- The droplet can match your device's current theme colour
- Watch the droplet fill in 10% steps as you approach your daily goal, including with themed icons

Changed
- Dynamic icon colour and droplet progress can be adjusted separately in Appearance settings

[2.2]
Added
- HydroTracker Immersive: a new resizable widget with horizontal one-row and larger vertical layouts, Squircle or launcher-shaped containers, quick add, and a goal celebration
- New Immersive appearance controls for Squircle, beverage colours, segment gaps, vibrant colours, and Success at goal

Changed
- Automatic pausing after two consecutive missed reminders is now optional and disabled by default
- Added a pause-after-missed-reminders option in Notifications settings
- Improved compact layouts, text contrast, quick-add placement, and RTL support

Fixed
- Fixed incorrect icon colour in notification settings

[2.1.1]
Fixed
- Fixed backup restores leaving out drinks that were logged close together
- Restoring the same backup again no longer creates duplicate entries
- Fixed Health Connect restores treating separate drinks as duplicates
- Improved handling of CSV backups with notes spanning multiple lines

Changed
- Backups now include only drinks recorded by HydroTracker
- Improved reliability when restoring backups and Health Connect history

[2.1]
Added
- New floating navigation bar with smoother animations
- Soft blur along the bottom edge of the screen

Changed
- Improved navigation layout and spacing on larger screens
- Appearance option sheets now open fully without needing to be pulled up
- Updated translations

[2.0.1]
Changed
- General stability and reliability improvements
- Improved compatibility with newer Android versions

[2.0]
Added
- Adaptive layouts for Home, History, Statistics and Settings on tablets and foldables
- Side-by-side categories and options in Settings on larger screens
- Helpful empty states when there are no drinks or daily details to show

Changed
- Improved navigation animations and back gestures across different screen sizes
- Refined daily drink entries, charts and beverage statistics for larger screens
- Updated translations

[1.9]
Added
- New liquid ripple celebration every time you reach your daily goal

Fixed
- Fixed the first morning reminder arriving late when the previous day's goal was not completed
- Reminders now pause automatically after two consecutive reminders are ignored and resume the next day
- Adding a drink from a home-screen widget now resets the reminder schedule correctly
- Paused reminder indicators now update immediately on Home and in notification settings

[1.8.3]
Fixed
- Fixed Days Tracked in Profile counting only the last 30 days instead of the full tracking history

[1.8.2]
Changed
- Enabled R8 code and resource optimization for release builds

[1.8.1]
Changed
- Update translations

[1.8]
Added
- Distribution-specific update handling, including verified, user-confirmed APK downloads and installation through Android for GitHub builds
- Download progress notifications with Live Updates on Android 16+
- Pull-to-refresh update checks on Home

Changed
- F-Droid builds now rely entirely on F-Droid for updates and have no self-updater or Internet permission
- Google Play updates and reviews are included only in the Google Play build
- Hydration reminders are now opt-in for new users and only show as active when notification permission is granted
- Updated translations

[1.7]
Added
- Adaptive home-screen widgets: the hydration widget now reshapes its progress and quick-add UI from 1x1 upwards, and a separate quick-add widget provides one to three actions without a progress display
- Localization contributors are listed in the language selection settings page

Fixed
- Fixed custom beverages added from a home-screen widget being logged as water

[1.6]
Added
- Battery optimization prompt in Notifications settings: if your device is delaying or stopping reminders to save power, HydroTracker now lets you know and offers a one-tap fix
- New "Not receiving reminders?" link in Notifications ▸ Schedule with device-specific advice for phones that restrict apps aggressively (OnePlus, Xiaomi, Oppo and others)

Changed
- Updated translations (German, Spanish, French, Portuguese, Russian, Turkish, Chinese Simplified)

[1.5.1]
Fixed
- Fixed the app crashing when picking a beverage other than water in some languages
- Fixed the app crashing when opening the Statistics tab in some languages
- Fixed a hint in the custom beverage editor showing "100%%" instead of "100%"

[1.5]
Added
- New animation option under Appearance ▸ Interaction & Feedback — you can now switch off the rolling number animation for a simpler one that runs more smoothly on older or slower devices

Fixed
- Fixed a crash when scrolling the container carousel all the way to the end
- Fixed drinks logged before bedtime being counted towards the previous day when using Sleep time mode; any entries affected in the past are corrected automatically
- Fixed the reminders switch turning itself back on after being turned off
- Turning on reminders or fun fact notifications now asks for the needed permissions instead of doing nothing
- Fixed fun fact notifications sometimes arriving twice on the same day
- The number in the daily goal editor now follows the slider smoothly as you drag it

[1.4.1]
Added
- Expanded the contributors list in Settings

Fixed
- Number input in custom water and container dialogues now matches your device's locale (for example, 1,5 versus 1.5)

[1.4]
Added
- Option to pause hydration reminders until the next day after two ignored reminders in a row
- Manual pause and resume control for reminders in Notifications ▸ Schedule
- Home-screen indicator showing when reminders are paused until the next day
- Translation disclaimer in language settings

Changed
- Switched the default day-end time mode from **Sleep time** to **Midnight**
- Subtle AMOLED borders now also appear around daily entry cards

[1.3]
Added
- 6 new font options added:
  - Bricolage Grotesque
  - Darker Grotesque
  - DM Serif Display
  - Geist
  - Instrument Serif
  - Inter
- New language settings menu and translation progress

Fixed
- Fixed large font size compatibility

[1.2]
- Performance improvements

[1.1]
Added
### Settings
- Complete Settings Hub with dedicated sub-screens for Appearance, Display & Locale, Hydration & Health, Notifications, and more
#### About
- Image cropping screen for profile photos in both settings and onboarding
#### Appearance
- Label types for navigation bar:
  1. Always shown
  2. Selected only
  3. Off
- Scroll edge effects:
  1. Blurred
  2. Scrim
  3. Transparent
- Custom font selection:
  1. Google Sans Flex (Default)
  2. System Default
  3. Outfit
  4. DM Sans
  5. JetBrains Mono
- Auto-hiding navigation bar and FAB on scroll
- Extended colour palette with success and warning semantic colours
- Haptic feedback toggle
- Optional subtle borders around cards in AMOLED mode
- Font warning for Xiaomi group devices (HyperOS/MIUI) where custom fonts don't work as intended
- Beverage Colours toggle under Appearance ▸ Home screen (default off)
- When enabled, the home carousel, daily entry list, beverage selectors and custom entry dialogue take on each beverage's colour
#### Display & Locale
- Multi-language and localization support
- Multiple date format options:
  1. dd MMM YYYY
  2. MMM dd, YYYY
  3. YYYY-MM-DD
  4. System format
- Multiple week-start options (Monday-Sunday)
- Multiple container volume unit options:
  1. Metric
  2. British Imperial System
  3. US Customary System:
     - US fluid ounces
#### Quick Add Customization
- Custom beverage type creation and management
- Custom container icons
#### Notifications
- Detailed notification examples
- Three different types of notifications:
  1. Gentle
  2. Energetic
  3. Simple
##### Reminder Schedule
- Detailed explanation on how the notification system works
- Ability to choose day end:
  1. Sleep time (Default)
  2. Midnight
- Ability to choose notification mode:
  1. Automatic (Default)
  2. Custom interval
- Progress-centric reminder notifications that show your daily goal progress
- Quick-add actions directly from the reminder notification
- Optional daily hydration fun facts
#### Data Management
- Export your entries as CSV or JSON
- Import CSV or JSON backups with automatic duplicate detection
- Delete entries before a chosen date
- Delete local data only, Health Connect data only, or everything
#### Support Development
- Support Development page
- Rate on Google Play and share buttons
#### About
- About page
- Contributors
- Automatic update checker
- Third-part licenses
#### Developer Options
- Developer options only visible to developers
### Miscellaneous
- Custom haptic feedback engine with multi-tier OEM-aware fallback
- Backdrop blur visual effects module
### Widget
- Complete rebuild of the home-screen widget using Jetpack Glance
- Large widget now shows a progress ring and up to three quick-add cards
- Material You dynamic colours on Android 12+ with a fallback HydroTracker water-themed palette
- Widget refreshes automatically whenever you add, edit or delete an entry
- New Widget settings under Appearance for choosing dynamic colours, transparent background, and pure black or white surfaces
- Customizable quick-add buttons: pin your own container and beverage combos or let the widget pick your most-used ones
- Quick-add cards automatically suggest your most common beverage and container combinations
- Generated picker previews on Android 15; static preview fallback on older devices
### Home
- FAB menu with three options:
  1. Add a custom entry
  2. Add a new container type
  3. Add a new beverage type
### History
- Animated goal-met badge in the history screen
- Staggered bar animations for weekly, monthly, and yearly charts
- Ability to add, remove, and edit past entries from History page
### Statistics
- New Statistics tab with all-time insights:
  - Overview: current streak, daily average, total intake, success rate and days tracked
  - Beverage breakdown doughnut chart with dedicated colours for each beverage type
  - Container usage card showing your most-used containers

Changed
- Switched default font to Google Sans Flex
- Migrated navigation to Navigation 3 with predictive back gesture and scrim/blur animation
- Switched to single Scaffold architecture
- Replaced old Material icons with Material Symbols throughout
- Overhauled History screen UI with new chart designs and period transition animations
- Redesigned daily entry list with tonal elevation and animations
- Overhauled notification settings UI with updated time pickers
- Overhaul home page with container carousel, new beverage selector and more
- Update every sheet and dialogue UI
- Switched to squircle shapes throughout the app
- Smoother tab switch animations with animated top and bottom bars
- Larger FAB icon with a rotation animation
- Replaced in-app snack-bars with system toast messages
- Profile photo selection now uses the Android Photo Picker — no storage permission required
- Overhauled the notification system with goal-aware, progress-centric reminders
- Improved Health Connect sync with faster imports and a pull-to-refresh indicator on Home
- Redesigned the update available screen
- Updated edit and delete entry dialogues
- Updated libraries
- Replaced the Compact and Progress widgets with the redesigned Large widget

Fixed
- Fixed FAB visibility and animation glitches
- Fixed "Sleep time" day end so the day ends at your sleep time instead of your wake-up time; existing entries and summaries are corrected automatically
- Fixed widget quick-add actions not updating the widget straight away

[1.0.6.1]
• Small preparations for F-Droid release

[1.0.6]
Added
• Widgets and notifications now respect the system time configuration
• Add manual restore button to the HealthConnect page. Now you can retrieve your old entries if you delete and re-install the app
Fixed
• Fix Health Connect read pagination — now reads all pages instead of only the first page
• Fix restored entry date assignment to use user-day (wake-up time) instead of calendar day
• Fix duplicate detection during import/restore:
• Now queries the stored date field directly instead of recomputing from timestamp
• Compares effective hydration amounts instead of raw amounts
• Added fast-path exact match via healthConnectRecordId
• Fix healthConnectRecordId storage mismatch between write and restore paths
• Fix History screen only showing last 30 days — now displays all historical data
• Fix Health Connect Data screen only showing last 30 days — now displays all entries

[1.0.5]
Added
• Now you can remove and re-order beverages

[1.0.4]
Added
• Ability to add custom containers
• Ability to edit preset containers
• Ability to reset default containers

[1.0.3]
Added
• Add widgets

[1.0.1]
Added
• Add support for Medium and High Colour Contrast added with Android 16.1
• Add ability to change entry times
Updated
• Update Sources
• Update Privacy Policy
Fixed
• Fix dynamic colour problems

[1.0.0]
Added
• Add different beverage types

[0.9.10]
Added
• Add support for devices up to Android 8

[0.9.9]
Added
• Upgraded Libraries
• Update Room version
Fixed
• Bug Fixes

[0.9.7]
Added
• Add Health Connect support 🥲
Fixed
• Reduce padding in profile page
• Fixed notification permission is not automatically getting detected

[0.9.5]
Added
• Added privacy policy to the settings
• Sources section to settings
• Improve water intake amounts based on current research
• Add an option to choose from EFSA or IOM data
Fixed
• Fix: Age Group button opens the correct dialogue rather than gender dialogue

[0.9.4]
Fixed
• Fix notification problem

[0.9.3]
Added
• Bouncy animations to switches
• New pure black mode
Fixed
• Colours of the donation buttons are applied correctly now
• Reduce side padding on settings page

[0.9.1]
Added
• Dynamic version display in Settings screen
• Automatic version management from Git
Fixed
• Notification issues with app signing
• Settings timer reset problems

[0.9.0]
Added
• Initial release candidate
• Hydration tracking functionality
• Notification system
• Settings and profile management