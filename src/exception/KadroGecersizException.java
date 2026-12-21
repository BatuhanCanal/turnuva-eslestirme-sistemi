package exception;

public class KadroGecersizException extends Exception {

    // Katılımcı yada katılımcılar turnuvanın oyununa uygun değilse bu hatayı fırlatır.
    public KadroGecersizException(String mesaj) {
        super(mesaj);
    }
}
