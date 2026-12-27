package model;

import java.util.List;

// eslestirme yapabilen tum turnuva turleri bu arayuzu uyguluyor
// boylece lig mi eleme mi diye ayirmadan ortak referansla calisabiliyoz
public interface Eslestirilebilir {

    // turnuvanin formatina gore mac eslestirmelerini uretiyor
    List<Mac> eslesmeOlustur();

    // katilimci sayisi tekse ya da agacta bos yer kaldiysa bay gececek kisiyi seciyor
    Katilimci bayAta(List<Katilimci> katilimcilar);

    // elemede kazananlardan yeni tur cikariyor ligde tum fikstur basta hazir oldugu icin bos donuyor
    List<Mac> sonrakiTuruOlustur();
}
