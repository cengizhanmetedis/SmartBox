package model;

/**
 * Küçük boyutlu dolap bölmesini temsil eder.
 */
public class KucukDolap extends Dolap {

    /**
     * Bölmenin kimliğini ve koordinatlarını üst sınıfa aktarır.
     */
    public KucukDolap(String dolapNo, short satir, short sutun) {
        super(dolapNo, satir, sutun);
    }

    /**
     * Bu dolap türünün Boyut değerini döndürür.
     */
    @Override
    public Boyut getBoyut() {
        return Boyut.KUCUK;
    }

    /**
     * Dolap türünün iki boyutlu panelde kullanılan karakterini döndürür.
     */
    @Override
    public char getPanelKodu() {
        return 'K';
    }

    /**
     * Ortak dolap özetini bu türün kapasite bilgisiyle genişletir.
     */
    @Override
    public String toString() {
        return super.toString() + " | Boyut: " + getBoyut();
    }
}
