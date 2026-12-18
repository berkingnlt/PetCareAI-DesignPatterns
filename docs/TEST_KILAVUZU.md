# Test Kılavuzu (İlk Geliştirme)

## Otomatik testler

`backend` dizininden, Java 21 ve Maven Wrapper ile:

```powershell
.\mvnw.cmd test
```

| Test sınıfı | Doğrulanan davranış |
|---|---|
| `AppointmentStateTest` | `pending → quoted → confirmed → completed`; geçersiz `pending → confirmed` engellenir; red terminaldir; negatif fiyat engellenir |
| `VaccineScheduleFactoryTest` | Farklı creator'ların farklı ürün üretmesi, türlere özel aşı anahtarları, geçersiz tür/yaş hatası |
| `ClinicSortingStrategyTest` | Aynı klinik listesi üzerinde strateji değişince sıralama değişmesi; kaynak listeye dokunulmaması |
| `AppointmentFacadeTest` | Boş saat rezervasyonu, dolu saatin reddi, randevu reddedilince saatin yeniden açılması |
| `AppointmentCommandTest` | Fiyat teklifinin geri alınması; müşteri onayının geri alınamaması; red geri alınınca saatin yeniden kilitlenmesi; saat başkasına verildiyse geri almanın reddi; arada değişen randevuda geri almanın reddi; geçersiz geçişin geçmişe yazılmaması |
| `VetAssistantAdapterTest` | OpenAI adaptörünün istek/cevap dönüşümü; rehber adaptörünün acil durumu "ACİL" ile işaretlemesi; kısa anahtarların başka kelimelerle eşleşmemesi; OpenAI hata verince ve anahtar yokken çevrimdışı rehbere geçiş |

`DemoApplicationTests` DB olmadan çalışmadığı için geçici `@Disabled` durumundadır. Bu testler bir entegrasyon testi yerine geçmez. Maven test çıktısını GitHub yüklemeden önce yerel bilgisayarda doğrula.

## Elle test edilecek senaryolar

1. **Randevu oluştur:** Uygun bir slot seç, randevu gönder. Beklenen: kayıt `pending`, ilgili slot `isBooked=true`.
2. **Fiyat ver:** Veteriner olarak geçerli pozitif fiyat gir. Beklenen: `quoted` ve fiyat kaydı.
3. **Fiyatı onayla:** Hayvan sahibi kabul etsin. Beklenen: `confirmed`.
4. **Red:** Yeni bir `pending` veya `quoted` randevuyu reddet. Beklenen: `rejected`, slot yeniden boş.
5. **Geçersiz geçiş:** `pending` kaydı doğrudan `/confirm` ile onaylamayı dene. Beklenen: HTTP **409 Conflict**.
6. **Çift rezervasyon:** Aynı slot iki kez alınmasın. Beklenen: ikinci giriş HTTP **409 Conflict**.
7. **Aşı oluşturucu:** Tarayıcıdan `http://localhost:8080/api/vaccines/schedule?type=cat&ageWeeks=12` çağır. Beklenen: JSON aşı kuralları; köpekte başka kurallar.
8. **Klinik Strategy:** `vets.html` sıralama alanında ad / puan / yorum sayısı seçeneklerini dene. Beklenen: sıralama sunucudan belirlenir, filtreler çalışır.
9. **Command – teklifi geri al:** Veteriner panelinde fiyat ver, ardından "↶ Teklifi Geri Al". Beklenen: randevu tekrar "Fiyat Bekliyor"; `GET /api/appointments/{id}/history` iki kayıt gösterir.
10. **Command – reddi geri al:** Bir randevuyu reddet, alttaki çubuktan 8 sn içinde "↶ Geri Al". Beklenen: önceki durum geri gelir, slot tekrar dolu.
11. **Command – geri alınamayan işlem:** Müşteri onayından sonra `POST /api/appointments/{id}/undo`. Beklenen: HTTP **409 Conflict**.
12. **Adapter – çevrimdışı rehber:** `OPENAI_API_KEY` boşken (veya internet kapalıyken) sohbete "köpeğim çikolata yedi" yaz. Beklenen: "PetCare AI (çevrimdışı rehber)" etiketli, kırmızı vurgulu ACİL cevap.
13. **Adapter – OpenAI:** Geçerli anahtarla aynı soru. Beklenen: etiketsiz normal AI cevabı.
14. **Geriye uyumluluk:** Giriş, hayvan ekleme, aşı görüntüleme, veteriner takvimi ve klinik panelinin eski akışlarını doğrula.

**Önemli:** Bu testlerin tamamının gerçek MariaDB ve tarayıcı ortamında geçtiği bu arşivde iddia edilmemektedir. Sonuçları çalıştırdıktan sonra kaydet.
