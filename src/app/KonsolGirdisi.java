package app;

import exception.DolapDoluException;
import exception.GecersizKargoException;
import java.io.IOException;
import java.util.List;
import java.util.Scanner;
import java.util.function.UnaryOperator;
import model.Gonderi;
import model.Boyut;
import model.Durum;
import model.GonderiTuru;
import service.KargoYonetimi;

/**
 * Konsolların ortak menü, girdi doğrulama ve listeleme işlemlerini yürütür.
 */
final class KonsolGirdisi {
    private static final String IPTAL_KOMUTU = ":iptal";
    private static final String BASLIK_RENGI = "\u001B[36m";
    private static final String UYARI_RENGI = "\u001B[33m";
    private static final String HATA_RENGI = "\u001B[31m";
    private static final String RENK_SIFIRLA = "\u001B[0m";
    private static final boolean RENK_ETKIN = renkDestekleniyor();
    private final Scanner tarayici;

    /**
     * Açık olan tek klavye tarayıcısını kullanır.
     */
    KonsolGirdisi(Scanner tarayici) {
        this.tarayici = tarayici;
    }

    /**
     * ANSI destekli terminallerde renk kullanır; NO_COLOR veya SMARTBOX_RENK=0 ile kapatılabilir.
     */
    private static boolean renkDestekleniyor() {
        if (System.getenv("NO_COLOR") != null || "0".equals(System.getenv("SMARTBOX_RENK"))) return false;
        if ("1".equals(System.getenv("SMARTBOX_RENK"))) return true;
        String terminal = System.getenv("TERM");
        return System.console() != null
                && (System.getenv("WT_SESSION") != null || (terminal != null && !terminal.equals("dumb")));
    }

    /**
     * Renk kapalıyken de başlık, uyarı ve hata etiketlerini aynen korur.
     */
    private static void renkliYaz(String metin, String renk) {
        System.out.println(RENK_ETKIN ? renk + metin + RENK_SIFIRLA : metin);
    }

    /**
     * Başarılı veya hatalı bir işlemden sonra aynı ekranı yeniden gösterir.
     */
    void menu(String baslik, String cikis, String[] secenekler, MenuIslemi islem) {
        while (true) {
            System.out.println("\n==============================");
            renkliYaz(baslik, BASLIK_RENGI);
            System.out.println("==============================");
            for (int i = 0; i < secenekler.length; i++) {
                System.out.println((i + 1) + ". " + secenekler[i]);
            }
            System.out.println("0. " + cikis);
            int secim = sayiOku("Seçim", 0, secenekler.length, this::satirOku);
            if (secim == 0) {
                return;
            }
            try {
                islem.uygula(secim);
            } catch (IslemIptal hata) {
                System.out.println("İşlem iptal edildi.");
            } catch (GecersizKargoException | DolapDoluException hata) {
                renkliYaz("Uyarı — " + hata.getMessage(), UYARI_RENGI);
            } catch (IOException hata) {
                renkliYaz("Dosya hatası — " + hata.getMessage(), HATA_RENGI);
            }
        }
    }

    /**
     * Hatalı metin girildiğinde yalnızca o alanı tekrar sorar.
     */
    String metinOku(String etiket, UnaryOperator<String> dogrula) {
        while (true) {
            String deger = kayitSatiriOku(etiket);
            try {
                return dogrula.apply(deger);
            } catch (GecersizKargoException hata) {
                renkliYaz("Uyarı — " + hata.getMessage(), UYARI_RENGI);
            }
        }
    }

    /**
     * İptal komutunu gönderi formunda değerlendirir.
     */
    String kayitSatiriOku(String etiket) {
        String deger = satirOku(etiket);
        if (IPTAL_KOMUTU.equalsIgnoreCase(deger.strip())) {
            throw new IslemIptal();
        }
        return deger;
    }

    /**
     * Liste boş olduğunda sonuç mesajı, dolu olduğunda gönderi satırlarını gösterir.
     */
    void listeYaz(List<? extends Gonderi> gonderiler) {
        if (gonderiler.isEmpty()) {
            System.out.println("Eşleşen gönderi yok.");
            return;
        }
        for (Gonderi gonderi : gonderiler) {
            System.out.println(gonderi);
        }
    }

