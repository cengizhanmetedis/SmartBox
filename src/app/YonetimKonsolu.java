package app;

import exception.DolapDoluException;
import exception.GecersizKargoException;
import java.io.IOException;
import model.Boyut;
import model.Durum;
import model.Gonderi;
import model.GonderiTuru;
import model.Paket;
import model.TakipEdilebilir;
import model.TasimaKurallari;
import service.KargoYonetimi;
import util.Telefon;

/**
 * Gönderilerin kayıt, takip, yönlendirme ve yönetim işlemlerini sunar.
 */
final class YonetimKonsolu {
    private final KargoYonetimi kargoYonetimi;
    private final KonsolGirdisi girdi;

    /**
     * Gönderi yönetimi için ortak hizmeti ve konsol girdisini alır.
     */
    YonetimKonsolu(KargoYonetimi kargoYonetimi, KonsolGirdisi girdi) {
        this.kargoYonetimi = kargoYonetimi;
        this.girdi = girdi;
    }

    /**
     * Kullanıcı ana konsola dönene kadar yönetim işlemlerini sunar.
     */
    void calistir() {
        girdi.menu("Gönderi yönetimi konsolu", "Ana konsola dön", new String[] {
                "Gönderi kaydet", "Takip numarasıyla sorgula", "Teslimat istasyonu bekleyenleri listele",
                "Ara, filtrele ve sırala", "Gönderiyi düzelt", "Gönderiyi sil",
                "Yaklaşan ve dolan teslim süreleri", "Süresi dolan gönderiyi iade et",
                "Durum ve doluluk özeti", "Eski telefonsuz gönderiye telefon bağla", "İşlem geçmişi",
                "Bölgelere göre otomatik kuryeye ata", "Aktif kurye atamalarını listele", "Kayıtlı alıcı hesapları",
                "Kurye atamasını geri al"
        }, secim -> {
            switch (secim) {
                case 1 -> kaydet();
                case 2 -> sorgula();
                case 3 -> girdi.operasyonListeYaz(kargoYonetimi.ara(model.Durum.KAYITLI));
                case 4 -> yonetimdeAra();
                case 5 -> duzelt();
                case 6 -> sil();
                case 7 -> kargoYonetimi.sureleriYazdir();
                case 8 -> iadeEt();
                case 9 -> kargoYonetimi.durumOzetiYazdir();
                case 10 -> telefonBagla();
                case 11 -> girdi.gecmisYaz(kargoYonetimi.sorgula(girdi.kayitSatiriOku("Takip numarası")));
                case 12 -> girdi.otomatikAtamaYaz(kargoYonetimi.otomatikKuryeAta());
                case 13 -> girdi.kuryeAtamalariYaz(kargoYonetimi.aktifKuryeAtamalari());
                case 14 -> hesaplariListele();
                case 15 -> girdi.kuryeAtamasiniGeriAl(kargoYonetimi);
                default -> throw new IllegalStateException("Beklenmeyen yönetim menüsü seçimi.");
            }
        });
    }

    /**
     * Form tamamlanıp onaylandığında gönderiyi kaydeder.
     */
    private void kaydet() throws IOException {
        System.out.println("Gönderi kaydı. Vazgeçmek için :iptal yazın.");
        GonderiFormu form = formOku(null);
        Gonderi gonderi = form.boyut() == Boyut.KUCUK
                ? kargoYonetimi.kaydet(form.tur(), form.firma(), form.telefon())
                : kargoYonetimi.kaydet(form.tur(), form.firma(), form.boyut(), form.telefon());
        System.out.println("Gönderi kaydedildi.");
        System.out.println("Takip numarası > " + gonderi.getTakipNo());
        System.out.println("Durum > " + gonderi.getDurum());
        System.out.println("Alıcı türü > " + (gonderi.misafirMi() ? "Misafir" : "Kayıtlı hesap: " + gonderi.getAliciHesabi()));
        System.out.println("Alıcı telefonu kaydedildi, SMS doğrulaması bekleniyor. Alıcı kendi telefonuyla Alıcı / Misafir menüsüne giriş yapıp istasyonunu seçecek.");
    }

