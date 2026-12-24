package model;

import exception.DolapDoluException;

/**
 * Tüm dolap türlerinin ortak özelliklerini taşır.
 */
public abstract class Dolap implements DolapArayuzu {

    private final String dolapNo;
    private final short satir;
    private final short sutun;
    private String takipNo;

    /**
     * Soyut dolabın değişmez kimliğini ve panel koordinatlarını tanımlar.
     */
    public Dolap(String dolapNo, short satir, short sutun) {
        this.dolapNo = dolapNo;
        this.satir = satir;
        this.sutun = sutun;
        this.takipNo = null;
    }

    /**
     * Bölmenin benzersiz numarası.
     */
    public String getDolapNo() {
        return dolapNo;
    }

    /**
     * Paneldeki satır konumu.
     */
    public short getSatir() {
        return satir;
    }

    /**
     * Paneldeki sütun konumu.
     */
    public short getSutun() {
        return sutun;
    }

    /**
     * Bölmede bulunan gönderi; boşsa null.
     */
    public String getTakipNo() {
        return takipNo;
    }

    /**
     * Takip numarası üzerinden doluluğu denetler.
     */
    @Override
    public boolean doluMu() {
        return takipNo != null;
    }

    /**
     * Her dolap türü kendi kapasite sınıfını belirtir.
     */
    @Override
    public abstract Boyut getBoyut();

    /**
     * Her dolap türü kendi panel simgesini polimorfik olarak sağlar.
     */
    @Override
    public abstract char getPanelKodu();

    /**
     * Dolu bölmenin içeriğini korur, yalnız boş bölmeye gönderi yerleştirir.
     */
    @Override
    public void yerlestir(String takipNo)
            throws DolapDoluException {

        if (doluMu()) {
            throw new DolapDoluException(
                    dolapNo + " numarali dolap dolu."
            );
        }

        setTakipNo(takipNo);
    }

    /**
     * Null ve 10 karakterlik harf-rakam biçimine uymayan takip numaralarını reddeder.
     */
    private void setTakipNo(String takipNo) {
        this.takipNo = Gonderi.takipNoDogrula(takipNo);
    }

    /**
     * Takip numarasını kaldırarak bölmeyi boşaltır.
     */
    @Override
    public void bosalt() {
        this.takipNo = null;
    }

    /**
     * Bölmenin ortak kimliğini ve doluluğunu gösterir; alt tür boyut bilgisini ekler.
     */
    @Override
    public String toString() {
        return dolapNo + " | " + (doluMu() ? "DOLU" : "BOS");
    }
}
