package model;
import java.time.LocalDate;
import java.util.List;
import java.util.ArrayList;
import java.util.Collections;
public class EleminasyonTurnuvasi extends Turnuva {

    private Katilimci[] tohumlar;
    private Mac[][] agac;         // Tunruva ağacı için maçları ve turu tutcak indeksşer
    private int toplamTurSayisi;

    public EleminasyonTurnuvasi(String ad, Oyun oyun, MacFormati format,
                                LocalDate baslangicTarihi, LocalDate kayitSonTarihi, int turArasiGun) {
        super(ad, oyun, format, baslangicTarihi, kayitSonTarihi, turArasiGun);
    }

    public EleminasyonTurnuvasi(int turnuvaNo, String ad, Oyun oyun, MacFormati format,
                                LocalDate baslangicTarihi, LocalDate kayitSonTarihi, int turArasiGun) {
        super(turnuvaNo, ad, oyun, format, baslangicTarihi, kayitSonTarihi, turArasiGun);
    }

    @Override
    public List<Mac> eslesmeOlustur() {
        List<Katilimci> hazirlar = new ArrayList<>(checkInYapanlar());
        List<Mac> ilkTur = new ArrayList<>();
        if (hazirlar.size() < 2) {
            return ilkTur;
        }
        // ELO'ya göre sırala
        Collections.sort(hazirlar);
        int boyut = 1;
        int turSayisi = 0;
        while (boyut < hazirlar.size()) {
            boyut *= 2;
            turSayisi++;
        }
        this.toplamTurSayisi = turSayisi;
        this.tohumlar = new Katilimci[boyut];
        for (int i = 0; i < hazirlar.size(); i++) {
            tohumlar[i] = hazirlar.get(i);
        }

        List<Integer> sira = new ArrayList<>();
        sira.add(0);
        while (sira.size() < boyut) {
            int m = sira.size() * 2;
            List<Integer> yeni = new ArrayList<>();
            for (int s : sira) {
                yeni.add(s);
                yeni.add(m - 1 - s);
            }
            sira = yeni;
        }
        // Turnuca ağacının gitilemis
        this.agac = new Mac[turSayisi][];
        for (int r = 0; r < turSayisi; r++) {
            agac[r] = new Mac[boyut >> (r + 1)];
        }
        // İlk turun maçlarını oluştur
        for (int i = 0; i < boyut / 2; i++) {
            Katilimci a = tohumlar[sira.get(2 * i)];
            Katilimci b = tohumlar[sira.get(2 * i + 1)];
            if (a == null) {
                a = b;
                b = null;
            }
            Mac mac = yeniMacOlustur(a, b, 1);
            if (b == null) {
                sonucuIsle(mac);
            }
            agac[0][i] = mac;
            ilkTur.add(mac);
        }
        return ilkTur;
    }

    @Override
    public Katilimci bayAta(List<Katilimci> katilimcilar) {
        if (katilimcilar == null || katilimcilar.size() < 2) {
            return null;
        }
        int boyut = 1;
        while (boyut < katilimcilar.size()) {
            boyut *= 2;
        }
        if (boyut == katilimcilar.size()) {
            return null; // Tam 2'nin kuvveti -> bay yok
        }
        List<Katilimci> kopya = new ArrayList<>(katilimcilar);
        Collections.sort(kopya);
        return kopya.get(0); // En yüksek ELO'lu katılımcı ilk bayı alır
    }

