package com.example.demo.patterns.adapter;

import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

// GoF Adapter - Adapter (2): VetAssistant arayuzunu VetFirstAidGuide'in anahtar kelime API'sine cevirir.
// Istek: serbest metin -> kucuk harfli kelime kumesi
// Cevap: List<Entry> (sayisal aciliyet) -> "ACIL" vurgulu Turkce metin
@Component
@Order(2)
public class FirstAidGuideAdapter implements VetAssistant {
    static final String DISCLAIMER = "\n\n(Bu cevap çevrimdışı ilk yardım rehberinden gelmektedir ve veteriner muayenesinin yerini tutmaz.)";
    private final VetFirstAidGuide guide;

    public FirstAidGuideAdapter(VetFirstAidGuide guide) { this.guide = guide; }

    @Override public String providerName() { return "offline-guide"; }
    @Override public boolean isAvailable() { return true; }

    @Override
    public String ask(String context, String message) {
        List<VetFirstAidGuide.Entry> hits = guide.search(toKeywords(message));
        if (hits.isEmpty()) {
            return "Şu an yapay zekâ servisine bağlanamıyorum ve bu soru için çevrimdışı rehberde bilgi bulamadım. "
                    + "Belirtiler devam ediyorsa veterinerinize danışın ya da 'Randevu Al' sayfasından randevu oluşturun." + DISCLAIMER;
        }
        StringBuilder sb = new StringBuilder();
        for (VetFirstAidGuide.Entry e : hits.subList(0, Math.min(2, hits.size()))) {
            if (sb.length() > 0) sb.append("\n\n");
            sb.append(label(e.severity())).append(" ").append(e.topic()).append(":\n").append(e.advice());
        }
        return sb.append(DISCLAIMER).toString();
    }

    static Set<String> toKeywords(String message) {
        if (message == null) return Set.of();
        return Arrays.stream(message.toLowerCase(Locale.forLanguageTag("tr-TR")).split("[^\\p{L}\\p{N}]+"))
                .filter(w -> w.length() > 1)
                .collect(Collectors.toCollection(LinkedHashSet::new));
    }

    private static String label(int severity) {
        return switch (severity) {
            case VetFirstAidGuide.SEVERITY_EMERGENCY -> "⚠️ ACİL DURUM -";
            case VetFirstAidGuide.SEVERITY_SOON -> "🩺 Takip edin -";
            default -> "ℹ️ Bilgi -";
        };
    }
}
