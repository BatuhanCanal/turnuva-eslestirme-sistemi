package app;

import exception.GecersizDegerException;
import exception.KadroGecersizException;
import exception.KatilimciBulunamadiException;
import exception.KayitKapaliException;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Locale;
import java.util.NoSuchElementException;
import java.util.Scanner;
import java.util.stream.Collectors;
import model.CiftDevreliLigTurnuvasi;
import model.EleminasyonTurnuvasi;
import model.Katilimci;
import model.LigTurnuvasi;
import model.Mac;
import model.MacDurumu;
import model.MacFormati;
import model.Oyun;
import model.Oyuncu;
import model.Takim;
import model.Turnuva;
import service.TurnuvaYoneticisi;
import util.DosyaIslemleri;
import util.GenelYardimci;
import util.Konsol;

public class Menu {

    // Kullanıcıdan tarih bu biçimde alınır.
    static final DateTimeFormatter TARIH_GIRIS_BICIMI =
        DateTimeFormatter.ofPattern("dd.MM.yyyy");
    private static final int TUR_ARASI_EN_FAZLA_GUN = 30;
    private static final Scanner GIRDI = new Scanner(System.in);

    // Menünün üstündeki başlık. Blok karakterlerle çizildi, 80 sütunluk konsola sığıyor.
    private static final String[] BASLIK_GAZI = {
        "                                                  ▄▄",
        "                           ▄▄▄▄     ▄▄    ▄▄▄▄▄▄  ▄▄",
        "                         ▄█▀▀▀▀▀   ████   ▀▀▀███  ██",
        "                        ▄██  ▄▄▄  ▄██▀██    ██▀   ██",
        "                         ██  ▀██  ██▄▄██▄ ▄██     ██",
        "                         ▀██████ ██▀  ▀██▄██████  ██",
    };
    private static final String[] BASLIK_ESLESTIRME = {
        "                                               ▄▄",
        "  ▄▄▄▄▄   ▄▄▄▄   ▄▄     ▄▄▄▄▄   ▄▄▄▄  ▄▄▄▄▄▄▄  ▄▄  ▄▄▄▄▄   ▄▄▄   ▄▄▄  ▄▄▄▄▄",
        "  ██▀▀▀▀ ██▀▀▀▀  ██     ██▀▀▀▀ ██▀▀▀▀ ▀▀▀██▀▀  ██  ██▀▀██  ███▄ ▄███  ██▀▀▀▀",
        "  ███▄▄  ███▄▄   ██     ███▄▄  ███▄▄     ██    ██  ██▄▄█▀  ██▀█▄█▀██  ███▄▄",
        "  ██       ▀▀██  ██     ██       ▀▀██    ██    ██  ██▀▀█▄  ██ ██▀ ██  ██",
        "  █████▄ █████▀  █████▄ █████▄ █████▀    ██    ██  ██  ▀█▄ ██     ██  █████▄",
        "           ▄█                    ▄█",
    };

    private boolean ilkGosterim = true; // ilk açılışta ekran temizlenmesin diye
    private final TurnuvaYoneticisi yonetici;

    // Turnuva ekranları bu nesnede. Aynı Scanner verilir ki iki ayrı Scanner olmasın.
    private final TurnuvaMenusu turnuvaMenusu = new TurnuvaMenusu(GIRDI);

    // Menüyü verilen yönetici ile oluşturur.
    public Menu(TurnuvaYoneticisi yonetici) {
        if (yonetici == null) {
            throw new GecersizDegerException("Yönetici boş olamaz.");
        }
        this.yonetici = yonetici;
    }

