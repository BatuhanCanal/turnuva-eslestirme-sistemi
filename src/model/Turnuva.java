package model;
import exception.GecersizDegerException;
import exception.KadroGecersizException;
import exception.KayitKapaliException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.TreeMap;
import java.util.Locale;
import util.EloHesaplayici;
public abstract class Turnuva implements Eslestirilebilir, Kaydedilebilir {
    private static int sonrakiTurnuvaNo = 1;
    private final int turnuvaNo;
    private String ad;
    private Oyun oyun;
    private MacFormati format;
    private LocalDate baslangicTarihi;
    private LocalDate kayitSonTarihi;
    private int turArasiGun;
    private List<Katilimci> katilimcilar;
    private TreeMap<Integer, List<Mac>> turlar;
    private final List<Mac> tamamlananMaclar = new ArrayList<>();
    private int oynananMacSayisi;
    protected Turnuva(String ad, Oyun oyun, MacFormati format, LocalDate baslangicTarihi, LocalDate kayitSonTarihi, int turArasiGun) {
        this(sonrakiTurnuvaNo++, ad, oyun, format, baslangicTarihi, kayitSonTarihi, turArasiGun);
    }
    protected Turnuva(int turnuvaNo, String ad, Oyun oyun, MacFormati format, LocalDate baslangicTarihi, LocalDate kayitSonTarihi, int turArasiGun){
    if (turnuvaNo<1)
        throw new GecersizDegerException("Turnuva numarası 0 dan büyük olmadılır");
    if (oyun ==null || format == null)
        throw new GecersizDegerException("oyun ve maç formatı girilmelidir");
    if (baslangicTarihi == null || kayitSonTarihi == null)
        throw new GecersizDegerException("tarihler boş olamaz");
    if (turArasiGun < 0)
        throw new GecersizDegerException("Turlar arası gör negatif olamaz");
    this.turnuvaNo = turnuvaNo;
    setAd(ad);
    this.oyun=oyun;
    this.format=format;
    this.baslangicTarihi=baslangicTarihi;
    this.kayitSonTarihi=kayitSonTarihi;
    this.turArasiGun=turArasiGun;
    this.katilimcilar= new ArrayList<>();
    this.turlar = new TreeMap<>();
    this.oynananMacSayisi= 0;
    }
    public abstract String formatAdi();
    public abstract boolean bittiMi();
    public abstract Katilimci sampiyon();
    //Katılımcı ekleme
    public void katilimciEkle(Katilimci k) throws KayitKapaliException, KadroGecersizException{
        if (k == null)
            throw new GecersizDegerException("Katılımcı olmak zorunda");
        if(LocalDate.now().isAfter(kayitSonTarihi) || !turlar.isEmpty())
            throw new KayitKapaliException("Kaytılar kapandı. Son tarih:"+ kayitSonTarihi);
        if (!k.oyunaUygunMu(this.oyun))
            throw new KadroGecersizException(k.getAd() + "bu oyun için uygun değil: "+ oyun);
        katilimcilar.add(k);
    }
    //Checkin yapan katılımcılar
    public List<Katilimci> checkInYapanlar(){
        List<Katilimci> hazirlar = new ArrayList<>();
        for (Katilimci k : katilimcilar){
            if(!k.isCheckInYapti())
                continue;
            hazirlar.add(k);
        }
        return hazirlar;
    }
    protected Mac yeniMacOlustur(Katilimci a,Katilimci b, int turNo){
        LocalDate macGunu = baslangicTarihi.plusDays((long)(turNo-1)*turArasiGun);
        Mac mac = new Mac(turnuvaNo,a,b,format,macGunu,turNo);
        if(!turlar.containsKey(turNo))
            turlar.put(turNo, new ArrayList<>());
        turlar.get(turNo).add(mac);
        return mac;
    }
    //Biten maç için güncellemeler
    public final synchronized void sonucuIsle(Mac mac){
        if (mac == null || tamamlananMaclar.contains(mac) || !mac.seriBittiMi())
            return;
        if (mac.getDurum() != MacDurumu.HUKMEN)
            mac.durumAyarla(MacDurumu.OYNANDI);
        if (mac.getTaraf2() != null){
            long toplam1 = 0;
            long toplam2 = 0;
            for (OyunSonucu o : mac.getOyunlar()){
                toplam1 += o.getSkor1();
                toplam2 += o.getSkor2();
            }
            Katilimci kazanan = mac.kazananGetir();
            boolean birinciKazandi = mac.getTaraf1().equals(kazanan);
            mac.getTaraf1().sonucEkle(toplam1,toplam2, birinciKazandi);
            mac.getTaraf2().sonucEkle(toplam2,toplam1,!birinciKazandi);
            //hükmen galibiyet durumu yoksa elo hesaplama işlemi
            if (mac.getDurum() != MacDurumu.HUKMEN)
                EloHesaplayici.guncelle(mac.getTaraf1(),mac.getTaraf2(),birinciKazandi);

        }
        tamamlananMaclar.add(mac);
        oynananMacSayisi++;
    }
    protected String turKodu(){
        return "genel";
    }
    public static void sayaciGuncelle(int enBuyukTurnuvaNo){
        if(enBuyukTurnuvaNo >= sonrakiTurnuvaNo)
            sonrakiTurnuvaNo = enBuyukTurnuvaNo+1;
    }
    public static Turnuva satirdanOlustur(String[] alanlar){
        int no = Integer.parseInt(alanlar[1].trim());
        String ad = alanlar[2].trim();
        Oyun oyun = Oyun.valueOf(alanlar[3].trim().toUpperCase(Locale.ROOT));
        String tur = alanlar[4].trim().toUpperCase(Locale.ROOT);
        MacFormati format = MacFormati.valueOf(alanlar[5].trim().toUpperCase(Locale.ROOT));
        LocalDate baslangic = LocalDate.parse(alanlar[6].trim());
        LocalDate kayitSon  = LocalDate.parse(alanlar[7].trim());
        int turArasiGun = Integer.parseInt(alanlar[8].trim());
        switch (tur){
            case "LIG":
                return new LigTurnuvasi(no,ad,oyun,format,baslangic,kayitSon,turArasiGun);
            case "CIFT_LIG":
                return new CiftDevreliLigTurnuvasi(no,ad,oyun,format,baslangic,kayitSon,turArasiGun);
            case "ELEME":
                return new EleminasyonTurnuvasi(no,ad,oyun,format,baslangic,kayitSon,turArasiGun);
            default:
                throw new GecersizDegerException("Bilinmeyen turnuva türü: " + tur);
        }
    }
    @Override
    public String dosyaSatirinaDonustur(){
        return "TURNUVA;" + turnuvaNo + ";" + ad + ";" + oyun.name() + ";" + turKodu()
                + ";" + format.name() + ";" + baslangicTarihi + ";" + kayitSonTarihi + ";" + turArasiGun;
    }
    @Override
    public String kayitTuru(){
        return "TURNUVA";
    }
    @Override
    public boolean kaydaHazirMi(){
        return ad != null && !ad.isEmpty() && oyun !=null && format != null && baslangicTarihi != null && kayitSonTarihi != null;
    }

