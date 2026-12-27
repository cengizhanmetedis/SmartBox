package service;

import exception.DolapDoluException;
import model.Boyut;
import model.Istasyon;
import model.Dolap;
import model.Gonderi;
import model.TeslimatKaydi;
import model.TeslimatNoktasi;

import java.util.List;

/**
 * Teslimat noktalarını ve dolap atamalarını yönetir.
 */
class DolapYonetimi {

    private final List<TeslimatNoktasi> noktalar;

    /**
     * 12 bölgenin 24 bağımsız teslimat istasyonunu boş dolaplarla oluşturur.
     */
    public DolapYonetimi() {
        noktalar = Istasyon.tumu().stream()
                .map(i -> new TeslimatNoktasi(i.getNoktaNo())).toList();
    }

    /**
     * Mevcut teslimat noktalarının değiştirilemez listesini verir.
     */
    public List<TeslimatNoktasi> getNoktalar() {
        return noktalar;
    }

    /**
     * Numara ile teslimat noktası bulur.
     */
    public TeslimatNoktasi noktaBul(String noktaNo) {

        String kimlik = Istasyon.dogrula(noktaNo);
        for (TeslimatNoktasi nokta : noktalar) {

            if (nokta.getNoktaNo().equals(kimlik)) {

                return nokta;
            }
        }

        throw new IllegalArgumentException(
                "Teslimat noktasi bulunamadi: " + noktaNo);
    }

    /**
     * Dolap boyutlarını kapasite sırasına dönüştürür.
     */
    private int boyutDegeri(Boyut boyut) {

        return switch (boyut) {
            case KUCUK -> 1;
            case ORTA -> 2;
            case BUYUK -> 3;
        };
    }

    /**
     * En küçük uygun boş dolabı bulur.
     */
    public Dolap uygunDolapBul(String noktaNo,
                               Boyut kargoBoyutu)
            throws DolapDoluException {

        TeslimatNoktasi nokta = noktaBul(noktaNo);

        Dolap enUygun = null;

        for (Dolap dolap : nokta.getDolaplar()) {

            if (dolap.doluMu()) {
                continue;
            }

            if (boyutDegeri(dolap.getBoyut())
                    < boyutDegeri(kargoBoyutu)) {
                continue;
            }

            if (enUygun == null
                    || boyutDegeri(dolap.getBoyut())
                    < boyutDegeri(enUygun.getBoyut())) {

                enUygun = dolap;
            }

            if (dolap.getBoyut() == kargoBoyutu) {
                break;
            }
        }

        if (enUygun == null) {
            throw new DolapDoluException(
                    "Uygun bos dolap bulunamadi: "
                            + noktaNo);
        }

        return enUygun;
    }

    /**
     * Gönderiyi uygun boş dolaba yerleştirir.
     */
    public TeslimatKaydi yerlestir(String takipNo,
                                   String noktaNo,
                                   Boyut kargoBoyutu)
            throws DolapDoluException {

        takipNo = Gonderi.takipNoDogrula(takipNo);

        for (TeslimatNoktasi nokta : noktalar) {
            for (Dolap dolap : nokta.getDolaplar()) {

                if (takipNo.equals(dolap.getTakipNo())) {
                    throw new IllegalArgumentException(
                            "Gonderi zaten dolapta.");
                }
            }
        }

        TeslimatNoktasi nokta = noktaBul(noktaNo);

        Dolap dolap = uygunDolapBul(
                nokta.getNoktaNo(), kargoBoyutu);

        TeslimatKaydi kayit = new TeslimatKaydi(
                takipNo,
                nokta.getNoktaNo(),
                dolap.getDolapNo());

        dolap.yerlestir(takipNo);

        return kayit;
    }

    /**
     * Tüm teslimat ağının doluluk yüzdesini verir.
     */
    public double doluluk() {

        int dolu = 0;
        int toplam = 0;

        for (TeslimatNoktasi nokta : noktalar) {
            dolu += nokta.doluDolapSayisi();
            toplam += nokta.toplamDolapSayisi();
        }

        return (double) dolu / toplam * 100;
    }

    /**
     * Belirli teslimat noktasının doluluk yüzdesi.
     */
    public float doluluk(String noktaNo) {
        return noktaBul(noktaNo).doluluk();
    }

    /**
     * Bütün teslimat noktalarının panelini gösterir.
     */
    public void panelleriYazdir() {

        float enYuksek = -1;
        List<String> enYogun = new java.util.ArrayList<>();
        for (TeslimatNoktasi nokta : noktalar) {
            nokta.panelYazdir();
            // Aynı isimli tek nokta doluluk metodu ağ raporundaki her istasyon için çağrılır.
            float oran = doluluk(nokta.getNoktaNo());
            if (oran > enYuksek) {
                enYogun.clear();
                enYuksek = oran;
            }
            if (oran == enYuksek) {
                enYogun.add(nokta.getNoktaNo());
            }
        }
        System.out.printf(
                "%nAg dolulugu: %%%.2f%n",
                doluluk());
        System.out.printf("En yüksek nokta doluluğu: %s (%%%.2f)%n",
                String.join(", ", enYogun), enYuksek);
    }
}