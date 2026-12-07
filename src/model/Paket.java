package model;

/** Standart paket kaydı. */
public class Paket extends Gonderi {
    /** Boyut verilmediğinde küçük paket oluşturur. */
    public Paket(String takipNo, String alici, String aliciHesabi, String firma) {
        this(takipNo, alici, aliciHesabi, firma, Boyut.KUCUK);
    }

    /** Paket kaydını verilen boyutla oluşturur. */
    public Paket(String takipNo, String alici, String aliciHesabi, String firma, Boyut boyut) {
        super(takipNo, alici, aliciHesabi, firma, boyut);
    }

    /** Paket türünü döndürür. */
    @Override
    public GonderiTuru getTur() {
        return GonderiTuru.PAKET;
    }
}
