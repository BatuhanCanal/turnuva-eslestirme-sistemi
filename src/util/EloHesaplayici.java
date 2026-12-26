package util;
import  model.Katilimci;
//Elo puanlarını hesaplamka için yardımcı bir sınfı oluşturuyoruz
public final class EloHesaplayici {
    // k faktörü eşik ve katsayıları
    private static final double[] ESIKLER;
    private static final int[] k_DEGERLERI;
    static {
        ESIKLER = new double[]{1200.0,2000.0};
        k_DEGERLERI= new int[]{40,24,16};
    }
    // dışarıdan nesne üretilemez
    private EloHesaplayici(){}
    public static int kFaktorunuGetir(double elo){
        if(elo < ESIKLER[0])
            return k_DEGERLERI[0];
        else if(elo < ESIKLER[1])
            return k_DEGERLERI[1];
        else
            return k_DEGERLERI[2];
    }
    public static double beklenenSkor(double eloA, double eloB){
        return 1.0 / (1.0 + Math.pow(10.0, (eloB-eloA)/400.0));
    }
    public static double yeniElo(double mevcutElo, double rakipElo, boolean kazandi){
        double beklenen = beklenenSkor(mevcutElo,rakipElo);
        double gercekSkor = kazandi ? 1.0 : 0.0;
        int k = kFaktorunuGetir(mevcutElo);
        double sonuc = mevcutElo + k*(gercekSkor - beklenen);
        if (sonuc < Katilimci.EN_DUSUK_ELO)
            return Katilimci.EN_DUSUK_ELO;
        if (sonuc>Katilimci.EN_YUKSEK_ELO)
            return Katilimci.EN_YUKSEK_ELO;
        return sonuc;
    }
    public static void guncelle(Katilimci taraf1, Katilimci taraf2, boolean birinciKazandiMi){
        double eski1 = taraf1.getElo();
        double eski2 = taraf2.getElo();
        double yeni1= yeniElo(eski1,eski2,birinciKazandiMi);
        double yeni2 = yeniElo(eski2,eski1,!birinciKazandiMi);
        taraf1.setElo(yeni1);
        taraf2.setElo(yeni2);
    }
    // ekranda tam sayı görmek için yuvaralam yapıyoruz
    public static int yuvarla(double elo){
        return (int) Math.round(elo);
    }
}
