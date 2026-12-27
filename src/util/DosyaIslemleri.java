package util;

import exception.GecersizDegerException;
import exception.GecersizSkorException;
import exception.KadroGecersizException;
import exception.KatilimciBulunamadiException;
import exception.KayitKapaliException;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Scanner;
import model.EleminasyonTurnuvasi;
import model.Katilimci;
import model.Kaydedilebilir;
import model.Mac;
import model.MacDurumu;
import model.Oyun;
import model.Oyuncu;
import model.Takim;
import model.Turnuva;
import service.TurnuvaYoneticisi;

public final class DosyaIslemleri {

    public static final String VERI_KLASORU = "data";
    public static final String VERI_DOSYASI =
        VERI_KLASORU + File.separator + "veriler.txt";
    public static final String ORNEK_CSV =
        VERI_KLASORU + File.separator + "kayit_ornek.csv";
    public static final String DISCORD_DOSYASI =
        VERI_KLASORU + File.separator + "discord_cikti.txt";

    // Discord çıktısındaki tarih.
    private static final DateTimeFormatter DISCORD_TARIHI =
        DateTimeFormatter.ofPattern(
            "dd.MM.yyyy EEEE",
            Locale.forLanguageTag("tr-TR")
        );

    // Nesne oluşturulmasın diye private yapıcı tanımlanıyor.
    private DosyaIslemleri() {}

    // Bir nesneyi tek satır olarak yazar.
    private static void satirYaz(
        BufferedWriter yazici,
        Kaydedilebilir nesne
    ) throws IOException {
        if (!nesne.kaydaHazirMi()) {
            return; // eksik alanlı nesne dosyayı bozmasın diye
        }
        yazici.write(nesne.dosyaSatirinaDonustur());
        yazici.newLine();
    }

    // Satırdaki turnuva numarasının turnuvasını bulur.
    private static Turnuva turnuvayiBul(
        TurnuvaYoneticisi yonetici,
        String turnuvaNoAlani
    ) {
        int turnuvaNo = Integer.parseInt(turnuvaNoAlani.trim());
        Turnuva t = yonetici.turnuvaBul(turnuvaNo);
        if (t == null) {
            throw new GecersizDegerException(
                "Turnuva #" + turnuvaNo + " bulunamadı."
            );
        }
        return t;
    }

    // Maç satırındaki taraf numarası okunan bir katılımcıya ait mi? 0 bay demektir.
    private static void tarafVarMi(
        Map<Integer, Katilimci> katilimcilar,
        String noAlani
    ) {
        int no = Integer.parseInt(noAlani.trim());
        if (no != 0 && !katilimcilar.containsKey(no)) {
            throw new KatilimciBulunamadiException(
                "Maçtaki #" + no + " numaralı katılımcı dosyada yok."
            );
        }
    }

    // Yöneticiyi parametre olarak almadan kaydeder tek yönetici nesnesini kendisi bulur.
    // Böylece diğer sınıflar sadece DosyaIslemleri.kaydet() yazarak kayıt yapabilir.
    public static boolean kaydet() {
        return kaydet(TurnuvaYoneticisi.getInstance());
    }

    // Tüm veriyi dosyaya yazar. Sırasıyla turnuva, oyuncu, takım ve maç şeklinde yazar.
    public static synchronized boolean kaydet(TurnuvaYoneticisi yonetici) {
        File klasor = new File(VERI_KLASORU);
        if (!klasor.exists() && !klasor.mkdirs()) {
            Konsol.hata(
                "'" +
                    VERI_KLASORU +
                    "' klasörü oluşturulamadı, veriler kaydedilemedi."
            );
            return false;
        }
        // Hata olsa da dosya kapanır.
        try (
            BufferedWriter yazici = new BufferedWriter(
                new FileWriter(VERI_DOSYASI, StandardCharsets.UTF_8)
            )
        ) {
            for (Turnuva t : yonetici.getTurnuvalar()) {
                satirYaz(yazici, t);
            }
            for (Oyuncu o : yonetici.getOyuncular().hepsi()) {
                satirYaz(yazici, o);
            }
            for (Takim t : yonetici.getTakimlar().hepsi()) {
                satirYaz(yazici, t);
            }
            for (Turnuva t : yonetici.getTurnuvalar()) {
                for (Mac m : TurnuvaYoneticisi.turnuvaninMaclari(t)) {
                    satirYaz(yazici, m);
                }
            }
            return true;
        } catch (IOException e) {
            Konsol.hata("Veriler kaydedilemedi: " + e.getMessage());
            return false;
        }
    }