    // Menü döngüsü. 0 seçilene kadar menüyü gösterir ve seçimi ilgili metoda yönlendirir.
    public void baslat() {
        boolean calisiyor = true;
        do {
            menuyuYazdir();
            try {
                int secim = sayiOku("Seçiminiz", 0, 13);
                switch (secim) {
                    case 1:
                        yeniTurnuva();
                        break;
                    case 2:
                        katilimciKaydet();
                        break;
                    case 3:
                        csvdenKayit();
                        break;
                    case 4:
                        katilimciGuncelleSil();
                        break;
                    case 5:
                        turnuvaMenusu.checkInVeEslestirme();
                        break;
                    case 6:
                        turnuvaMenusu.fiksturuGoruntule();
                        break;
                    case 7:
                        turnuvaMenusu.macSonucuGir();
                        break;
                    case 8:
                        turnuvaMenusu.puanTablosuGoster();
                        break;
                    case 9:
                        turnuvaMenusu.elemeAgaciniGoster();
                        break;
                    case 10:
                        katilimciAra();
                        break;
                    case 11:
                        turnuvaMenusu.turSimulasyonuBaslat();
                        break;
                    case 12:
                        discordCiktisi();
                        break;
                    case 13:
                        verileriYenidenYukle();
                        break;
                    case 0:
                        calisiyor = false;
                        break;
                    default:
                        Konsol.uyari("Geçersiz seçim."); // sayiOku aralığı kontrol etse de olsun
                }
                if (calisiyor) {
                    devamEt(); // sonuç ekranda kalsın Enter'a basınca menü gelsin
                }
            } catch (NoSuchElementException e) {
                // Girdi kapandıysa sonsuz döngüye girmeden çıkılır.
                Konsol.uyari("Girdi sona erdi, program kapatılıyor.");
                calisiyor = false;
            }
        } while (calisiyor);

        DosyaIslemleri.kaydet(yonetici);
        Konsol.basarili("Veriler kaydedildi. Görüşmek üzere!");
    }

    // Menüdeki grup başlığını mor yazar.
    private static void grupBasligi(String ad) {
        System.out.println();
        Konsol.yaz("  ── " + ad + " ──", Konsol.KALIN + Konsol.MOR);
    }

    // Menü seçeneğini numarası renkli olacak şekilde yazar.
    private static void secenek(int no, String metin) {
        System.out.printf("%s%4d%s  %s%n", Konsol.CAMGOBEGI, no, Konsol.SIFIRLA, metin);
    }

    // Kullanıcı Enter'a basana kadar bekler. Böylece sonuç menünün altında kaybolmaz.
    private static void devamEt() {
        System.out.print("\n" + Konsol.GRI + "Devam etmek için Enter'a basın..." + Konsol.SIFIRLA);
        if (GIRDI.hasNextLine()) {
            GIRDI.nextLine();
        }
    }

    // Ana menü seçeneklerini yazdırır.
    private void menuyuYazdir() {
        if (!ilkGosterim) {
            Konsol.ekraniTemizle(); // ilk açılışta yükleme mesajı görünsün diye temizlenmez
        }
        ilkGosterim = false;
        System.out.println();
        for (String satir : BASLIK_GAZI) {
            Konsol.yaz(satir, Konsol.KALIN + Konsol.MAVI);
        }
        System.out.println();
        for (String satir : BASLIK_ESLESTIRME) {
            Konsol.yaz(satir, Konsol.KALIN);
        }
        Konsol.yaz("                  Turnuva Eşleştirme ve Maç Takip Sistemi", Konsol.MAVI);

        grupBasligi("KAYIT");
        secenek(1, "Yeni turnuva oluştur");
        secenek(2, "Katılımcı kaydet (oyuncu / takım)");
        secenek(3, "CSV'den toplu kayıt");
        secenek(4, "Katılımcı güncelle / sil");
        grupBasligi("TURNUVA");
        secenek(5, "Check-in ve eşleştirme yap");
        secenek(6, "Fikstürü görüntüle");
        secenek(7, "Maç sonucu gir / hükmen");
        secenek(8, "Puan tablosu (sıralama seçimiyle)");
        secenek(9, "Eleme ağacını göster");
        grupBasligi("ARAÇLAR");
        secenek(10, "Katılımcı ara");
        secenek(11, "Tur simülasyonu başlat");
        secenek(12, "Discord çıktısı oluştur");
        secenek(13, "Verileri yeniden yükle");
        System.out.println();
        Konsol.yaz("   0  Çıkış", Konsol.KIRMIZI);
    }

