package model;
import exception.KadroGecersizException;
import exception.KayitKapaliException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.TreeMap;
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
        this.turnuvaNo= turnuvaNo;
        this.ad=ad;
        this.oyun=oyun;
        this.format=format;
        this.baslangicTarihi = baslangicTarihi;
        this.kayitSonTarihi=kayitSonTarihi;
        this.turArasiGun=turArasiGun;
        this.katilimcilar= new ArrayList<>();
        this.turlar= new TreeMap<>();
        this.oynananMacSayisi=0;
    }
    public abstract String formatAdi();
    public abstract boolean bittiMi();
    public abstract Katilimci sampiyon();
    //Katılımcı ekleme
    public void katilimciEkle(Katilimci k) throws KayitKapaliException, KadroGecersizException{
        throw new UnsupportedOperationException("22");
    }
    //Checkin yapan katılımcılar
    public List<Katilimci> checkInYapanlar(){
        throw new UnsupportedOperationException("22");
    }
    protected Mac yeniMacOlustur(Katilimci a,Katilimci b, int turNo){
        throw new UnsupportedOperationException("22");
    }
    //Biten maç için güncellemeler
    public final synchronized void sonucuIsle(Mac mac){
        throw new UnsupportedOperationException("23");
    }
    public static void sayaciGuncelle(int enBuyukTurnuvaNo){
        if(enBuyukTurnuvaNo >= sonrakiTurnuvaNo)
            sonrakiTurnuvaNo = enBuyukTurnuvaNo+1;
    }
    public static Turnuva satirdanOlustur(String[] alanlar){
        throw new UnsupportedOperationException("Alt sınıflar");
    }
    @Override
    public String dosyaSatirinaDonustur(){
        throw new UnsupportedOperationException("22");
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
        this.ad = ad;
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
