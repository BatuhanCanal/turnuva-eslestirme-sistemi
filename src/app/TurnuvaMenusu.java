package app;

import exception.GecersizDegerException;
import exception.GecersizSkorException;
import model.EleminasyonTurnuvasi;
import model.Katilimci;
import model.Mac;
import model.MacDurumu;
import model.Oyun;
import model.OyunSonucu;
import model.Turnuva;
import service.PuanTablosu;
import service.SimulasyonThread;
import service.TurnuvaYoneticisi;
import util.DosyaIslemleri;
import util.Konsol;
import util.Siralayicilar;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Scanner;

// ana menudeki turnuva ve mac ekranlari burda duruyor (menu 5, 6, 7, 8, 9 ve 11)
// Menu sinifiyla ayni dosyada cakismayalim diye bunlari ayri sinifa aldik
public class TurnuvaMenusu {

    private static final DateTimeFormatter TARIH_FORMATI =
            DateTimeFormatter.ofPattern("dd.MM.yyyy EEEE", Locale.forLanguageTag("tr-TR"));

    private final PuanTablosu puanTablosu = new PuanTablosu();
    private final Scanner scanner;

    // ana menudeki tek Scanner nesnesini burda ortak kullaniyoz
    public TurnuvaMenusu(Scanner scanner) {
        this.scanner = scanner;
    }

    // kayitli turnuvalari listeleyip kullaniciya birini sectiriyor
    private Turnuva turnuvaSec() {
        List<Turnuva> turnuvalar = TurnuvaYoneticisi.getInstance().getTurnuvalar();
        if (turnuvalar.isEmpty()) {
            Konsol.uyari("Kayıtlı turnuva yok. Önce yeni bir turnuva oluşturun.");
            return null;
        }
        Konsol.baslik("TURNUVALAR");
        for (int i = 0; i < turnuvalar.size(); i++) {
            System.out.println((i + 1) + ") " + turnuvalar.get(i));
        }
        int secim = Menu.sayiOku("Turnuva seçin (0: İptal): ", 0, turnuvalar.size());
        if (secim == 0) {
            return null;
        }
        return turnuvalar.get(secim - 1);
    }

    // menu 5: katilimcilara check-in yaptirip ardindan eslestirme olusturuyo
    public void checkInVeEslestirme() {
        Turnuva turnuva = turnuvaSec();
        if (turnuva == null) {
            return;
        }
        List<Katilimci> katilimcilar = turnuva.getKatilimcilar();
        if (katilimcilar.isEmpty()) {
            Konsol.uyari("Bu turnuvada henüz katılımcı yok.");
            return;
        }

        Konsol.baslik("CHECK-IN — " + turnuva.getAd());
        for (int i = 0; i < katilimcilar.size(); i++) {
            Katilimci k = katilimcilar.get(i);
            String durum = k.isCheckInYapti() ? "[HAZIR]" : "[BEKLİYOR]";
            Konsol.yaz(Konsol.durumRenklendir((i + 1) + ") " + k.getAd() + " " + durum));
        }

        if (Menu.evetHayirOku("Tüm katılımcılar için toplu check-in yapılsın mı? (E/H): ")) {
            for (Katilimci k : katilimcilar) {
                k.setCheckInYapti(true);
            }
            Konsol.basarili("Tüm katılımcılar check-in yaptı.");
            DosyaIslemleri.kaydet();
        } else {
            int sec = Menu.sayiOku("Check-in yapacak katılımcı no (0: Geç): ", 0, katilimcilar.size());
            if (sec > 0) {
                Katilimci secilen = katilimcilar.get(sec - 1);
                secilen.setCheckInYapti(true);
                Konsol.basarili(secilen.getAd() + " check-in yaptı.");
                DosyaIslemleri.kaydet();
            }
        }

        if (Menu.evetHayirOku("Eşleştirme oluşturulsun mu? (E/H): ")) {
            List<Mac> olusanlar;
            if (turnuva.getTurlar().isEmpty()) {
                olusanlar = turnuva.eslesmeOlustur();
            } else {
                olusanlar = turnuva.sonrakiTuruOlustur();
            }
            if (olusanlar.isEmpty()) {
                Konsol.uyari("Yeni eşleştirme oluşturulamadı (en az 2 check-in yapmış katılımcı gerekir veya önceki tur bitmedi).");
            } else {
                Konsol.basarili(olusanlar.size() + " maç oluşturuldu.");
                DosyaIslemleri.kaydet();
            }
        }
    }

