package util;

public final class Konsol {

    // Renkli metin yazımı için bir sınıf oluşturuluyor.
    // ANSI kodları ile renkler oluşturuluyor. Açık tonlar koyu arka planda daha iyi okunuyor.
    public static final String SIFIRLA = "\u001B[0m";
    public static final String KIRMIZI = "\u001B[91m";
    public static final String YESIL = "\u001B[92m";
    public static final String SARI = "\u001B[93m";
    public static final String MAVI = "\u001B[94m";
    public static final String MOR = "\u001B[95m";
    public static final String CAMGOBEGI = "\u001B[96m";
    public static final String GRI = "\u001B[90m";
    public static final String KALIN = "\u001B[1m";

    // Nesne oluşturulmasın diye private yapıldı.
    private Konsol() {}

    // Metini renksiz yazar.
    public static void yaz(String metin) {
        System.out.println(metin);
    }

    // Metni verilen renkte yazar sonra rengi sıfırlar.
    public static void yaz(String metin, String renk) {
        System.out.println(renk + metin + SIFIRLA);
    }

    // Başarılı bir işlemi yeşil ve "✔" ile bildirir.
    public static void basarili(String mesaj) {
        yaz("✔ " + mesaj, YESIL);
    }

    // Hata mesajını kırmızı ve "✘" ile yazar.
    public static void hata(String mesaj) {
        yaz("✘ " + mesaj, KIRMIZI);
    }

    // Uyarıyı sarı ve "!" ile yazar.
    public static void uyari(String mesaj) {
        yaz("! " + mesaj, SARI);
    }

    // Ekran başlığını kalın ve mavi, iki yanında çizgiyle yazar.
    public static void baslik(String metin) {
        System.out.println();
        yaz("══ " + metin + " ══", KALIN + MAVI);
    }

    // Ekranı temizler ve imleci en üste alır.
    public static void ekraniTemizle() {
        System.out.print("\u001B[H\u001B[2J");
        System.out.flush();
    }

    // Maç ve check-in durumlarını renkli hale getirir.
    public static String durumRenklendir(String metin) {
        return metin
            .replace("[OYNANDI]", YESIL + "[OYNANDI]" + SIFIRLA)
            .replace("[PLANLANDI]", SARI + "[PLANLANDI]" + SIFIRLA)
            .replace("[HUKMEN]", MOR + "[HUKMEN]" + SIFIRLA)
            .replace("[GÜNÜ GEÇTİ!]", KIRMIZI + "[GÜNÜ GEÇTİ!]" + SIFIRLA)
            .replace("[HAZIR]", YESIL + "[HAZIR]" + SIFIRLA)
            .replace("[BEKLİYOR]", SARI + "[BEKLİYOR]" + SIFIRLA)
            .replace("— BAY", GRI + "— BAY" + SIFIRLA)
            .replace("— oynanmadı", GRI + "— oynanmadı" + SIFIRLA);
    }
}
