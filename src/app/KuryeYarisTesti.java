package app;

import exception.DolapDoluException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import model.Boyut;
import model.Durum;
import model.Gonderi;
import model.GonderiTuru;
import service.KargoYonetimi;

/**
 * İki kurye grubunun son uygun bölme için yarıştığı eş zamanlılık kabul testini, ana veriden ayrı
 * bir dizinde yürütür.
 */
public final class KuryeYarisTesti {
    /**
     * Yarış testi statik main metoduyla çalıştığından bu sınıfın yapıcısı dışarıya kapalıdır.
     */
    private KuryeYarisTesti() { }

    /**
     * Boş çalışma dizininde iki farklı Thread oluşturma yöntemini karşılaştırır.
     */
    public static void main(String[] args) throws Exception {
        // Asıl proje verilerine dokunmamak için yalnızca boş bir test dizininde çalışır.
        if (Files.exists(Path.of("data", "gonderiler.tsv"))) {
            throw new IOException("Test için boş bir çalışma dizini kullanın. Mevcut veri korunuyor.");
        }
        KargoYonetimi yonetim = KargoYonetimi.getInstance();
        for (int i = 1; i <= 2; i++) {
            String takipNo = gonderiHazirla(yonetim, i);
            yonetim.dolabaYerlestir(takipNo);
        }
        String takip1 = gonderiHazirla(yonetim, 3);
        String takip2 = gonderiHazirla(yonetim, 4);

        System.out.println("Yarış öncesi: Kızılay-1'de yalnızca B3 büyük bölmesi boş.");
        yonetim.panelleriYazdir("Kızılay-1");
        CountDownLatch hazir = new CountDownLatch(2);
        CountDownLatch basla = new CountDownLatch(1);
        KuryeGorevi gorev1 = new KuryeGorevi(takip1, hazir, basla);
        KuryeGorevi gorev2 = new KuryeGorevi(takip2, hazir, basla);
        Thread kurye1 = new KuryeThread(gorev1, "Kurye-1");
        Thread kurye2 = new Thread(gorev2, "Kurye-2");
        kurye1.start();
        kurye2.start();
        try {
            hazir.await();
        } finally {
            basla.countDown();
        }
        kurye1.join();
        kurye2.join();

        // join() sonrasında her iki iş parçacığının sonucu görünürdür.
        if (gorev1.beklenmeyenHata != null || gorev2.beklenmeyenHata != null) {
            throw new IllegalStateException("Beklenmeyen yarış hatası",
                    gorev1.beklenmeyenHata != null ? gorev1.beklenmeyenHata : gorev2.beklenmeyenHata);
        }
        int basarili = (gorev1.yerlesti ? 1 : 0) + (gorev2.yerlesti ? 1 : 0);
        int reddedilen = (gorev1.kapasiteHatasi ? 1 : 0) + (gorev2.kapasiteHatasi ? 1 : 0);
        KargoYonetimi yeniden = KargoYonetimi.getInstance();
        long kayitSayisi = yeniden.kayitlariYukle();
        Gonderi bir = yeniden.sorgula(takip1);
        Gonderi iki = yeniden.sorgula(takip2);
        System.out.println("\nBaşarılı kurye: " + basarili + " | Kapasite nedeniyle reddedilen: " + reddedilen);
        System.out.println("Kurye-1: " + bir);
        System.out.println("Kurye-2: " + iki);
        yeniden.panelleriYazdir("Kızılay-1");
        if (basarili != 1 || reddedilen != 1 || kayitSayisi != 4) {
            throw new IllegalStateException("Yarışta tam bir kazanan ve bir reddedilen bekleniyordu.");
        }
        Gonderi kazanan = gorev1.yerlesti ? bir : iki;
        Gonderi bekleyen = gorev1.yerlesti ? iki : bir;
        if (kazanan.getDurum() != Durum.YERLESTIRILDI
                || !"Kızılay-1-B3".equals(kazanan.getTeslimatKaydi().getDolapNo())
                || bekleyen.getDurum() != Durum.NOKTA_SECILDI
                || bekleyen.getKuryeKodu() != null
                || bekleyen.getTeslimatKaydi() != null) {
            throw new IllegalStateException("Kalıcı gönderi durumları beklenen sonuçla eşleşmiyor.");
        }
        System.out.println("YARIŞ TESTİ: BAŞARILI");
    }

    /**
     * Yarış için yeni büyük gönderi oluşturur ve Kızılay-1 noktasına yönlendirir.
     */
    private static String gonderiHazirla(KargoYonetimi yonetim, int sira)
            throws IOException, DolapDoluException {
        Gonderi gonderi = yonetim.kaydet(GonderiTuru.PAKET, "Yaris Testi " + sira,
                "yaris.test" + sira, "Ornek Kargo", Boyut.BUYUK);
        yonetim.noktaSec(gonderi.getTakipNo(), "Kızılay-1");
        return gonderi.getTakipNo();
    }

    /**
     * Her kurye ayrı görev ve ortak Singleton hizmetiyle aynı kalıcı veri üzerinde çalışır.
     */
    private static final class KuryeGorevi implements Runnable {
        private final String takipNo;
        private final CountDownLatch hazir;
        private final CountDownLatch basla;
        private boolean yerlesti;
        private boolean kapasiteHatasi;
        private Exception beklenmeyenHata;

        /**
         * Yarışan gönderinin takip numarasını ve ortak başlangıç eşiklerini tanımlar.
         */
        private KuryeGorevi(String takipNo, CountDownLatch hazir, CountDownLatch basla) {
            this.takipNo = takipNo;
            this.hazir = hazir;
            this.basla = basla;
        }

        /**
         * Aynı anda son boş bölme için kapasite ayırıp gönderiyi yerleştirmeyi dener.
         */
        @Override
        public void run() {
            hazir.countDown();
            try {
                basla.await();
                // Her grup oluşturulurken bekleyen kurye kapasitesi aynı dosya kilidi altında hesaplanır.
                KargoYonetimi yonetim = KargoYonetimi.getInstance();
                String kuryeKodu = yonetim.grupOlustur(List.of(takipNo));
                yonetim.grubuYerlestir(kuryeKodu, "Kızılay-1");
                yerlesti = true;
                System.out.println(Thread.currentThread().getName() + ": Yerleştirme başarılı.");
            } catch (DolapDoluException hata) {
                kapasiteHatasi = true;
                System.out.println(Thread.currentThread().getName() + ": " + hata.getMessage());
            } catch (InterruptedException hata) {
                Thread.currentThread().interrupt();
                beklenmeyenHata = hata;
            } catch (IOException | RuntimeException hata) {
                beklenmeyenHata = hata;
            }
        }
    }
}
