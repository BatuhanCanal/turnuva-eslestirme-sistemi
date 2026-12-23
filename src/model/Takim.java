package model;

import exception.GecersizDegerException;
import exception.KadroGecersizException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

public class Takim extends Katilimci implements Iterable<Oyuncu> {

    public static final int KISALTMA_EN_AZ = 2;
    public static final int KISALTMA_EN_FAZLA = 5;

    private String kisaltma;
    private final List<Oyuncu> kadro = new ArrayList<>();
    private int kadroKapasitesi;

    // Oyuna göre kapasiteli, varsayılan elolu yeni takım.
    public Takim(int turnuvaNo, String ad, String kisaltma, Oyun oyun) {
        this(turnuvaNo, ad, kisaltma, oyun.getTakimBoyutu(), VARSAYILAN_ELO);
    }

    // Verilen kapasite ve elo ile yeni takım.
    public Takim(
        int turnuvaNo,
        String ad,
        String kisaltma,
        int kadroKapasitesi,
        double elo
    ) {
        super(turnuvaNo, ad, elo);
        setKisaltma(kisaltma);
        setKadroKapasitesi(kadroKapasitesi);
    }

    // Dosyadan yüklemede kayıt numarası dosyadan gelir.
    public Takim(
        int kayitNo,
        int turnuvaNo,
        String ad,
        String kisaltma,
        int kadroKapasitesi,
        double elo
    ) {
        super(kayitNo, turnuvaNo, ad, elo);
        setKisaltma(kisaltma);
        setKadroKapasitesi(kadroKapasitesi);
    }

    // Dosyadaki TAKIM satırından takım oluşturur.
    public static Takim satirdanOlustur(
        String[] alanlar,
        Map<Integer, Katilimci> katilimcilar,
        Oyun oyun
    ) throws KadroGecersizException {
        if (alanlar.length < ORTAK_ALAN_SAYISI || !"TAKIM".equals(alanlar[0])) {
            throw new GecersizDegerException("Hatalı TAKIM satırı");
        }
        Takim takim = new Takim(
            Integer.parseInt(alanlar[1].trim()),
            Integer.parseInt(alanlar[2].trim()),
            alanlar[3],
            alanlar[4],
            oyun.getTakimBoyutu(),
            Double.parseDouble(alanlar[5].trim())
        );
        takim.istatistikleriYukle(alanlar);

        String kadroAlani =
            alanlar.length > ORTAK_ALAN_SAYISI
                ? alanlar[ORTAK_ALAN_SAYISI].trim()
                : "";
        if (!kadroAlani.isEmpty()) {
            for (String no : kadroAlani.split(",")) {
                Katilimci k = katilimcilar.get(Integer.parseInt(no.trim()));
                if (!(k instanceof Oyuncu)) {
                    throw new GecersizDegerException(
                        takim.getAd() +
                            " kadrosundaki " +
                            no +
                            " numaralı oyuncu bulunamadı"
                    );
                }
                takim.kadroyaEkle((Oyuncu) k);
            }
        }
        return takim;
    }

    // Kısaltmayı doğrular ve büyük harfli hâlini döndürür.
    public static String kisaltmaDogrula(String kisaltma) {
        if (kisaltma == null || kisaltma.trim().isEmpty()) {
            throw new GecersizDegerException("Kısaltma boş olamaz");
        }
        String temiz = kisaltma.trim().toUpperCase(Locale.ROOT);
        if (
            temiz.length() < KISALTMA_EN_AZ ||
            temiz.length() > KISALTMA_EN_FAZLA
        ) {
            throw new GecersizDegerException(
                "Kısaltma " +
                    KISALTMA_EN_AZ +
                    "-" +
                    KISALTMA_EN_FAZLA +
                    " karakter olmalı: " +
                    temiz
            );
        }
        if (temiz.contains(";") || temiz.contains(",") || temiz.contains(" ")) {
            throw new GecersizDegerException(
                "Kısaltma boşluk, ; ve , içeremez: " + temiz
            );
        }
        return temiz;
    }

    // Kadroya oyuncu ekler.
    public void kadroyaEkle(Oyuncu oyuncu) throws KadroGecersizException {
        if (oyuncu == null) {
            throw new GecersizDegerException("Oyuncu boş olamaz");
        }
        if (oyuncu.getTurnuvaNo() != getTurnuvaNo()) {
            throw new GecersizDegerException(
                oyuncu.getAd() + " başka bir turnuvaya ait"
            );
        }
        if (kadro.contains(oyuncu)) {
            throw new KadroGecersizException(
                oyuncu.getOyunIciId() + " zaten " + kisaltma + " kadrosunda"
            );
        }
        if (kadroDoluMu()) {
            throw new KadroGecersizException(
                kisaltma + " kadrosu dolu (" + kadroKapasitesi + " kişi)"
            );
        }
        kadro.add(oyuncu);
    }

