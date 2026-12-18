# Arsitektur Deep-Module Harmonic-Bars

Setiap fitur kompleks disembunyikan di balik *interface* kecil di modul `core/` sehingga aplikasi Android, iOS, TV, dan Windows cukup menyediakan *adapter* tipis.

```text
core (Kotlin Multiplatform)
├── AudioEngine       play, pause, seek, setQuality, attachDsp
├── CatalogSource     search, resolveStream, browseHome
├── LyricsEngine      fetchSyncedLyrics, parseLrc
├── LibraryStore      playlists, downloads, metadata
└── SessionSync       listenTogether, scrobble, handoff

Platform Adapters
├── android-phone     Media3, USB DAC, Android Auto, OLED Compose
├── android-tv        10-foot Compose Foundation, focusRestorer, D-pad
├── windows-desktop   Compose Desktop (JVM), libmpv/VLC, SMTC, System Tray
└── ios-app           SwiftUI / AVAudioEngine, Lock Screen & Dynamic Island
```

## Prinsip UI & Performa
1. Tanpa gradien ungu-biru, *glow* neon, atau efek *slop* dekoratif.
2. Komponen *popup* di Android Phone memakai standar `PopupSheet` native (*drag handle* + animasi *recede*).
3. Android TV memakai `LazyRow`/`LazyColumn` Compose Foundation dengan `focusRestorer()` dan `FocusRequester` eksplisit tanpa blur GPU berat.
4. State cepat (scroll/animasi) dibaca di dalam lambda modifier (`graphicsLayer { }`, `offset { }`).
