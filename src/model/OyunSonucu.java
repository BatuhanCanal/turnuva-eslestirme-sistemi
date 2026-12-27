package model;
import exception.GecersizDegerException;
import exception.GecersizSkorException;
//Not tek bir oyunun sonucunu tutmak için
public class OyunSonucu {
    private int oyunNo; //serideki kaçıcı oyun olduğunu tutacak
    private long skor1; //1. takım skor
    private long skor2; // 2.takım skor
    private String  aciklama; // gerekli durumlarda kullanmak için

    public OyunSonucu(int oyunNo, long skor1, long skor2){
        this(oyunNo,skor1,skor2,"");
    }
    public OyunSonucu(int oyunNo, long skor1, long skor2, String aciklama){
        setOyunNo(oyunNo);
        setSkorlar(skor1, skor2);
        setAciklama(aciklama);
    }
    public int getOyunNo(){
        return oyunNo;
    }
    public void setOyunNo(int oyunNo){
        if (oyunNo <= 0)
            throw new GecersizDegerException("oyun numarası 1 den küçük olamaz");
        this.oyunNo= oyunNo;
    }
    public long getSkor1(){
        return skor1;
    }
    public long getSkor2(){
        return skor2;
    }
    public void setSkorlar(long skor1, long skor2){
        if(skor1 <0 || skor2 <0)
            throw new GecersizSkorException("Skor negatif olamamlıdır");
        if (skor1 == skor2)
            throw new GecersizSkorException("Skor berabere olamaz kazanan takım bi şekilde seçilmeli");
        this.skor1= skor1;
        this.skor2 = skor2;
    }
    public String getAciklama(){
        return aciklama;
    }
    public void setAciklama(String aciklama){
        if (aciklama == null){
            this.aciklama = "";
            return;
        }
        if ( aciklama.contains(";") || aciklama.contains(",") || aciklama.contains("@"))
            throw new GecersizDegerException("','';' '@' harfleri açıkladma bulunuzamaz");
        this.aciklama=aciklama.trim();
    }
    // 1.Tarafın kazanıp kazanmadğını denetlenmesi
    public boolean birinciTarafKazandiMi(){
        return skor1 > skor2;
    }
    String dosyaFormati(){
        if (aciklama == null || aciklama.isEmpty())
            return skor1 + "-" + skor2;
        return skor1 + "-" + skor2 + "@" + aciklama;
    }
    @Override
    public String toString(){
        String ek = (aciklama==null || aciklama.isEmpty())?"": " (" + aciklama + ")";
        return "Oyun "+ oyunNo + ":" + skor1 + " - " + skor2 + ek;
    }
}