    // menu 6: turlari entrySet ile gezip fiksturu ve gunu gecmis maclari gosteriyo
    public void fiksturuGoruntule() {
        Turnuva turnuva = turnuvaSec();
        if (turnuva == null) {
            return;
        }
        if (turnuva.getTurlar().isEmpty()) {
            Konsol.uyari("Bu turnuva için henüz fikstür oluşturulmadı.");
            return;
        }

        Konsol.baslik("FİKSTÜR — " + turnuva.getAd());
        LocalDate bugun = LocalDate.now();
        int gecmisSayisi = 0;

        for (Map.Entry<Integer, List<Mac>> girdi : turnuva.getTurlar().entrySet()) {
            int turNo = girdi.getKey();
            List<Mac> maclar = girdi.getValue();
            String tarih = maclar.isEmpty() ? "" : " (" + TARIH_FORMATI.format(maclar.get(0).getMacGunu()) + ")";
            Konsol.baslik("Tur " + turNo + tarih);

            for (Mac m : maclar) {
                String gecmisEtiket = "";
                // gunu gecmis ama hala bitmemis maclari isaretliyoz
                if (m.getMacGunu().isBefore(bugun)
                        && m.getDurum() != MacDurumu.OYNANDI
                        && m.getDurum() != MacDurumu.HUKMEN) {
                    gecmisEtiket = " [GÜNÜ GEÇTİ!]";
                    gecmisSayisi++;
                }
                if (m.getTaraf2() == null) {
                    Konsol.yaz(Konsol.durumRenklendir("  #" + m.getMacNo() + " " + m.getTaraf1().getAd() + " — BAY"));
                } else if (m.getDurum() == MacDurumu.OYNANDI || m.getDurum() == MacDurumu.HUKMEN) {
                    Konsol.yaz(Konsol.durumRenklendir("  #" + m.getMacNo() + " " + m.getTaraf1().getAd() + " "
                            + m.taraf1GalibiyetSayisi() + " - " + m.taraf2GalibiyetSayisi()
                            + " " + m.getTaraf2().getAd() + " [" + m.getDurum() + "]"));
                } else {
                    Konsol.yaz(Konsol.durumRenklendir("  #" + m.getMacNo() + " " + m.getTaraf1().getAd()
                            + " vs " + m.getTaraf2().getAd() + " [" + m.getDurum() + "]" + gecmisEtiket));
                }
            }
        }

        if (gecmisSayisi > 0) {
            Konsol.uyari("Günü geçmiş ama oynanmamış " + gecmisSayisi + " maç var.");
        }
    }

    // menu 7: oynanmamis mactan birini secip seri skoru ya da hukmen galibiyet giriyo
    public void macSonucuGir() {
        Turnuva turnuva = turnuvaSec();
        if (turnuva == null) {
            return;
        }

        List<Mac> bekleyenler = new ArrayList<>();
        for (List<Mac> turMaclari : turnuva.getTurlar().values()) {
            for (Mac m : turMaclari) {
                if (m.getTaraf2() != null
                        && m.getDurum() != MacDurumu.OYNANDI
                        && m.getDurum() != MacDurumu.HUKMEN) {
                    bekleyenler.add(m);
                }
            }
        }
        if (bekleyenler.isEmpty()) {
            Konsol.uyari("Sonuç girilecek oynanmamış maç bulunamadı.");
            return;
        }

        Konsol.baslik("OYNANMAMIŞ MAÇLAR — " + turnuva.getAd());
        for (int i = 0; i < bekleyenler.size(); i++) {
            Konsol.yaz(Konsol.durumRenklendir((i + 1) + ") " + bekleyenler.get(i)));
        }
        int secim = Menu.sayiOku("Maç seçin (0: İptal): ", 0, bekleyenler.size());
        if (secim == 0) {
            return;
        }
        Mac mac = bekleyenler.get(secim - 1);

        System.out.println("1) Normal skor gir");
        System.out.println("2) Hükmen galibiyet ver");
        int islem = Menu.sayiOku("Seçim: ", 1, 2);

        if (islem == 2) {
            System.out.println("1) " + mac.getTaraf1().getAd());
            System.out.println("2) " + mac.getTaraf2().getAd());
            int kazananSec = Menu.sayiOku("Hükmen kazanan taraf: ", 1, 2);
            Katilimci kazanan = (kazananSec == 1) ? mac.getTaraf1() : mac.getTaraf2();
            try {
                mac.hukmenVer(kazanan);
                turnuva.sonucuIsle(mac);
                Konsol.basarili("Hükmen galibiyet işlendi: " + kazanan.getAd());
                DosyaIslemleri.kaydet();
            } catch (GecersizDegerException e) {
                Konsol.hata(e.getMessage());
            }
            return;
        }

        // normal seri girisi seri bitene kadar her oyunu tek tek soruyor
        Konsol.baslik(mac.getTaraf1().getAd() + " vs " + mac.getTaraf2().getAd()
                + " (" + mac.getFormat() + ")");
        while (!mac.seriBittiMi()) {
            int oyunNo = mac.getOyunlar().size() + 1;
            System.out.println("--- Oyun " + oyunNo + " ---");
            try {
                long skor1;
                long skor2;
                if (turnuva.getOyun() == Oyun.VALORANT) {
                    // valorant round skorunu short alip long a aktariyoz (implicit donusum)
                    System.out.print(mac.getTaraf1().getAd() + " round skoru: ");
                    short r1 = Short.parseShort(scanner.nextLine().trim());
                    System.out.print(mac.getTaraf2().getAd() + " round skoru: ");
                    short r2 = Short.parseShort(scanner.nextLine().trim());
                    skor1 = r1;
                    skor2 = r2;
                } else {
                    System.out.print(mac.getTaraf1().getAd() + " skoru: ");
                    skor1 = Long.parseLong(scanner.nextLine().trim());
                    System.out.print(mac.getTaraf2().getAd() + " skoru: ");
                    skor2 = Long.parseLong(scanner.nextLine().trim());
                }
                System.out.print("Açıklama / Harita (isteğe bağlı, Enter ile geç): ");
                String aciklama = scanner.nextLine().trim();

                mac.sonucGir(new OyunSonucu(oyunNo, skor1, skor2, aciklama));
                System.out.println("Güncel seri: " + mac.taraf1GalibiyetSayisi()
                        + " - " + mac.taraf2GalibiyetSayisi());
            } catch (NumberFormatException e) {
                Konsol.hata("Lütfen geçerli bir sayı girin.");
            } catch (GecersizSkorException e) {
                Konsol.hata("Geçersiz skor: " + e.getMessage());
            } catch (GecersizDegerException e) {
                Konsol.hata("Geçersiz değer: " + e.getMessage());
            }
        }

        turnuva.sonucuIsle(mac);
        Konsol.basarili("Seri tamamlandı! Kazanan: " + mac.kazananGetir().getAd());

        // elemede turdaki son mac da bittiyse sonraki turu direkt aciyor
        if (turnuva instanceof EleminasyonTurnuvasi) {
            List<Mac> yeniTur = turnuva.sonrakiTuruOlustur();
            if (!yeniTur.isEmpty()) {
                Konsol.basarili("Önceki tur tamamlandı, sonraki tur oluşturuldu (" + yeniTur.size() + " maç).");
            }
        }
        DosyaIslemleri.kaydet();
    }

