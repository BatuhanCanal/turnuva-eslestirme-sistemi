package service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.function.Predicate;
import model.Katilimci;

public class Depo<T extends Katilimci> {

    private final List<T> elemanlar = new ArrayList<>();

    // Tek eleman ekler.
    public boolean ekle(T eleman) {
        if (eleman == null || elemanlar.contains(eleman)) {
            return false;
        }
        return elemanlar.add(eleman);
    }

    // Listedeki tüm elemanları ekler.
    public int ekle(List<? extends T> liste) {
        int eklenen = 0;
        for (T eleman : liste) {
            if (ekle(eleman)) {
                eklenen++;
            }
        }
        return eklenen;
    }

    // Elemanı siler ve silindiyse true döndürür.
    public boolean sil(T eleman) {
        return elemanlar.remove(eleman);
    }

    // Koşulu sağlayan ilk elemanı bulur. Koşul lambda ile verilir.
    public T bul(Predicate<T> kosul) {
        for (T eleman : elemanlar) {
            if (kosul.test(eleman)) {
                return eleman;
            }
        }
        return null;
    }

    // Koşulu sağlayan tüm elemanları bulur ve yeni liste oluşturur.
    public List<T> filtrele(Predicate<T> kosul) {
        List<T> sonuc = new ArrayList<>();
        for (T eleman : elemanlar) {
            if (kosul.test(eleman)) {
                sonuc.add(eleman);
            }
        }
        return sonuc;
    }

    // Elemanların verilen ölçüte göre sıralanmış kopyası. Deponun kendi sırası değişmez.
    public List<T> sirala(Comparator<? super T> karsilastirici) {
        List<T> kopya = new ArrayList<>(elemanlar);
        kopya.sort(karsilastirici);
        return kopya;
    }

    // Eleman depoda var mı?
    public boolean iceriyorMu(T eleman) {
        return elemanlar.contains(eleman);
    }

    // Eleman sayısı.
    public int boyut() {
        return elemanlar.size();
    }

    // Depo boş mu?
    public boolean bosMu() {
        return elemanlar.isEmpty();
    }

    // Tüm elemanları siler. Verileri yeniden yüklerken kullanılır.
    public void temizle() {
        elemanlar.clear();
    }

    // Tüm elemanları listeler.
    public List<T> hepsi() {
        return Collections.unmodifiableList(elemanlar);
    }
}