    /**
     * Yeni kayıt ve düzeltme için aynı doğrulamaları ve onayı kullanır.
     */
    private GonderiFormu formOku(Gonderi onceki) throws IOException {
        String telefon;
        if (onceki != null && onceki.getTelefon() != null) {
            System.out.println("Doğrulanmış telefon: " + Telefon.maskele(onceki.getTelefon()) + " (değiştirilemez)");
            telefon = null;
        } else if (onceki != null && onceki.getKayitTelefonu() != null) {
            String deger = girdi.metinOku("Alıcı telefonu (Enter: koru)", t -> t.isBlank() ? "" : Telefon.dogrula(t));
            telefon = deger.isEmpty() ? null : deger;
        } else {
            telefon = girdi.metinOku("Alıcı telefonu (05XXXXXXXXX)", Telefon::dogrula);
        }
        String iletisim = telefon != null ? telefon
                : (onceki.getTelefon() != null ? onceki.getTelefon() : onceki.getKayitTelefonu());
        var hesap = kargoYonetimi.telefonlaHesapBul(iletisim);
        System.out.println("Alıcı türü: " + (hesap == null ? "Misafir" : "Kayıtlı hesap — " + hesap.ad()));
        String firma = girdi.metinOku("Kargo firması", Gonderi::firmaDogrula);
        GonderiTuru tur = GonderiTuru.menuSecimi(girdi.sayiOku(
                GonderiTuru.menuEtiketi(), 1, GonderiTuru.values().length, girdi::kayitSatiriOku));
        Boyut boyut = switch (girdi.sayiOku("Boyut (1 Küçük, 2 Orta, 3 Büyük)", 1, 3, girdi::kayitSatiriOku)) {
            case 1 -> Boyut.KUCUK;
            case 2 -> Boyut.ORTA;
            case 3 -> Boyut.BUYUK;
            default -> throw new IllegalStateException("Beklenmeyen boyut.");
        };

        String telefonOzeti = telefon != null ? telefon
                : (onceki.getTelefon() != null ? Telefon.maskele(onceki.getTelefon()) : onceki.getKayitTelefonu());
        ozetGoster(hesap == null ? "Misafir" : hesap.ad(),
                hesap == null ? "" : hesap.hesapAdi(), firma, tur, boyut, telefonOzeti);
        if (girdi.sayiOku("Onay (1 Kaydet, 0 Vazgeç)", 0, 1, girdi::kayitSatiriOku) == 0) {
            throw new KonsolGirdisi.IslemIptal();
        }

        return new GonderiFormu(firma, tur, boyut, telefon);
    }

    /**
     * Kullanıcının dosyaya yazılacak bilgileri kontrol etmesini sağlar.
     */
    private void ozetGoster(String alici, String hesap, String firma, GonderiTuru tur, Boyut boyut, String telefon) {
        System.out.println();
        System.out.println("Kayıt özeti");
        System.out.println("Alıcı > " + alici);
        System.out.println("Alıcı hesabı > " + (hesap.isEmpty() ? "Misafir" : hesap));
        System.out.println("Alıcı telefonu > " + telefon);
        System.out.println("Kargo firması > " + firma);
        System.out.println("Tür > " + tur);
        System.out.println("Boyut > " + boyut);
    }