    // Kullanıcıdan bilgileri alıp lig, çift devreli lig ya da eleme turnuvası oluşturur.
    private void yeniTurnuva() {
        Konsol.baslik("Yeni Turnuva");
        String ad = bosOlmayanMetinOku("Turnuva adı");

        Oyun[] oyunlar = Oyun.values();
        for (int i = 0; i < oyunlar.length; i++) {
            String tur = oyunlar[i].takimOyunuMu()
                ? oyunlar[i].getTakimBoyutu() + " kişilik takım"
                : "bireysel";
            Konsol.yaz(i + 1 + "  " + oyunlar[i] + " (" + tur + ")");
        }
        Oyun oyun = oyunlar[sayiOku("Oyun", 1, oyunlar.length) - 1];

        Konsol.yaz("1  Lig");
        Konsol.yaz("2  Çift devreli lig");
        Konsol.yaz("3  Eleme");
        int turnuvaTuru = sayiOku("Turnuva türü", 1, 3);

        MacFormati format = oyun.getVarsayilanFormat();
        if (
            !evetHayirOku(
                oyun +
                    " için varsayılan maç formatı " +
                    format +
                    ". Kullanılsın mı?"
            )
        ) {
            MacFormati[] formatlar = MacFormati.values();
            for (int i = 0; i < formatlar.length; i++) {
                Konsol.yaz(i + 1 + "  " + formatlar[i]);
            }
            format = formatlar[sayiOku("Maç formatı", 1, formatlar.length) - 1];
        }

        LocalDate kayitSon = tarihOku("Kayıt son tarihi (gg.aa.yyyy)");
        LocalDate baslangic = tarihOku("Başlangıç tarihi (gg.aa.yyyy)");
        if (baslangic.isBefore(kayitSon)) {
            // Yapıcıya gitmeden kontrol edilir böylece hatalı giriş turnuva numarası harcamaz.
            Konsol.hata("Başlangıç tarihi kayıt son tarihinden önce olamaz.");
            return;
        }
        int turArasiGun = sayiOku(
            "Turlar arası gün",
            1,
            TUR_ARASI_EN_FAZLA_GUN
        );

        try {
            Turnuva turnuva;
            if (turnuvaTuru == 1) {
                turnuva = new LigTurnuvasi(
                    ad,
                    oyun,
                    format,
                    baslangic,
                    kayitSon,
                    turArasiGun
                );
            } else if (turnuvaTuru == 2) {
                turnuva = new CiftDevreliLigTurnuvasi(
                    ad,
                    oyun,
                    format,
                    baslangic,
                    kayitSon,
                    turArasiGun
                );
            } else {
                turnuva = new EleminasyonTurnuvasi(
                    ad,
                    oyun,
                    format,
                    baslangic,
                    kayitSon,
                    turArasiGun
                );
            }
            yonetici.turnuvaEkle(turnuva);
            kaydet();
            Konsol.basarili("Turnuva oluşturuldu: " + turnuva);
        } catch (GecersizDegerException e) {
            Konsol.hata(e.getMessage());
        }
    }

    // Turnuva seçtirir. Oyun takım oyunuysa takım değilse oyuncu kaydı alır.
    private void katilimciKaydet() {
        Konsol.baslik("Katılımcı Kaydı");
        Turnuva turnuva = turnuvaSec(yonetici);
        if (turnuva == null || !kayitAcikMi(turnuva)) {
            return;
        }
        try {
            if (turnuva.getOyun().takimOyunuMu()) {
                takimKaydet(turnuva);
            } else {
                oyuncuKaydet(turnuva);
            }
            kaydet();
        } catch (
            KayitKapaliException
            | KadroGecersizException
            | GecersizDegerException e
        ) {
            Konsol.hata("Kayıt yapılamadı: " + e.getMessage());
        }
    }

