package model;

/**
 * Büyük boyutlu dolap bölmesini temsil eder.
 */
public class BuyukDolap extends Dolap {

    /**
     * Bölmenin kimliğini ve koordinatlarını üst sınıfa aktarır.
     */
    public BuyukDolap(String dolapNo, short satir, short sutun) {
        super(dolapNo, satir, sutun);
    }

    /**
     * Bu dolap türünün Boyut değerini döndürür.
     */
    @Override
    public Boyut getBoyut() {
        return Boyut.BUYUK;
    }

    /**
     * Dolap türünün iki boyutlu panelde kullanılan karakterini döndürür.
     */
    @Override
    public char getPanelKodu() {
        return 'B';
    }

    /**
     * Ortak dolap özetini bu türün kapasite bilgisiyle genişletir.
     */
    @Override
    public String toString() {
        return super.toString() + " | Boyut: " + getBoyut();
    }
}
