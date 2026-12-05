# Measure My Land

An offline Android app for measuring land area. Walk to each corner of a plot,
record a GPS waypoint at every corner, and the app closes the polygon and
calculates the area for you.

The UI is the same shell, theme and components as ShahabTech's business
app (navigation drawer, top bar with three-dot menu, floating bottom bar, the
locked green/gold/blue/magenta palette, dark and light themes), with only the
land-measurement screens inside. No login, no server, no account: everything
stays on the phone.

## Features

- **Home**: live GPS status (current accuracy in meters, satellites in use),
  a New Survey button, and the list of saved surveys with their areas.
- **Measure**: a satellite map fills the screen. Your position shows live,
  with the current accuracy on top. The map is Google satellite imagery when
  a Google Maps API key is set, and a built-in keyless satellite imagery
  (Esri World Imagery) when it is not — the interactions are the same.
  - **Add Waypoint**: stands at a corner, tap the button, hold the phone
    still for about 10 seconds. The app averages the GPS samples (dropping
    noisy outliers) and saves the point with its accuracy and satellite count.
  - **Drag to correct**: every recorded point is a draggable marker. If GPS
    put the pin a meter or two off, drag it onto the exact wall corner you
    can see in the satellite picture.
  - **Manual points**: long-press the map to drop a point by hand.
  - Points join up with a line as you record them, and a shaded polygon
    appears once you have 3 or more. **Finish** (3+ points) closes the plot
    and opens the result.
- **Points**: the survey's points in walking order, with coordinates,
  accuracy (or "Manual"), and delete / re-record actions.
- **Result**: total area in Marla, Kanal, Acre, Square Feet, Square Yards
  (Ghaz) and Hectare, plus the perimeter in meters and feet. Name the survey
  and save it; saved surveys reopen for viewing and editing.
- **Settings**: Marla standard (272.25 sq ft, default, or 225 sq ft — both
  are used in Pakistan), the accuracy warning threshold (default 2 m: the
  Measure screen warns when live accuracy is worse than this, recording is
  still allowed), and the theme (System / Light / Dark).

Area and perimeter are computed on the phone from the coordinates
(spherical polygon area, geodesic distances). GPS recording, points and
results work fully offline, with or without a Maps key.

## Google Maps API key (optional)

The API key is **optional**. The Measure screen picks its satellite imagery
at startup:

- **No key set** (the manifest keeps the `YOUR_GOOGLE_MAPS_API_KEY`
  placeholder): the app uses its built-in keyless satellite map — Esri World
  Imagery tiles through osmdroid, free, no account and no key. Markers,
  dragging, manual points, the boundary line and the polygon all work the
  same. The keyless tiles are the only part of the app that needs internet.
- **Key set**: the app uses Google satellite imagery (Google Maps SDK for
  Android) instead.

To use your own Google key:

1. Open [Google Cloud Console](https://console.cloud.google.com/), create or
   pick a project, and enable **Maps SDK for Android**.
2. Create an API key under **APIs & Services > Credentials**. Restrict it to
   your app (package `com.shahabtech.measuremyland` + your signing SHA-1) if
   you want it locked down.
3. In `app/src/main/AndroidManifest.xml`, replace the placeholder value:

   ```xml
   <meta-data
       android:name="com.google.android.geo.API_KEY"
       android:value="YOUR_GOOGLE_MAPS_API_KEY" />
   ```

   with your real key.
4. Rebuild.

## Build

1. Open the project in Android Studio (it will sync Gradle 8.7, AGP 8.5.2,
   Kotlin 2.0.20).
2. Optionally paste your Maps API key as above — skip it and the keyless
   satellite map is used.
3. Run the `app` configuration on a phone or emulator (Android 10 / API 29
   or newer). For real GPS accuracy testing, use a physical phone outdoors.

## Tech

- Kotlin + Jetpack Compose, Material 3
- Room (surveys + points) and DataStore (settings), fully offline
- Android LocationManager + GnssStatus for fixes, accuracy and satellites
  (no fused location, no Play Services location)
- Satellite map behind one abstraction (`ui/map/SurveyMap.kt`): Google Maps
  SDK via maps-compose when a Maps API key is set, osmdroid with Esri World
  Imagery tiles when it is not
- Spherical polygon area computed locally in `geo/GeoMath.kt`

## Project layout

```
app/src/main/java/com/shahabtech/measuremyland/
  MainActivity.kt            theme + status bar wiring, hosts the shell
  theme/                     the shared palette and theme (single color source)
  ui/components/             shared buttons, cards, fields, dialogs, toast
  nav/AppRoot.kt             the app shell: drawer, top bar, bottom bar, routes
  ui/screens/                Home, Measure, Points, Result, Settings
  ui/map/                    the map abstraction: Google + keyless (osmdroid)
  data/                      Room database, settings store, view model
  location/LocationEngine.kt GPS fixes, satellite count, waypoint averaging
  geo/GeoMath.kt             area, perimeter, Marla/Kanal/Acre conversions
```
