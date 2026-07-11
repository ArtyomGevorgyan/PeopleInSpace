# App Navigation — Test Cases

<!-- Screen prefix: NAV -->
<!--
Cross-cutting concerns not tied to a single screen: tab switching, adaptive list-detail layout,
backgrounding/resuming, back-stack behavior.

Android source: app/src/main/java/dev/johnoreilly/peopleinspace/peopleinspace/ui/PeopleInSpaceApp.kt
              (NavigationSuiteScaffold + ListDetailPaneScaffold, AppDestinations enum)
iOS source:    PeopleInSpaceSwiftUI/PeopleInSpaceSwiftUI/ContentView.swift (TabView, NavigationStack)
-->

| ID | Title | Preconditions | Steps | Expected Result | Platform | Priority |
|---|---|---|---|---|---|---|
| NAV-BOTH-001 | Switching between People and ISS Position tabs preserves each screen's own state | App launched, People list already loaded | 1. Launch the app (People tab shown by default)<br>2. Switch to the ISS Position tab<br>3. Switch back to the People tab | The tab selection indicator reflects the current tab; the People tab shows the previously loaded list without re-showing a loading state | Both | High |
| NAV-AND-001 | Expanded (tablet-width) window shows list and detail panes side by side | Running on a large-screen/tablet emulator or an expanded window size class, People tab active | 1. Launch the app on a wide window in the People tab<br>2. Tap a person row | The detail pane appears alongside the list pane simultaneously (both visible at once); no back button is shown in the detail top bar | Android | Med |
| NAV-AND-002 | Compact window navigates to a full-screen detail pane, hiding the list | Running on a phone-width window, People tab active | 1. Launch the app on a compact window in the People tab<br>2. Tap a person row | The detail screen occupies the full screen; the list is no longer visible; a back arrow is shown in the top bar | Android | High |
| NAV-AND-003 | System back gesture from the detail pane returns to the list pane | Compact window; detail pane currently shown after selecting a person | 1. Trigger the system back gesture/button while the detail pane is shown | The app navigates back to the list pane (intercepted via `BackHandler`/`navigator.navigateBack()`) instead of exiting the app | Android | High |
| NAV-IOS-001 | Tapping a person row pushes the detail screen; the back chevron pops back to the list | People tab active, list loaded | 1. Tap a person row<br>2. Tap the navigation bar's back chevron | Step 1 pushes the detail screen onto the `NavigationStack`; step 2 pops back to the list screen with its prior content/scroll position intact | iOS | High |
| NAV-BOTH-002 | Backgrounding and resuming the app preserves the current tab and navigation state | App navigated to the ISS Position tab (or a pushed detail screen) | 1. Navigate away from the default tab / push a detail screen<br>2. Background the app (home button/app switcher)<br>3. Resume the app | The app returns to the same tab/screen it was on before backgrounding, rather than restarting at the default People tab/list root | Both | Med |
| NAV-AND-004 | Cold launch briefly shows the Android system splash screen before app content appears | Fresh cold launch of the app (process not already running) | 1. Cold-launch the app from the launcher | The `androidx.core.splashscreen` splash screen is displayed first, then transitions to the People list screen (`PeopleInSpaceApp`) without a blank/black frame in between | Android | Low |
| NAV-AND-005 | Rotating the device (or a process-death recreation) while the detail pane is showing preserves the selected person without crashing | Compact or expanded window with the detail pane currently showing a selected person | 1. Select a person to show the detail pane<br>2. Trigger a configuration change (rotate the device) or simulate process death/recreation (e.g. via "Don't keep activities") | The app does not crash, and the detail pane still shows the same selected person's details after recreation — `PersonNavKey` (an Android-only `java.io.Serializable` mirror of `Assignment`'s fields) lets the `ThreePaneScaffoldNavigator`'s saved destination round-trip through `onSaveInstanceState`, since `Assignment` itself is a plain KMP `@Serializable` class, not `Parcelable`/`Serializable` | Android | High |
