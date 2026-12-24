package model;

/**
 * Paket türleri için kurye ve yönetim ekranlarında gösterilen taşıma davranışları.
 */
public interface TasimaKurallari {
    /**
     * Kurye için taşıma talimatını döndürür.
     */
    String getTasimaTalimat();

    /**
     * Dağıtım önceliğini döndürür; yüksek değer daha önceliklidir.
     */
    byte getDagitimOnceligi();

    /**
     * Standart taşıma dışında özel işlem gerekip gerekmediğini belirtir.
     */
    boolean ozelTasimaGerekirMi();
}