    public int getTurnuvaNo() {
        return turnuvaNo;
    }
    public String getAd(){
        return ad;
    }

    public void setAd(String ad) {
        if (ad == null || ad.trim().isEmpty())
            throw new GecersizDegerException("Turnuva adı girilmedilir");
        if(ad.contains(";"))
            throw new GecersizDegerException("Turnuva adı ; içermemellidr");
        this.ad =ad.trim();
    }

    public static int getSonrakiTurnuvaNo() {
        return sonrakiTurnuvaNo;
    }

    public Oyun getOyun() {
        return oyun;
    }

    public MacFormati getFormat() {
        return format;
    }

    public LocalDate getBaslangicTarihi() {
        return baslangicTarihi;
    }

    public LocalDate getKayitSonTarihi() {
        return kayitSonTarihi;
    }

    public int getTurArasiGun() {
        return turArasiGun;
    }

    public List<Katilimci> getKatilimcilar() {
        return katilimcilar;
    }

    public TreeMap<Integer, List<Mac>> getTurlar() {
        return turlar;
    }

    public List<Mac> getTamamlananMaclar() {
        return tamamlananMaclar;
    }

    public int getOynananMacSayisi() {
        return oynananMacSayisi;
    }
    @Override
    public String toString() {
        return "#" + turnuvaNo + " " + ad + " (" + oyun + " - " + formatAdi() + ", " + format + ")";
    }
}
