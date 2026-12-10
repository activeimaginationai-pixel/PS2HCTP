# PS2 HCTP — Android prototype

An original Android launcher/ISO-inspection prototype for a user's own PlayStation 2 disc image of WWE SmackDown! Here Comes the Pain.

## Current functionality
- Android Storage Access Framework file picker.
- Reads a selected file stream and searches its initial 32 MiB for a PS2 boot serial.
- Recognizes the expected North American WWE Here Comes the Pain serial `SLUS-20787`.
- Shows whether the selected image appears to match the expected game.

## Important limitation
This prototype does **not** emulate or launch PS2 games. The supplied Downhill Revived APK contains a game-specific native runtime for Downhill Domination; its native game engine cannot be repurposed as a general PS2 emulator by changing the ISO check. A real playable release still needs a legally distributable PS2 emulation core, graphics/audio/input integration, BIOS handling, and device testing. No BIOS or game image is included.

## Build using only an Android phone
1. Create a GitHub repository and upload the contents of this project (including the hidden `.github/workflows/android-apk.yml` file).
2. Open the repository's **Actions** tab.
3. Select **Build PS2 HCTP APK** and tap **Run workflow** (or push to `main`).
4. When the run finishes, open it and download the `PS2HCTP-debug-apk` artifact.
5. Extract the downloaded artifact ZIP; it contains the debug APK.

The workflow builds the Android prototype only. It does **not** add PS2 emulation or make the game playable.
