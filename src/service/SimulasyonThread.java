package service;

import model.Mac;
import model.Turnuva;
import util.Konsol;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

// bi turdaki tum maclari ayni anda paralel thread lerle oynatan ana simulasyon thread i
public class SimulasyonThread extends Thread {

    // turkce gun adiyla tarih yazdirmak icin (ornek: 28.12.2026 Pazartesi)
    private static final DateTimeFormatter TARIH_FORMATI =
            DateTimeFormatter.ofPattern("dd.MM.yyyy EEEE", Locale.forLanguageTag("tr-TR"));

    private final Turnuva turnuva;
    private final int turNo;
    private final Runnable kayitIslemi;

    // kayit islemi olmadan hizli simulasyon acmak icin
    public SimulasyonThread(Turnuva turnuva, int turNo) {
        this(turnuva, turNo, null);
    }

    // bitince dosyaya kaydetmek icin kayitIslemi callback i alan yapici
    public SimulasyonThread(Turnuva turnuva, int turNo, Runnable kayitIslemi) {
        super("Simulasyon-Tur-" + turNo);
        this.turnuva = turnuva;
        this.turNo = turNo;
        this.kayitIslemi = kayitIslemi;
    }

    // turdaki her mac icin ayri thread aciyor hepsini join ile bekliyor
    // finally blogunda sonuclari ekrana basip varsa kayit islemini cagiriyor
    @Override
    public void run() {
        List<Mac> turMaclari = turnuva.getTurlar().get(turNo);
        if (turMaclari == null || turMaclari.isEmpty()) {
            System.out.println("Simüle edilecek maç bulunamadı (Tur " + turNo + ").");
            return;
        }
        String tarihStr = TARIH_FORMATI.format(turMaclari.get(0).getMacGunu());
        Konsol.baslik(turnuva.getAd() + " — Tur " + turNo + " Simülasyonu (" + tarihStr + ")");

        List<Thread> macThreadleri = new ArrayList<>();
        try {
            // oynanmamis her mac icin ayri thread baslatiyoz
            for (Mac m : turMaclari) {
                if (m.getTaraf2() != null && !m.seriBittiMi()) {
                    Thread t = new Thread(new MacGorevi(turnuva, m), "Mac-" + m.getMacNo());
                    macThreadleri.add(t);
                    t.start();
                }
            }
            // tum mac thread leri bitmeden sonuclari yazmasin diye join ile bekliyoz
            for (Thread t : macThreadleri) {
                try {
                    t.join();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    System.out.println("Simülasyon kesildi.");
                    break;
                }
            }
        } finally {
            // yarida kesilse bile o ana kadar biten sonuclari gosterip dosyaya kaydediyor
            System.out.println("--- Tur " + turNo + " Sonuçları ---");
            for (Mac m : turMaclari) {
                if (m.getTaraf2() == null) {
                    Konsol.yaz(Konsol.durumRenklendir("  " + m.getTaraf1().getAd() + " — BAY"));
                } else {
                    Konsol.yaz(Konsol.durumRenklendir("  " + m.getTaraf1().getAd() + " "
                            + m.taraf1GalibiyetSayisi() + " - " + m.taraf2GalibiyetSayisi()
                            + " " + m.getTaraf2().getAd()
                            + " [" + m.getDurum() + "]"));
                }
            }
            System.out.println("Turnuvada tamamlanan toplam maç: "
                    + turnuva.getOynananMacSayisi() + " / " + turnuva.getTamamlananMaclar().size());

            if (kayitIslemi != null) {
                kayitIslemi.run();
            }
        }
    }
}
