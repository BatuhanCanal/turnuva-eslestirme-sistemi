package model;
import java.util.List;
public interface Eslestirilebilir {
    List<Mac> eslesmeOlustur(); //Eşleştirmeleri oluşturmak için
    Katilimci bayAta(List<Katilimci> katilimcilar); // katılımcı sayısına göre
    List<Mac> sonrakiTuruOlustur(); // Sonraki tur maçlarını belirlemek için
}
