package model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

// cift devreli lig turnuvasi herkesin herkesle iki kere oynadigi format
// Turnuva -> LigTurnuvasi -> CiftDevreliLigTurnuvasi seklinde 3 seviyeli kalitim burda oluyor
public class CiftDevreliLigTurnuvasi extends LigTurnuvasi {

    // yeni cift devreli lig acarken ust sinifin yapicisini cagiriyor
    public CiftDevreliLigTurnuvasi(String ad, Oyun oyun, MacFormati format,
                                   LocalDate baslangicTarihi, LocalDate kayitSonTarihi, int turArasiGun) {
        super(ad, oyun, format, baslangicTarihi, kayitSonTarihi, turArasiGun);
    }

    // dosyadan yuklerken eski turnuvaNo ile olusturuyor
    public CiftDevreliLigTurnuvasi(int turnuvaNo, String ad, Oyun oyun, MacFormati format,
                                   LocalDate baslangicTarihi, LocalDate kayitSonTarihi, int turArasiGun) {
        super(turnuvaNo, ad, oyun, format, baslangicTarihi, kayitSonTarihi, turArasiGun);
    }

    // once super.eslesmeOlustur ile ilk devreyi aliyor sonra taraflari ters cevirip rovansi ekliyor
    @Override
    public List<Mac> eslesmeOlustur() {
        List<Mac> ilkDevre = super.eslesmeOlustur();
        if (ilkDevre.isEmpty()) {
            return ilkDevre;
        }
        int ilkDevreTurSayisi = getTurlar().lastKey();
        List<Mac> tumMaclar = new ArrayList<>(ilkDevre);

        // ikinci devrede taraflar yer degistiriyor ama bay macinda taraf1 bos kalmasin diye sabit birakiyoz
        for (Mac m : ilkDevre) {
            int ikinciTur = m.getTurNo() + ilkDevreTurSayisi;
            Katilimci t1;
            Katilimci t2;
            if (m.getTaraf2() == null) {
                t1 = m.getTaraf1();
                t2 = null;
            } else {
                t1 = m.getTaraf2();
                t2 = m.getTaraf1();
            }
            Mac rovans = yeniMacOlustur(t1, t2, ikinciTur);
            if (t2 == null) {
                sonucuIsle(rovans);
            }
            tumMaclar.add(rovans);
        }
        return tumMaclar;
    }

    // ekranda gorunecek format adi
    @Override
    public String formatAdi() {
        return "Çift Devreli Lig";
    }

    // veriler.txt ye yazilacak tur kodu
    @Override
    public String turKodu() {
        return "CIFT_LIG";
    }
}