    /**
     * Operasyon ekranlarında kişisel veri olmadan gönderi özetlerini gösterir.
     */
    void operasyonListeYaz(List<? extends Gonderi> gonderiler) {
        if (gonderiler.isEmpty()) { System.out.println("Eşleşen gönderi yok."); return; }
        for (Gonderi g : gonderiler) System.out.println(g.operasyonOzeti());
    }

    /**
     * Uzun takip numarası yerine listeden seçim yapmayı sağlar.
     */
    Gonderi gonderiSec(List<? extends Gonderi> gonderiler) {
        if (gonderiler.isEmpty()) throw new GecersizKargoException("Listelenecek gönderi yok.");
        for (int i=0; i<gonderiler.size(); i++)
            System.out.println((i+1) + ". " + gonderiler.get(i).operasyonOzeti());
        int secim = sayiOku("Gönderi seç (0: Geri)", 0, gonderiler.size(), this::kayitSatiriOku);
        if (secim == 0) throw new IslemIptal();
        return gonderiler.get(secim-1);
    }

    /**
     * Nokta seçimini standartlaştırır.
     */
    String noktaOku() {
        System.out.println("Çankaya | 12 bölge, 24 örnek SmartBox istasyonu");
        for (model.Bolge bolge : model.Bolge.values()) {
            System.out.println(bolge.getEtiket());
            for (model.Istasyon i : model.Istasyon.tumu())
                if (i.bolge() == bolge) System.out.print("  " + i.getListeNumarasi() + ". " + i.getNoktaNo());
            System.out.println();
        }
        return metinOku("İstasyon (1-24 veya istasyon adı)", model.Istasyon::dogrula);
    }

    /**
     * Otomatik atama özetini hem yönetim hem dağıtım ekranında aynı biçimde gösterir.
     */
    void otomatikAtamaYaz(service.KargoYonetimi.OtomatikAtamaSonucu sonuc) {
        System.out.println("Otomatik kurye ataması tamamlandı.");
        kuryeAtamalariYaz(sonuc.gruplar());
        System.out.println("Atanan gönderi: " + sonuc.atanan() + " | Yeni kurye grubu: " + sonuc.gruplar().size());
        System.out.println("İstasyon seçimi bekleyen: " + sonuc.bolgeBekleyen());
        System.out.println("Telefon doğrulaması bekleyen: " + sonuc.telefonBekleyen());
        System.out.println("Kapasite nedeniyle bekleyen: " + sonuc.kapasiteBekleyen());
    }

    /**
     * Aktif atamaların kodları yalnız yetkili menülerden görülebilir.
     */
    void kuryeAtamalariYaz(List<service.KargoYonetimi.BolgeAtamasi> gruplar) {
        if (gruplar.isEmpty()) System.out.println("Listelenecek kurye ataması yok.");
        for (var grup : gruplar) {
            System.out.println(grup.bolge() + " | Kurye kodu: " + grup.kuryeKodu()
                    + " | " + grup.gonderiSayisi() + " gönderi");
            for (var durak : grup.istasyonlar())
                System.out.println("  " + durak.istasyon() + ": " + durak.gonderiSayisi() + " gönderi");
        }
    }

    /**
     * Yetkili yönetim ekranlarında bir veya tüm bekleyen gönderilerin kurye atamasını geri alır.
     */
    void kuryeAtamasiniGeriAl(KargoYonetimi yonetim) throws IOException {
        var gruplar = yonetim.aktifKuryeAtamalari();
        kuryeAtamalariYaz(gruplar);
        if (gruplar.isEmpty()) return;
        String kod = metinOku("Kurye grup kodu", Gonderi::kuryeKoduDogrula);
        List<Gonderi> bekleyenler = yonetim.grupListele(kod).stream()
                .filter(g -> g.getDurum() == Durum.NOKTA_SECILDI).toList();
        if (bekleyenler.isEmpty())
            throw new GecersizKargoException("Bu grupta ataması geri alınabilecek gönderi yok.");
        int secim = sayiOku("1: Bir gönderi seç, 2: Tüm bekleyenleri çıkar, 0: Vazgeç",
                0, 2, this::kayitSatiriOku);
        if (secim == 0) throw new IslemIptal();
        List<String> takipler = secim == 1
                ? List.of(gonderiSec(bekleyenler).getTakipNo())
                : bekleyenler.stream().map(Gonderi::getTakipNo).toList();
        System.out.println(takipler.size() + " gönderi yeniden kurye atamasına açılacak. İstasyon seçimi korunacak.");
        if (sayiOku("Onay (1 Geri al, 0 Vazgeç)", 0, 1, this::kayitSatiriOku) == 0)
            throw new IslemIptal();
        List<Gonderi> cikarilanlar = yonetim.gruptanCikar(kod, takipler);
        System.out.println(cikarilanlar.size() + " gönderinin kurye ataması geri alındı.");
        operasyonListeYaz(cikarilanlar);
    }

