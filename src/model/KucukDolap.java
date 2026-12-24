package model;

/** Küçük boyutlu dolap bölmesini temsil eder. */
public class KucukDolap extends Dolap {

    public KucukDolap(String dolapNo, short satir, short sutun) {
        super(dolapNo, satir, sutun);
    }

    @Override
    public Boyut getBoyut() {
        return Boyut.KUCUK;
    }
}