# APK Test Checklist

## Server-side prerequisite

- Desktop/server app is running.
- Admin logged in.
- Web Access is ON.
- Server URL opens in a normal phone browser first.

## APK tests

- App opens setup screen.
- Manual URL entry works.
- QR scan button opens camera scanner.
- Scanned URL opens the Web Access page.
- User login works.
- Admin login works if server Web Access supports admin page.
- Chat list loads.
- New chat works.
- Message send works.
- File upload opens Android file picker.
- Back button shows Reload / Change Server URL / Exit.

## Notes

If the APK opens the server page but a web UI feature is missing, update the server Web Access page. The APK only wraps and displays the server web UI.
