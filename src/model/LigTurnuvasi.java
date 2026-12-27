package model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

// tek devreli lig turnuvasi herkesin herkesle bi kere oynadigi cember yontemini kullaniyo
public class LigTurnuvasi extends Turnuva {

    // yeni lig turnuvasi acarken ust sinifin yapicisini cagiriyor
    public LigTurnuvasi(String ad, Oyun oyun, MacFormati format, LocalDate baslangicTarihi,
                        LocalDate kayitSonTarihi, int turArasiGun) {
        super(ad, oyun, format, baslangicTarihi, kayitSonTarihi, turArasiGun);
    }

    // dosyadan yuklerken eski turnuvaNo ile olusturuyor
    public LigTurnuvasi(int turnuvaNo, String ad, Oyun oyun, MacFormati format,
                        LocalDate baslangicTarihi, LocalDate kayitSonTarihi, int turArasiGun) {
        super(turnuvaNo, ad, oyun, format, baslangicTarihi, kayitSonTarihi, turArasiGun);
    }

    // cember yontemiyle tum turlarin fiksturunu tek seferde cikariyor
    // katilimci sayisi tekse listeye null ekliyoz ki cift olsun null ile eslesen bay geciyor
    @Override
    public List<Mac> eslesmeOlustur() {
        List<Katilimci> liste = new ArrayList<>(checkInYapanlar());
        List<Mac> tumMaclar = new ArrayList<>();
        if (liste.size() < 2) {
            return tumMaclar;
        }
        if (liste.size() % 2 != 0) {
            liste.add(null); // tek sayidaysa bay icin bos slot ekliyoz
        }
        int n = liste.size();
        int toplamTur = n - 1;
        for (int tur = 1; tur <= toplamTur; tur++) {
            for (int i = 0; i < n / 2; i++) {
                Katilimci a = liste.get(i);
                Katilimci b = liste.get(n - 1 - i);
                // bay macinda taraf1 bos kalmasin diye null gelirse yer degistiriyoz
                if (a == null) {
                    a = b;
                    b = null;
                }
                Mac mac = yeniMacOlustur(a, b, tur);
                if (b == null) {
                    sonucuIsle(mac);
                }
                tumMaclar.add(mac);
            }
            // ilk eleman sabit kaliyor digerleri % operatoruyle bi adim donuyor
            List<Katilimci> sonraki = new ArrayList<>(liste);
            for (int i = 1; i < n; i++) {
                int yeniIndeks = (i % (n - 1)) + 1;
                sonraki.set(yeniIndeks, liste.get(i));
            }
            liste = sonraki;
        }
        return tumMaclar;
    }

    // katilimci sayisi tekse bay gececek kisiyi donduruyor
    @Override
    public Katilimci bayAta(List<Katilimci> katilimcilar) {
        if (katilimcilar == null || katilimcilar.isEmpty() || katilimcilar.size() % 2 == 0) {
            return null;
        }
        return katilimcilar.get(katilimcilar.size() - 1);
    }

    // ligde tum fikstur basta uretildigi icin burasi bos liste donuyo
    @Override
    public List<Mac> sonrakiTuruOlustur() {
        return new ArrayList<>();
    }

    // ekranda gorunecek format adi
    @Override
    public String formatAdi() {
        return "Lig";
    }

    // veriler.txt ye yazilacak tur kodu
    @Override
    public String turKodu() {
        return "LIG";
    }

    // fiksturdeki tum maclar oynandi ya da hukmen olduysa lig bitmis sayiliyo
    @Override
    public boolean bittiMi() {
        if (getTurlar().isEmpty()) {
            return false;
        }
        for (List<Mac> turMaclari : getTurlar().values()) {
            for (Mac m : turMaclari) {
                if (m.getDurum() != MacDurumu.OYNANDI && m.getDurum() != MacDurumu.HUKMEN) {
                    return false;
                }
            }
        }
        return true;
    }

    // lig bittiyse esitlik bozma kuralina gore birinciyi donuyo
    @Override
    public Katilimci sampiyon() {
        if (!bittiMi()) {
            return null;
        }
        List<Katilimci> adaylar = checkInYapanlar();
        if (adaylar.isEmpty()) {
            return null;
        }
        Katilimci lider = adaylar.get(0);
        for (int i = 1; i < adaylar.size(); i++) {
            Katilimci k = adaylar.get(i);
            if (dahaIyiMi(k, lider)) {
                lider = k;
            }
        }
        return lider;
    }

    // puan averaj galibiyet ve isim sirasina gore kimin ustte olduguna bakiyor
    private boolean dahaIyiMi(Katilimci a, Katilimci b) {
        if (a.puanHesapla() != b.puanHesapla()) {
            return a.puanHesapla() > b.puanHesapla();
        }
        if (a.averajGetir() != b.averajGetir()) {
            return a.averajGetir() > b.averajGetir();
        }
        if (a.getGalibiyet() != b.getGalibiyet()) {
            return a.getGalibiyet() > b.getGalibiyet();
        }
        return a.getAd().compareToIgnoreCase(b.getAd()) < 0;
    }
}