    // Kayıt alınabilir mi diye bakar. Turnuva.katilimciEkle de bunu kontrol ediyor
    // ama kullanıcı 5 oyuncuyu tek tek yazdıktan sonra kayıt kapalı uyarısı almasın diye önceden bakılır.
    private boolean kayitAcikMi(Turnuva turnuva) {
        if (LocalDate.now().isAfter(turnuva.getKayitSonTarihi())) {
            Konsol.uyari(
                "Bu turnuvanın kayıtları " +
                    turnuva.getKayitSonTarihi().format(TARIH_GIRIS_BICIMI) +
                    " tarihinde kapandı."
            );
            return false;
        }
        if (!turnuva.getTurlar().isEmpty()) {
            // fikstür oluştuysa eşleştirme yapılmıştır
            Konsol.uyari("Eşleştirme yapıldığı için yeni kayıt alınmıyor.");
            return false;
        }
        return true;
    }

    // Bireysel turnuvaya oyuncu kaydeder.
    private void oyuncuKaydet(Turnuva turnuva)
        throws KayitKapaliException, KadroGecersizException
    {
        String ad = bosOlmayanMetinOku("Oyuncu adı");
        String kimlik = kimlikOku(turnuva.getOyun());
        double elo = eloOku(
            "ELO (boş bırakılırsa " + (int) Katilimci.VARSAYILAN_ELO + ")",
            Katilimci.VARSAYILAN_ELO
        );
        Oyuncu oyuncu = new Oyuncu(turnuva.getTurnuvaNo(), ad, kimlik, elo);
        yonetici.oyuncuKaydet(turnuva, oyuncu);
        Konsol.basarili("Kaydedildi: " + oyuncu);
    }

    // Takım turnuvasına takım kaydeder. Önce tüm bilgiler alınıp kontrol edilir nesneler en sonda oluşturulur.
    // Böylece yarıda kalan bir giriş kayıt numarası harcamaz.
    private void takimKaydet(Turnuva turnuva)
        throws KayitKapaliException, KadroGecersizException
    {
        String ad = bosOlmayanMetinOku("Takım adı");
        String kisaltma = kisaltmaOku();
        double elo = eloOku(
            "Takım ELO'su (boş bırakılırsa " +
                (int) Katilimci.VARSAYILAN_ELO +
                ")",
            Katilimci.VARSAYILAN_ELO
        );

        int boyut = turnuva.getOyun().getTakimBoyutu();
        String[] oyuncuAdlari = new String[boyut];
        String[] kimlikler = new String[boyut];
        for (int i = 0; i < boyut; i++) {
            Konsol.yaz(i + 1 + ". oyuncu", Konsol.KALIN);
            oyuncuAdlari[i] = bosOlmayanMetinOku("  Ad");
            kimlikler[i] = kimlikOku(turnuva.getOyun());
        }

        Takim takim = new Takim(
            turnuva.getTurnuvaNo(),
            ad,
            kisaltma,
            boyut,
            elo
        );
        for (int i = 0; i < boyut; i++) {
            takim.kadroyaEkle(
                new Oyuncu(
                    turnuva.getTurnuvaNo(),
                    oyuncuAdlari[i],
                    kimlikler[i]
                )
            );
        }
        yonetici.takimKaydet(turnuva, takim);
        Konsol.basarili("Kaydedildi: " + takim);
    }

