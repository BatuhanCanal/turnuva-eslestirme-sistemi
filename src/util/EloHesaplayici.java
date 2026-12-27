package util;

import model.Katilimci;

// mac sonrasinda oyuncularin elo puanini hesaplayan yardimci sinif
// sadece static metotlari oldugu icin final yaptik disardan nesne de uretilmiyo
public final class EloHesaplayici {

    // k faktoru esik ve katsayilari sinif yuklenirken static blokta hazirlaniyo
    private static final double[] ESIKLER;
    private static final int[] K_DEGERLERI;

    static {
        ESIKLER = new double[]{1200.0, 2000.0};
        K_DEGERLERI = new int[]{40, 24, 16};
    }

    // yardimci sinif oldugu icin yapiciyi gizledik
    private EloHesaplayici() {
    }

    // elo ya gore k katsayisini seciyo dusuk elo lu oyuncular daha hizli puan kazanip kaybediyor
    public static int kFaktorunuGetir(double elo) {
        if (elo < ESIKLER[0]) {
            return K_DEGERLERI[0];
        } else if (elo < ESIKLER[1]) {
            return K_DEGERLERI[1];
        } else {
            return K_DEGERLERI[2];
        }
    }

    // iki elo arasindaki kazanma olasiligini standart elo formuluyle hesapliyor
    public static double beklenenSkor(double eloA, double eloB) {
        return 1.0 / (1.0 + Math.pow(10.0, (eloB - eloA) / 400.0));
    }

    // mac sonucuna gore yeni elo yu hesaplayip 0 ile 4000 arasinda sinirliyor
    public static double yeniElo(double mevcutElo, double rakipElo, boolean kazandi) {
        double beklenen = beklenenSkor(mevcutElo, rakipElo);
        double gercekSkor = kazandi ? 1.0 : 0.0;
        int k = kFaktorunuGetir(mevcutElo);
        double sonuc = mevcutElo + k * (gercekSkor - beklenen);
        if (sonuc < Katilimci.EN_DUSUK_ELO) {
            return Katilimci.EN_DUSUK_ELO;
        }
        if (sonuc > Katilimci.EN_YUKSEK_ELO) {
            return Katilimci.EN_YUKSEK_ELO;
        }
        return sonuc;
    }

    // iki tarafin elo sunu eski degerleri ustunden ayni anda guncelliyor
    // once birini degistirip digerini yeni degerle hesaplamasin diye eski1 eski2 yi ayri tuttuk
    public static void guncelle(Katilimci taraf1, Katilimci taraf2, boolean birinciKazandiMi) {
        double eski1 = taraf1.getElo();
        double eski2 = taraf2.getElo();
        double yeni1 = yeniElo(eski1, eski2, birinciKazandiMi);
        double yeni2 = yeniElo(eski2, eski1, !birinciKazandiMi);
        taraf1.setElo(yeni1);
        taraf2.setElo(yeni2);
    }

    // ekranda kusuratli gorunmesin diye explicit cast ile tam sayiya ceviriyor
    public static int yuvarla(double elo) {
        return (int) Math.round(elo);
    }
}
