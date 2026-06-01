# GitHub Actions APK Build Guide

## Use existing repository

You can use the same GitHub repository you already created for the APK.

Recommended flow:

1. Delete old project files from the repo, or upload this project over them.
2. Make sure this file exists:

```text
.github/workflows/build-apk.yml
```

3. Commit changes.
4. Go to **Actions**.
5. Open **Build Android APK**.
6. Click **Run workflow**.
7. Wait until green check mark appears.
8. Download artifact named **OllamaChat-Mobile-APK**.
9. Extract artifact ZIP.
10. Install `app-debug.apk` on phone.

## New repository needed?

No, a new repo is not required. Use the same APK repo unless you want a clean separation.

If GitHub Actions does not appear, check that the workflow file is exactly here:

```text
.github/workflows/build-apk.yml
```
