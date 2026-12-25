# Tasya Trips — Native Android App (Kotlin + Jetpack Compose)

100% free, **offline-first** Android app for **Tasya Trips** (*"Take the trip. We'll hold the map."*), built with **Jetpack Compose (Material 3)**, **Room** local persistence, and zero paid APIs or `INTERNET` permission.

## Features
- **Maple, Crimson-Red & Burnt-Orange Material 3 Theme** + custom adaptive Maple Leaf icon (`ic_maple_foreground.xml`).
- **16 Curated Trips**: 12 India weekend getaways + 4 International escapes (`Bali`, `Vietnam`, `Thailand`, `Dubai`), with search, region tabs, vibe chips, price sort, Eco CO₂ badges, and Room-persisted Wishlist.
- **Native UPI Checkout**: Squad tier discounts (`3+`: −₹300/seat, `6+`: −₹500/seat), dynamic coupons (`TASYA250`, `WEEKEND300`, `INTL1000`), `₹999/seat` token deposit, Plant a Tree (+₹99) carbon offset, Saved Traveler Profile autofill, and direct `upi://pay` Android Intent.
- **Offline Traveler Tools**: Baggage Weight Estimator, Full Trip Budget Planner, and multi-language Phrasebook.
- **Hidden Admin & Captain Portal**: Long-press the **Tasya Trips** title in the top bar and enter PIN `1234` to confirm bookings, toggle Boarded / Gov ID / Waiver status, manage dynamic coupons, or dial SOS (`112` / `108`).
- **Multi-Language Support**: English (`values`), Kannada (`values-kn`), and Hindi (`values-hi`).

## Build & Run
1. Open the `tasya-trips-android` folder in **Android Studio Ladybug / Meerkat** (JDK 17, Android SDK 35).
2. Let Gradle sync, then run on a device/emulator or execute `./gradlew assembleDebug`.
