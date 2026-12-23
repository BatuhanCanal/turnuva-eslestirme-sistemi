package util;

public final class Konsol {

    // Renkli metin yazımı için bir sınıf oluşturuluyor.
    // ANSI kodları ile renkler oluşturuluyor.
    public static final String SIFIRLA = "\u001B[0m";
    public static final String KIRMIZI = "\u001B[31m";
    public static final String YESIL = "\u001B[32m";
    public static final String SARI = "\u001B[33m";
    public static final String MAVI = "\u001B[34m";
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
}
