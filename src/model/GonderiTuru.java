package model;

/** Tür seçimini ilgili gönderi sınıfına bağlar. */
public enum GonderiTuru {
    PAKET, EVRAK;

    /** Kayıt ekranı ve dosya yükleyici aynı modeli oluşturur. */
    public Gonderi olustur(String takipNo, String alici, String aliciHesabi, String firma, Boyut boyut) {
        return switch (this) {
            case PAKET -> new Paket(takipNo, alici, aliciHesabi, firma, boyut);
            case EVRAK -> new Evrak(takipNo, alici, aliciHesabi, firma, boyut);
        };
    }
}
