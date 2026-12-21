package exception;

public class GecersizDegerException extends RuntimeException {

    // Bir setter a kurala aykırı değer verilirse fırlatılır.
    // Boş ad aralık dışı ELO veya yanlış ID girilirse de fırlatılır.
    public GecersizDegerException(String mesaj) {
        super(mesaj);
    }
}
