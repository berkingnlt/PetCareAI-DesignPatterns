# Proje Genişletmesi: Command ve Adapter Kalıpları

**Ders:** EBLG443 Tasarım Kalıpları · **Proje:** PetCare AI · **Genişletme tarihi:** Aralık 2026

## Seçilen kalıplar ve nedenleri

Verilen dört kalıptan **Command** (davranışsal) ve **Adapter** (yapısal) seçildi. **Factory** seçilmedi çünkü projede aşı takvimleri için zaten Factory Method (`VaccineScheduleCreator`) var. Aynı kalıbı tekrar eklemek projeye yeni bir tasarım kararı getirmezdi. **Singleton** da seçilmedi: Spring, `@Service` ve `@Component` sınıflarını zaten tek örnek (singleton scope) olarak yönetiyor. Elle yazılmış bir `getInstance()` hem bağımlılık enjeksiyonuyla çakışır hem de Mockito ile test etmeyi zorlaştırır.

## Eklenen özellikler

**1. Randevu işlem geçmişi ve geri alma (Command).** Veterinerin ve müşterinin randevu üzerindeki her işlemi (fiyat ver, onayla, reddet, tamamla) artık bir komut nesnesidir. `AppointmentCommandInvoker` bu komutları çalıştırır, randevu başına bir geçmiş yığınında tutar ve son işlemi geri alabilir. Örneğin veteriner yanlış fiyat girdiğinde "Teklifi Geri Al" ile randevu `pending` durumuna döner. Yanlışlıkla reddedilen bir randevu geri alınırsa önceki durumu geri gelir ve serbest bırakılan saat yeniden kilitlenir. Saat bu arada başkasına verildiyse geri alma reddedilir. Müşteri onayı, karşı tarafın kararı olduğu için geri alınamaz. Yeni uç noktalar: `POST /api/appointments/{id}/undo` ve `GET /api/appointments/{id}/history`.
*Roller:* Command → `AppointmentCommand`; ConcreteCommand → `Quote…`, `Confirm…`, `Reject…`, `CompleteAppointmentCommand`; Invoker → `AppointmentCommandInvoker`; Receiver → `AppointmentFacade`; Client → `AppointmentController`.

**2. Değiştirilebilir AI asistanı ve çevrimdışı ilk yardım rehberi (Adapter).** Önceden `ChatController` OpenAI'nin JSON biçimini doğrudan işliyordu; API anahtarı yokken ya da servise ulaşılamadığında sohbet tamamen çalışmıyordu. Artık controller yalnızca `VetAssistant` arayüzünü (`ask(context, message)`) biliyor. Bu arayüze uymayan iki sınıf adaptörlerle bağlandı. `OpenAiAssistantAdapter`, OpenAI'nin `messages` / `choices` biçimindeki ham API'sini çeviriyor. `FirstAidGuideAdapter` ise anahtar kelime kümesi alıp sayısal aciliyet düzeyli kayıtlar döndüren yerel `VetFirstAidGuide` rehberini serbest metin cevaba çeviriyor. OpenAI'ye ulaşılamazsa cevap rehberden gelir ve acil durumlar "ACİL" olarak vurgulanır.
*Roller:* Target → `VetAssistant`; Adaptee → `OpenAiChatClient`, `VetFirstAidGuide`; Adapter → `OpenAiAssistantAdapter`, `FirstAidGuideAdapter`; Client → `VetAssistantService` / `ChatController`.

## Karıştırılabilir kalıplardan ayrımı

**Command – Strategy:** İkisi de davranışı bir nesneye koyar. Ancak Strategy *aynı işi yapmanın* değiştirilebilir yollarını sunar (ör. projedeki klinik sıralama). Bir algoritma seçilir ve sonucu döner, geçmişi tutulmaz. Command ise *belirli bir isteği* alıcısı ve parametreleriyle (randevu no, fiyat) paketler, kaydedilir ve geri alınabilir.
**Command – State:** State, bir geçişin *izinli olup olmadığına* karar verir (`pending → confirmed` yasak). Command bu kuralı değiştirmez. İsteği nesneleştirir ve işlem öncesindeki durumu saklayarak geri almayı mümkün kılar. Komutlar geçişleri yine State üzerinden yapar.
**Command – Memento:** Geri alma için yalnızca durum ve fiyat komutun içinde saklanır. Ayrı bir Originator/Caretaker yapısı ve tam nesne anlık görüntüsü yoktur, bu yüzden yapı Memento değildir.
**Adapter – Facade:** Projedeki `AppointmentFacade`, *birçok* alt sistemi (repository, state, müsaitlik) tek ve yeni bir arayüzle *basitleştirir*. Adapter ise *tek* bir sınıfın uyumsuz arayüzünü, istemcinin *zaten beklediği* arayüze *çevirir*. Yeni bir arayüz tasarlamaz.
**Adapter – Decorator / Proxy:** Decorator ve Proxy, sarmaladıkları nesneyle *aynı* arayüzü korur ve davranış ekler ya da erişimi denetler. Adapter ise arayüzü *değiştirir*: `OpenAiChatClient` bir `Map` alıp `Map` döndürürken adaptör `String` alıp `String` döndürür.
*Not:* `VetAssistantService` içindeki "sırayla dene, olmazsa sonrakine geç" mantığı Chain of Responsibility'ye benzer. Ancak zincir halkaları birbirini tanımadığı için ayrı bir kalıp olarak sayılmamıştır.

## Bedeller

Komut geçmişi bellekte tutulduğu için sunucu yeniden başlatılınca geri alma bilgisi kaybolur. Kalıcı bir işlem günlüğü tablosu sonraki adım olabilir. Rehber içeriği genel ilk yardım bilgisidir ve veteriner muayenesinin yerini tutmaz.
