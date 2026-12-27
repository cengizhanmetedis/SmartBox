package model;

/**
 * Kurye planında yüksek dağıtım önceliği taşıyan paket.
 */
public final class AcilPaket extends Paket {
    /**
     * Acil paket kaydını ortak Paket yapıcısı üzerinden oluşturur.
     */
    public AcilPaket(String takipNo, String alici, String aliciHesabi, String firma, Boyut boyut) {
        super(takipNo, alici, aliciHesabi, firma, boyut);
    }

    /**
     * Kalıcı kayıtta acil paket türünü ayırt eder.
     */
    @Override
    public GonderiTuru getTur() {
        return GonderiTuru.ACIL_PAKET;
    }

    /**
     * Ortak taşıma talimatına öncelikli dağıtım notu ekler.
     */
    @Override
    public String getTasimaTalimat() {
        return super.getTasimaTalimat() + " Öncelikli dağıtım planına al.";
    }

    /**
     * Acil paketler, dağıtım planında en yüksek önceliğe sahiptir.
     */
    @Override
    public byte getDagitimOnceligi() {
        return 3;
    }

    /**
     * Acil paket, standart işlemden farklı öncelik gerektirir.
     */
    @Override
    public boolean ozelTasimaGerekirMi() {
        return true;
    }

    /**
     * Standart paket özetinde hızlı dağıtım sınıfını da gösterir.
     */
    @Override
    public String toString() {
        return super.toString() + " | Dağıtım sınıfı: Öncelikli";
    }
}
