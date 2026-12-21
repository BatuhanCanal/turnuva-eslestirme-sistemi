package model;

public interface Puanlanabilir {
    // Bir maç serisinin sonucunu istatistiklere ekler.
    void sonucEkle(long atilan, long yenilen, boolean kazandi);

    // Toplam puan = Galibiyet 3, Mağlubiyet 0 gibi
    int puanHesapla();

    // Averaj = Atılan - Yenilen.
    long averajGetir();
}
