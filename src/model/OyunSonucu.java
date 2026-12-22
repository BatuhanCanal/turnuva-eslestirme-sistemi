package model;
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
        this.oyunNo= oyunNo;
        this.skor1 = skor1;
        this.skor2 = skor2;
        this.aciklama = (aciklama == null)? "" : aciklama.trim();
    }
    public int getOyunNo(){
        return oyunNo;
    }
    public void setOyunNo(int oyunNo){
        this.oyunNo=oyunNo;
    }
    public long getSkor1(){
        return skor1;
    }
    public long getSkor2(){
        return skor2;
    }
    public void setSkorlar(long skor1, long skor2){
        this.skor1= skor1;
        this.skor2 = skor2;
    }
    public String getAciklama(){
        return aciklama;
    }
    public void setAciklama(String aciklama){
        this.aciklama= (aciklama==null)?"" : aciklama.trim();
    }
    // 1.Tarafın kazanıp kazanmadğını denetlenmesi
    public boolean birinciTarafKazandiMi(){
        return skor1 > skor2;
    }
    @Override
    public String toString(){
        String ek = (aciklama==null || aciklama.isEmpty())?"": " (" + aciklama + ")";
        return "Oyun "+ oyunNo + ":" + skor1 + " - " + skor2 + ek;
    }
}
