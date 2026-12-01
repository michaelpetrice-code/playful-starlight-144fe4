# The Local for Fire TV

A landscape Fire OS app for compatible Android-based Fire TV devices. Its native home screen works with the remote's directional pad. The app loads the live site for accounts and content, and adds arrow-key focus navigation to visible links and controls on pages from thelocal.me.uk. The phone and browser site requires no deployment changes for this app.

## Install for testing

Download the signed APK to your Windows PC. Enable ADB Debugging in Fire TV Developer Options, put both devices on the same network, and find the Fire TV's IP address under Settings → My Fire TV → About → Network. Use the same ADB setup as for Fireview UK.

```bat
adb connect FIRE_TV_IP:5555
adb install -r "%USERPROFILE%\Downloads\The-Local-Fire-TV.apk"
```

Accept the Fire TV's debugging prompt if shown, then open **The Local** from your apps. You can also launch it with `adb shell am start -n me.thelocal.tv/.MainActivity`.

Amazon's [ADB connection guide](https://developer.amazon.com/docs/fire-tv/connecting-adb-to-device) covers devices with hidden Developer Options. Vega OS devices use a different app format.

## Build

Use Linux with JDK 17, Android SDK Platform 35, Android Build Tools 35.0.0 and an APK signing keystore. Keep the keystore private and reuse it for updates.

```bash
./fire-tv/build.sh "$ANDROID_HOME/build-tools/35.0.0" \
  "$ANDROID_HOME/platforms/android-35/android.jar" /path/to/signing.jks /path/to/The-Local-Fire-TV.apk
```

## Device checks

Verify that the app appears in My Library, all four tiles can be reached by the remote, the back button restores the previous tile, and a temporary network failure offers Retry. Test sign-in and games with your model's WebView and controller. Dedicated pub quiz and racing displays require their own session and playback integration.
