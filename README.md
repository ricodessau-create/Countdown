# Countdown

Countdown bis Neujahr, startet jedes Jahr automatisch neu. Um Mitternacht gibt es eine Stunde Feuerwerk.

Farben, Markenzeichen und Icon folgen dem Look der RicoDessau-Familie (Vorbild: Andromeda Browser).

## Android-App

Kotlin, ab Android 8.0, ohne Internetzugriff. Mit Startbildschirm-Widget (Tage bis Neujahr).

- Bauen: `./gradlew assembleDebug`, die APK liegt danach in `app/build/outputs/apk/debug/`.
- GitHub baut sie bei jeder Änderung an der App: Actions → Android → Countdown-APK.
- Mitternacht testen: `adb shell am start -n de.ricodessau.countdown/.MainActivity --ei test 15`

`app/debug.keystore` ist nur ein Testschlüssel. Für den Play Store wird ein eigener, geheimer Schlüssel gebraucht.

## Web-Version

`index.html` im Browser öffnen. Test: `index.html?test=15`.