    // Dosyadaki verileri yöneticiye yükler. Program açılışında ve yeniden yükle seçeneğinde çağrılır.
    // Bozuk satır atlanır kalan satırlar okunmaya devam eder.
    public static synchronized void yukle(TurnuvaYoneticisi yonetici) {
        // kayıt no -> katılımcı kadro ve maçlar için.
        Map<Integer, Katilimci> katilimcilar = new HashMap<>();
        int satirNo = 0;
        int okunan = 0;
        int atlanan = 0;
        int enBuyukTurnuvaNo = 0;
        int enBuyukKayitNo = 0;
        int enBuyukMacNo = 0;

        try (
            BufferedReader okuyucu = new BufferedReader(
                new FileReader(VERI_DOSYASI, StandardCharsets.UTF_8)
            )
        ) {
            String satir;
            while ((satir = okuyucu.readLine()) != null) {
                satirNo++;
                if (satir.isBlank()) {
                    continue;
                }
                // -1 sondaki boş alanlar (boş kadro, sonuçsuz maç) kaybolmasın.
                String[] alanlar = satir.split(";", -1);
                try {
                    switch (alanlar[0].trim()) {
                        case "TURNUVA": {
                            Turnuva t = Turnuva.satirdanOlustur(alanlar);
                            yonetici.turnuvaEkle(t);
                            enBuyukTurnuvaNo = Math.max(
                                enBuyukTurnuvaNo,
                                t.getTurnuvaNo()
                            );
                            break;
                        }
                        case "OYUNCU": {
                            Oyuncu o = Oyuncu.satirdanOlustur(alanlar);
                            yonetici.kayittanOyuncuEkle(o);
                            katilimcilar.put(o.getKayitNo(), o);
                            enBuyukKayitNo = Math.max(
                                enBuyukKayitNo,
                                o.getKayitNo()
                            );
                            break;
                        }
                        case "TAKIM": {
                            Turnuva t = turnuvayiBul(yonetici, alanlar[2]);
                            Takim takim = Takim.satirdanOlustur(
                                alanlar,
                                katilimcilar,
                                t.getOyun()
                            );
                            yonetici.kayittanTakimEkle(takim);
                            katilimcilar.put(takim.getKayitNo(), takim);
                            enBuyukKayitNo = Math.max(
                                enBuyukKayitNo,
                                takim.getKayitNo()
                            );
                            break;
                        }
                        case "MAC": {
                            // Mac.satirdanOlustur bulunamayan ikinci tarafı bay sayardı bu yüzden önce kontrol edilir.
                            tarafVarMi(katilimcilar, alanlar[3]);
                            tarafVarMi(katilimcilar, alanlar[4]);
                            Mac m = Mac.satirdanOlustur(alanlar, katilimcilar);
                            yonetici.kayittanMacEkle(m);
                            enBuyukMacNo = Math.max(enBuyukMacNo, m.getMacNo());
                            break;
                        }
                        default:
                            throw new GecersizDegerException(
                                "Bilinmeyen satır türü: " + alanlar[0]
                            );
                    }
                    okunan++;
                } catch (NumberFormatException | DateTimeParseException e) {
                    atlanan++;
                    Konsol.uyari(
                        "Satır " +
                            satirNo +
                            " atlandı, sayı ya da tarih bozuk: " +
                            e.getMessage()
                    );
                } catch (
                    KadroGecersizException
                    | GecersizDegerException
                    | GecersizSkorException
                    | KatilimciBulunamadiException e
                ) {
                    atlanan++;
                    Konsol.uyari(
                        "Satır " + satirNo + " atlandı: " + e.getMessage()
                    );
                } catch (
                    IllegalArgumentException
                    | ArrayIndexOutOfBoundsException e
                ) {
                    // IllegalArgumentException = Oyun.valueOf("FIFA") gibi bilinmeyen enum adı verilirse
                    atlanan++;
                    Konsol.uyari(
                        "Satır " +
                            satirNo +
                            " atlandı, alan eksik ya da geçersiz: " +
                            e.getMessage()
                    );
                }
            }
        } catch (FileNotFoundException e) {
            // FileNotFoundException, IOException'ın alt sınıfı özel olan önce yakalanmalı.
            Konsol.uyari(
                "İlk açılış, boş veriyle başlanıyor (" +
                    VERI_DOSYASI +
                    " bulunamadı)"
            );
            return;
        } catch (IOException e) {
            Konsol.hata("Veriler okunamadı: " + e.getMessage());
        } finally {
            // Dosya yarıda kesilse de o ana kadar okunanların numaraları korunur.
            // Sayaçlar en büyük numaraya çekilmezse yeni kayıtlar eski numaralarla çakışır.
            Turnuva.sayaciGuncelle(enBuyukTurnuvaNo);
            Katilimci.sayaciGuncelle(enBuyukKayitNo);
            Mac.sayaciGuncelle(enBuyukMacNo);
            yonetici.maclariIndeksle();
        }

        String ozet = okunan + " kayıt yüklendi";
        if (atlanan > 0) {
            ozet += ", " + atlanan + " satır hatalı olduğu için atlandı";
        }
        Konsol.basarili(ozet + ".");
    }

