package model;
import java.time.LocalDate;
import java.util.List;
import java.util.ArrayList;
public class LigTurnuvasi extends Turnuva {
    public LigTurnuvasi(String ad, Oyun oyun,MacFormati format, LocalDate baslangicTarihi,
                        LocalDate kayitSonTarihi,int turArasiGun){
        super(ad,oyun,format,baslangicTarihi,kayitSonTarihi,turArasiGun);
    }
    public LigTurnuvasi(int turnuvaNo, String ad,Oyun oyun, MacFormati format,
                        LocalDate baslangicTarihi,LocalDate kayitSonTarihi,int turArasiGun){
        super(turnuvaNo,ad,oyun,format,baslangicTarihi,kayitSonTarihi,turArasiGun);
    }
    @Override
    public List<Mac> eslesmeOlustur(){
        List<Katilimci> liste = new ArrayList<>(checkInYapanlar());
        List<Mac> tumMaclar = new ArrayList<>();
        if (liste.size() < 2)
            return tumMaclar;
        // bye geçtiği zamanlarda null ekliyoruz
        if (liste.size() %2 !=0)
            liste.add(null);
        int n = liste.size();
        int toplamTur = n-1;
        for (int tur =1; tur<= toplamTur;tur++){
            for (int i=0; i<n/2;i++){
                Katilimci a= liste.get(i);
                Katilimci b = liste.get(n-1-i);
                if(a == null){
                    a=b;
                    b= null;
                }
                Mac mac = yeniMacOlustur(a,b,tur);
                if(b == null)
                    sonucuIsle(mac);
                tumMaclar.add(mac);
            }
            List<Katilimci> sonraki = new ArrayList<>(liste);
            for (int i = 1; i<n;i++){
                int yeniIndeks = (i%(n-1))+1;
                sonraki.set(yeniIndeks, liste.get(i));
            }
            liste = sonraki;
        }
        return tumMaclar;
    }
    @Override
    public Katilimci bayAta(List<Katilimci> katilimcilar){
        if(katilimcilar== null || katilimcilar.isEmpty() || katilimcilar.size()%2==0)
            return null;
        return katilimcilar.get(katilimcilar.size()-1);
    }
    @Override
    public List<Mac> sonrakiTuruOlustur(){
        return new ArrayList<>();
    }
    @Override
    public String formatAdi(){
        return "Lig";
    }
    @Override
    public String turKodu(){
        return "LIG";
    }
    @Override
    public boolean bittiMi(){
        if (getTurlar().isEmpty())
            return false;
        for (List<Mac> turMaclari : getTurlar().values()){
            for(Mac m : turMaclari){
                if (m.getDurum() != MacDurumu.OYNANDI && m.getDurum() != MacDurumu.HUKMEN)
                    return false;
            }
        }
        return true;
    }
    @Override
    public Katilimci sampiyon(){
        if(!bittiMi())
            return null;
        List<Katilimci> adaylar = checkInYapanlar();
        if (adaylar.isEmpty())
            return null;
        Katilimci lider =adaylar.get(0);
        for (int i=1; i<adaylar.size();i++){
            Katilimci k = adaylar.get(i);
            if(dahaIyiMi(k,lider))
                lider =k;
        }
        return lider;
    }
    private boolean dahaIyiMi(Katilimci a, Katilimci b){
        if (a.puanHesapla() != b.puanHesapla())
            return a.puanHesapla() > b.puanHesapla();
        if (a.averajGetir() != b.averajGetir())
            return a.averajGetir() > b.averajGetir();
        if (a.getGalibiyet() != b.getGalibiyet())
            return a.getGalibiyet() > b.getGalibiyet();
        return a.getAd().compareToIgnoreCase(b.getAd()) < 0;
    }
}