    // Kadrodan oyuncu çıkarır eğer kadroda değilse false döner.
    public boolean kadrodanCikar(Oyuncu oyuncu) {
        return kadro.remove(oyuncu);
    }

    // Kadro kapasiteye ulaştı mı?
    public boolean kadroDoluMu() {
        return kadro.size() >= kadroKapasitesi;
    }

    // Kadro verilen oyun için geçerli mi? Geçerliyse true döner geçersiz ise nedenini anlatan exceptionı fırlatır.
    public boolean kadroGecerliMi(Oyun oyun) throws KadroGecersizException {
        if (!oyun.takimOyunuMu()) {
            throw new KadroGecersizException(
                oyun.getGorunenAd() + " bireysel bir oyun, takım katılamaz"
            );
        }
        if (kadro.size() != oyun.getTakimBoyutu()) {
            throw new KadroGecersizException(
                kisaltma +
                    " kadrosunda " +
                    kadro.size() +
                    " oyuncu var, " +
                    oyun.getGorunenAd() +
                    " için " +
                    oyun.getTakimBoyutu() +
                    " gerekli"
            );
        }
        for (Oyuncu oyuncu : this) {
            if (!oyuncu.kadroyaUygunMu(oyun)) {
                throw new KadroGecersizException(
                    oyuncu.getOyunIciId() +
                        " geçerli bir Riot ID değil (Ad#TAG)"
                );
            }
        }
        return true;
    }

    // Kadrodaki oyunlar üzerinde dolaşır.
    @Override
    public Iterator<Oyuncu> iterator() {
        return Collections.unmodifiableList(kadro).iterator();
    }

    // Tekrar kaydı önleyen anahtar kısaltma yapılır.
    @Override
    public String benzersizAnahtar() {
        return kisaltma;
    }

    // Ayrıntı için kadroGecerliMi kullanılır burada sadece evet hayır döner.
    @Override
    public boolean oyunaUygunMu(Oyun oyun) {
        try {
            return kadroGecerliMi(oyun);
        } catch (KadroGecersizException e) {
            return false;
        }
    }

    // Ekranda görünecek tür.
    @Override
    public String katilimciTuru() {
        return "Takım";
    }

    // TAKIM;ortak alanlar;oyuncu numaraları virgülle ayıracak şekildeki formata dönüştürür.
    @Override
    public String dosyaSatirinaDonustur() {
        String oyuncuNolari = kadro
            .stream()
            .map(oyuncu -> String.valueOf(oyuncu.getKayitNo()))
            .collect(Collectors.joining(","));
        return kayitTuru() + ";" + ortakAlanlarSatiri() + ";" + oyuncuNolari;
    }

    // Satır türü.
    @Override
    public String kayitTuru() {
        return "TAKIM";
    }

    // Üst sınıfın metnini kadro listesiyle genişletir.
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder(super.toString());
        sb.append(" | Kadro ")
            .append(kadro.size())
            .append('/')
            .append(kadroKapasitesi);
        for (Oyuncu oyuncu : this) {
            sb.append("\n    - ")
                .append(oyuncu.getAd())
                .append(" (")
                .append(oyuncu.getOyunIciId())
                .append(')');
        }
        return sb.toString();
    }

    // Setter Getter metotları tanımlanıyor.
    // Kısaltmayı döndürür.
    public String getKisaltma() {
        return kisaltma;
    }

    // Kısaltmayı doğrulayıp büyük harfe ayarlar.
    public final void setKisaltma(String kisaltma) {
        this.kisaltma = kisaltmaDogrula(kisaltma);
    }

    // Kadroyu döndürür.
    public List<Oyuncu> getKadro() {
        return Collections.unmodifiableList(kadro);
    }

    // Kadro kapasitesini döndürür.
    public int getKadroKapasitesi() {
        return kadroKapasitesi;
    }

    // Kapasite 1'den küçük olamaz ve mevcut kadrodan küçük olamaz.
    public final void setKadroKapasitesi(int kadroKapasitesi) {
        if (kadroKapasitesi < 1) {
            throw new GecersizDegerException(
                "Kadro kapasitesi 1'den küçük olamaz: " + kadroKapasitesi
            );
        }
        if (kadroKapasitesi < kadro.size()) {
            throw new GecersizDegerException(
                "Kadroda " +
                    kadro.size() +
                    " oyuncu var, kapasite daha az olamaz"
            );
        }
        this.kadroKapasitesi = kadroKapasitesi;
    }
}
