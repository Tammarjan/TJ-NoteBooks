# TJ-NoteBooks
Android 7+ reader for 129 Sindhi and Urdu listings from https://ebooks.stbb.edu.pk/. Search, filter and link personal PDFs through Android’s system picker. Linked PDFs open in the installed PDF reader. STBB links open in the browser.

The public build includes the catalog only. Personal notebooks are excluded. For private builds put consecutively numbered WebP files starting at 1 in assets/BOOK_ID/ and map numeric IDs to page counts in assets/pages.js. Avoid committing private material.

Build with JDK 17, ANDROID_HOME, Android SDK platform 34 and build tools 34.0.0 using bash build.sh. Test builds use temporary keys and cannot update one another. Use a persistent private signing key for production releases.
