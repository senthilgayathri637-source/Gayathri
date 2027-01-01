# ReachMe Static Website — $0 Hosting Guide

This `compliance/web/` folder is a complete, zero-tracker, ready-to-host website for **ReachMe** (landing page + APK download button + Privacy Policy + Terms of Service + Delete Account page).

## 1. Before You Publish (1-Minute Swap)

Replace these placeholder values across `compliance/web/*.html` and `compliance/web/app.js` with your real details:

- `https://reachme-safety.example` → your live website URL
- `support@reachme-safety.example` → your real support email
- `SHA-256 Checksum` row in `index.html` → output of `sha256sum reachme-latest.apk`
- Put your exported APK at `downloads/reachme-latest.apk` (or point the download buttons in `index.html` to your GitHub Releases asset URL)

> **Tip:** If your exported APK is larger than 25 MB, host the APK on **GitHub Releases** (supports files up to 2 GB free) or **Google Drive**, and keep this lightweight website on GitHub Pages / Firebase Hosting / Cloudflare Pages.

## 2. Free Static Hosting Options ($0)

### Option A: GitHub Pages (Recommended — Free HTTPS)
1. Push the contents of `compliance/web/` to a GitHub repository (or a `gh-pages` branch / `docs/` folder).
2. Open **Repository → Settings → Pages**.
3. Choose the branch and folder containing `index.html`, then click **Save**.
4. Your ReachMe website is live over HTTPS in ~1 minute.

### Option B: Firebase Hosting (Spark Plan — $0)
1. Install Firebase CLI: `npm install -g firebase-tools`
2. Run `firebase login` and `firebase init hosting` inside your web folder (public directory: `.`, single-page rewrite: **No**).
3. Run `firebase deploy --only hosting`.

### Option C: Cloudflare Pages ($0)
1. Drag and drop the `compliance/web/` folder into **Cloudflare Dashboard → Workers & Pages → Create → Upload assets**.
2. Use GitHub Releases for the `.apk` link if the file exceeds 25 MiB.

## 3. Connect Back to the ReachMe Android App

Once your website is live, replace `https://reachme-safety.example` in `ReachMeShareHelper.kt` so the in-app **Invite to ReachMe** button shares your real website link.