    // Turnuvadaki bir katılımcının adını, Elosunu ya da anahtarını değiştirir veya katılımcıyı siler.
    private void katilimciGuncelleSil() {
        Konsol.baslik("Katılımcı Güncelle / Sil");
        Turnuva turnuva = turnuvaSec(yonetici);
        if (turnuva == null) {
            return;
        }
        List<Katilimci> liste = turnuva.getKatilimcilar();
        if (liste.isEmpty()) {
            Konsol.uyari("Bu turnuvada katılımcı yok.");
            return;
        }
        for (Katilimci k : liste) {
            Konsol.yaz("  " + k);
        }

        int no = sayiOku("Kayıt numarası", 1, Integer.MAX_VALUE);
        Katilimci secilen = null;
        for (Katilimci k : liste) {
            if (k.getKayitNo() == no) {
                secilen = k;
                break;
            }
        }
        if (secilen == null) {
            Konsol.hata("Bu turnuvada #" + no + " numaralı katılımcı yok.");
            return;
        }

        String anahtarAdi =
            secilen instanceof Takim ? "Kısaltmayı" : "Oyun içi kimliği";
        Konsol.yaz("1  Adı değiştir");
        Konsol.yaz("2  ELO'yu değiştir");
        Konsol.yaz("3  " + anahtarAdi + " değiştir");
        Konsol.yaz("4  Sil");
        Konsol.yaz("0  Geri");
        int islem = sayiOku("İşlem", 0, 4);

        try {
            switch (islem) {
                case 1:
                    secilen.setAd(bosOlmayanMetinOku("Yeni ad"));
                    break;
                case 2:
                    secilen.setElo(
                        eloOku(
                            "Yeni ELO (boş bırakılırsa değişmez)",
                            secilen.getElo()
                        )
                    );
                    break;
                case 3:
                    yonetici.anahtarGuncelle(
                        secilen,
                        bosOlmayanMetinOku("Yeni değer")
                    );
                    break;
                case 4:
                    if (!evetHayirOku(secilen.getAd() + " silinsin mi?")) {
                        return;
                    }
                    yonetici.katilimciSil(secilen);
                    break;
                default:
                    return; // 0 seçildiyse geri döner
            }
            kaydet();
            Konsol.basarili("İşlem tamamlandı.");
        } catch (GecersizDegerException | IllegalStateException e) {
            Konsol.hata(e.getMessage());
        }
    }

    // Google Forms'tan alınan CSV dosyasındaki takımları seçilen turnuvaya kaydeder.
    private void csvdenKayit() {
        Konsol.baslik("CSV'den Toplu Kayıt");
        Turnuva turnuva = turnuvaSec(yonetici);
        if (turnuva == null || !kayitAcikMi(turnuva)) {
            return;
        }
        if (!turnuva.getOyun().takimOyunuMu()) {
            Konsol.uyari(
                "CSV kaydı sadece takım turnuvaları için (Valorant, LoL)."
            );
            return;
        }
        String yol = metinOku(
            "CSV dosyası (boş bırakılırsa " + DosyaIslemleri.ORNEK_CSV + ")"
        );
        if (yol.isEmpty()) {
            yol = DosyaIslemleri.ORNEK_CSV;
        }
        try {
            int eklenen = DosyaIslemleri.csvdenKayit(yonetici, turnuva, yol);
            if (eklenen > 0) {
                kaydet();
            }
        } catch (FileNotFoundException e) {
            Konsol.hata("Dosya bulunamadı: " + yol);
        }
    }

