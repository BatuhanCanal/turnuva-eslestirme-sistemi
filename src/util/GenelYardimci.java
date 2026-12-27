package util;

import java.util.List;

public final class GenelYardimci {

    // Nesne oluşturulmasın diye private yapıcı metot tanımlanıyor.
    private GenelYardimci() {}

    // Listeyi numaralı olarak yazdırır.
    public static <T> void listeYazdir(List<T> liste) {
        if (liste.isEmpty()) {
            Konsol.uyari("Liste boş");
            return;
        }
        for (int i = 0; i < liste.size(); i++) {
            Konsol.yaz(i + 1 + ". " + liste.get(i));
        }
    }

    // Doğal sıralamada yani compareTo da en önde gelen elemanı döndürür.
    public static <T extends Comparable<? super T>> T enOndeki(List<T> liste) {
        if (liste.isEmpty()) {
            return null;
        }
        T onde = liste.get(0);
        for (T eleman : liste) {
            if (eleman.compareTo(onde) < 0) {
                onde = eleman;
            }
        }
        return onde;
    }

    // Sayı listesinin ortalaması.
    public static double ortalama(List<? extends Number> sayilar) {
        if (sayilar.isEmpty()) {
            return 0;
        }
        double toplam = 0;
        for (Number sayi : sayilar) {
            toplam += sayi.doubleValue();
        }
        return toplam / sayilar.size();
    }

    // Listenin eleman sayısı.
    public static int elemanSayisi(List<?> liste) {
        return liste == null ? 0 : liste.size();
    }
}
