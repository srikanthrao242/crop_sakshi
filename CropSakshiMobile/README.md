# Water Measure Mobile (React Native CLI)

A bare React Native CLI mobile UI project, designed from the SMSWeb screen inventory and intentionally independent of the existing `SMSMobile` codebase. It does not use Expo.

## Start

```bash
npm install
npm run android # Android emulator or attached device
# or
npm run ios     # iOS simulator (macOS)
```

For iOS, install Ruby dependencies once with `bundle install`, then run
`bundle exec pod install` from `ios/` before the first build.

## Tester builds

```bash
npm run android:apk                 # standalone tester APK; no Metro required
TEAM_ID=XXXXXXXXXX npm run ios:testflight -- --upload
```

`android:apk` uses the debug signing key and is for direct tester distribution,
not Google Play. `ios:testflight` uses automatic Xcode signing and requires the
Apple Developer Team ID in `TEAM_ID`.

The reusable responsive layout foundation is at `src/components/Window/TileLayoutComponent.tsx`. It turns web-style tile groupings into a single-column phone layout and a two-column tablet layout.
