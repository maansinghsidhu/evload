# Política de Privacidad — EVLoad

**Fecha de vigencia:** 28 de diciembre de 2026  
**Desarrollador:** Northfield Software LTD (`maanindersinghsidhu@gmail.com`)  
**URL de la política alojada:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#evload

## 1. Inspecciones Eléctricas Locales Primero
EVLoad opera sin conexión por defecto. Sus inspecciones de paneles eléctricos, mediciones de tramos de circuitos y estimaciones de cotizaciones se almacenan localmente en su dispositivo mediante Android Room y DataStore. No se requiere iniciar sesión en ninguna cuenta para calcular cargas NEC 220.82, dimensionar conductores o exportar resúmenes en texto/CSV.

## 2. Permiso de Cámara y Análisis de Panel por IA (Opcional)
EVLoad solicita `android.permission.CAMERA` únicamente para permitirle capturar fotos de directorios de paneles de disyuntores o facturas de demanda de servicios públicos dentro del HUD de CameraX. Las fotos se procesan solo cuando usted activa un análisis. Cuando se inicia el análisis Pro por IA en línea, la imagen seleccionada se envía directamente a Firebase AI Logic (`gemini-2.5-flash`) para extraer calibres de disyuntores y cargas; EVLoad no vende ni comparte imágenes con anunciantes externos.

## 3. Inicio de Sesión de Google y Sincronización en la Nube (Opcional)
Si decide iniciar sesión opcionalmente con Google en Configuración para sincronizar inspecciones entre dispositivos, la autenticación es manejada por Google Credential Manager y Firebase Authentication (`evload-3fokw`), y las inspecciones sincronizadas se almacenan en sus registros de Cloud Firestore privados y aislados por inquilino (`evload`). Puede cerrar sesión o eliminar inspecciones en cualquier momento.

## 4. Google Play Billing
Las suscripciones y compras de por vida dentro de la aplicación son procesadas exclusivamente por Google Play Billing. EVLoad nunca recopila ni almacena números de tarjetas de pago.

## 5. Contacto
Para consultas de privacidad o solicitudes de eliminación de datos, comuníquese a `maanindersinghsidhu@gmail.com`.
