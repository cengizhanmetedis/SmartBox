package app;

import exception.DolapDoluException;
import exception.GecersizKargoException;
import java.io.IOException;
import model.Boyut;
import model.Durum;
import model.Gonderi;
import model.GonderiTuru;
import service.KargoYonetimi;

/** Gönderilerin kayıt, takip, yönlendirme ve yönetim işlemlerini sunar. */
final class YonetimKonsolu {
    private final KargoYonetimi kargoYonetimi;
    private final KonsolGirdisi girdi;

    /** Gönderi yönetimi için ortak hizmeti ve konsol girdisini alır. */
    YonetimKonsolu(KargoYonetimi kargoYonetimi, KonsolGirdisi girdi) {
        this.kargoYonetimi = kargoYonetimi;
        this.girdi = girdi;
    }

    /** Kullanıcı ana konsola dönene kadar yönetim işlemlerini sunar. */
    void calistir() {
        girdi.menu("Gönderi yönetimi konsolu", "Ana konsola dön", new String[] {
                "Gönderi kaydet", "Takip numarasıyla sorgula", "Teslimat noktası seç",
                "Ara, filtrele ve sırala", "Gönderiyi düzelt", "Gönderiyi sil",
                "Yaklaşan ve dolan teslim süreleri", "Süresi dolan gönderiyi iade et",
                "Durum ve doluluk özeti"
        }, secim -> {
            switch (secim) {
                case 1 -> kaydet();
                case 2 -> sorgula();
                case 3 -> noktaSec();
                case 4 -> yonetimdeAra();
                case 5 -> duzelt();
                case 6 -> sil();
                case 7 -> kargoYonetimi.sureleriYazdir();
                case 8 -> iadeEt();
                case 9 -> kargoYonetimi.durumOzetiYazdir();
                default -> throw new IllegalStateException("Beklenmeyen yönetim menüsü seçimi.");
            }
        });
    }

    /** Form tamamlanıp onaylandığında gönderiyi kaydeder. */
    private void kaydet() throws IOException {
        System.out.println("Gönderi kaydı. Vazgeçmek için :iptal yazın.");
        GonderiFormu form = formOku();
        Gonderi gonderi = kargoYonetimi.kaydet(form.tur(), form.alici(), form.hesap(), form.firma(), form.boyut());
        System.out.println("Gönderi kaydedildi.");
        System.out.println("Takip numarası > " + gonderi.getTakipNo());
        System.out.println("Durum > " + gonderi.getDurum());
    }

    /** Yeni kayıt ve düzeltme için aynı doğrulamaları ve onayı kullanır. */
    private GonderiFormu formOku() {
        String alici = girdi.metinOku("Alıcı adı", Gonderi::aliciDogrula);
        String hesap = girdi.metinOku("Alıcı hesabı", Gonderi::aliciHesabiDogrula);
        String firma = girdi.metinOku("Kargo firması", Gonderi::firmaDogrula);
        GonderiTuru tur = switch (girdi.sayiOku("Tür (1 Paket, 2 Evrak)", 1, 2, girdi::kayitSatiriOku)) {
            case 1 -> GonderiTuru.PAKET;
            case 2 -> GonderiTuru.EVRAK;
            default -> throw new IllegalStateException("Beklenmeyen gönderi türü.");
        };
        Boyut boyut = switch (girdi.sayiOku("Boyut (1 Küçük, 2 Orta, 3 Büyük)", 1, 3, girdi::kayitSatiriOku)) {
            case 1 -> Boyut.KUCUK;
            case 2 -> Boyut.ORTA;
            case 3 -> Boyut.BUYUK;
            default -> throw new IllegalStateException("Beklenmeyen boyut.");
        };

        ozetGoster(alici, hesap, firma, tur, boyut);
        if (girdi.sayiOku("Onay (1 Kaydet, 0 Vazgeç)", 0, 1, girdi::kayitSatiriOku) == 0) {
            throw new KonsolGirdisi.IslemIptal();
        }

        return new GonderiFormu(alici, hesap, firma, tur, boyut);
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
    }

    /** Tek bir gönderinin kayıt bilgilerini gösterir. */
    void sorgula() throws IOException {
        Gonderi gonderi = kargoYonetimi.sorgula(girdi.satirOku("Takip numarası"));
        System.out.println("Takip no | Alıcı | Hesap | Firma | Tür | Boyut | Durum | Teslimat bilgileri (varsa)");
        System.out.println(gonderi);
    }

