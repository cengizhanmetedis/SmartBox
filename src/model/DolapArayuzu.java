package model;

import exception.DolapDoluException;

/**
 * Dolapların gerçekleştirmesi gereken temel işlemler.
 */
public interface DolapArayuzu {

    /**
     * Bölmenin kapasite sınıfı.
     */
    Boyut getBoyut();

    /**
     * Konsol panelinde gösterilecek boyut simgesi.
     */
    char getPanelKodu();

    /**
     * Bölmenin doluluk durumu.
     */
    boolean doluMu();

    /**
     * Boş bölmeye bir gönderi yerleştirir.
     */
    void yerlestir(String takipNo) throws DolapDoluException;

    /**
     * Bölmeyi yeniden kullanılabilir hale getirir.
     */
    void bosalt();
}
