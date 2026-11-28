# GOATYE

**The YE quotes app for Android, free.**

A fan-made Android app that shows a Kanye West quote at a time. Swipe for another,
swipe back for the last one, double tap to like, get a daily notification, and play
the quoted line from the song it came from.

## What it does

- **Quotes on a full-screen card.** Each song quote takes its album's colour theme;
  the album cover is drawn behind the quote. Quotes that aren't from a song get the
  white "tweet" theme with the old bird mark behind them.
- **Play the quoted line.** The bottom bar jumps into the song at the line's
  timestamp and keeps playing. Playback happens inside the app with ExoPlayer,
  using an audio file that is already on the phone — it never hands off to another
  music app.
- **Missing songs.** If the song isn't in the phone's music library the bar says so
  and offers a file picker; the choice is remembered per song. A song with no
  verified lyric timestamp simply starts from the beginning.
- **Liked quotes** (double tap the quote, Instagram style, with a heart that pops
  up) reachable from Settings, plus a home-screen widget that wears the same theme
  as the quote, with the album cover or the bird mark, a daily quote notification,
  and an optional lock-screen quote notification.

## Requirements

- Android 8.0 (API 26) or newer; built and tested against Android 16 (API 36)
- JDK 17+ (built here with JDK 21)
- Android SDK with platform 36

## Build

```bash
# point Gradle at your SDK
echo "sdk.dir=/path/to/Android/sdk" > local.properties

./gradlew assembleDebug
```

The dependency set is Compose (BOM), Material 3, DataStore, WorkManager, Glance
(widget) and Media3 ExoPlayer.

## Key files

| File | Purpose |
| --- | --- |
| `Quotes.kt` | The quote list and the album colour themes |
| `AlbumThemes` / `Albums.kt` | Song → album mapping, and theme selection per quote |
| `QuoteClips.kt` | Pre-set video ids and lyric timestamps per quote |
| `Player.kt` | Bottom bar and in-app ExoPlayer playback |
| `AudioLibrary.kt` | Finds a song file in the phone's MediaStore, remembers picked files |
| `AlbumArt.kt` | Album artwork: embedded in the file, else fetched once and cached |
| `Screens.kt` | Quote, favourites and settings screens |

## Notes on media

The app ships no music and no album artwork. Playback uses audio files the user
already has on the device, matched by song title, and artwork is read from those
files or fetched and cached on first use. Lyric timestamps are stored in
`QuoteClips.kt`.

## Disclaimer

Fan-made, not affiliated with Ye, GOOD Music, any label, or X Corp. Quotes are
short excerpts from songs, interviews, and public posts. Album and brand marks
belong to their owners.
