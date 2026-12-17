package com.example.demo.patterns.adapter;

// GoF Adapter - Target: uygulamanin beklentisi olan tek, sade asistan arayuzu.
// ChatController yalnizca bu arayuzu bilir; arkadaki saglayicinin API bicimini bilmez.
public interface VetAssistant {
    /** Saglayicinin kisa adi (frontend'de etiket olarak gosterilir). */
    String providerName();

    /** Saglayici su an kullanilabilir mi? (or. API anahtari tanimli mi) */
    boolean isAvailable();

    /**
     * @param context Sistem baglami (asistanin rolu, kullanicinin hayvanlari)
     * @param message Kullanicinin sorusu
     * @return Kullaniciya gosterilecek Turkce cevap
     */
    String ask(String context, String message);
}
