package model;

/**
 * Kırılgan veya darbeden korunması gereken paket.
 */
public final class HassasPaket extends Paket {
    /**
     * Hassas paket kaydını oluşturur; ortak kimlik ve boyut Paket üzerinden doğrulanır.
     */
    public HassasPaket(String takipNo, String alici, String aliciHesabi, String firma, Boyut boyut) {
        super(takipNo, alici, aliciHesabi, firma, boyut);
    }

    /**
     * Kalıcı kayıtta hassas paket türünü ayırt eder.
     */
    @Override
    public GonderiTuru getTur() {
        return GonderiTuru.HASSAS_PAKET;
    }

    /**
     * Üst sınıfın ambalaj koruma talimatını hassas taşıma kurallarıyla genişletir.
     */
    @Override
    public String getTasimaTalimat() {
        return super.getTasimaTalimat() + " Darbeden koru; üzerine yük koyma.";
    }

    /**
     * Hassas paketleri standart paketlerden önce listeler.
     */
    @Override
    public byte getDagitimOnceligi() {
        return 2;
    }

    /**
     * Kırılgan paket, özel taşıma gerektirir.
     */
    @Override
    public boolean ozelTasimaGerekirMi() {
        return true;
    }

    /**
     * Standart paket özetini istifleme kısıtıyla genişletir.
     */
    @Override
    public String toString() {
        return super.toString() + " | İstiflenebilir: Hayır";
    }
}
