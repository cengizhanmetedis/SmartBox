package app;

import exception.GecersizKargoException;
import exception.DolapDoluException;
import java.io.IOException;
import java.util.Scanner;
import java.util.function.UnaryOperator;
import model.Boyut;
import model.Gonderi;
import model.GonderiTuru;
import service.KargoYonetimi;

/** Kayıt, takip ve dolap işlemlerini konsoldan çalıştırır. */
final class KonsolMenu {
    private static final String IPTAL_KOMUTU = ":iptal";

    private final KargoYonetimi kargoYonetimi;
    private final Scanner girdi;

    /** Menünün kullanacağı hizmeti ve klavye girdisini alır. */
    KonsolMenu(KargoYonetimi kargoYonetimi, Scanner girdi) {
        this.kargoYonetimi = kargoYonetimi;
        this.girdi = girdi;
    }

    /** Çıkış seçilene veya girdi bitene kadar menüyü çalıştırır. */
    void calistir() {
        int secim;
        do {
            System.out.println();
            System.out.println("1. Gönderi kaydet");
            System.out.println("2. Takip numarasıyla sorgula");
            System.out.println("3. Teslimat noktası seç");
            System.out.println("4. Gönderiyi dolaba yerleştir");
            System.out.println("5. Dolap panellerini göster");
            System.out.println("0. Çıkış");
            try {
                secim = sayiOku("Seçim", 0, 5, this::satirOku);
                switch (secim) {
                    case 0 -> System.out.println("SmartBox kapatıldı.");
                    case 1 -> kaydet();
                    case 2 -> sorgula();
                    case 3 -> noktaSec();
                    case 4 -> dolabaYerlestir();
                    case 5 -> kargoYonetimi.panelleriYazdir();
                    default -> throw new IllegalStateException("Beklenmeyen menü seçimi.");
                }
            } catch (KayitIptal hata) {
                System.out.println("Kayıt iptal edildi.");
                secim = -1; } catch (GecersizKargoException | DolapDoluException hata) {
                System.out.println("Uyarı — " + hata.getMessage());
                secim = -1;
            } catch (IOException hata) {
                System.out.println("Dosya hatası — " + hata.getMessage());
                secim = -1;
            } catch (GirdiBitti hata) {
                System.out.println();
                System.out.println("Girdi sona erdi.");
                return;
            }
        } while (secim != 0);
    }

    /** Form tamamlanıp onaylandığında gönderiyi kaydeder. */
    private void kaydet() throws IOException {
        System.out.println("Gönderi kaydı. Ana menüye dönmek için :iptal yazın.");
        String alici = metinOku("Alıcı adı", Gonderi::aliciDogrula);
        String hesap = metinOku("Alıcı hesabı", Gonderi::aliciHesabiDogrula);
        String firma = metinOku("Kargo firması", Gonderi::firmaDogrula);
        GonderiTuru tur = switch (sayiOku("Tür (1 Paket, 2 Evrak)", 1, 2, this::kayitSatiriOku)) {
            case 1 -> GonderiTuru.PAKET;
            case 2 -> GonderiTuru.EVRAK;
            default -> throw new IllegalStateException("Beklenmeyen gönderi türü.");
        };
        Boyut boyut = switch (sayiOku("Boyut (1 Küçük, 2 Orta, 3 Büyük)", 1, 3, this::kayitSatiriOku)) {
            case 1 -> Boyut.KUCUK;
            case 2 -> Boyut.ORTA;
            case 3 -> Boyut.BUYUK;
            default -> throw new IllegalStateException("Beklenmeyen boyut.");
        };

        ozetGoster(alici, hesap, firma, tur, boyut);
        if (sayiOku("Onay (1 Kaydet, 0 Vazgeç)", 0, 1, this::kayitSatiriOku) == 0) {
            throw new KayitIptal();
        }

        Gonderi gonderi = kargoYonetimi.kaydet(tur, alici, hesap, firma, boyut);
        System.out.println("Gönderi kaydedildi.");
        System.out.println("Takip numarası > " + gonderi.getTakipNo());
        System.out.println("Durum > " + gonderi.getDurum());
    }

