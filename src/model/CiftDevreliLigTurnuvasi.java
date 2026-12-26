package model;
import java.awt.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class CiftDevreliLigTurnuvasi extends LigTurnuvasi {
    public CiftDevreliLigTurnuvasi(String ad, Oyun oyun, MacFormati format,
                                   LocalDate baslangicTarihi, LocalDate kayitSonTarihi, int turArasiGun) {
        super(ad, oyun, format, baslangicTarihi, kayitSonTarihi, turArasiGun);
    }

    public CiftDevreliLigTurnuvasi(int turnuvaNo, String ad, Oyun oyun, MacFormati format,
                                   LocalDate baslangicTarihi, LocalDate kayitSonTarihi, int turArasiGun) {
        super(turnuvaNo, ad, oyun, format, baslangicTarihi, kayitSonTarihi, turArasiGun);
    }
    @Override
    public List<Mac> eslesmeOlustur(){
        //önce üst sınıftan üretilmesi lazım
        List<Mac> ilkDevre = super.eslesmeOlustur();
        if (ilkDevre.isEmpty())
            return ilkDevre;
        int ilkDevreTurSayisi = getTurlar().lastKey();
        List<Mac> tumMaclar = new ArrayList<>(ilkDevre);
        //Tarafların yer değiştimresi ile 2.devre
        for (Mac m : ilkDevre){
            int ikinciTur = m.getTurNo() + ilkDevreTurSayisi;
            Katilimci t1;
            Katilimci t2;
            if(m.getTaraf2() == null){
                t1= m.getTaraf1();
                t2=null;
            }
            else {
                t1 = m.getTaraf2();
                t2= m.getTaraf1();
            }
            Mac rovans = yeniMacOlustur(t1,t2,ikinciTur);
                if (t2 == null)
                    sonucuIsle(rovans);
                tumMaclar.add(rovans);
        }
        return tumMaclar;
    }
    @Override
    public String formatAdi(){
        return "Çift devreli lig";
    }
    @Override
    public String turKodu(){
        return "CIFT_LIG";
    }
}
