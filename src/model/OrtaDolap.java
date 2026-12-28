package model;

/**
 * Orta boyutlu dolap bölmesini temsil eder.
 */
public class OrtaDolap extends Dolap {

    /**
     * Bölmenin kimliğini ve koordinatlarını üst sınıfa aktarır.
     */
    public OrtaDolap(String dolapNo, short satir, short sutun) {
        super(dolapNo, satir, sutun);
    }

    /**
     * Bu dolap türünün Boyut değerini döndürür.
     */
    @Override
    public Boyut getBoyut() {
        return Boyut.ORTA;
    }

    /**
     * Dolap türünün iki boyutlu panelde kullanılan karakterini döndürür.
     */
    @Override
    public char getPanelKodu() {
        return 'O';
    }

    /**
     * Ortak dolap özetini bu türün kapasite bilgisiyle genişletir.
     */
    @Override
    public String toString() {
        return super.toString() + " | Boyut: " + getBoyut();
    }
}
