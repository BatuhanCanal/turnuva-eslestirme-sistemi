package service;

import exception.GecersizDegerException;
import exception.KadroGecersizException;
import exception.KatilimciBulunamadiException;
import exception.KayitKapaliException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import model.Katilimci;
import model.Mac;
import model.Oyuncu;
import model.Takim;
import model.Turnuva;
import util.Siralayicilar;

public class TurnuvaYoneticisi {

    private static TurnuvaYoneticisi ornek;
    private final List<Turnuva> turnuvalar = new ArrayList<>();
    private final Depo<Oyuncu> oyuncular = new Depo<>();
    private final Depo<Takim> takimlar = new Depo<>();
    private final Set<Katilimci> tumKatilimcilar = new HashSet<>();
    private final Map<Integer, List<Mac>> katilimciMaclari = new HashMap<>();

    // Nesne oluşturulmasın diye private yapıcı tanımlanıyor.
    private TurnuvaYoneticisi() {}

    // Tek örneği dönüştürür yoksa oluşturur.
    public static synchronized TurnuvaYoneticisi getInstance() {
        if (ornek == null) {
            ornek = new TurnuvaYoneticisi();
        }
        return ornek;
    }

    // Yeni turnuvayı listeye ekler.
    public void turnuvaEkle(Turnuva turnuva) {
        if (turnuva == null) {
            throw new GecersizDegerException("Turnuva boş olamaz.");
        }
        if (turnuvaBul(turnuva.getTurnuvaNo()) != null) {
            throw new GecersizDegerException(
                "Bu numarada bir turnuva zaten var: " + turnuva.getTurnuvaNo()
            );
        }
        turnuvalar.add(turnuva);
    }

    // Numarasıyla turnuva bulur yoksa null döndürür.
    public Turnuva turnuvaBul(int turnuvaNo) {
        for (Turnuva t : turnuvalar) {
            if (t.getTurnuvaNo() == turnuvaNo) {
                return t;
            }
        }
        return null;
    }

    // Tüm turnuvaları döndürür.
    public List<Turnuva> getTurnuvalar() {
        return Collections.unmodifiableList(turnuvalar);
    }

    // Bireysel turnuvaya oyuncu kaydeder. Aynı kişi kaydolmaya çalışırsa, kayıt süresi bittiyse ve oyuncu bu oyuna uygun değilse hata fırlatır.
    public void oyuncuKaydet(Turnuva turnuva, Oyuncu oyuncu)
        throws KayitKapaliException, KadroGecersizException
    {
        if (tumKatilimcilar.contains(oyuncu)) {
            throw new GecersizDegerException(
                "Bu katılımcı zaten kayıtlı: " + oyuncu.getOyunIciId()
            );
        }
        turnuva.katilimciEkle(oyuncu); // Tarih ve oyun kontrolü burada. Hata olursa aşağısı çalışmaz.
        tumKatilimcilar.add(oyuncu);
        oyuncular.ekle(oyuncu);
    }

    // Takım turnuvasına takım kaydeder. Takım oyuncularını da teker teker kontrol eder.
    // Takımdaki birisi zaten kayıtlıysa, kayıt süresi geçtiyse ve takım ismi zaten varsa hata fırlatır.
    public void takimKaydet(Turnuva turnuva, Takim takim)
        throws KayitKapaliException, KadroGecersizException
    {
        if (tumKatilimcilar.contains(takim)) {
            throw new GecersizDegerException(
                "Bu kısaltmayla kayıtlı bir takım zaten var: " +
                    takim.getKisaltma()
            );
        }
        for (Oyuncu o : takim) {
            // Takim Iterable<Oyuncu> olduğu için for-each ile dolaşılır.
            if (tumKatilimcilar.contains(o)) {
                throw new GecersizDegerException(
                    o.getOyunIciId() + " başka bir takımda kayıtlı."
                );
            }
        }
        turnuva.katilimciEkle(takim);
        tumKatilimcilar.add(takim);
        takimlar.ekle(takim);
        for (Oyuncu o : takim) {
            tumKatilimcilar.add(o);
            oyuncular.ekle(o);
        }
    }