    // İsimle ya da numarayla katılımcı arar veya bir turnuvanın istatistiklerini gösterir.
    private void katilimciAra() {
        Konsol.baslik("Katılımcı Ara");
        Konsol.yaz("1  Ad / kimlik / kısaltma ile ara");
        Konsol.yaz("2  Kayıt numarasıyla ara (maçlarıyla)");
        Konsol.yaz("3  Turnuva istatistikleri");
        Konsol.yaz("0  Geri");
        int secim = sayiOku("Seçim", 0, 3);
        try {
            switch (secim) {
                case 1: {
                    // String alan katilimciBul çağrılır
                    List<Katilimci> sonuc = yonetici.katilimciBul(
                        bosOlmayanMetinOku("Aranan")
                    );
                    GenelYardimci.listeYazdir(sonuc);
                    break;
                }
                case 2: {
                    // int alan katilimciBul çağrılır
                    Katilimci k = yonetici.katilimciBul(
                        sayiOku("Kayıt numarası", 1, Integer.MAX_VALUE)
                    );
                    Turnuva t = yonetici.turnuvaBul(k.getTurnuvaNo());
                    Konsol.yaz(k.toString(), Konsol.KALIN);
                    Konsol.yaz(
                        "Turnuva: " +
                            (t == null ? "#" + k.getTurnuvaNo() : t.getAd())
                    );
                    List<Mac> maclar = yonetici.katilimcininMaclari(k);
                    if (maclar.isEmpty()) {
                        Konsol.yaz("Henüz maçı yok.");
                    }
                    for (Mac m : maclar) {
                        Konsol.yaz("  " + m);
                    }
                    break;
                }
                case 3:
                    istatistikleriGoster();
                    break;
                default:
                    break; // 0 seçildiyse geri döner
            }
        } catch (KatilimciBulunamadiException | GecersizDegerException e) {
            Konsol.uyari(e.getMessage());
        }
    }

    // Seçilen turnuvanın özet istatistiklerini gösterir. Generic metotlar ve Stream burada kullanılıyor.
    private void istatistikleriGoster() {
        Turnuva turnuva = turnuvaSec(yonetici);
        if (turnuva == null) {
            return;
        }
        List<Katilimci> katilimcilar = turnuva.getKatilimcilar();
        if (katilimcilar.isEmpty()) {
            Konsol.uyari("Bu turnuvada katılımcı yok.");
            return;
        }
        List<Double> elolar = katilimcilar
            .stream()
            .map(Katilimci::getElo)
            .collect(Collectors.toList());
        List<Mac> maclar = TurnuvaYoneticisi.turnuvaninMaclari(turnuva);
        long oynanmamis = maclar
            .stream()
            .filter(
                m ->
                    m.getDurum() == MacDurumu.PLANLANDI ||
                    m.getDurum() == MacDurumu.OYNANIYOR
            )
            .count();
        Katilimci enYuksek = GenelYardimci.enOndeki(katilimcilar); // doğal sıralama ELO'ya göre yüksekten düşüğe

        Konsol.yaz(turnuva.toString(), Konsol.KALIN);
        Konsol.yaz(
            "Katılımcı sayısı : " + GenelYardimci.elemanSayisi(katilimcilar)
        );
        Konsol.yaz(
            String.format(
                Locale.ROOT,
                "ELO ortalaması   : %.1f",
                GenelYardimci.ortalama(elolar)
            )
        );
        Konsol.yaz(
            "En yüksek ELO    : " +
                enYuksek.getAd() +
                " (" +
                (int) Math.round(enYuksek.getElo()) +
                ")"
        );
        Konsol.yaz(
            "Maç sayısı       : " +
                GenelYardimci.elemanSayisi(maclar) +
                " (" +
                oynanmamis +
                " oynanmadı)"
        );
        if (turnuva.bittiMi()) {
            Katilimci sampiyon = turnuva.sampiyon();
            Konsol.yaz(
                "Şampiyon         : " +
                    (sampiyon == null ? "-" : sampiyon.getAd()),
                Konsol.YESIL
            );
        }
    }

