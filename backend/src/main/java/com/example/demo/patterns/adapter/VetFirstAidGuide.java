package com.example.demo.patterns.adapter;

import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

// GoF Adapter - Adaptee (2): internet gerektirmeyen, anahtar kelimeyle calisan ilk yardim rehberi.
// Arayuzu VetAssistant'a uymaz: serbest metin degil anahtar kelime kumesi alir,
// String degil sayisal aciliyet seviyeli kayit listesi dondurur.
// Icerik genel bilgilendirme amaclidir; veteriner muayenesinin yerini tutmaz.
@Component
public class VetFirstAidGuide {
    public static final int SEVERITY_INFO = 1;
    public static final int SEVERITY_SOON = 2;
    public static final int SEVERITY_EMERGENCY = 3;

    public record Entry(String topic, Set<String> keywords, int severity, String advice) { }

    private final List<Entry> entries = List.of(
        new Entry("Zehirlenme / yabancı madde yutma",
            Set.of("zehir", "zehirlen", "cikolata", "çikolata", "ilac", "ilaç", "yuttu", "yutmus", "yutmuş", "deterjan", "fare zehri", "uzum", "üzüm", "sogan", "soğan"),
            SEVERITY_EMERGENCY,
            "Veterinerin onayı olmadan kusturmaya çalışmayın. Yutulan maddenin ambalajını veya adını yanınıza alın ve hemen bir veteriner kliniğine başvurun."),
        new Entry("Kanama / yaralanma",
            Set.of("kanama", "kaniyor", "kanıyor", "kan", "yara", "kesik", "isirik", "ısırık", "kaza", "carpti", "çarptı"),
            SEVERITY_EMERGENCY,
            "Temiz bir bez veya gazlı bezle yaraya sabit baskı uygulayın, hayvanı sakin ve hareketsiz tutun ve gecikmeden veterinere götürün."),
        new Entry("Nefes darlığı",
            Set.of("nefes darl", "nefes alam", "zor nefes", "solunum", "bogul", "boğul", "morardi", "morardı"),
            SEVERITY_EMERGENCY,
            "Ağız ve burun çevresini kontrol edin, hayvanı serin ve sakin bir ortamda tutun ve hemen veterinere ulaşın."),
        new Entry("Sıcak çarpması",
            Set.of("sicak", "sıcak", "gunes", "güneş", "hararet", "asiri soluma", "aşırı soluma"),
            SEVERITY_EMERGENCY,
            "Hayvanı gölgeye/serin bir ortama alın, oda sıcaklığında su ve ıslak havluyla yavaşça serinletin (buzlu su kullanmayın) ve veterinere götürün."),
        new Entry("Kusma / ishal",
            Set.of("kus", "kustu", "kusuyor", "kusma", "ishal", "dışkı", "diski"),
            SEVERITY_SOON,
            "Taze suya erişimi olduğundan emin olun. Kusma/ishal 24 saatten uzun sürerse, kan görülürse veya hayvan halsizse veterinere başvurun."),
        new Entry("İştahsızlık / halsizlik",
            Set.of("istah", "iştah", "yemiyor", "halsiz", "uyuşuk", "uyusuk", "keyifsiz"),
            SEVERITY_SOON,
            "Su içip içmediğini ve diğer belirtileri takip edin. 24 saatten uzun sürerse veya başka belirti eklenirse veterinerinize danışın."),
        new Entry("Aşı takvimi",
            Set.of("asi", "aşı", "aşısı", "aşıları", "asisi", "asilari", "kuduz", "karma", "parazit"),
            SEVERITY_INFO,
            "Aşı takvimi hayvanın türüne ve yaşına göre değişir. Panelinizdeki aşı uyarılarını kontrol edin ve takvimi veterinerinizle netleştirin.")
    );

    /** Verilen kelimelerden en az biriyle eslesen kayitlari, en acil olandan baslayarak dondurur. */
    public List<Entry> search(Set<String> words) {
        String sentence = String.join(" ", words);
        List<Entry> hits = new ArrayList<>();
        for (Entry e : entries) {
            if (e.keywords().stream().anyMatch(k -> matches(k, words, sentence))) hits.add(e);
        }
        hits.sort((a, b) -> Integer.compare(b.severity(), a.severity()));
        return hits;
    }

    // Kisa anahtarlar (kan, kus, asi...) tam kelime olarak, uzunlar kelime basi olarak eslesir;
    // boylece "kan" kelimesi "kanepe" ile eslesmez ama "zehirlen" -> "zehirlendi" eslesir.
    private static boolean matches(String keyword, Set<String> words, String sentence) {
        if (keyword.contains(" ")) return sentence.contains(keyword);
        if (keyword.length() <= 3) return words.contains(keyword);
        return words.stream().anyMatch(w -> w.startsWith(keyword));
    }
}
