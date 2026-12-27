package service;

import model.Katilimci;
import model.Turnuva;
import util.EloHesaplayici;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

// turnuvadaki katilimcilari siralayip konsola duzgun hizali tablo olarak basiyor
// kendi veri tutmuyor istatistikleri direkt katilimcilarin uzerinden okuyup yaziyo
public class PuanTablosu {

    private static final String YESIL = "\u001B[32m";   // ilk 3 sirayi yesil gostermek icin
    private static final String SIFIRLA = "\u001B[0m";

    // sadece puan tablosuna ozel esitlik bozma kurali oldugu icin ic sinif olarak yazdik
    // sira: puan -> averaj -> galibiyet -> isim
    public class EsitlikBozmaSiralayici implements Comparator<Katilimci> {

        // iki katilimciyi esitlik bozma sirasina gore karsilastiriyo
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

    // varsayilan esitlik bozma kuralina gore sirali listeyi veriyo
    public List<Katilimci> siraliListeGetir(Turnuva turnuva) {
        return siraliListeGetir(turnuva, new EsitlikBozmaSiralayici());
    }

    // menuden secilen herhangi bi Comparator a gore siralayip kopya liste donuyor
    public List<Katilimci> siraliListeGetir(Turnuva turnuva, Comparator<Katilimci> siralayici) {
        List<Katilimci> liste = new ArrayList<>(turnuva.getKatilimcilar());
        liste.sort(siralayici);
        return liste;
    }

    // varsayilan siralamayla puan tablosunu ekrana yazdiriyor
    public void yazdir(Turnuva turnuva) {
        yazdir(turnuva, new EsitlikBozmaSiralayici());
    }

    // secilen siralamayla sutunlari printf ile hizalayip ilk 3 sirayi yesil basiyor
    public void yazdir(Turnuva turnuva, Comparator<Katilimci> siralayici) {
        List<Katilimci> liste = siraliListeGetir(turnuva, siralayici);
        if (liste.isEmpty()) {
            System.out.println("Bu turnuvada henüz katılımcı yok.");
            return;
        }
        System.out.println("\n══ " + turnuva.getAd() + " — PUAN TABLOSU ══");
        System.out.printf("%-4s %-22s %4s %4s %4s %9s %6s %6s%n",
                "#", "Katılımcı", "O", "G", "M", "Averaj", "ELO", "Puan");
        System.out.println("-------------------------------------------------------------------");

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
