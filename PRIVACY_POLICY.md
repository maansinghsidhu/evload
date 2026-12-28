# Privacy Policy — EVLoad

**Effective Date:** December 28, 2026  
**Developer:** Northfield Software LTD (`maanindersinghsidhu@gmail.com`)  
**Hosted Policy URL:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#evload

## 1. Local-First Electrical Surveys
EVLoad operates offline by default. Your electrical panel surveys, circuit run measurements, and bid estimates are stored locally on your device using Android Room and DataStore. No account sign-in is required to calculate NEC 220.82 loads, size conductors, or export text/CSV summaries.

## 2. Camera Permission & AI Panel Analysis (Optional)
EVLoad requests `android.permission.CAMERA` solely so you can capture photos of breaker panel directories or utility demand bills inside the CameraX HUD. Photos are processed only when you trigger a scan. When Pro AI analysis is invoked online, the selected image is sent directly to Google Firebase AI Logic (`gemini-2.5-flash`) to extract breaker ratings and loads; EVLoad does not sell or share images with third-party advertisers.

## 3. Optional Google Sign-In & Cloud Sync
If you optionally sign in with Google in Settings to sync surveys across devices, authentication is handled by Google Credential Manager and Firebase Authentication (`evload-3fokw`), and synced surveys are stored in your private, tenant-isolated Cloud Firestore records (`evload`). You may sign out or delete surveys at any time.

## 4. Google Play Billing
In-app subscriptions and lifetime purchases are processed exclusively by Google Play Billing. EVLoad never collects or stores payment card numbers.

## 5. Contact
For privacy inquiries or data deletion requests, contact `maanindersinghsidhu@gmail.com`.
