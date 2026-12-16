# TJ-NoteBooks
Android 7+ reader for 129 Sindhi and Urdu listings from https://ebooks.stbb.edu.pk/. Search, filter and link personal PDFs through Android’s system picker. Linked PDFs open in the installed PDF reader. STBB links open in the browser.

The public build includes the catalog only. Personal notebooks are excluded. For private builds put consecutively numbered WebP files starting at 1 in assets/BOOK_ID/ and map numeric IDs to page counts in assets/pages.js. Avoid committing private material.

Build with JDK 17, ANDROID_HOME, Android SDK platform 34 and build tools 34.0.0 using bash build.sh. Test builds use temporary keys and cannot update one another. Use a persistent private signing key for production releases.

## Online edition
The new mobile-first site lives in `web/`, deployed from `.github/workflows/pages.yml` to https://tammarjan.github.io/TJ-NoteBooks/. In Settings > Pages select GitHub Actions as the source. The separate online Android package `pk.tj.notebooks.online` opens that site and supports A4 HTML printing; its build workflow produces a signed test APK. The original Android app and its files are preserved.

Existing private notebooks stay on the device. Use Import PDF to associate a local copy with a catalog entry. The public manifest is intentionally empty until source-checked, publication-cleared solutions are added. See `web/CONTENT.md` for the publishing format. Mobile PDF embedding depends on browser support; open or download the PDF for printing. The online APK is a test build; a stable production signing key is required for future compatible updates.
