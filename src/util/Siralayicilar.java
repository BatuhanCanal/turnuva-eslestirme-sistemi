package util;

import java.text.Collator;
import java.util.Comparator;
import java.util.Locale;
import model.Katilimci;

public final class Siralayicilar {

    // Eloya göre yüksekten düşüğe sıralar. Eşitse galibiyeti çok olan önde olur.
    public static final Comparator<Katilimci> ELO_GORE =
        new Comparator<Katilimci>() {
            @Override
            public int compare(Katilimci a, Katilimci b) {
                int sonuc = Double.compare(b.getElo(), a.getElo());
                if (sonuc != 0) {
                    return sonuc;
                }
                return Integer.compare(b.getGalibiyet(), a.getGalibiyet());
            }
        };

    // Galibiyete göre sıralar. Eşitse mağlubiyeti az olan önde olur.
    public static final Comparator<Katilimci> GALIBIYETE_GORE = (a, b) -> {
        int sonuc = Integer.compare(b.getGalibiyet(), a.getGalibiyet());
        if (sonuc != 0) {
            return sonuc;
        }
        return Integer.compare(a.getMaglubiyet(), b.getMaglubiyet());
    };

    // İsme göre sıralar. A dan Z ye doğru sıralar ve türkçe alfabesini kullanır.
    public static final Comparator<Katilimci> ISME_GORE = Comparator.comparing(
        Katilimci::getAd,
        Collator.getInstance(Locale.forLanguageTag("tr-TR"))
    );

    // Nesne oluşturulmasın diye private yapıcı metot oluşturuluyor.
    private Siralayicilar() {}
}
