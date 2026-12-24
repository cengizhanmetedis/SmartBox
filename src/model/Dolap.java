package model;

import exception.DolapDoluException;

/** Tüm dolap türlerinin ortak özelliklerini taşır. */
public abstract class Dolap implements DolapArayuzu {

    private final String dolapNo;
    private final short satir;
    private final short sutun;
    private String takipNo;

    public Dolap(String dolapNo, short satir, short sutun) {
        this.dolapNo = dolapNo;
        this.satir = satir;
        this.sutun = sutun;
        this.takipNo = null;
    }

    public String getDolapNo() {
        return dolapNo;
    }

    public short getSatir() {
        return satir;
    }

    public short getSutun() {
        return sutun;
    }

    public String getTakipNo() {
        return takipNo;
    }

    @Override
    public boolean doluMu() {
        return takipNo != null;
    }

    @Override
    public abstract Boyut getBoyut();

    @Override
    public void yerlestir(String takipNo)
            throws DolapDoluException {

        if (doluMu()) {
            throw new DolapDoluException(
                    dolapNo + " numarali dolap dolu."
            );
        }

        if (takipNo == null || takipNo.isBlank()) {
            throw new IllegalArgumentException(
                    "Takip numarasi bos olamaz."
            );
        }

        this.takipNo = takipNo;
    }

    @Override
    public void bosalt() {
        this.takipNo = null;
    }

    @Override
    public String toString() {
        return dolapNo + " | " + getBoyut()
                + " | " + (doluMu() ? "DOLU" : "BOS");
    }
}