package model;

/**
 * Evrak gönderisinin kaydı.
 */
public final class Evrak extends Gonderi {
    /**
     * Evrak kaydını verilen boyutla oluşturur.
     */
    public Evrak(String takipNo, String alici, String aliciHesabi, String firma, Boyut boyut) {
        super(takipNo, alici, aliciHesabi, firma, boyut);
    }

    /**
     * Evrak türünü döndürür.
     */
    @Override
    public GonderiTuru getTur() {
        return GonderiTuru.EVRAK;
    }

    /**
     * Evrakların bükülmesini ve nem almasını engellemeye yönelik talimat.
     */
    @Override
    public String getTasimaTalimat() {
        return islemNotu("Bükme; kuru tut.");
    }

    /**
     * Evraklar standart dağıtım önceliğine sahiptir.
     */
    @Override
    public byte getDagitimOnceligi() {
        return 1;
    }

    /**
     * Evrakın ortak bilgilerini ve standart önceliğini gösterir.
     */
    @Override
    public String toString() {
        return super.toString() + " | Öncelik: " + getDagitimOnceligi();
    }
}
