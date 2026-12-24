
package model;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Gönderinin dolaba yerleştirilme bilgilerini saklar.
 */
public class TeslimatKaydi {

    public static final byte TESLIM_SURESI_GUN = 3;

    private final String takipNo;
    private final String noktaNo;
    private final String dolapNo;
    private final LocalDateTime yerlestirmeZamani;

    /**
     * Şu anki yerleştirme zamanıyla teslimat kaydı oluşturur.
     */
    public TeslimatKaydi(String takipNo, String noktaNo,
                         String dolapNo) {

        this(takipNo, noktaNo, dolapNo,
                LocalDateTime.now());
    }

    /**
     * Kalıcı dosyadan gelen özgün yerleştirme zamanı ile kayıt oluşturur.
     */
    public TeslimatKaydi(String takipNo, String noktaNo,
                         String dolapNo,
                         LocalDateTime yerlestirmeZamani) {

        this.takipNo = Gonderi.takipNoDogrula(takipNo);
        this.noktaNo = Objects.requireNonNull(noktaNo);
        this.dolapNo = Objects.requireNonNull(dolapNo);
        this.yerlestirmeZamani =
                Objects.requireNonNull(yerlestirmeZamani);
    }

    /**
     * Kayda bağlı gönderinin takip numarası.
     */
    public String getTakipNo() {
        return takipNo;
    }

    /**
     * Yerleştirmenin gerçekleştiği nokta.
     */
    public String getNoktaNo() {
        return noktaNo;
    }

    /**
     * Atanmış dolabın numarası.
     */
    public String getDolapNo() {
        return dolapNo;
    }

    /**
     * Kayıt oluşturulurken belirlenen, sonradan değiştirilmeyen dolaba yerleştirme zamanını
     * döndürür.
     */
    public LocalDateTime getYerlestirmeZamani() {
        return yerlestirmeZamani;
    }

    /**
     * Yerleştirme zamanına üç gün ekleyerek son teslim anını hesaplar.
     */
    public LocalDateTime getSonTeslimZamani() {
        return yerlestirmeZamani.plusDays(TESLIM_SURESI_GUN);
    }

    /**
     * Son teslim anına ulaşıldığında süre dolmuş kabul edilir.
     */
    public boolean suresiDolduMu(LocalDateTime simdi) {
        return !simdi.isBefore(getSonTeslimZamani());
    }

    /**
     * Son 24 saat içindeki, henüz dolmamış teslim sürelerini belirtir.
     */
    public boolean suresiYaklastiMi(LocalDateTime simdi) {
        return !suresiDolduMu(simdi) && !getSonTeslimZamani().isAfter(simdi.plusHours(24));
    }

    /**
     * Teslimat geçmişini özetler.
     */
    @Override
    public String toString() {
        return takipNo + " | " + noktaNo
                + " | " + dolapNo
                + " | " + yerlestirmeZamani;
    }
}
