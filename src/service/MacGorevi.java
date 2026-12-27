package service;

import model.Mac;
import model.MacDurumu;
import model.OyunSonucu;
import model.Turnuva;
import util.EloHesaplayici;

import java.util.Random;

// tek bi maci ayri thread icinde simule eden Runnable gorevi
// her macin kendi tohumu oldugu icin ayni veriyle tekrar calistirinca ayni sonuc cikiyor
public class MacGorevi implements Runnable {

    private static final String[] VALORANT_HARITALARI = {"Ascent", "Bind", "Haven", "Split", "Lotus"};

    private final Turnuva turnuva;
    private final Mac mac;

    // hangi turnuvadaki hangi maci oynatacagini aliyor
    public MacGorevi(Turnuva turnuva, Mac mac) {
        this.turnuva = turnuva;
        this.mac = mac;
    }

    // seri bitene kadar her oyun arasinda kisa sure bekleyip elo ya gore skor uretiyor
    // en sonda sonucuIsle yi cagiriyor o metot synchronized oldugu icin thread ler cakismiyo
    @Override
    public void run() {
        // bay gecilen ya da zaten bitmis maclara dokunmuyo
        if (mac == null || mac.getTaraf2() == null || mac.seriBittiMi()
                || mac.getDurum() == MacDurumu.OYNANDI || mac.getDurum() == MacDurumu.HUKMEN) {
            return;
        }
        Random rastgele = new Random(mac.getMacNo());
        double olasilik1 = EloHesaplayici.beklenenSkor(mac.getTaraf1().getElo(), mac.getTaraf2().getElo());

        while (!mac.seriBittiMi()) {
            try {
                Thread.sleep(300);
            } catch (InterruptedException e) {
                // thread kesilirse bayragi geri acip temizce cikiyoz
                Thread.currentThread().interrupt();
                return;
            }
            boolean birinciKazandiMi = rastgele.nextDouble() < olasilik1;
            int oyunNo = mac.getOyunlar().size() + 1;
            OyunSonucu sonuc = rastgeleOyunSonucuUret(oyunNo, birinciKazandiMi, rastgele);
            mac.sonucGir(sonuc);
        }
        turnuva.sonucuIsle(mac);
    }

    // turnuvanin oyununa gore mantikli skor uretiyo (valorantta 13-x osu da milyonluk skor gibi)
    private OyunSonucu rastgeleOyunSonucuUret(int oyunNo, boolean birinciKazandi, Random rastgele) {
        long skor1;
        long skor2;
        String aciklama = "";

        switch (turnuva.getOyun()) {
            case VALORANT:
                // burda short degeri long a otomatik (implicit) donusuyor
                short kazananRound = 13;
                short kaybedenRound = (short) rastgele.nextInt(12);
                skor1 = birinciKazandi ? kazananRound : kaybedenRound;
                skor2 = birinciKazandi ? kaybedenRound : kazananRound;
                aciklama = VALORANT_HARITALARI[rastgele.nextInt(VALORANT_HARITALARI.length)];
                break;
            case LOL:
                skor1 = birinciKazandi ? 1L : 0L;
                skor2 = birinciKazandi ? 0L : 1L;
                aciklama = "Sihirdar Vadisi";
                break;
            case OSU:
                long yuksek = 750_000L + rastgele.nextInt(250_000);
                long dusuk = 450_000L + rastgele.nextInt(290_000);
                skor1 = birinciKazandi ? yuksek : dusuk;
                skor2 = birinciKazandi ? dusuk : yuksek;
                aciklama = "Beatmap #" + (rastgele.nextInt(20) + 1);
                break;
            case SATRANC:
            default:
                skor1 = birinciKazandi ? 1L : 0L;
                skor2 = birinciKazandi ? 0L : 1L;
                break;
        }
        return new OyunSonucu(oyunNo, skor1, skor2, aciklama);
    }
}