    // menu 8: kullanicinin sectigi olcute gore puan tablosunu siralayip basiyor
    public void puanTablosuGoster() {
        Turnuva turnuva = turnuvaSec();
        if (turnuva == null) {
            return;
        }
        System.out.println("\nSıralama ölçütü seçin:");
        System.out.println("1) Puan (eşitlik bozmalı)");
        System.out.println("2) ELO");
        System.out.println("3) Galibiyet sayısı");
        System.out.println("4) İsim (A-Z)");
        int secim = Menu.sayiOku("Seçim: ", 1, 4);

        switch (secim) {
            case 1:
                puanTablosu.yazdir(turnuva);
                break;
            case 2:
                puanTablosu.yazdir(turnuva, Siralayicilar.ELO_GORE);
                break;
            case 3:
                puanTablosu.yazdir(turnuva, Siralayicilar.GALIBIYETE_GORE);
                break;
            case 4:
                puanTablosu.yazdir(turnuva, Siralayicilar.ISME_GORE);
                break;
            default:
                puanTablosu.yazdir(turnuva);
                break;
        }
    }

    // menu 9: secilen turnuva elemeyse klasik downcast yapip agaci tur tur yazdiriyor
    public void elemeAgaciniGoster() {
        Turnuva turnuva = turnuvaSec();
        if (turnuva == null) {
            return;
        }
        if (!(turnuva instanceof EleminasyonTurnuvasi)) {
            Konsol.uyari("Seçilen turnuva eleme formatında değil (" + turnuva.formatAdi() + ").");
            return;
        }
        // pattern matching yerine klasik downcast yapiyoz gereksinimde acikca gorunsun diye
        EleminasyonTurnuvasi eleme = (EleminasyonTurnuvasi) turnuva;
        Konsol.baslik("ELEME AĞACI — " + eleme.getAd());
        Konsol.yaz(Konsol.durumRenklendir(eleme.agacMetniOlustur()));

        if (eleme.bittiMi() && eleme.sampiyon() != null) {
            Konsol.basarili("ŞAMPİYON: " + eleme.sampiyon().getAd());
        }
    }

    // menu 11: secilen turu SimulasyonThread ile calistirip bitene kadar join ile bekliyor
    public void turSimulasyonuBaslat() {
        Turnuva turnuva = turnuvaSec();
        if (turnuva == null) {
            return;
        }
        if (turnuva.getTurlar().isEmpty()) {
            Konsol.uyari("Önce eşleştirme oluşturmalısınız (Menü 5).");
            return;
        }

        int sonTur = turnuva.getTurlar().lastKey();
        int turNo = Menu.sayiOku("Simüle edilecek tur (1 - " + sonTur + "): ", 1, sonTur);

        SimulasyonThread st = new SimulasyonThread(turnuva, turNo, () -> DosyaIslemleri.kaydet());
        st.start();
        try {
            // beklemezsek menu yazilari simulasyon ciktisinin icine karisiyor
            st.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            Konsol.hata("Simülasyon beklenirken kesildi.");
        }

        if (turnuva instanceof EleminasyonTurnuvasi) {
            List<Mac> yeniTur = turnuva.sonrakiTuruOlustur();
            if (!yeniTur.isEmpty()) {
                Konsol.basarili("Sonraki tur otomatik oluşturuldu (" + yeniTur.size() + " maç).");
                DosyaIslemleri.kaydet();
            }
        }
    }
}
