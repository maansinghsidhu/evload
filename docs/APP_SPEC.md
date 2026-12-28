# EVLoad (`evload`) — Bespoke Commercial Google Play Specification

- **Global Portfolio Number:** App #62 of 150 (Wave 3 · Position #2/30)
- **Package ID:** `com.northfield.evload`
- **Google Play Title (`<= 30` chars):** `EVLoad: Panel Calc & Bid`
- **Cluster & Pillar:** `A1` — MEP Trades: Electrical, HVAC, Plumbing, Refrigeration & Solar Installers (Pillar A — Field Trade & Solo-Business Estimators/Inspectors)
- **Research Rubric Score:** **95/100**
- **Firebase Blaze Project:** `fleet-04-maani`
- **Identity Platform Auth Tenant ID (`FIREBASE_TENANT_ID`):** `evload-3fokw`
- **Named Cloud Firestore Database ID (`FIRESTORE_DATABASE_ID`):** `evload`
- **Privacy Policy URL:** `https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#evload`

---

## 1. Market Research & Competitor Gap Evidence
- **Value Proposition:** NEC 220.82 EV charger panel load calculator, wire sizer & instant install bid builder
- **Competitor Gap Verified:** Existing Play Store EV tools like EV Charger Calc: Load & Wire calculate basic NEC 220.82 loads and voltage drop, but lack CameraX breaker-panel nameplate capture, visual breaker-slot occupancy mapping, EVEMS load-management comparisons, and homeowner-ready bid PDFs.
- **Primary ASO Keyword:** `ev charger load calculator`
- **Secondary ASO Keywords:** `nec 220.82 load calculation`, `electrician panel load calc`, `evse wire size estimator`

## 2. Strictly Bespoke UX & Visual Identity (ZERO Starter Templates Allowed)
- **UX Navigation Paradigm (Build Ground-Up):** **CameraX Live HUD Workbench**
- **Design Archetype:** Electrified Utility Field Scanner
- **Verified Light/Dark Brand Palette (`>= 4.5:1` WCAG Contrast):**
  - Light Surface: `#F4F8F6` · Dark Surface: `#0E1512`
  - Primary Accent: `#00C853` · Secondary Accent: `#2962FF`
- **Typography Pairing:** Sora (Headlines/Bids) + JetBrains Mono (Amps/kVA/AWG Telemetry) (use `fontFeatureSettings = "tnum"` on all numeric metrics/calculators).
- **Signature Custom Compose `Canvas` / Interactive Control:** Interactive 100A/200A service-panel capacity meter with live 80% continuous-duty needle, CameraX main-breaker overlay HUD, and drag-to-toggle 240V appliance & EVEMS load-shed switches.
- **Native Android Superpower:** CameraX Live HUD Workbench for snapping open main-breaker ratings & panel directories + App Shortcuts ('NEC 220.82 Check', 'New EV Bid')
- **Permissions Policy:** `android.permission.CAMERA`

## 3. Core Pure-Kotlin Domain Engine
Deterministic NEC 220.82 Optional Dwelling Unit & NEC 220.87 historical-demand load calculator evaluating 100% first 10kVA + 40% remainder general loads plus 100% largest HVAC/heat, continuous 125% EVSE sizing (32A/40A/48A/80A), NEC 625.42 EVEMS load-management pass/fail, copper/aluminum conductor & EMT/NM-B voltage drop, and itemized labor/material bid pricing.

## 4. Two-Tier Commercial Value & Monetization (Google Play Billing Library v8)

### Generous Free Tier (100% Offline-Capable, Zero Forced Login, Zero Ads)
- 100% offline NEC 220.82 residential service-panel load calculator and EVSE wire/breaker sizer with zero login or ads
- Interactive 100A/150A/200A panel headroom needle gauge with one-tap EVEMS & appliance load toggles
- Single-home panel survey & EV charger install cost breakdown stored locally offline
- Instant plain-text & CSV permit summary + material list share

### High-Converting Paid Pro Tier (`com.android.billingclient:billing-ktx:8.0.0`)
- **Play Billing Product IDs & Pricing:**
  - Monthly Subscription (`evload_pro_monthly`): `$5.99/mo`
  - Annual Subscription (`evload_pro_yearly`): `$39.99/yr` *(highlighted best-value plan)*
  - Lifetime One-Time Unlock (`evload_pro_lifetime`): `$74.99`
- **Pro Features:**
- Firebase AI Logic (gemini-2.5-flash) CameraX panel directory & utility demand bill parser for instant NEC 220.82 fill-in
- Multi-device bid & survey cloud sync via Firebase Auth + Cloud Firestore
- Branded homeowner EV installation proposal & AHJ permit NEC 220.82 load-calc PDF packet
- Unlimited site surveys, customizable labor/wire markup templates, and Hardwired vs. NEMA 14-50 vs. EVEMS quote matrix
- **Firebase AI Logic (`com.google.firebase:firebase-ai` -> `gemini-2.5-flash`):**
  Multimodal breaker-panel & utility-bill photo parser via Firebase AI Logic (gemini-2.5-flash): point CameraX at an open panel directory/main breaker or import a 12-month utility kW peak bill to extract breaker amperages, existing 240V appliances, and generate a NEC 220.82 pass/EVEMS recommendation.
  *(Must support deterministic offline/CI preview fallback when `google-services.json` is absent in untrusted PR CI or device is offline, and live `Firebase.ai.generativeModel("gemini-2.5-flash")` when `google-services.json` is present!)*
- **Multi-Device Cloud Sync (Identity Platform Tenant + Named Firestore DB):**
  - Tenant-scoped `FirebaseAuth`: `FirebaseAuth.getInstance().apply { tenantId = BuildConfig.FIREBASE_TENANT_ID }` + Google Credential Manager sign-in (strictly optional in Settings/Sync — never block cold start!).
  - Named `FirebaseFirestore`: `FirebaseFirestore.getInstance(FirebaseApp.getInstance(), BuildConfig.FIRESTORE_DATABASE_ID)` syncing owner-scoped collections (`ev_site_surveys`, `panel_inventories`, `bid_templates`) under `/users/{uid}/records/<collection>/items/{docId}`, `/users/{uid}/backups/{docId}`, `/users/{uid}/preferences/{docId}`, and `/users/{uid}/ai_history/{docId}`.

## 5. Required Skills for This App's Dedicated Builder Chat
- `android-design-craft`
- `ui-ux-craft`
- `firebase-ai-logic-basics`
- `firebase-auth-basics`
- `firestore-rules-author`
- `app-security-audit`
- `android-qa-testing`
- `release-readiness-gate`

## 6. Mandatory Maestro KVM E2E Flows
- `.maestro/01-nec22082-panel-load-calc.yaml`
- `.maestro/02-evse-amp-wire-voltage-drop.yaml`
- `.maestro/03-ev-bid-summary-share.yaml`