    // CSV satırından takım ve kadro oluşturur.
    // Kimlik ve kısaltma önceden kontrol edilir böylece hatalı satır işlenmez.
    private static Takim csvSatirindanTakim(
        String[] alanlar,
        Turnuva turnuva,
        int boyut
    ) throws KadroGecersizException {
        if (alanlar.length < 3 + boyut) {
            throw new GecersizDegerException(
                "eksik alan, " + boyut + " oyuncu bekleniyordu."
            );
        }
        String kisaltma = Takim.kisaltmaDogrula(alanlar[2]);
        String[] kimlikler = new String[boyut];
        for (int i = 0; i < boyut; i++) {
            kimlikler[i] = Oyuncu.oyunIciIdDogrula(alanlar[3 + i]);
            if (
                turnuva.getOyun().riotIdGerekirMi() &&
                kimlikler[i].indexOf(Oyuncu.RIOT_AYIRICI) < 0
            ) {
                throw new GecersizDegerException(
                    "Riot ID değil: " + kimlikler[i]
                );
            }
        }

        Takim takim = new Takim(
            turnuva.getTurnuvaNo(),
            alanlar[1],
            kisaltma,
            turnuva.getOyun()
        );
        for (String kimlik : kimlikler) {
            int ayirici = kimlik.indexOf(Oyuncu.RIOT_AYIRICI);
            String oyuncuAdi =
                // "Batu#TR1" halinden "Batu" haline getirir.
                ayirici < 0 ? kimlik : kimlik.substring(0, ayirici);
            takim.kadroyaEkle(
                new Oyuncu(turnuva.getTurnuvaNo(), oyuncuAdi, kimlik)
            );
        }
        return takim;
    }

    public static int csvdenKayit(
        TurnuvaYoneticisi yonetici,
        Turnuva turnuva,
        String yol
    ) throws FileNotFoundException {
        Oyun oyun = turnuva.getOyun();
        int boyut = oyun.getTakimBoyutu();
        int eklenen = 0;
        int hatali = 0;
        int satirNo = 1;

        try (Scanner okuyucu = new Scanner(new File(yol), "UTF-8")) {
            if (okuyucu.hasNextLine()) {
                okuyucu.nextLine(); // başlık satırı
            }
            // hasNextLine = satır kalmadıysa nextLine NoSuchElementException fırlatırdı
            while (okuyucu.hasNextLine()) {
                String satir = okuyucu.nextLine();
                satirNo++;
                if (satir.trim().isEmpty()) {
                    continue;
                }
                String[] alanlar = satir.split(",");
                for (int i = 0; i < alanlar.length; i++) {
                    alanlar[i] = alanlar[i].replace("\"", "").trim(); // Forms alanları tırnaklayabilir
                }
                try {
                    Takim takim = csvSatirindanTakim(alanlar, turnuva, boyut);
                    yonetici.takimKaydet(turnuva, takim);
                    eklenen++;
                } catch (KadroGecersizException | GecersizDegerException e) {
                    hatali++;
                    Konsol.uyari(
                        "Satır " + satirNo + " atlandı: " + e.getMessage()
                    );
                } catch (KayitKapaliException e) {
                    // Kayıt kapandıysa sonraki satırlar da kaydedilemez okumaya devam etmeye gerek yok.
                    Konsol.hata(e.getMessage());
                    break;
                }
            }
        }

        String ozet = eklenen + " kayıt eklendi";
        if (hatali > 0) {
            ozet += ", " + hatali + " satır hatalı.";
        }
        Konsol.basarili(ozet + ".");
        return eklenen;
    }

