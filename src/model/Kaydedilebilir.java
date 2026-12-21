package model;

public interface Kaydedilebilir {
    // Nesneyi ayarlanan biçimde tek satıra çıkartır.
    String dosyaSatirinaDonustur();

    // Satırın ilk alanını belirler.
    String kayitTuru();

    // Zorunlu alanlar dolu mu? Doluysa eğer dosyaya yazılabilir.
    boolean kaydaHazirMi();
}
