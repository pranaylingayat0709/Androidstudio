# Interview Masterclass for Android

A small Android app that holds the whole reader (all seven books) inside a WebView, the same way the Windows app does. It works offline. Bookmarks, notes, highlights and progress are kept on the phone.

## Get the APK (easiest: GitHub builds it for you)
1. Create a new GitHub repository and upload everything in this folder (keep the `.github` folder).
2. Open the repository's **Actions** tab, choose **android-apk**, then **Run workflow**. (It also runs on every push to `main`.)
3. When it finishes, open the run and download the **interview-masterclass-apk** artifact. Unzip it to get `app-debug.apk`.
4. Copy the APK to your phone and open it. Android will ask you to allow installing from this source once.

## Or build it in Android Studio
Open this folder in Android Studio, let it sync, then **Build > Build APK(s)**. The file is in `app/build/outputs/apk/debug/`.

## Notes
- Needs Android 10 or newer.
- The APK is signed with the debug key, which is fine for installing on your own phone. Publishing to Google Play would need a release key and an app bundle.
- Backups you export from the app are saved to the phone's **Downloads** folder.
- To update the content later, replace `app/src/main/assets/index.html` with the new app file and build again.
