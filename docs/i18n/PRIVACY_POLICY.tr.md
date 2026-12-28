# Gizlilik Politikası — EVLoad

**Yürürlük Tarihi:** 28 Aralık 2026  
**Geliştirici:** Northfield Software LTD (`maanindersinghsidhu@gmail.com`)  
**Barındırılan Politika URL\'si:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#evload

## 1. Yerel Öncelikli Elektrik Anketleri
EVLoad varsayılan olarak çevrimdışı çalışır. Elektrik panosu anketleriniz, devre uzunluğu ölçümleriniz ve teklif tahminleriniz Android Room ve DataStore kullanılarak cihazınızda yerel olarak saklanır. NEC 220.82 yüklerini hesaplamak, iletkenleri boyutlandırmak veya metin/CSV özetlerini dışa aktarmak için hiçbir hesap oturumu açma gereksinimi yoktur.

## 2. Kamera İzni &amp; Yapay Zeka Pano Analizi (İsteğe Bağli)
EVLoad, yalnızca CameraX HUD içinde sigorta kutusu panosu dizinlerinin veya şebeke pik talep faturalarının fotoğraflarını çekebilmeniz için `android.permission.CAMERA` iznini ister. Fotoğraflar yalnızca bir tarama başlattığınızda işlenir. Pro AI analizi çevrimdışı olarak tetiklendiğinde, seçilen görsel sigorta değerlerini ve yükleri çıkarmak için doğrudan Google Firebase AI Logic'e (`gemini-2.5-flash`) gönderilir; EVLoad görselleri üçüncü taraf reklamverenlerle satmaz veya paylaşmaz.

## 3. İsteğe Bağlı Google ile Oturum Açma &amp; Bulut Eşitleme
Anketleri cihazlar arasında eşitlemek için Ayarlar'da isteğe bağlı olarak Google ile oturum açarsanız, kimlik doğrulama Google Credential Manager ve Firebase Authentication (`evload-3fokw`) tarafından gerçekleştirilir ve eşitlenen anketler özel, kiracı izolasyonlu Cloud Firestore kayıtlarınızda (`evload`) saklanır. İstediğiniz zaman oturumu kapatabilir veya anketleri silebilirsiniz.

## 4. Google Play Faturalandırma
Uygulama içi abonelikler ve ömür boyu satın alımlar yalnızca Google Play Billing tarafından işlenir. EVLoad asla ödeme kartı numaralarını toplamaz veya saklamaz.

## 5. İletişim
Gizlilik soruları veya veri silme talepleri için `maanindersinghsidhu@gmail.com` adresine başvurun.