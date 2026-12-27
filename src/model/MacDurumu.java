package model;

// bi macin basindan sonuna kadar alabilecegi durumlari burda tutuluyor
public enum MacDurumu {
    PLANLANDI, // eslestirme yapildi ama mac daha baslamadi
    OYNANIYOR, // seri devam ediyor mesela bo3 te ilk oyun bitti
    OYNANDI,   // seri bitti ya da bay maci direkt tamamlandi
    HUKMEN     // taraflardan biri gelmedi hukmen sonuc verildi burda elo degismiyor
}