    // Seçilen turun ya da tüm fikstürün Discord metnini dosyaya yazar.
    private void discordCiktisi() {
        Konsol.baslik("Discord Çıktısı");
        Turnuva turnuva = turnuvaSec(yonetici);
        if (turnuva == null) {
            return;
        }
        if (turnuva.getTurlar().isEmpty()) {
            Konsol.uyari("Bu turnuvada henüz eşleştirme yapılmadı.");
            return;
        }
        int sonTur = turnuva.getTurlar().lastKey();
        int turNo = sayiOku(
            "Tur numarası (0 = tüm fikstür, 1-" + sonTur + ")",
            0,
            sonTur
        );
        try {
            String metin = DosyaIslemleri.discordCiktisiYaz(turnuva, turNo);
            Konsol.yaz(metin);
            Konsol.basarili("Yazıldı: " + DosyaIslemleri.DISCORD_DOSYASI);
        } catch (IOException e) {
            Konsol.hata("Dosya yazılamadı: " + e.getMessage());
        } catch (GecersizDegerException e) {
            Konsol.uyari(e.getMessage());
        }
    }

    // Bellekteki verileri silip dosyadan tekrar okur.
    private void verileriYenidenYukle() {
        if (
            !evetHayirOku(
                "Bellekteki veriler silinip " +
                    DosyaIslemleri.VERI_DOSYASI +
                    " yeniden okunsun mu?"
            )
        ) {
            return;
        }
        yonetici.temizle();
        DosyaIslemleri.yukle(yonetici);
    }

    // Veriyi değiştiren her işlemden sonra çağrılır.
    private void kaydet() {
        DosyaIslemleri.kaydet(yonetici);
    }

    // Turnuvaları listeler ve numarasıyla birini seçtirir.
    // Turnuva yoksa ya da numara bulunamazsa null döndürür.
    static Turnuva turnuvaSec(TurnuvaYoneticisi yonetici) {
        List<Turnuva> turnuvalar = yonetici.getTurnuvalar();
        if (turnuvalar.isEmpty()) {
            Konsol.uyari("Henüz turnuva yok, önce 1 ile turnuva oluşturun.");
            return null;
        }
        for (Turnuva t : turnuvalar) {
            Konsol.yaz("  " + t);
        }
        int no = sayiOku("Turnuva numarası", 1, Integer.MAX_VALUE);
        Turnuva secilen = yonetici.turnuvaBul(no);
        if (secilen == null) {
            Konsol.hata(no + " numaralı turnuva yok.");
        }
        return secilen;
    }

    // Mesajı yazar ve bir satır okur. Baştaki ve sondaki boşluklar silinir.
    // Mesaj zaten ":" ile bitiyorsa tekrar eklenmez.
    // Girdi kapandıysa hata fırlatır baslat() bunu yakalayıp programı kapatır.
    static String metinOku(String mesaj) {
        String istem = mesaj.trim();
        if (!istem.endsWith(":")) {
            istem += ":";
        }
        System.out.print(Konsol.KALIN + Konsol.CAMGOBEGI + istem + Konsol.SIFIRLA + " ");
        if (!GIRDI.hasNextLine()) {
            throw new NoSuchElementException("Girdi akışı kapandı.");
        }
        return GIRDI.nextLine().trim();
    }

    // Boş olmayan bir metin girilene kadar tekrar sorar.
    static String bosOlmayanMetinOku(String mesaj) {
        String girdi = metinOku(mesaj);
        while (girdi.isEmpty()) {
            Konsol.uyari("Boş bırakılamaz.");
            girdi = metinOku(mesaj);
        }
        return girdi;
    }

    // min ile max arasında bir tam sayı girilene kadar tekrar sorar.
    static int sayiOku(String mesaj, int min, int max) {
        while (true) {
            String girdi = metinOku(mesaj);
            try {
                int sayi = Integer.parseInt(girdi);
                if (sayi >= min && sayi <= max) {
                    return sayi;
                } else if (max == Integer.MAX_VALUE) {
                    Konsol.uyari("En az " + min + " olmalı.");
                } else {
                    Konsol.uyari(
                        min + " ile " + max + " arasında bir sayı girin."
                    );
                }
            } catch (NumberFormatException e) {
                Konsol.uyari("Lütfen sayı girin.");
            }
        }
    }

