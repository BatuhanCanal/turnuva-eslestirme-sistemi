package app;

import service.TurnuvaYoneticisi;
import util.DosyaIslemleri;

public class Main {

    public static void main(String[] args) {
        TurnuvaYoneticisi yonetici = TurnuvaYoneticisi.getInstance();
        DosyaIslemleri.yukle(yonetici);
        new Menu(yonetici).baslat();
    }
}
