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

/** İki kurye grubunun son uygun bölme için eş zamanlı yarışını sınar. */
public final class KuryeYarisTesti {
    private KuryeYarisTesti() { }

    public static void main(String[] args) throws Exception {
        // Asıl proje verilerine dokunmamak için yalnızca boş bir test dizininde çalışır.
        if (Files.exists(Path.of("data", "gonderiler.tsv"))) {
            throw new IOException("Test için boş bir çalışma dizini kullanın. Mevcut veri korunuyor.");
        }
        KargoYonetimi yonetim = new KargoYonetimi();
        for (int i = 1; i <= 2; i++) {
            String takipNo = gonderiHazirla(yonetim, i);
            yonetim.dolabaYerlestir(takipNo);
        }
        String takip1 = gonderiHazirla(yonetim, 3);
        String takip2 = gonderiHazirla(yonetim, 4);
        String kod1 = yonetim.grupOlustur(List.of(takip1));
        String kod2 = yonetim.grupOlustur(List.of(takip2));

        System.out.println("Yarış öncesi: N1'de yalnızca B3 büyük bölmesi boş.");
        yonetim.panelleriYazdir();
        CountDownLatch hazir = new CountDownLatch(2);
        CountDownLatch basla = new CountDownLatch(1);
        KuryeGorevi gorev1 = new KuryeGorevi(kod1, hazir, basla);
        KuryeGorevi gorev2 = new KuryeGorevi(kod2, hazir, basla);
        Thread kurye1 = new Thread(gorev1, "Kurye-1");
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
        KargoYonetimi yeniden = new KargoYonetimi();
        int kayitSayisi = yeniden.kayitlariYukle();
        Gonderi bir = yeniden.sorgula(takip1);
        Gonderi iki = yeniden.sorgula(takip2);
        System.out.println("\nBaşarılı kurye: " + basarili + " | Kapasite nedeniyle reddedilen: " + reddedilen);
        System.out.println("Kurye-1: " + bir);
        System.out.println("Kurye-2: " + iki);
        yeniden.panelleriYazdir();
        if (basarili != 1 || reddedilen != 1 || kayitSayisi != 4) {
            throw new IllegalStateException("Yarışta tam bir kazanan ve bir reddedilen bekleniyordu.");
        }
        Gonderi kazanan = gorev1.yerlesti ? bir : iki;
        Gonderi bekleyen = gorev1.yerlesti ? iki : bir;
        if (kazanan.getDurum() != Durum.YERLESTIRILDI
                || !"N1-B3".equals(kazanan.getTeslimatKaydi().getDolapNo())
                || bekleyen.getDurum() != Durum.NOKTA_SECILDI
                || bekleyen.getTeslimatKaydi() != null) {
            throw new IllegalStateException("Kalıcı gönderi durumları beklenen sonuçla eşleşmiyor.");
        }
        System.out.println("YARIŞ TESTİ: BAŞARILI");
    }

    private static String gonderiHazirla(KargoYonetimi yonetim, int sira)
            throws IOException, DolapDoluException {
        Gonderi gonderi = yonetim.kaydet(GonderiTuru.PAKET, "Yaris Testi " + sira,
                "yaris.test" + sira, "Ornek Kargo", Boyut.BUYUK);
        yonetim.noktaSec(gonderi.getTakipNo(), "N1");
        return gonderi.getTakipNo();
    }

    /** Her kurye ayrı hizmet nesnesiyle aynı kalıcı veri üzerinde işlem yapar. */
    private static final class KuryeGorevi implements Runnable {
        private final String kuryeKodu;
        private final CountDownLatch hazir;
        private final CountDownLatch basla;
        private boolean yerlesti;
        private boolean kapasiteHatasi;
        private Exception beklenmeyenHata;

        private KuryeGorevi(String kuryeKodu, CountDownLatch hazir, CountDownLatch basla) {
            this.kuryeKodu = kuryeKodu;
            this.hazir = hazir;
            this.basla = basla;
        }

        @Override
        public void run() {
            hazir.countDown();
            try {
                basla.await();
                // Mevcut DosyaIslemleri.kilitli() static synchronized metodu,
                // okuma, dolap seçimi ve yazmayı tek kritik bölümde tutar.
                new KargoYonetimi().grubuYerlestir(kuryeKodu, "N1");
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
