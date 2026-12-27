package app;

import exception.DolapDoluException;
import exception.GecersizKargoException;
import java.io.IOException;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;
import model.AliciHesabi;
import model.Bolge;
import model.Boyut;
import model.Dolap;
import model.Evrak;
import model.Gonderi;
import model.Istasyon;
import model.Paket;
import model.TeslimatKaydi;
import model.TeslimatNoktasi;

/**
 * Dosyaya erişmeden model kurallarını ve istasyon kataloğunu doğrulayan tekrar çalıştırılabilir
 * test.
 */
final class ModelDogrulamaTesti {
    /**
     * Test sınıfı için nesne oluşturulmaz.
     */
    private ModelDogrulamaTesti() { }

    /**
     * Geçersiz girişlerin özel exception ile reddedildiğini ve geçerli değerlerin korunduğunu
     * sınar.
     */
    static void calistir() throws IOException {
        try {
            Set<String> istasyonKimlikleri = new HashSet<>();
            Set<Integer> listeNumaralari = new HashSet<>();
            for (Istasyon istasyon : Istasyon.tumu()) {
                dogrula(istasyonKimlikleri.add(istasyon.getNoktaNo()), "Tekrarlanan istasyon kimliği.");
                dogrula(listeNumaralari.add(istasyon.getListeNumarasi()), "Tekrarlanan liste numarası.");
                dogrula(Istasyon.bul(Integer.toString(istasyon.getListeNumarasi())).equals(istasyon),
                        "Liste numarası yanlış istasyonu çözüyor.");
                dogrula(new TeslimatNoktasi(istasyon.getNoktaNo()).toplamDolapSayisi() == 9,
                        "İstasyon kapasitesi yanlış.");
            }
            dogrula(Istasyon.tumu().size() == 24, "24 istasyon bekleniyordu.");
            for (Bolge bolge : Bolge.values()) {
                dogrula(Istasyon.tumu().stream().filter(i -> i.getBolge() == bolge).count() == 2,
                        "Her bölgede iki istasyon bulunmalıdır.");
            }
            reddet(() -> new Istasyon(null, 1));
            reddet(() -> new Istasyon(Bolge.KIZILAY, 0));
            reddet(() -> new Istasyon(Bolge.KIZILAY, 3));
            System.out.println("BAŞARILI — 12 bölge, 24 benzersiz istasyon, 216 bölme.");

            AliciHesabi hesap = new AliciHesabi("test.hesap", "Test Alıcı", "05550000009");
            dogrula(LocalDate.now().equals(hesap.kayitTarihi()), "Yeni hesabın kayıt tarihi eksik.");
            dogrula(!hesap.toString().contains(hesap.telefon()), "Telefon maskelenmemiş.");
            dogrula(new AliciHesabi("eski.hesap", "Eski Hesap", "05550000008", null).kayitTarihi() == null,
                    "Bilinmeyen geçmiş tarih uydurulmamalı.");
            reddet(() -> new AliciHesabi("", "Test", "05550000009"));
            reddet(() -> new AliciHesabi("test.hesap", "Test", "0"));
            System.out.println("BAŞARILI — Hesap doğrulama, kayıt tarihi ve telefon maskeleme.");

            Gonderi gonderi = new Paket("TEST000101", "Test", "", "Demo Firma", Boyut.KUCUK);
            reddet(() -> gonderi.setAlici(null));
            reddet(() -> gonderi.setAlici("a".repeat(81)));
            reddet(() -> gonderi.setAliciHesabi(null));
            reddet(() -> gonderi.setAliciHesabi("a".repeat(33)));
            reddet(() -> gonderi.setFirma(null));
            reddet(() -> gonderi.setFirma("a".repeat(81)));
            reddet(() -> gonderi.setBoyut(null));
            reddet(() -> gonderi.noktaSec(null));
            reddet(() -> gonderi.noktaSec("25"));
            gonderi.setAliciHesabi("");
            gonderi.noktaSec("Kizilay-1");
            dogrula("Kızılay-1".equals(gonderi.getNoktaNo()), "İstasyon doğrulaması başarısız.");
            reddet(() -> gonderi.kuryeGrubunaEkle(null));
            reddet(() -> gonderi.kuryeGrubunaEkle("K-123"));
            gonderi.kuryeGrubunaEkle("K-TEST000101");
            gonderi.dolabaYerlestir(new TeslimatKaydi(gonderi.getTakipNo(), "Kızılay-1", "Kızılay-1-K1"));
            reddet(() -> gonderi.teslimKoduAta(null));
            reddet(() -> gonderi.teslimKoduAta("12345"));
            gonderi.teslimKoduAta("012345");
            dogrula("012345".equals(gonderi.getTeslimKodu()), "Geçerli teslim kodu saklanmadı.");
            System.out.println("BAŞARILI — Gönderi setter'larında null, biçim, uzunluk ve aralık kontrolleri.");

            Dolap dolap = new TeslimatNoktasi("Kızılay-1").getDolaplar().getFirst();
            reddet(() -> dolap.yerlestir(null));
            reddet(() -> dolap.yerlestir("123"));
            dolap.yerlestir(gonderi.getTakipNo());
            dogrula(dolap.doluMu(), "Dolap doluluk durumu değişmedi.");
            try {
                dolap.yerlestir("TEST000102");
                throw new IllegalStateException("Dolu dolap ikinci gönderiyi kabul etti.");
            } catch (DolapDoluException beklenen) {
                System.out.println("BAŞARILI — Checked DolapDoluException ile ikinci atama reddedildi.");
            }
            dolap.bosalt();
            dogrula(!dolap.doluMu(), "Dolap düzgün boşaltılmadı.");
            dogrula(gonderi.equals(new Evrak(gonderi.getTakipNo(), "Test", "", "Demo Firma", Boyut.KUCUK)),
                    "Gönderi eşitliği takip numarasına göre çalışmıyor.");
            System.out.println("MODEL DOĞRULAMA TESTİ: BAŞARILI");
        } catch (DolapDoluException | RuntimeException hata) {
            throw new IOException("Model doğrulama testi başarısız: " + hata.getMessage(), hata);
        }
    }

    /**
     * Bir test koşulu gerçekleşmediyse açıklayıcı hata verir.
     */
    private static void dogrula(boolean kosul, String mesaj) {
        if (!kosul) throw new IllegalStateException(mesaj);
    }

    /**
     * Geçersiz model işleminin beklenen unchecked özel exception'ı ürettiğini doğrular.
     */
    private static void reddet(ModelIslemi islem) throws DolapDoluException {
        try {
            islem.uygula();
        } catch (GecersizKargoException beklenen) {
            return;
        }
        throw new IllegalStateException("Geçersiz model girdisi kabul edildi.");
    }

    /**
     * Bir model işleminde checked dolap hatasının da iletilebilmesini sağlayan test sözleşmesi.
     */
    @FunctionalInterface
    private interface ModelIslemi {
        /**
         * Test edilen işlemi çağırır.
         */
        void uygula() throws DolapDoluException;
    }
}