    // Katılımcıyı turnuvadan ve tüm listelerden siler. Takımsa oyuncuları da o turnuvadan silinir.
    // Eşleştirilme yapıldıysa hata fırlatır ve silemez.
    public void katilimciSil(Katilimci katilimci) {
        Turnuva turnuva = turnuvaBul(katilimci.getTurnuvaNo());
        if (turnuva != null) {
            if (!turnuva.getTurlar().isEmpty()) {
                throw new IllegalStateException(
                    "Eşleştirme yapıldığı için katılımcı silinemez."
                );
            }
            turnuva.getKatilimcilar().remove(katilimci);
        }
        tumKatilimcilar.remove(katilimci);
        if (katilimci instanceof Takim) {
            Takim takim = (Takim) katilimci; // kadroya yalnızca Takim üzerinden ulaşılır
            for (Oyuncu o : takim) {
                tumKatilimcilar.remove(o);
                oyuncular.sil(o);
            }
            takimlar.sil(takim);
        } else if (katilimci instanceof Oyuncu) {
            oyuncular.sil((Oyuncu) katilimci);
        }
    }

    // Katılımcının türüne göre anathar alanını ayarlar.
    private void anahtariAyarla(Katilimci katilimci, String anahtar) {
        if (katilimci instanceof Oyuncu) {
            ((Oyuncu) katilimci).setOyunIciId(anahtar);
        } else if (katilimci instanceof Takim) {
            ((Takim) katilimci).setKisaltma(anahtar);
        }
    }

    // Oyuncunun oyun içi kimliğini ya da takımın kısaltmasını değiştirir.
    public void anahtarGuncelle(Katilimci katilimci, String yeniAnahtar) {
        String eskiAnahtar = katilimci.benzersizAnahtar();
        tumKatilimcilar.remove(katilimci);
        try {
            anahtariAyarla(katilimci, yeniAnahtar);
        } catch (GecersizDegerException e) {
            tumKatilimcilar.add(katilimci); // eski haliyle geri koy
            throw e;
        }
        if (!tumKatilimcilar.add(katilimci)) {
            // yeni anahtar başkasında varsa
            anahtariAyarla(katilimci, eskiAnahtar);
            tumKatilimcilar.add(katilimci);
            throw new GecersizDegerException(
                yeniAnahtar + " bu turnuvada başka bir katılımcıda kayıtlı."
            );
        }
    }

    // Kayıt numarası ile katılımcı bulunur.
    public Katilimci katilimciBul(int kayitNo) {
        Katilimci bulunan = null;
        for (Katilimci k : tumKatilimcilar) {
            if (k.getKayitNo() == kayitNo) {
                bulunan = k;
                break; // Numaradan sadece bir tane var. Bulununca aramaya devam etmeye gerek yok.
            }
        }
        if (bulunan == null) {
            throw new KatilimciBulunamadiException(
                kayitNo + " numaralı katılımcı bulunamadı."
            );
        }
        return bulunan;
    }

    // Adında ya da oyun içi kimliğinde / kısaltmasında aranan metin geçen katılımcıları bulur.
    public List<Katilimci> katilimciBul(String aranan) {
        if (aranan == null || aranan.trim().isEmpty()) {
            throw new GecersizDegerException("Aranan metin boş olamaz.");
        }
        String kucukAranan = aranan.trim().toLowerCase(Locale.ROOT);
        List<Katilimci> sonuc = new ArrayList<>();
        for (Katilimci k : tumKatilimcilar) {
            boolean adindaVar = k
                .getAd()
                .toLowerCase(Locale.ROOT)
                .contains(kucukAranan);
            boolean anahtardaVar = k
                .benzersizAnahtar()
                .toLowerCase(Locale.ROOT)
                .contains(kucukAranan);
            if (adindaVar || anahtardaVar) {
                sonuc.add(k);
            }
        }
        if (sonuc.isEmpty()) {
            throw new KatilimciBulunamadiException(
                "\"" + aranan.trim() + "\" ile eşleşen katılımcı yok."
            );
        }
        sonuc.sort(Siralayicilar.ISME_GORE);
        return sonuc;
    }

    // Tüm katılımcıları yeni bir listeye alır. İstatistik ve arama ekranları kullanır.
    public List<Katilimci> tumKatilimcilar() {
        return new ArrayList<>(tumKatilimcilar);
    }

    // Turnuvanın tüm maçlarını tur sırasıyla bir listede toplar.
    public static List<Mac> turnuvaninMaclari(Turnuva turnuva) {
        List<Mac> maclar = new ArrayList<>();
        for (List<Mac> turMaclari : turnuva.getTurlar().values()) {
            maclar.addAll(turMaclari);
        }
        return maclar;
    }

