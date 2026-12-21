package exception;

public class GecersizSkorException extends RuntimeException {

    // Negatif ya da berabere bir oyun skoru girildiğinde fırlatılır.
    public GecersizSkorException(String mesaj) {
        super(mesaj);
    }
}
