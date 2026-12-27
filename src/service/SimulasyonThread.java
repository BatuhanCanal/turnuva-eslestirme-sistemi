package service;
import model.Mac;
import model.Turnuva;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
// Bir turdaki tüm maçları eş zamanlı thread'lerle simüle eder.
public class SimulasyonThread extends Thread {
    private static final DateTimeFormatter TARIH_FORMATI =
            DateTimeFormatter.ofPattern("dd.MM.yyyy EEEE",Locale.forLanguageTag("tr-TR"));
    private final Turnuva turnuva;
    private final int turNo;
    private final Runnable kayitIslemi;
    public SimulasyonThread(Turnuva turnuva, int turNo) {
        this(turnuva, turNo, null);
    }

    public SimulasyonThread(Turnuva turnuva, int turNo, Runnable kayitIslemi) {
        super("Simulasyon-Tur-" + turNo);
        this.turnuva = turnuva;
        this.turNo = turNo;
        this.kayitIslemi = kayitIslemi;
    }
    @Override
    public void run(){
        List<Mac> turMaclari = turnuva.getTurlar().get(turNo);
        if (turMaclari == null  || turMaclari.isEmpty()){
            System.out.println("Simüle edilecek maç bulunamadı. TurNo: "+turNo);
            return;
        }
        String tarihStr = TARIH_FORMATI.format(turMaclari.get(0).getMacGunu());
        System.out.println("\n══ " + turnuva.getAd() + " — Tur " + turNo
                + " Simülasyonu (" + tarihStr + ") ══");

        List<Thread> macThreadleri = new ArrayList<>();
        try {
            // Her oynanmamış maç için ayrı bir thread başlat
            for (Mac m : turMaclari) {
                if (m.getTaraf2() != null && !m.seriBittiMi()) {
                    Thread t = new Thread(new MacGorevi(turnuva, m), "Mac-" + m.getMacNo());
                    macThreadleri.add(t);
                    t.start();
                }
            }
            // Tüm maç thread'lerinin bitmesini bekle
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
            // Sonuçları ekrana yazdıran ve kayıt görevi verildiyse dosyaya kaydeden taraf
            System.out.println(" Tur " + turNo + " Sonuçları");
            for (Mac m : turMaclari) {
                if (m.getTaraf2() == null) {
                    System.out.println("  " + m.getTaraf1().getAd() + " — BAY");
                } else {
                    System.out.println("  " + m.getTaraf1().getAd() + " "
                            + m.taraf1GalibiyetSayisi() + " - " + m.taraf2GalibiyetSayisi()
                            + " " + m.getTaraf2().getAd()
                            + " [" + m.getDurum() + "]");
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
