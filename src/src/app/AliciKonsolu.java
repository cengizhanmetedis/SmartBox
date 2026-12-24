package app;

import java.io.IOException;
import java.time.LocalDateTime;
import exception.DolapDoluException;
import exception.GecersizKargoException;
import model.Durum;
import model.Gonderi;
import service.KargoYonetimi;
import service.KargoYonetimi.AliciOturumu;
import util.Bicimlendirici;
import util.Telefon;

/**
 * SMS onayıyla telefon sahipliğini doğrulayan alıcı konsoludur; kayıtlı hesapla eşleşmeyen
 * telefonlar misafir olarak kullanılır.
 */
final class AliciKonsolu {
    private final KargoYonetimi kargoYonetimi;
    private final KonsolGirdisi girdi;

    /**
     * Ortak hizmeti ve konsol girdisini alır.
     */
    AliciKonsolu(KargoYonetimi kargoYonetimi, KonsolGirdisi girdi) {
        this.kargoYonetimi = kargoYonetimi; this.girdi = girdi;
    }

    /**
     * Telefon numarasına gönderilen demo SMS kodunu doğrular ve alıcı için 30 dakikalık oturum
     * açar.
     */
    void calistir() throws IOException {
        System.out.println("Telefonla giriş yapın. Kayıtlı numaralar hesabına, diğerleri misafir oturumuna yönlendirilir.");
        String telefon = girdi.metinOku("Telefon", Telefon::dogrula);
        String id = kargoYonetimi.aliciOnayiBaslat(telefon);
        girdi.smsBilgisi(Telefon.maskele(telefon));
        AliciOturumu oturum = oturumAc(telefon, id);
        if (!oturum.kayitliHesapMi()) System.out.println("Misafir telefon bilgisi teslim veya iade tamamlandığında gönderiden kaldırılır.");
        girdi.menu(oturum.etiket() + " | " + oturum.maskeliTelefon(), "Oturumu kapat", new String[]{
                "Taleplerim ve kargolarım / istasyon seçimi", "Kargo firması için teslimat referansı oluştur", "Teslimat istasyonları ve doluluk", "Dolapların metinsel görünümü"
        }, secim -> {
            switch (secim) {
                case 1 -> gonderiMenu(oturum);
                case 2 -> talepOlustur(oturum);
                case 3 -> kargoYonetimi.panelleriYazdir();
                case 4 -> kargoYonetimi.metinPanelleriYazdir();
                default -> throw new IllegalStateException("Beklenmeyen menü seçimi.");
            }
        });
    }

    /**
     * Kullanıcıya aynı SMS oturumunda üç doğrulama denemesi sağlar.
     */
    private AliciOturumu oturumAc(String telefon, String id) throws IOException {
        for (int i=0; i<3; i++) {
            String kod = girdi.kayitSatiriOku("SMS giriş kodu");
            try { return kargoYonetimi.aliciOturumuAc(telefon,id,kod); }
            catch (GecersizKargoException hata) {
                System.out.println("Uyarı — " + hata.getMessage());
                if (i==2 || hata.getMessage().contains("süresi") || hata.getMessage().contains("kilitli")) throw hata;
            }
        }
        throw new GecersizKargoException("Oturum doğrulanamadı.");
    }

    /**
     * Kargo kaydı öncesi yalnız kişisel veri içermeyen referansı üretir.
     */
    private void talepOlustur(AliciOturumu oturum) throws IOException {
        Gonderi g = kargoYonetimi.misafirTalebiOlustur(oturum);
        System.out.println("Teslimat referansı > " + g.getTakipNo());
        System.out.println("Kargo firmasıyla yalnızca bu referansı paylaşın. Telefon ve üyelik bilgisi paylaşılmaz.");
        System.out.println("Firma gönderiyi kaydettikten sonra Taleplerim ve kargolarım menüsünden istasyonunuzu seçin.");
    }

    /**
     * Durumuna göre yalnız kullanılabilir gönderi işlemlerini gösterir.
     */
    private void gonderiMenu(AliciOturumu oturum) throws IOException, DolapDoluException {
        Gonderi g = girdi.gonderiSec(kargoYonetimi.aliciGonderileri(oturum));
        System.out.println(g.operasyonOzeti());
        if (g.getDurum()==Durum.TALEP_OLUSTURULDU) {
            System.out.println("İstasyon seçimi, kargo firması kaydından sonra yapılabilir.");
            int secim = girdi.sayiOku("1: İşlem geçmişi, 2: Kullanılmamış referansı iptal et, 0: Geri",
                    0, 2, girdi::kayitSatiriOku);
            if (secim == 1) girdi.gecmisYaz(g);
            else if (secim == 2 && girdi.sayiOku("Onay (1 İptal et, 0 Vazgeç)", 0, 1, girdi::kayitSatiriOku)==1) {
                kargoYonetimi.referansIptal(oturum, g.getTakipNo());
                System.out.println("Referans iptal edildi.");
            }
        } else if (g.getKuryeKodu()==null && (g.getDurum()==Durum.KAYITLI || g.getDurum()==Durum.NOKTA_SECILDI)) {
            girdi.menu("Gönderi | "+g.getTakipNo(), "Geri", new String[]{"Teslimat istasyonu seç veya değiştir", "İşlem geçmişi"}, secim -> {
                if (secim==1) {
                    kargoYonetimi.kapasiteOnerisi(g.getBoyut());
                    System.out.println(kargoYonetimi.aliciNoktaSec(oturum,g.getTakipNo(),girdi.noktaOku()).operasyonOzeti());
                } else girdi.gecmisYaz(guncel(oturum,g.getTakipNo()));
            });
        } else if (g.getDurum()==Durum.YERLESTIRILDI) {
            girdi.menu("Gönderi | "+g.getTakipNo(), "Geri", new String[]{"İlk teslim kodu ve son teslim zamanı","İşlem geçmişi"}, secim -> {
                if(secim==1) teslimBilgisi(kargoYonetimi.aliciTeslimBilgisi(oturum,g.getTakipNo()));
                else girdi.gecmisYaz(guncel(oturum,g.getTakipNo()));
            });
        } else {
            girdi.gecmisYaz(g);
        }
    }

    /**
     * Sahiplik denetimli güncel sürümü okur.
     */
    private Gonderi guncel(AliciOturumu oturum, String takip) throws IOException {
        for (Gonderi g : kargoYonetimi.aliciGonderileri(oturum))
            if (takip.equals(g.getTakipNo())) return g;
        throw new GecersizKargoException("Gönderi artık oturumunuza ait değil.");
    }

    /**
     * Kargomata götürülecek ilk kodu, sadece doğrulanmış oturuma gösterir.
     */
    private void teslimBilgisi(Gonderi g) {
        var kayit = g.getTeslimatKaydi();
        System.out.println("Nokta: " + g.getNoktaNo());
        System.out.println("Son teslim zamanı: " + Bicimlendirici.tarihSaat(kayit.getSonTeslimZamani()));
        if (kayit.suresiDolduMu(LocalDateTime.now())) System.out.println("Teslim süresi dolmuş.");
        else {
            if(kayit.suresiYaklastiMi(LocalDateTime.now())) System.out.println("Uyarı: Son 24 saat.");
            System.out.println("İlk teslim kodu: " + g.getTeslimKodu());
            System.out.println("Teslim noktasında bu kodu girin. İkinci SMS onayı olmadan dolap açılmaz.");
        }
    }
}
