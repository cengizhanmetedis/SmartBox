package model;

/** Büyük boyutlu dolap bölmesini temsil eder. */
public class BuyukDolap extends Dolap {

    public BuyukDolap(String dolapNo, short satir, short sutun) {
        super(dolapNo, satir, sutun);
    }

    @Override
    public Boyut getBoyut() {
        return Boyut.BUYUK;
    }
}