    // Discord'da kalın yazılan kısa ad. Takımsa kısa ad, oyuncu ise direkt adı.
    private static String kalin(Katilimci k) {
        String ad = k instanceof Takim ? ((Takim) k).getKisaltma() : k.getAd();
        return "**" + ad + "**";
    }

    // Tek bir turun Discord metni.
    private static String discordTuru(Turnuva turnuva, int turNo) {
        List<Mac> maclar = turnuva.getTurlar().get(turNo);
        if (maclar == null || maclar.isEmpty()) {
            throw new GecersizDegerException(
                "Bu turnuvada " + turNo + ". tur yok."
            );
        }

        String turAdi = "Tur " + turNo;
        if (turnuva instanceof EleminasyonTurnuvasi) {
            EleminasyonTurnuvasi eleme = (EleminasyonTurnuvasi) turnuva;
            if (eleme.getAgac() == null) {
                // dosyadan yüklendiyse ağaç henüz kurulmamış olabilir
                eleme.agaciYenidenKur();
            }
            turAdi = eleme.turAdiGetir(turNo - 1);
        }

        StringBuilder sb = new StringBuilder();
        sb.append("**🏆 ")
            .append(turnuva.getAd())
            .append(" — ")
            .append(turAdi)
            .append("**\n");
        sb.append("📅 ")
            .append(maclar.get(0).getMacGunu().format(DISCORD_TARIHI))
            .append('\n');
        for (Mac m : maclar) {
            sb.append("> ");
            if (m.getTaraf2() == null) {
                sb.append(kalin(m.getTaraf1())).append(" — BAY");
            } else if (m.getDurum() == MacDurumu.PLANLANDI) {
                sb.append(kalin(m.getTaraf1()))
                    .append(" vs ")
                    .append(kalin(m.getTaraf2()))
                    .append(" (")
                    .append(m.getFormat())
                    .append(") — oynanmadı");
            } else {
                sb.append(kalin(m.getTaraf1()))
                    .append(' ')
                    .append(m.taraf1GalibiyetSayisi())
                    .append(" - ")
                    .append(m.taraf2GalibiyetSayisi())
                    .append(' ')
                    .append(kalin(m.getTaraf2()))
                    .append(" (")
                    .append(m.getFormat())
                    .append(')');
                if (m.getDurum() == MacDurumu.HUKMEN) {
                    sb.append(" -- hükmen");
                } else if (m.getDurum() == MacDurumu.OYNANIYOR) {
                    sb.append(" -- devam ediyor");
                }
            }
            sb.append('\n');
        }
        return sb.toString();
    }

    // Turnuvanın bir turunu Discord markdown biçiminde discord_cikti.txt dosyasına yazar.
    // turNo = 0 ise tüm turları yazar.
    public static String discordCiktisiYaz(
        Turnuva turnuva,
        int turNo
    ) throws IOException {
        StringBuilder sb = new StringBuilder();
        if (turNo == 0) {
            for (Integer tur : turnuva.getTurlar().keySet()) {
                sb.append(discordTuru(turnuva, tur)).append('\n');
            }
        } else {
            sb.append(discordTuru(turnuva, turNo));
        }
        String metin = sb.toString();

        new File(VERI_KLASORU).mkdirs();
        try (
            BufferedWriter yazici = new BufferedWriter(
                new FileWriter(DISCORD_DOSYASI, StandardCharsets.UTF_8)
            )
        ) {
            yazici.write(metin);
        }
        return metin;
    }
}
