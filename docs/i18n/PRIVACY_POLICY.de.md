# Datenschutzrichtlinie — EVLoad

**Datum des Inkrafttretens:** 28. Dezember 2026  
**Entwickler:** Northfield Software LTD (`maanindersinghsidhu@gmail.com`)  
**Gehostete Richtlinien-URL:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#evload

## 1. Lokale elektrische Erfassungen zuerst
EVLoad arbeitet standardmäßig offline. Ihre Schaltschrankerfassungen, Leitungsmessungen und Angebotskalkulationen werden lokal auf Ihrem Gerät über Android Room und DataStore gespeichert. Es ist kein Konto erforderlich, um NEC 220.82 Lasten zu berechnen, Leiter zu bemessungen oder Text-/CSV-Zusammenfassungen zu exportieren.

## 2. Kameraberechtigung & KI-Schaltschrankanalyse (Optional)
EVLoad fordert `android.permission.CAMERA` ausschließlich an, damit Sie Fotos von Schutzschalterverzeichnissen oder Rechnungen im CameraX HUD erfassen können. Fotos werden nur verarbeitet, wenn Sie einen Scan auslösen. Wenn die Pro-KI-Analyse online gestartet wird, wird das ausgewählte Bild direkt an Firebase AI Logic (`gemini-2.5-flash`) gesendet, um Schutzschalterwerte und Lasten zu extrahieren; EVLoad verkauft oder teilt Bilder niemals mit Werbetreibenden Dritter.

## 3. Optionaler Google-Login & Cloud-Synchronisation
Wenn Sie sich optional über die Einstellungen mit Google anmelden, um Erfassungen geräteübergreifend zu synchronisieren, wird die Authentifizierung von Google Credential Manager und Firebase Authentication (`evload-3fokw`) übernommen, und synchronisierte Erfassungen werden in Ihren privaten, mandantenisolierten Cloud Firestore-Datensätzen (`evload`) gespeichert. Sie können sich jederzeit abmelden oder Erfassungen löschen.

## 4. Google Play Billing
In-App-Abonnements und lebenslange Käufe werden ausschließlich über Google Play Billing abgewickelt. EVLoad sammelt oder speichert niemals Zahlungskartennummern.

## 5. Kontakt
Für datenschutzbezogene Fragen oder Löschungsanträge kontaktieren Sie `maanindersinghsidhu@gmail.com`.
