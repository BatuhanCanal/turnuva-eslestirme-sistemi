package model;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
public class Mac implements Kaydedilebilir {
    private static int macSayaci = 0;
    private final int macNo;
    private final int turnuvaNo;
    private Katilimci taraf1;
    private Katilimci taraf2;
    private MacFormati format;
    private List<OyunSonucu> oyunlar;
    private LocalDate macGunu;
    private MacDurumu durum;
    private int turNo;

    public Mac(int turnuvaNo, Katilimci taraf1, Katilimci taraf2, MacFormati format, LocalDate macGunu, int turNo) {
        this(++macSayaci, turnuvaNo, taraf1, taraf2, format, macGunu, MacDurumu.PLANLANDI, turNo);
    }

    public Mac(int macNo, int turnuvaNo, Katilimci taraf1, Katilimci taraf2, MacFormati format, LocalDate macGunu, MacDurumu durum, int turNo) {
        this.macNo = macNo;
        this.turnuvaNo = turnuvaNo;
        this.taraf1 = taraf1;
        this.taraf2 = taraf2;
        this.format = format;
        this.oyunlar = new ArrayList<>();
        this.macGunu = macGunu;
        this.durum = durum;
        this.turNo = turNo;
    }

    //hazır nesneden oyun ekleme işlemi
    public void sonucGir(OyunSonucu sonuc) {
        throw new UnsupportedOperationException("Sonra Girilecek");
    }

    //iki skor girerek oyun ekleme
    public void sonucGir(long skor1, long skor2) {
        throw new UnsupportedOperationException("Sonra Girilecek");
    }

    // Galibiyet kontrolü
    public boolean seriBittiMi() {
        throw new UnsupportedOperationException("Sonra girilecek");
    }

    // Seri bittiyse kazananı döndürmek için
    public Katilimci kazananGetir() {
        throw new UnsupportedOperationException("Sonra doldurlcuak");
    }
    //hükmen galibihyet verilmesi
    public void hukmenVer(Katilimci kazanan) {
        throw new UnsupportedOperationException("sONRA");
    }
    // mac durumu güncelleme
    void durumAyarla(MacDurumu durum) {
        this.durum = durum;
    }
    public static void sayaciGuncelle(int enBuyukMacNo) {
        if (enBuyukMacNo > macSayaci)
            macSayaci = enBuyukMacNo;
    }
    public static Mac satirdanOlustur(String[] alanlar, Map<Integer, Katilimci>katilimciHaritasi) {
        throw new UnsupportedOperationException("Dolduram");
    }
    @Override
    public String dosyaSatirinaDonustur() {
        throw new UnsupportedOperationException("22");
    }
    @Override
    public String kayitTuru() {
        return "MAC";
    }
    @Override
    public boolean kaydaHazirMi() {
        return taraf1 != null && format != null && macGunu != null && durum != null;
    }

    public int getMacNo() {
        return macNo;
    }

    public int getTurnuvaNo() {
        return turnuvaNo;
    }
    public Katilimci getTaraf1(){
        return taraf1;
    }
    public Katilimci getTaraf2(){
        return  taraf2;
    }

    public MacFormati getFormat() {
        return format;
    }

    public List<OyunSonucu> getOyunlar() {
        return oyunlar;
    }
    public LocalDate getMacGunu(){
        return macGunu;
    }
    public void setMacGunu(LocalDate macGunu){
        this.macGunu=macGunu;
    }
    public MacDurumu getDurum(){
        return durum;
    }

    public int getTurNo() {
        return turNo;
    }
    @Override
    public String toString() {
        String ad1 = (taraf1 == null) ? "?" : taraf1.getAd();
        String ad2 = (taraf2 == null) ? "BAY" : taraf2.getAd();
        return "Maç #" + macNo + " (Tur " + turNo + "): " + ad1 + " vs " + ad2 + " [" + durum + "]";
    }
}