    /** Kullanıcının dosyaya yazılacak bilgileri kontrol etmesini sağlar. */
    private void ozetGoster(String alici, String hesap, String firma, GonderiTuru tur, Boyut boyut) {
        System.out.println();
        System.out.println("Kayıt özeti");
        System.out.println("Alıcı adı > " + alici);
        System.out.println("Alıcı hesabı > " + hesap);
        System.out.println("Kargo firması > " + firma);
        System.out.println("Tür > " + tur);
        System.out.println("Boyut > " + boyut);
    }/** Hatalı metin girildiğinde yalnızca o alanı tekrar sorar. */
    private String metinOku(String etiket, UnaryOperator<String> dogrula) {
        while (true) {
            String deger = kayitSatiriOku(etiket);
            try {
                return dogrula.apply(deger);
            } catch (GecersizKargoException hata) {
                System.out.println("Uyarı — " + hata.getMessage());
            }
        }
    }

    /** İptal komutunu yalnızca kayıt formunda değerlendirir. */
    private String kayitSatiriOku(String etiket) {
        String deger = satirOku(etiket);
        if (IPTAL_KOMUTU.equalsIgnoreCase(deger.strip())) {
            throw new KayitIptal();
        }
        return deger;
    }

    /** Tek bir gönderinin kayıt bilgilerini gösterir. */
    private void sorgula() throws IOException {
        Gonderi gonderi = kargoYonetimi.sorgula(satirOku("Takip numarası"));
        System.out.println("Takip no | Alıcı | Hesap | Firma | Tür | Boyut | Durum | Teslimat bilgileri (varsa)");
        System.out.println(gonderi);
    }

    /** Gönderiye N1 veya N2 teslimat noktasını seçtirir. */
    private void noktaSec() throws IOException, DolapDoluException {
        String takipNo = satirOku("Takip numarası");
        String noktaNo = satirOku("Teslimat noktası (N1/N2)");
        Gonderi gonderi = kargoYonetimi.noktaSec(takipNo, noktaNo);
        System.out.println("Teslimat noktası seçildi.");
        System.out.println(gonderi);
    }

    /** Gönderiyi seçilen noktadaki en küçük uygun boş dolaba yerleştirir. */
    private void dolabaYerlestir() throws IOException, DolapDoluException {
        Gonderi gonderi = kargoYonetimi.dolabaYerlestir(satirOku("Takip numarası"));
        System.out.println("Gönderi dolaba yerleştirildi.");
        System.out.println(gonderi);
    }

    /** Hatalı seçimde aynı alanı tekrar sorar. */
    private int sayiOku(String etiket, int altSinir, int ustSinir, UnaryOperator<String> oku) { while (true) {
        try {
            int deger = Integer.valueOf(oku.apply(etiket).strip());
            if (deger >= altSinir && deger <= ustSinir) {
                return deger;
            }
        } catch (NumberFormatException hata) {
            System.out.println("Uyarı — Bir tam sayı girin.");
            continue;
        }
        System.out.println("Uyarı — " + altSinir + " ile " + ustSinir + " arasında bir seçim yapın.");
    }
    }

    /** Girdi akışı biterse yarım kalan işlemi iptal eder. */
    private String satirOku(String etiket) {
        System.out.print(etiket + " > ");
        if (!girdi.hasNextLine()) {
            throw new GirdiBitti();
        }
        return girdi.nextLine();
    }

    /** Yarım kalan kayıt formundan ana menüye döner. */
    private static final class KayitIptal extends RuntimeException {
        private static final long serialVersionUID = 1L;
    }

    /** Konsol girdisinin kapandığını menü döngüsüne bildirir. */
    private static final class GirdiBitti extends RuntimeException {
        private static final long serialVersionUID = 1L;
    }
}