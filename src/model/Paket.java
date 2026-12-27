package model;

/**
 * Standart paket kaydı.
 */
public class Paket extends Gonderi implements TasimaKurallari {
    /**
     * Boyut verilmediğinde küçük paket oluşturur.
     */
    public Paket(String takipNo, String alici, String aliciHesabi, String firma) {
        this(takipNo, alici, aliciHesabi, firma, Boyut.KUCUK);
    }

    /**
     * Paket kaydını verilen boyutla oluşturur.
     */
    public Paket(String takipNo, String alici, String aliciHesabi, String firma, Boyut boyut) {
        super(takipNo, alici, aliciHesabi, firma, boyut);
    }

    /**
     * Paket türünü döndürür.
     */
    @Override
    public GonderiTuru getTur() {
        return GonderiTuru.PAKET;
    }

    /**
     * Standart paketlerin taşıma talimatı.
     */
    @Override
    public String getTasimaTalimat() {
        return islemNotu("Ambalajı koru.");
    }

    /**
     * Standart gönderinin dağıtım önceliği.
     */
    @Override
    public byte getDagitimOnceligi() {
        return 1;
    }

    /**
     * Standart paket için ek işlem gerekmez.
     */
    @Override
    public boolean ozelTasimaGerekirMi() {
        return false;
    }

    /**
     * Ortak gönderi bilgilerine paketin sayısal dağıtım önceliğini ekler.
     */
    @Override
    public String toString() {
        return super.toString() + " | Öncelik: " + getDagitimOnceligi();
    }
}