    /**
     * Tek bir gönderinin kayıt bilgilerini gösterir.
     */
    void sorgula() throws IOException {
        Gonderi gonderi = kargoYonetimi.sorgula(girdi.kayitSatiriOku("Takip numarası"));
        System.out.println("Takip no | Alıcı | Hesap | Firma | Tür | Boyut | Durum | Teslimat bilgileri (varsa)");
        System.out.println(gonderi);
        TakipEdilebilir takip = gonderi;
        System.out.println("Takip durumu: " + takip.getDurum());
        if (gonderi.getTelefon() != null)
            System.out.println("Telefon doğrulaması: Doğrulandı | " + Telefon.maskele(gonderi.getTelefon()));
        else if (gonderi.getKayitTelefonu() != null)
            System.out.println("Telefon doğrulaması: Alıcı SMS onayı bekleniyor | " + Telefon.maskele(gonderi.getKayitTelefonu()));
        else if (gonderi.misafirMi() && (gonderi.getDurum()==Durum.TESLIM_EDILDI || gonderi.getDurum()==Durum.IADE_EDILDI))
            System.out.println("Telefon: Misafir bilgisi kaldırıldı.");
        else System.out.println("Telefon doğrulaması: Telefon kaydı yok");
        // instanceof ile kontrol edildikten sonra alt türün paket kurallarına güvenle erişilir.
        if (gonderi instanceof Paket) {
            Paket paket = (Paket) gonderi;
            TasimaKurallari kurallar = paket;
            System.out.println("Dağıtım önceliği: " + kurallar.getDagitimOnceligi()
                    + " | Özel taşıma: " + (kurallar.ozelTasimaGerekirMi() ? "Evet" : "Hayır"));
        }
    }

    /**
     * Arama, filtre ve sıralama seçimlerini toplar.
     */
    private void yonetimdeAra() throws IOException {
        String metin = girdi.kayitSatiriOku("Takip no, alıcı, hesap veya firma (boş: tümü)");
        Durum durum = filtreSec("Durum", Durum.values());
        GonderiTuru tur = filtreSec("Tür", GonderiTuru.values());
        Boyut boyut = filtreSec("Boyut", Boyut.values());
        String nokta = girdi.kayitSatiriOku("Teslimat istasyonu (1-24, boş: tümü)");
        int sira = girdi.sayiOku("Sıralama (1 Takip no, 2 Alıcı, 3 Boyut, 4 Öncelik)", 1, 4, girdi::kayitSatiriOku);
        girdi.listeYaz(kargoYonetimi.ara(metin, durum, tur, boyut, nokta, KargoYonetimi.Siralama.values()[sira - 1]));
    }

    /**
     * Bir enum listesini, tüm değerleri seçme seçeneğiyle sunar.
     */
    private <T extends Enum<T>> T filtreSec(String etiket, T[] secenekler) {
        StringBuilder etiketler = new StringBuilder(etiket).append(" (0 Tümü");
        for (int i = 0; i < secenekler.length; i++) {
            etiketler.append(", ").append(i + 1).append(' ').append(secenekler[i].name());
        }
        int secim = girdi.sayiOku(etiketler.append(')').toString(), 0, secenekler.length, girdi::kayitSatiriOku);
        return secim == 0 ? null : secenekler[secim - 1];
    }

    /**
     * Kayıtlı gönderinin mevcut bilgilerini gösterip düzeltme formunu açar.
     */
    private void duzelt() throws IOException {
        Gonderi onceki = kargoYonetimi.sorgula(takipSec("Takip numarası", kargoYonetimi.ara(Durum.KAYITLI)));
        kayitliMi(onceki);
        System.out.println("Mevcut kayıt > " + onceki);
        System.out.println("Yeni bilgileri girin. Vazgeçmek için :iptal yazın.");
        GonderiFormu form = formOku(onceki);
        Gonderi yeni = kargoYonetimi.duzelt(onceki.getTakipNo(), form.tur(), onceki.getAlici(),
                onceki.getAliciHesabi(), form.firma(), form.boyut(), form.telefon());
        System.out.println("Gönderi düzeltildi.");
        System.out.println(yeni);
    }