    /** Gönderiye N1 veya N2 teslimat noktasını seçtirir. */
    private void noktaSec() throws IOException, DolapDoluException {
        String takipNo = girdi.satirOku("Takip numarası");
        String noktaNo = girdi.satirOku("Teslimat noktası (N1/N2)");
        Gonderi gonderi = kargoYonetimi.noktaSec(takipNo, noktaNo);
        System.out.println("Teslimat noktası seçildi.");
        System.out.println(gonderi);
    }

    /** Arama, filtre ve sıralama seçimlerini toplar. */
    private void yonetimdeAra() throws IOException {
        String metin = girdi.satirOku("Takip no, alıcı, hesap veya firma (boş: tümü)");
        Durum durum = filtreSec("Durum", Durum.values());
        GonderiTuru tur = filtreSec("Tür", GonderiTuru.values());
        Boyut boyut = filtreSec("Boyut", Boyut.values());
        String nokta = girdi.satirOku("Teslimat noktası (N1/N2, boş: tümü)");
        int sira = girdi.sayiOku("Sıralama (1 Takip no, 2 Alıcı, 3 Boyut)", 1, 3, girdi::satirOku);
        girdi.listeYaz(kargoYonetimi.ara(metin, durum, tur, boyut, nokta, KargoYonetimi.Siralama.values()[sira - 1]));
    }

    /** Bir enum listesini, tüm değerleri seçme seçeneğiyle sunar. */
    private <T extends Enum<T>> T filtreSec(String etiket, T[] secenekler) {
        StringBuilder etiketler = new StringBuilder(etiket).append(" (0 Tümü");
        for (int i = 0; i < secenekler.length; i++) {
            etiketler.append(", ").append(i + 1).append(' ').append(secenekler[i].name());
        }
        int secim = girdi.sayiOku(etiketler.append(')').toString(), 0, secenekler.length, girdi::satirOku);
        return secim == 0 ? null : secenekler[secim - 1];
    }

    /** Kayıtlı gönderinin mevcut bilgilerini gösterip düzeltme formunu açar. */
    private void duzelt() throws IOException {
        Gonderi onceki = kargoYonetimi.sorgula(girdi.satirOku("Takip numarası"));
        kayitliMi(onceki);
        System.out.println("Mevcut kayıt > " + onceki);
        System.out.println("Yeni bilgileri girin. Vazgeçmek için :iptal yazın.");
        GonderiFormu form = formOku();
        Gonderi yeni = kargoYonetimi.duzelt(onceki.getTakipNo(), form.tur(), form.alici(),
                form.hesap(), form.firma(), form.boyut());
        System.out.println("Gönderi düzeltildi.");
        System.out.println(yeni);
    }

    /** Silinecek gönderiyi gösterir ve onaydan sonra siler. */
    private void sil() throws IOException {
        Gonderi gonderi = kargoYonetimi.sorgula(girdi.satirOku("Takip numarası"));
        kayitliMi(gonderi);
        System.out.println(gonderi);
        if (girdi.sayiOku("Onay (1 Sil, 0 Vazgeç)", 0, 1, girdi::satirOku) == 0) {
            throw new KonsolGirdisi.IslemIptal();
        }
        kargoYonetimi.sil(gonderi.getTakipNo());
        System.out.println("Gönderi silindi.");
    }

    /** Uygun durumda olmayan gönderi için form açılmasını engeller. */
    private void kayitliMi(Gonderi gonderi) {
        if (gonderi.getDurum() != Durum.KAYITLI) {
            throw new GecersizKargoException("Yalnızca KAYITLI gönderiler düzeltilebilir veya silinebilir.");
        }
    }

    /** Görevli, doğru noktada iade işlemini onaylar. */
    private void iadeEt() throws IOException, DolapDoluException {
        String takip = girdi.kayitSatiriOku("Takip numarası");
        String nokta = girdi.kayitSatiriOku("Kargomat noktası (N1/N2)");
        System.out.println(kargoYonetimi.sorgula(takip));
        if (girdi.sayiOku("Onay (1 İade et, 0 Vazgeç)", 0, 1, girdi::kayitSatiriOku) == 0) {
            throw new KonsolGirdisi.IslemIptal();
        }
        System.out.println(kargoYonetimi.iadeEt(takip, nokta));
        System.out.println("Gönderi iade edildi. Dolap boşaltıldı.");
    }

    /** Onay bekleyen gönderi bilgilerini taşır. */
    private record GonderiFormu(String alici, String hesap, String firma, GonderiTuru tur, Boyut boyut) { }
}
