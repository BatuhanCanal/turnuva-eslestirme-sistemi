package exception;

public class KatilimciBulunamadiException extends RuntimeException {

    // Aranan katılımcı bulunamadığında bu hata fırlatılır.
    public KatilimciBulunamadiException(String mesaj) {
        super(mesaj);
    }
}