    /**
     * Kullanıcının seçtiği sayısal menü değerini Boyut enum değerine dönüştürür.
     */
    Boyut boyutOku() {
        return Boyut.values()[sayiOku("Boyut (1 Küçük, 2 Orta, 3 Büyük)", 1, 3, this::kayitSatiriOku)-1];
    }

    /**
     * Kullanıcının menüden seçtiği gönderi türünü GonderiTuru enum değeri olarak döndürür.
     */
    GonderiTuru turOku() {
        return GonderiTuru.menuSecimi(sayiOku(GonderiTuru.menuEtiketi(), 1, GonderiTuru.values().length, this::kayitSatiriOku));
    }

    /**
     * Kalıcı işlem geçmişini metinsel, ekran okuyucu dostu sırada gösterir.
     */
    void gecmisYaz(Gonderi gonderi) {
        System.out.println("İşlem geçmişi | " + gonderi.getTakipNo());
        if (gonderi.getGecmis().isEmpty()) System.out.println("Eski kaydın ayrıntılı geçmişi tutulmamış.");
        for (String olay : gonderi.getGecmis()) System.out.println("- " + olay);
    }

    /**
     * Maskeli alıcı numarasını ve kodun gerçek SMS yerine demo dosyasından okunacağını kullanıcıya
     * bildirir.
     */
    void smsBilgisi(String maskeliTelefon) {
        System.out.println("Doğrulama kanalı: " + maskeliTelefon);
        if (service.DogrulamaServisi.getInstance().getSmsServisi().demoMu())
            System.out.println("DEMO SMS: data/demo_sms.txt dosyasını ayrı pencerede kontrol edin. Gerçek SMS gönderilmez.");
    }

    /**
     * Hatalı seçimde aynı alanı tekrar sorar.
     */
    int sayiOku(String etiket, int altSinir, int ustSinir, UnaryOperator<String> oku) {
        while (true) {
            try {
                int deger = Integer.valueOf(oku.apply(etiket).strip());
                if (deger >= altSinir && deger <= ustSinir) {
                    return deger;
                }
            } catch (NumberFormatException hata) {
                renkliYaz("Uyarı — Bir tam sayı girin.", UYARI_RENGI);
                continue;
            }
            renkliYaz("Uyarı — " + altSinir + " ile " + ustSinir + " arasında bir seçim yapın.", UYARI_RENGI);
        }
    }

    /**
     * Girdi akışı biterse yarım kalan işlemi iptal eder.
     */
    String satirOku(String etiket) {
        System.out.print(etiket + " > ");
        if (!tarayici.hasNextLine()) {
            throw new GirdiBitti();
        }
        return tarayici.nextLine();
    }

    /**
     * Menüdeki sayısal seçimin bağlı olduğu işlemi çalıştıran işlevsel arayüz.
     */
    @FunctionalInterface
    interface MenuIslemi {
        /**
         * Kullanıcının menüde seçtiği işlemi yürütür.
         */
        void uygula(int secim) throws IOException, DolapDoluException;
    }

    /**
     * Formun veya onayın iptal edildiğini menüye bildirir.
     */
    static final class IslemIptal extends RuntimeException {
        private static final long serialVersionUID = 1L;
    }

    /**
     * Girdi akışının kapandığını ana menüye bildirir.
     */
    static final class GirdiBitti extends RuntimeException {
        private static final long serialVersionUID = 1L;
    }
}
