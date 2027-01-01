# ReachMe APK Download Slot

Place your exported Android APK file in this folder and name it:

```text
reachme-latest.apk
```

The **Download ReachMe APK** buttons on `index.html` link directly to:

```text
downloads/reachme-latest.apk
```

## Optional: Use a GitHub Releases link instead

If your hosting provider limits single file sizes (for example, Cloudflare Pages caps individual files at 25 MiB, whereas the ReachMe debug APK is ~30 MiB):

1. Upload `ReachMe.apk` to a **GitHub Release** on your repository.
2. Replace `downloads/reachme-latest.apk` in `index.html` with the direct GitHub Release asset URL.
3. Update the **SHA-256 Checksum** row on `index.html` with the output of:
   ```bash
   sha256sum reachme-latest.apk
   ```
