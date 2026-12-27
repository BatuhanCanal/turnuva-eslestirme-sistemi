package model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

// tek elemeli turnuva kaybeden direkt eleniyo kazanan bi ust tura cikiyo
// burda hem tek boyutlu tohum dizisi hem de cok boyutlu agac dizisi kullaniyoz
public class EleminasyonTurnuvasi extends Turnuva {

    private Katilimci[] tohumlar; // elo sirasina gore dizilen katilimcilar
    private Mac[][] agac;         // tur ve mac sirasina gore eleme agaci
    private int toplamTurSayisi;

    // yeni eleme turnuvasi acarken ust sinifin yapicisini cagiriyo
    public EleminasyonTurnuvasi(String ad, Oyun oyun, MacFormati format,
                                LocalDate baslangicTarihi, LocalDate kayitSonTarihi, int turArasiGun) {
        super(ad, oyun, format, baslangicTarihi, kayitSonTarihi, turArasiGun);
    }

    // dosyadan yuklerken eski turnuvaNo ile olusturuyor
    public EleminasyonTurnuvasi(int turnuvaNo, String ad, Oyun oyun, MacFormati format,
                                LocalDate baslangicTarihi, LocalDate kayitSonTarihi, int turArasiGun) {
        super(turnuvaNo, ad, oyun, format, baslangicTarihi, kayitSonTarihi, turArasiGun);
    }

    // katilimcilari elo ya gore siralayip standart agac sirasiyla ilk turu kuruyor
    // 1. ve 2. tohum yari finalde karsilasmasin diye 8 kiside 1-8, 4-5, 2-7, 3-6 sirasini uretiyoz
    @Override
    public List<Mac> eslesmeOlustur() {
        List<Katilimci> hazirlar = new ArrayList<>(checkInYapanlar());
        List<Mac> ilkTur = new ArrayList<>();
        if (hazirlar.size() < 2) {
            return ilkTur;
        }

        Collections.sort(hazirlar); // Katilimci daki compareTo elo ya gore yuksekten dusuge siraliyor

        // katilimci sayisina yeten en kucuk 2 nin kuvvetini buluyoz (4, 8, 16...)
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

        // standart agac sirasini uretiyor boylece en guclu iki kisi ancak finalde karsilasiyor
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

        // her turda mac sayisi yariya indiginden cok boyutlu diziyi ona gore aciyoz
        this.agac = new Mac[turSayisi][];
        for (int r = 0; r < turSayisi; r++) {
            agac[r] = new Mac[boyut >> (r + 1)];
        }

        for (int i = 0; i < boyut / 2; i++) {
            Katilimci a = tohumlar[sira.get(2 * i)];
            Katilimci b = tohumlar[sira.get(2 * i + 1)];
            if (a == null) {
                a = b;
                b = null;
            }
            Mac mac = yeniMacOlustur(a, b, 1);
            if (b == null) {
                sonucuIsle(mac); // bay maci direkt bitmis sayiliyor
            }
            agac[0][i] = mac;
            ilkTur.add(mac);
        }
        return ilkTur;
    }

    // katilimci sayisi 2 nin kuvveti degilse en yuksek elo lu kisi ilk bay i aliyor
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
            return null; // tam 2 nin kuvvetiyse kimse bay gecmiyo
        }
        List<Katilimci> kopya = new ArrayList<>(katilimcilar);
        Collections.sort(kopya);
        return kopya.get(0);
    }

    // onceki turdaki tum maclar bittiyse kazananlari ikiser ikiser eslestirip yeni tur aciyo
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
            return yeniMaclar; // final zaten acilmissa baska tur yok
        }
        List<Mac> oncekiTur = getTurlar().get(mevcutTur);
        for (Mac m : oncekiTur) {
            if (!m.seriBittiMi()) {
                return yeniMaclar; // onceki turda bitmeyen mac varsa bekle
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

    // dosyadan yukleme sonrasi turlar haritasina bakip cok boyutlu agac dizisini bastan kuruyo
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

    // agac dizisini ic ice donguyle dolasip ekrana basilacak tur tur metni hazirliyor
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

    // sondan basa gore turun adini veriyor (final yari final ceyrek final gibi)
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

    // ekranda gorunecek format adi
    @Override
    public String formatAdi() {
        return "Eleme";
    }

    // veriler.txt ye yazilacak tur kodu
    @Override
    protected String turKodu() {
        return "ELEME";
    }

    // son turdaki final maci oynandiysa turnuva bitmis sayiliyor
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

    // final macinin kazananini sampiyon olarak donuyor
    @Override
    public Katilimci sampiyon() {
        if (!bittiMi()) {
            return null;
        }
        return getTurlar().get(toplamTurSayisi).get(0).kazananGetir();
    }

    // tohum dizisini veriyor
    public Katilimci[] getTohumlar() {
        return tohumlar;
    }

    // cok boyutlu agac dizisini veriyor
    public Mac[][] getAgac() {
        return agac;
    }

    // toplam tur sayisini veriyor
    public int getToplamTurSayisi() {
        return toplamTurSayisi;
    }
}
