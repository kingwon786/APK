# Ollama Chat Mobile Client v1.1

This Android project builds a lightweight APK client for the Ollama Chat Web Access server.

The APK is a mobile WebView shell. It does not run Ollama and does not store user chats/documents. All real data remains on the desktop/server app through Web Access.

## Added in this version

- First-launch Server URL setup
- QR scan option for Server URL
- WebView client for the existing Web Access UI
- File upload support from Android file picker
- Back button menu: Reload / Change Server URL / Exit
- GitHub Actions workflow to build APK online
- HTTP LAN support for `http://SERVER-IP:5050`

## Important

The APK shows whatever Web Access UI the server provides. If a feature is missing from the server web interface, the APK cannot invent it by itself.

For the requested features below, the server Web Access must expose them:

- Admin login UI/content
- Username bottom dropdown
- Chat three-dot rename/delete menu
- Change password endpoint/UI

This APK is ready to display those features once present in the server Web Access page.

## Build APK using GitHub Actions

1. Create/open a GitHub repository.
2. Upload all files/folders from this project into the repo root.
3. Go to the **Actions** tab.
4. Select **Build Android APK**.
5. Click **Run workflow**.
6. Open the completed run.
7. Download artifact: **OllamaChat-Mobile-APK**.
8. Extract it and install `app-debug.apk` on your Android phone.

## Build APK using Android Studio

1. Open Android Studio.
2. Open this project folder.
3. Wait for Gradle sync.
4. Click `Build > Build Bundle(s) / APK(s) > Build APK(s)`.
5. APK output:

```text
app/build/outputs/apk/debug/app-debug.apk
```

## Phone setup

1. Turn Web Access ON in the desktop Admin tab.
2. Open the APK.
3. Enter or scan the server URL, for example:

```text
http://192.168.1.50:5050
```

4. Login.

Phone and server must be on same Wi-Fi/LAN, VPN, or HTTPS online route.
