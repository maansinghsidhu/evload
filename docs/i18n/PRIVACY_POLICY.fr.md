# Politique de confidentialité — EVLoad

**Date d'entrée en vigueur :** 28 décembre 2026  
**Développeur :** Northfield Software LTD (`maanindersinghsidhu@gmail.com`)  
**URL de la politique hébergée :** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#evload

## 1. Relevés électriques locaux en premier
EVLoad fonctionne hors ligne par défaut. Vos relevés de panneaux électriques, mesures de circuits et estimations de devis sont stockés localement sur votre appareil via Android Room et DataStore. Aucun compte n'est requis pour calculer les charges NEC 220.82, dimensionner les conducteurs ou exporter des résumés texte/CSV.

## 2. Permission Caméra & Analyse IA de Tableau (Facultatif)
EVLoad demande la permission `android.permission.CAMERA` uniquement pour vous permettre de capturer des photos de répertoires de tableaux électriques ou de factures de services publics dans le viseur CameraX. Les photos ne sont traitées que lorsque vous déclenchez une analyse. Lorsque l'analyse Pro par IA est lancée en ligne, l'image sélectionnée est envoyée directement à Firebase AI Logic (`gemini-2.5-flash`) pour extraire les calibres et charges des disjoncteurs ; EVLoad ne vend ni ne partage d'images avec des annonceurs tiers.

## 3. Connexion Google optionnelle & Synchronisation Cloud
Si vous choisissez de vous connecter avec Google dans les paramètres pour synchroniser vos relevés entre appareils, l'authentification est gérée par Google Credential Manager et Firebase Authentication (`evload-3fokw`), et les relevés synchronisés sont stockés dans vos enregistrements Cloud Firestore sécurisés et cloisonnés (`evload`). Vous pouvez vous déconnecter ou supprimer vos relevés à tout moment.

## 4. Google Play Billing
Les abonnements et achats à vie in-app sont traités exclusivement par Google Play Billing. EVLoad ne collecte ni ne stocke jamais de numéros de cartes de paiement.

## 5. Contact
Pour toute question relative à la confidentialité ou demande de suppression de données, contactez `maanindersinghsidhu@gmail.com`.
