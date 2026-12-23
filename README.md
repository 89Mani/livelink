# LiveLink

By Maniraj Idikuda. A website on the laptop that updates a phone live over the internet: text, buttons and voice.

## Run the laptop server (Windows)

1. Install Node.js LTS from https://nodejs.org (one time).
2. Open the `laptop` folder and double-click `START.bat`. Keep its window open.
3. The website opens at http://localhost:3000.
4. When the QR code appears, scan it with the phone camera.

On Mac or Linux: `cd laptop && npm install --ignore-scripts && npm start`

## Use the phone

- Browser: open the scanned link and tap **Connect**.
- App: open the scanned link and tap **Open in LiveLink app**, or paste the link into the app.

Scan again after each restart of the server, because the free tunnel address changes.

## Build the Android APK

1. Create a GitHub repository and upload everything in this folder, including the hidden `.github` folder.
2. Open the **Actions** tab, then the latest **Build APK** run. If none started, press **Run workflow**.
3. Download **LiveLink-APK**, unzip it and install `LiveLink.apk` on the phone.

You can also open the `android` folder in Android Studio and choose Build > Build APK.

Each GitHub build is signed with a new test key, so uninstall the old app before installing a newer APK.

## Keep private

- `laptop/data.json` holds the pairing code. It is not uploaded to GitHub by git. Do not upload it by hand.
- Anyone with the QR code or phone link can see the text, hear the voice and press the buttons.
- To change the pairing code, stop the server, delete `data.json` and start again.