    // Tüm turnuvalardaki maçları dolaşıp her katılımcıya maçlarını bağlayan bir harita kurar.
    public void maclariIndeksle() {
        katilimciMaclari.clear();
        for (Turnuva t : turnuvalar) {
            for (Mac m : turnuvaninMaclari(t)) {
                katilimciMaclari
                    .computeIfAbsent(m.getTaraf1().getKayitNo(), no ->
                        new ArrayList<>()
                    )
                    .add(m);
                if (m.getTaraf2() != null) {
                    // taraf2 null ise bay maçı
                    katilimciMaclari
                        .computeIfAbsent(m.getTaraf2().getKayitNo(), no ->
                            new ArrayList<>()
                        )
                        .add(m);
                }
            }
        }
    }

    // Katılımcının tüm maçları. Her sonuç girişi listeyi değiştireceğinden her sorguda indeks tazelenir.
    public List<Mac> katilimcininMaclari(Katilimci katilimci) {
        maclariIndeksle();
        List<Mac> maclar = katilimciMaclari.get(katilimci.getKayitNo());
        return maclar == null
            ? Collections.emptyList()
            : Collections.unmodifiableList(maclar);
    }

    // Yüklenen katılımcının turnuvası eğer dosyada turnuva satırı yoksa hata fırlatır.
    private Turnuva yuklemeTurnuvasi(Katilimci katilimci) {
        Turnuva turnuva = turnuvaBul(katilimci.getTurnuvaNo());
        if (turnuva == null) {
            throw new GecersizDegerException(
                katilimci.getAd() +
                    " için turnuva #" +
                    katilimci.getTurnuvaNo() +
                    " bulunamadı."
            );
        }
        return turnuva;
    }

    // Dosyadan okunan oyuncuyu ekler. Bireysel turnuvadaysa turnuvanın katılımcısı da olur.
    public void kayittanOyuncuEkle(Oyuncu oyuncu) {
        Turnuva turnuva = yuklemeTurnuvasi(oyuncu);
        if (!tumKatilimcilar.add(oyuncu)) {
            throw new GecersizDegerException(
                "Aynı kimlik dosyada iki kez var: " + oyuncu.getOyunIciId()
            );
        }
        oyuncular.ekle(oyuncu);
        if (!turnuva.getOyun().takimOyunuMu()) {
            turnuva.getKatilimcilar().add(oyuncu); // takım oyununda oyuncu yalnızca kadroda yer alır
        }
    }

    // Dosyadan okunan takımı ekler.
    public void kayittanTakimEkle(Takim takim) {
        Turnuva turnuva = yuklemeTurnuvasi(takim);
        if (!tumKatilimcilar.add(takim)) {
            throw new GecersizDegerException(
                "Aynı kısaltma dosyada iki kez var: " + takim.getKisaltma()
            );
        }
        takimlar.ekle(takim);
        turnuva.getKatilimcilar().add(takim);
    }

    // Dosyadan okunan maçı turnuvanın ilgili turuna ekler. Bitmiş maçlar için de tamamlananlar listesine girer.
    public void kayittanMacEkle(Mac mac) {
        Turnuva turnuva = turnuvaBul(mac.getTurnuvaNo());
        if (turnuva == null) {
            throw new GecersizDegerException(
                "Maç #" +
                    mac.getMacNo() +
                    " için turnuva #" +
                    mac.getTurnuvaNo() +
                    " bulunamadı"
            );
        }
        turnuva
            .getTurlar()
            .computeIfAbsent(mac.getTurNo(), tur -> new ArrayList<>())
            .add(mac);
        if (mac.seriBittiMi()) {
            turnuva.getTamamlananMaclar().add(mac);
        }
    }

    // Tüm veriyi siler.
    // Verileri yeniden yükle seçeneğinde yüklemeden önce çağrılır.
    public void temizle() {
        turnuvalar.clear();
        oyuncular.temizle();
        takimlar.temizle();
        tumKatilimcilar.clear();
        katilimciMaclari.clear();
    }

    // Getter metotlar tanımlanıyor.
    // Tüm oyuncuların deposunu döndürür.
    public Depo<Oyuncu> getOyuncular() {
        return oyuncular;
    }

    // Tüm takımların deposunu döndürür.
    public Depo<Takim> getTakimlar() {
        return takimlar;
    }

    // Kayıtlı toplam katılımcı sayısını döndürür.
    public int toplamKatilimciSayisi() {
        return tumKatilimcilar.size();
    }
}
