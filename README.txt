AlfaController - Android Studio project

This is a source project, NOT a compiled APK. The build environment used to prepare it did not have Android SDK or Gradle installed, so an APK could not be compiled here.

Build on Windows:
1. Install Android Studio (with Android SDK Platform 35 and Android SDK Build-Tools).
2. Open Android Studio > Open, then select this AlfaController folder.
3. Let Android Studio sync/download the Android Gradle Plugin and Kotlin plugin.
4. If prompted, install SDK Platform 35.
5. Select Build > Build Bundle(s) / APK(s) > Build APK(s).
6. Android Studio will show the APK location, normally app/build/outputs/apk/debug/app-debug.apk.

Important:
- The app requires a rooted Android device, a working `su` implementation, Kali NetHunter, and the configured bootkali_bash script path.
- Verify the NetHunter script path on your own device before using the app.
- The Custom Command field executes commands with root privileges inside your NetHunter environment. Use it only on your own device and networks/systems you are authorized to test.
- USB OTG adapter support depends on the phone kernel, chipset driver, power supply, and adapter. App installation alone cannot guarantee ALFA adapter support.
- The app does not capture handshakes or crack passwords; it provides interface controls, a basic scan command, and a custom command console.