    @Override
    public List<Mac> sonrakiTuruOlustur() {
        List<Mac> yeniMaclar = new ArrayList<>();
        if (getTurlar().isEmpty()) {
            return yeniMaclar;
        }
        if (agac == null) {
            agaciYenidenKur();
        }
        int mevcutTur = getTurlar().lastKey();
        if (mevcutTur >= toplamTurSayisi) {
            return yeniMaclar; // Final zaten oluştu
        }
        List<Mac> oncekiTur = getTurlar().get(mevcutTur);
        for (Mac m : oncekiTur) {
            if (!m.seriBittiMi()) {
                return yeniMaclar; // Önceki tur henüz bitmedi
            }
        }
        int yeniTur = mevcutTur + 1;
        for (int i = 0; i < oncekiTur.size() / 2; i++) {
            Katilimci k1 = oncekiTur.get(2 * i).kazananGetir();
            Katilimci k2 = oncekiTur.get(2 * i + 1).kazananGetir();
            Mac mac = yeniMacOlustur(k1, k2, yeniTur);
            if (agac != null && yeniTur - 1 < agac.length && i < agac[yeniTur - 1].length) {
                agac[yeniTur - 1][i] = mac;
            }
            yeniMaclar.add(mac);
        }
        return yeniMaclar;
    }
    // Dosyadan yükleme sonrası turlar haritasından Mac agacı dizisini yeniden kurar
    public void agaciYenidenKur() {
        if (getTurlar().isEmpty() || !getTurlar().containsKey(1)) {
            return;
        }
        int ilkTurMacSayisi = getTurlar().get(1).size();
        int boyut = ilkTurMacSayisi * 2;
        int turSayisi = 0;
        int temp = boyut;
        while (temp > 1) {
            temp /= 2;
            turSayisi++;
        }
        this.toplamTurSayisi = turSayisi;
        this.agac = new Mac[turSayisi][];
        for (int r = 0; r < turSayisi; r++) {
            int adet = boyut >> (r + 1);
            agac[r] = new Mac[adet];
            List<Mac> turListesi = getTurlar().get(r + 1);
            if (turListesi != null) {
                for (int i = 0; i < turListesi.size() && i < adet; i++) {
                    agac[r][i] = turListesi.get(i);
                }
            }
        }
    }
    public String agacMetniOlustur() {
        if (agac == null) {
            agaciYenidenKur();
        }
        if (agac == null || agac.length == 0) {
            return "Henüz eşleştirme yapılmadı.";
        }
        StringBuilder sb = new StringBuilder();
        for (int r = 0; r < agac.length; r++) {
            sb.append("══ ").append(turAdiGetir(r)).append(" ══\n");
            for (int i = 0; i < agac[r].length; i++) {
                Mac m = agac[r][i];
                if (m == null) {
                    sb.append("  (Belirlenmedi)\n");
                } else if (m.getTaraf2() == null) {
                    sb.append("  ").append(m.getTaraf1().getAd()).append(" — BAY\n");
                } else if (m.getDurum() == MacDurumu.OYNANDI || m.getDurum() == MacDurumu.HUKMEN) {
                    sb.append("  ").append(m.getTaraf1().getAd()).append(" ")
                            .append(m.taraf1GalibiyetSayisi()).append(" - ")
                            .append(m.taraf2GalibiyetSayisi()).append(" ")
                            .append(m.getTaraf2().getAd()).append("\n");
                } else {
                    sb.append("  ").append(m.getTaraf1().getAd()).append(" vs ")
                            .append(m.getTaraf2().getAd()).append(" — oynanmadı\n");
                }
            }
        }
        return sb.toString();
    }
    public String turAdiGetir(int turIndeks) {
        int kalan = toplamTurSayisi - turIndeks;
        if (kalan == 1) {
            return "Final";
        } else if (kalan == 2) {
            return "Yarı Final";
        } else if (kalan == 3) {
            return "Çeyrek Final";
        }
        return "Tur " + (turIndeks + 1);
    }

    @Override
    public String formatAdi() {
        return "Eleme";
    }

    @Override
    protected String turKodu() {
        return "ELEME";
    }

    @Override
    public boolean bittiMi() {
        if (toplamTurSayisi == 0 && !getTurlar().isEmpty()) {
            agaciYenidenKur();
        }
        if (toplamTurSayisi == 0 || !getTurlar().containsKey(toplamTurSayisi)) {
            return false;
        }
        List<Mac> finalTuru = getTurlar().get(toplamTurSayisi);
        if (finalTuru == null || finalTuru.isEmpty()) {
            return false;
        }
        Mac finalMaci = finalTuru.get(0);
        return finalMaci.getDurum() == MacDurumu.OYNANDI || finalMaci.getDurum() == MacDurumu.HUKMEN;
    }

    @Override
    public Katilimci sampiyon() {
        if (!bittiMi()) {
            return null;
        }
        return getTurlar().get(toplamTurSayisi).get(0).kazananGetir();
    }

    public Katilimci[] getTohumlar() {
        return tohumlar;
    }

    public Mac[][] getAgac() {
        return agac;
    }

    public int getToplamTurSayisi() {
        return toplamTurSayisi;
    }
}