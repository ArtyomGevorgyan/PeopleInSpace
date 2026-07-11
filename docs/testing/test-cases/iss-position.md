# ISS Position — Test Cases

<!-- Screen prefix: ISS -->
<!--
Android source: app/src/main/java/dev/johnoreilly/peopleinspace/peopleinspace/issposition/ISSPositionScreen.kt
              + common/src/commonMain/kotlin/dev/johnoreilly/common/ui/ISSPositionContent.kt (shared Compose UI)
              + common/src/androidMain/kotlin/dev/johnoreilly/common/ui/ISSMapView.android.kt (OpenStreetMap)
              + common/src/commonMain/kotlin/dev/johnoreilly/common/viewmodel/ISSPositionViewModel.kt
iOS source:    PeopleInSpaceSwiftUI/PeopleInSpaceSwiftUI/ISSPositionScreen.swift (hosts the shared Compose UI
              via SharedViewControllersKt.ISSPositionContentViewController)
              + PeopleInSpaceSwiftUI/PeopleInSpaceSwiftUI/NativeISSMapView.swift (native MapKit map)
-->

| ID | Title | Preconditions | Steps | Expected Result | Platform | Priority |
|---|---|---|---|---|---|---|
| ISS-BOTH-001 | Coordinate card shows default 0.0/0.0 before the first poll resolves | Fresh navigation to the ISS Position tab before any poll response has arrived | 1. Navigate to the ISS Position tab immediately after app launch | Latitude and Longitude values initially show "0.0" (the `IssPosition(0.0, 0.0)` default) until the first successful poll updates them | Both | Med |
| ISS-BOTH-002 | Coordinate values update as the position is polled | On the ISS Position tab, network available | 1. Navigate to the ISS Position tab<br>2. Wait for more than one poll interval (~10s)<br>3. Observe the Latitude/Longitude values | The displayed Latitude and/or Longitude text updates to reflect the latest polled position (values are numeric, not asserted to specific numbers) | Both | High |
| ISS-BOTH-003 | Map marker/pin tracks the same coordinates shown in the coordinate card | On the ISS Position tab with a resolved position | 1. Navigate to the ISS Position tab<br>2. Compare the marker's map location to the Latitude/Longitude values shown in the card | The map marker is positioned at (or the map is centered on) the same coordinates as displayed in the coordinate card | Both | High |
| ISS-BOTH-004 | Poll failures do not surface an error and retain the last known position | Position previously polled successfully, then network connectivity is lost | 1. Load the ISS Position screen with network available and confirm coordinates are shown<br>2. Disable network connectivity<br>3. Wait through at least one more poll interval | The last successfully fetched coordinates remain displayed; no error message, crash, or blank state appears (poll failures are swallowed silently by the repository) | Both | Med |
| ISS-BOTH-005 | Returning to the ISS Position tab preserves the last known coordinates | Coordinate previously resolved to a non-default value | 1. Open the ISS Position tab and wait for a resolved (non 0.0/0.0) position<br>2. Switch to the People tab<br>3. Switch back to the ISS Position tab | The screen immediately shows the previously observed coordinates rather than resetting to the 0.0/0.0 default | Both | Med |
| ISS-BOTH-006 | Negative latitude/longitude values render correctly | ISS is currently at a negative latitude and/or longitude (occurs naturally during orbit) | 1. Navigate to the ISS Position tab while the position has a negative coordinate | The coordinate text includes a leading "-" sign and remains fully visible within its card (no truncation/overlap) | Both | Low |
| ISS-AND-001 | Android map renders using OpenStreetMap tiles with a fixed zoom level | On the ISS Position tab | 1. Navigate to the ISS Position tab | The map is rendered via OpenStreetMap (osmdroid) with a single "ISS" marker at zoom level 4; no other user-location indicator is shown | Android | Low |
| ISS-IOS-001 | iOS map renders using native MapKit and also shows the device's own location | On the ISS Position tab, location permission granted or denied | 1. Navigate to the ISS Position tab | The map is rendered via native MapKit, centered on the ISS position with a `MapPin` annotation; `showsUserLocation` is enabled so the device's own location may also be shown | iOS | Low |
| ISS-BOTH-007 | Map rendering technology diverges between platforms | On the ISS Position tab on both platforms | 1. Compare the map implementation used on Android vs iOS | Android uses an embedded OpenStreetMap (osmdroid) Compose view; iOS uses a native `MapKit` view bridged in through a `UIViewControllerRepresentable` / shared `NativeViewFactory`, while the surrounding coordinate card is the same shared Compose UI on both platforms | Both | Low |
