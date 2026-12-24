package model;

/** Orta boyutlu dolap bölmesini temsil eder. */
public class OrtaDolap extends Dolap {

    public OrtaDolap(String dolapNo, short satir, short sutun) {
        super(dolapNo, satir, sutun);
    }

    @Override
    public Boyut getBoyut() {
        return Boyut.ORTA;
    }
}