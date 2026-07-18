# PaperWords — Android app

Native Android port of the PaperWords book-quote poster maker, built with
Kotlin + Jetpack Compose. Same core flow as the website:

1. Enter **Book Title**, **Author**, and **Quote** (400 char limit, live counter).
2. Tap **Generate Poster** → opens a full poster preview with a random palette
   from the same 12 solid-color palettes as the website.
3. Switch between 5 quote fonts, punch in a custom hex color (auto light/dark
   text detection, same luminance formula as the site), or reshuffle for a
   new random palette.
4. **Download as PNG** → saves straight to `Pictures/PaperWords` in the
   device gallery.

## How to open it

1. Install [Android Studio](https://developer.android.com/studio) (Koala or newer).
2. `File → Open` and select the `PaperWordsAndroid` folder.
3. Let Gradle sync (it will download the Android Gradle Plugin / Kotlin
   plugin / dependencies the first time — needs internet access).
4. Run on an emulator or a real device (`minSdk 26`, Android 8.0+).

## What's different from the website (and how to close the gap)

- **Fonts**: the site uses Playfair Display, Cormorant Garamond, DM Sans,
  Plus Jakarta Sans, and Syne via Google Fonts. Loading those exact families
  on Android needs either bundled `.ttf` files or Google's Downloadable Fonts
  API (which requires exact provider certificate hashes — not something I
  could safely fabricate without a way to verify them). Right now the 5 font
  options use built-in serif/sans-serif system fonts with varied weights and
  italics as stand-ins, so the picker still *works* and looks distinct, just
  not typographically identical.
  To upgrade: download the real `.ttf` files, drop them in
  `app/src/main/res/font/`, and swap the `FontFamily` values in
  `ui/theme/Type.kt` for `FontFamily(Font(R.font.your_font))`.
- **Custom color picker**: the website uses the OS-native color wheel via
  `<input type="color">`. Android has no equivalent system widget, so this
  app uses a hex text field + swatch preview + Apply button instead — same
  end result, different input method.
- **PNG export**: the website rasterizes the DOM with `html2canvas`. The
  Android app captures the actual poster Composable via Compose's
  `GraphicsLayer` API and writes it straight to the gallery through
  `MediaStore` — same output, more accurate rendering since there's no
  DOM-to-canvas translation step.

## Project structure

```
app/src/main/java/com/paperwords/app/
├── MainActivity.kt        # entry point + top-level state
├── HomeScreen.kt           # form screen
├── PosterDialog.kt         # poster preview, fonts, color, export
├── PosterData.kt           # palettes + color helpers (mirrors website data)
├── SaveImage.kt             # MediaStore save helper
└── ui/theme/
    ├── Color.kt             # same tokens as the site's CSS variables
    ├── Type.kt               # font stand-ins
    └── Theme.kt
```
