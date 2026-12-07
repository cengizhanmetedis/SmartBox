package model;

/** Evrak gönderisinin kaydı. */
public final class Evrak extends Gonderi {
    /** Evrak kaydını verilen boyutla oluşturur. */
    public Evrak(String takipNo, String alici, String aliciHesabi, String firma, Boyut boyut) {
        super(takipNo, alici, aliciHesabi, firma, boyut);
    }

    /** Evrak türünü döndürür. */
    @Override
    public GonderiTuru getTur() {
        return GonderiTuru.EVRAK;
    }
}
