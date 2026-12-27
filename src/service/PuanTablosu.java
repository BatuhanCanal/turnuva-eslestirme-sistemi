package service;
import model.Katilimci;
import model.Turnuva;
import util.EloHesaplayici;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
public class PuanTablosu {
    private static final String YESIL = "\u001B[32m";
    private static final String SIFIRLA = "\u001B[0m";
    public class EsitlikBozmaSiralayici implements Comparator<Katilimci> {
        @Override
        public int compare(Katilimci a, Katilimci b) {
            int puanFarki = Integer.compare(b.puanHesapla(), a.puanHesapla());
            if (puanFarki != 0) {
                return puanFarki;
            }
            int averajFarki = Long.compare(b.averajGetir(), a.averajGetir());
            if (averajFarki != 0) {
                return averajFarki;
            }
            int galibiyetFarki = Integer.compare(b.getGalibiyet(), a.getGalibiyet());
            if (galibiyetFarki != 0) {
                return galibiyetFarki;
            }
            return a.getAd().compareToIgnoreCase(b.getAd());
        }
    }
    // Varsayılan eşitlik bozma sırasıyla listeyi döndürür
    public List<Katilimci> siraliListeGetir(Turnuva turnuva) {
        return siraliListeGetir(turnuva, new EsitlikBozmaSiralayici());
    }
    // Seçilen herhangi bir Comparator ile sıralı listeyi döndürür
    public List<Katilimci> siraliListeGetir(Turnuva turnuva, Comparator<Katilimci> siralayici) {
        List<Katilimci> liste = new ArrayList<>(turnuva.getKatilimcilar());
        liste.sort(siralayici);
        return liste;
    }
    public void yazdir(Turnuva turnuva) {
        yazdir(turnuva, new EsitlikBozmaSiralayici());
    }
    public void yazdir(Turnuva turnuva, Comparator<Katilimci> siralayici) {
        List<Katilimci> liste = siraliListeGetir(turnuva, siralayici);
        if (liste.isEmpty()) {
            System.out.println("Bu turnuvada henüz katılımcı yok.");
            return;
        }
        System.out.println("\n══ " + turnuva.getAd() + " — PUAN TABLOSU ══");
        System.out.printf("%-4s %-22s %4s %4s %4s %9s %6s %6s%n",
                "#", "Katılımcı", "O", "G", "M", "Averaj", "ELO", "Puan");;
        for (int i = 0; i < liste.size(); i++) {
            Katilimci k = liste.get(i);
            String satir = String.format("%-4d %-22s %4d %4d %4d %+9d %6d %6d",
                    (i + 1),
                    k.getAd(),
                    k.oynananMacSayisi(),
                    k.getGalibiyet(),
                    k.getMaglubiyet(),
                    k.averajGetir(),
                    EloHesaplayici.yuvarla(k.getElo()),
                    k.puanHesapla());
            if (i < 3) {
                System.out.println(YESIL + satir + SIFIRLA);
            } else {
                System.out.println(satir);
            }
        }
    }
}
