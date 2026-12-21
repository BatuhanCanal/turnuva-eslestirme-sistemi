package model;

public enum MacFormati {
    // Maç serisinin formatını tanımlıyoruz.
    // Her format seriyi kazanmak için kaç galibiyet gerektiğini taşır.
    BO1(1),
    BO3(2),
    BO5(3);

    private final int gerekliGalibiyet;

    MacFormati(int gerekliGalibiyet) {
        this.gerekliGalibiyet = gerekliGalibiyet;
    }

    public int getGerekliGalibiyet() {
        return gerekliGalibiyet;
    }

    public int getEnFazlaOyun() {
        return gerekliGalibiyet * 2 - 1;
    }
}
