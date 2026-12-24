
package model;

import java.time.LocalDateTime;
import java.util.Objects;

/** Gönderinin dolaba yerleştirilme bilgilerini saklar. */
public class TeslimatKaydi {

    private final String takipNo;
    private final String noktaNo;
    private final String dolapNo;
    private final LocalDateTime yerlestirmeZamani;

    public TeslimatKaydi(String takipNo, String noktaNo,
                         String dolapNo) {

        this(takipNo, noktaNo, dolapNo,
                LocalDateTime.now());
    }

    public TeslimatKaydi(String takipNo, String noktaNo,
                         String dolapNo,
                         LocalDateTime yerlestirmeZamani) {

        this.takipNo = Gonderi.takipNoDogrula(takipNo);
        this.noktaNo = Objects.requireNonNull(noktaNo);
        this.dolapNo = Objects.requireNonNull(dolapNo);
        this.yerlestirmeZamani =
                Objects.requireNonNull(yerlestirmeZamani);
    }

    public String getTakipNo() {
        return takipNo;
    }

    public String getNoktaNo() {
        return noktaNo;
    }

    public String getDolapNo() {
        return dolapNo;
    }

    public LocalDateTime getYerlestirmeZamani() {
        return yerlestirmeZamani;
    }

    @Override
    public String toString() {
        return takipNo + " | " + noktaNo
                + " | " + dolapNo
                + " | " + yerlestirmeZamani;
    }
}