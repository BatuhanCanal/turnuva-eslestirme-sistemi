package exception;

public class KayitKapaliException extends Exception {

    // Kayıt son tarihi geçmişse ya da eşleştirme yapılmışsa yeni kayıt denendiğinde bu hatayı fırlatır.
    public KayitKapaliException(String mesaj) {
        super(mesaj);
    }
}