    /**
     * Silinecek gönderiyi gösterir ve onaydan sonra siler.
     */
    private void sil() throws IOException {
        Gonderi gonderi = kargoYonetimi.sorgula(takipSec("Takip numarası", kargoYonetimi.ara(Durum.KAYITLI)));
        kayitliMi(gonderi);
        System.out.println(gonderi);
        if (girdi.sayiOku("Onay (1 Sil, 0 Vazgeç)", 0, 1, girdi::kayitSatiriOku) == 0) {
            throw new KonsolGirdisi.IslemIptal();
        }
        kargoYonetimi.sil(gonderi.getTakipNo());
        System.out.println("Gönderi silindi.");
    }

    /**
     * Uygun durumda olmayan gönderi için form açılmasını engeller.
     */
    private void kayitliMi(Gonderi gonderi) {
        if (gonderi.getDurum() != Durum.KAYITLI) {
            throw new GecersizKargoException("Yalnızca KAYITLI gönderiler düzeltilebilir veya silinebilir.");
        }
    }

    /**
     * Görevli, doğru noktada iade işlemini onaylar.
     */
    private void iadeEt() throws IOException, DolapDoluException {
        String takip = girdi.kayitSatiriOku("Takip numarası");
        String nokta = girdi.noktaOku();
        System.out.println(kargoYonetimi.sorgula(takip));
        if (girdi.sayiOku("Onay (1 İade et, 0 Vazgeç)", 0, 1, girdi::kayitSatiriOku) == 0) {
            throw new KonsolGirdisi.IslemIptal();
        }
        System.out.println(kargoYonetimi.iadeEt(takip, nokta));
        System.out.println("Gönderi iade edildi. Dolap boşaltıldı.");
    }

    /**
     * Kayıtların telefonunu görevli kontrolü ve telefon sahibinin SMS onayıyla bağlar.
     */
    private void telefonBagla() throws IOException, DolapDoluException {
        String takip=girdi.metinOku("Takip numarası",Gonderi::takipNoDogrula);
        System.out.println("Sadece gönderinin gerçek alıcısının yetkisini kontrol ettikten sonra devam edin.");
        if(girdi.sayiOku("Alıcı yetkisi kontrol edildi mi? (1 Evet, 0 Hayır)",0,1,girdi::kayitSatiriOku)==0)
            throw new KonsolGirdisi.IslemIptal();
        String telefon=girdi.metinOku("Alıcının telefonu",Telefon::dogrula);
        String id=kargoYonetimi.telefonBaglamaBaslat(takip,telefon);
        girdi.smsBilgisi(Telefon.maskele(telefon));
        for(int i=0;i<3;i++) {
            try {
                kargoYonetimi.telefonBagla(takip,telefon,id,girdi.kayitSatiriOku("SMS kodu"));
                System.out.println("Doğrulanmış telefon bağlandı.");return;
            } catch(GecersizKargoException hata) {
                System.out.println("Uyarı — "+hata.getMessage());
                if(i==2 || hata.getMessage().contains("süresi") || hata.getMessage().contains("kilitli")) throw hata;
            }
        }
    }

    /**
     * Takip numarası bilinmiyorsa liste üzerinden seçim yapılabilir.
     */
    private String takipSec(String etiket, java.util.List<Gonderi> adaylar) {
        String deger=girdi.kayitSatiriOku(etiket+" (0: Listeden seç)").strip();
        return deger.equals("0") ? girdi.gonderiSec(adaylar).getTakipNo() : Gonderi.takipNoDogrula(deger);
    }

    /**
     * Hesap kimlikleri ve maskeli telefonlar yalnız yetkili yönetimde listelenir.
     */
    private void hesaplariListele() throws IOException {
        var hesaplar = kargoYonetimi.kayitliHesaplar();
        System.out.println("Kayıtlı hesap sayısı: " + hesaplar.size());
        for (var hesap : hesaplar) System.out.println(hesap);
    }

    /**
     * Onay bekleyen gönderi bilgilerini taşır; hesap bilgileri telefonla belirlenir.
     */
    private record GonderiFormu(String firma, GonderiTuru tur, Boyut boyut, String telefon) { }
}
