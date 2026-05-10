# SensorDash

Android-App, die fünf Hardware-Sensoren des Smartphones live anzeigt und auf Wunsch im Hintergrund mitschneidet. **Portfolio-Demo** — gebaut, um Jetpack Compose, Vico Charts und Foreground-Services praktisch durchzuspielen, nicht als produktives Tool gedacht.

## Funktionen

- Fünf Sensoren live: Gyroskop, Beschleunigung, Licht, Luftdruck, Magnetfeld
- 60-Werte-Ringbuffer pro Sensor mit Live-Verlauf-Graph
- Aufzeichnungs-Modus für längere Recording-Sessions
- Sensor-Hardware optional — App läuft auch wenn ein Sensor fehlt

## Stack

Kotlin · Jetpack Compose (BOM 2024.12, Material 3) · Vico Charts 2.0.1 · `minSdk` 26, `targetSdk` 35

## Build

```
./gradlew assembleDebug
```

Kein Release-APK — wer bauen will, hat den Source.

## Hinweis

Eine von mehreren kleinen Apps in diesem Repo-Bereich, die als Übungsstrecken für Android-Themen entstanden sind. Aufzeichnungen laufen über einen Health-Foreground-Service mit Notification, weil Android sonst beim Bildschirm-Aus die Aufzeichnung stoppt — Plattform-Realität, nicht Marketing-Erweiterung. Funktioniert, ist aber kein Versuch, einen weiteren Sensor-Tracker zu lancieren.

## Lizenz

MIT.