    // E ya da H girilene kadar tekrar sorar.
    // Mesajda (e/h) zaten yazıyorsa tekrar eklenmez (TurnuvaMenusu "(E/H)" yazıyor).
    static boolean evetHayirOku(String mesaj) {
        if (!mesaj.toLowerCase(Locale.ROOT).contains("(e/h)")) {
            mesaj += " (e/h)";
        }
        while (true) {
            String girdi = metinOku(mesaj);
            if (girdi.isEmpty()) {
                // boş metinde charAt(0) hata fırlatırdı
                Konsol.uyari("E ya da H girin.");
                continue;
            }
            char cevap = girdi.toLowerCase(Locale.ROOT).charAt(0);
            if (cevap == 'e') {
                return true;
            }
            if (cevap == 'h') {
                return false;
            }
            Konsol.uyari("E ya da H girin.");
        }
    }

    // gg.aa.yyyy biçiminde geçerli bir tarih girilene kadar tekrar sorar.
    static LocalDate tarihOku(String mesaj) {
        while (true) {
            try {
                return LocalDate.parse(metinOku(mesaj), TARIH_GIRIS_BICIMI);
            } catch (DateTimeParseException e) {
                Konsol.uyari(
                    "Tarih gg.aa.yyyy biçiminde olmalı. Örnek: 20.07.1982"
                );
            }
        }
    }

    // Elo okur. Boş bırakılırsa varsayılan değeri döndürür aralık dışındaysa tekrar sorar.
    static double eloOku(String mesaj, double varsayilan) {
        while (true) {
            String girdi = metinOku(mesaj);
            if (girdi.isEmpty()) {
                return varsayilan;
            }
            try {
                double elo = Double.parseDouble(girdi.replace(',', '.')); // 1250,5 de kabul edilsin diye
                if (
                    elo >= Katilimci.EN_DUSUK_ELO &&
                    elo <= Katilimci.EN_YUKSEK_ELO
                ) {
                    return elo;
                }
                Konsol.uyari(
                    "ELO " +
                        (int) Katilimci.EN_DUSUK_ELO +
                        "-" +
                        (int) Katilimci.EN_YUKSEK_ELO +
                        " arasında olmalı."
                );
            } catch (NumberFormatException e) {
                Konsol.uyari("Lütfen sayı girin.");
            }
        }
    }

    // Oyuna uygun oyun içi kimlik okur. Valorant ve Lol için Riot ID (Ad#TAG) diğerleri için kullanıcı adı.
    // Oyuncu.oyunIciIdDogrula static olduğu için nesne oluşturmadan kontrol edilebiliyor.
    private static String kimlikOku(Oyun oyun) {
        String mesaj = oyun.riotIdGerekirMi()
            ? "  Riot ID (Ad#TAG)"
            : "  Kullanıcı adı";
        while (true) {
            try {
                String kimlik = Oyuncu.oyunIciIdDogrula(
                    bosOlmayanMetinOku(mesaj)
                );
                if (
                    oyun.riotIdGerekirMi() &&
                    kimlik.indexOf(Oyuncu.RIOT_AYIRICI) < 0
                ) {
                    Konsol.uyari(
                        oyun + " için Riot ID gerekli. Örnek: Batu#TR1"
                    );
                    continue;
                }
                return kimlik;
            } catch (GecersizDegerException e) {
                Konsol.uyari(e.getMessage());
            }
        }
    }

    // Geçerli bir takım kısaltması girilene kadar tekrar sorar.
    private static String kisaltmaOku() {
        while (true) {
            try {
                return Takim.kisaltmaDogrula(
                    bosOlmayanMetinOku("Kısaltma (2-5 karakter, örnek GZU)")
                );
            } catch (GecersizDegerException e) {
                Konsol.uyari(e.getMessage());
            }
        }
    }
}
