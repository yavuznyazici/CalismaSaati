# Çalışma Saati
Android 8+ / Kotlin / SQLite. İlk açılışta 49 ekipman ve 08.12.2026 kayıtları yüklenir. Veriler cihazda saklanır.

## GitHub üzerinden APK
1. ZIP dosyasını açın. İçindeki dosyaları (gizli `.github` klasörü dahil) yeni bir GitHub deposunun köküne yükleyin.
2. Actions > Android APK > Run workflow (veya push sonrası otomatik çalışır).
3. Başarılı çalışmanın Artifacts bölümünden Calisma-Saati-APK indirin, açın ve APK'yı Android telefona kurun.

## Yerel derleme
JDK 17, Android SDK 35 ve Gradle 8.9 ile `gradle :app:assembleDebug`. Android Studio ile proje kökünü açın. Gradle wrapper dahil değildir.

## Kararlar ve sınırlar
- Haftalık dönem cihazın yerel tarihine göre Pazartesi–Pazar. Başlangıç kayıtları ilk haftayı tamamlar.
- Kullanıcı rolleri belgede tanımlanmadığı için tek yerel kullanıcı; Veriler ekranı herkese açık. Cihazlar arası eşitleme yok.
- Sayaç değişikliği ayrı kayıt türüdür; aynı gün mevcut kayıt varsa düzenlenmeli veya silinmelidir.
- Bildirim izni gereklidir; Android tam alarm izni yoksa bildirim gecikebilir. Sistem ayarlarından izin verilebilir.
- Excel gerçek XLSX biçiminde, tarih sütunları metin başlıkları, sayaçlar sayısal; WhatsApp dahil sistem paylaşım menüsü.
- Kaynak kod bu ortamda Android SDK ile derlenmemiştir. GitHub Actions derlemesi ve cihaz testi gereklidir.

## Kabul testi
- 49 başlangıç kaydı, 13.12.2026 tarihinde %100; 14.12.2026 tarihinde %0.
- TFLU000045 için 7559 altı normal kayıt reddedilir; 08.12.2026'dan iki gün sonra 7600 reddedilir, 7599 kabul edilir.
- Aynı gün ikinci kayıt reddedilir. Arızalı kaydı önceki değeri taşır. Sayaç değişikliği düşük değere izin verir.
- Arama: ` 45 `, `tflu`, `000` sonuç üretir. 20 ve altı kalan doğrudan listelenir; 21 ve üstü tipe göre gruplanır.
- Excel A1 Ekipman No, B1 08.12.2026; 49 ekipman ve sonraki tarihlerin geçmişi, eksik hücreler boş.
