package service;

import exception.GecersizKargoException;
import exception.DolapDoluException;
import java.io.IOException;
import java.time.LocalDateTime;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Set;
import java.util.Map;
import java.util.Locale;
import model.Boyut;
import model.AliciHesabi;
import repository.HesapDeposu;
import model.Bolge;
import model.Istasyon;
import model.Dolap;
import model.Durum;
import model.TeslimatKaydi;
import model.TeslimatNoktasi;
import model.Gonderi;
import model.GonderiTuru;
import util.DosyaIslemleri;
import util.Bicimlendirici;
import util.Telefon;

/**
 * Gönderi kaydı, sorgulama, nokta seçimi ve dolap atamasını yürütür.
 */
public final class KargoYonetimi {
    private static final int TAKIP_UZUNLUGU = 10;
    private static final String HARFLER = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
    private static final String RAKAMLAR = "0123456789";
    private static final String KARAKTERLER = HARFLER + RAKAMLAR;
    private static final KargoYonetimi INSTANCE = new KargoYonetimi();
    private final SecureRandom rastgele = new SecureRandom();
    private final DogrulamaServisi dogrulama = DogrulamaServisi.getInstance();

    /**
     * Merkezi hizmetin dışarıdan tekrar oluşturulmasını engeller.
     */
    private KargoYonetimi() { }

    /**
     * Bütün konsollar ve kurye görevleri için tek hizmet nesnesini döndürür.
     */
    public static KargoYonetimi getInstance() {
        return INSTANCE;
    }

    /**
     * Uygulama açılırken kalıcı kayıtların okunabildiğini doğrular.
     */
    public long kayitlariYukle() throws IOException {
        List<AliciHesabi> hesaplar = HesapDeposu.listele();
        Map<String, Gonderi> kayitlar = DosyaIslemleri.teslimKodlariniTamamla();
        // Eski kayıtlar da gerçek hesap deposuna göre sınıflandırılır.
        Map<String, AliciHesabi> numaralar = new HashMap<>();
        for (AliciHesabi h : hesaplar) numaralar.put(h.telefon(), h);
        boolean degisecek = kayitlar.values().stream().anyMatch(g -> kimlikGuncellemesiGerekir(g, numaralar));
        if (degisecek) {
            Set<String> silinecek = DosyaIslemleri.degistir(guncel -> {
                Set<String> misafirNumaralari = new java.util.HashSet<>();
                for (Gonderi g : guncel.values()) {
                    if (!kimlikGuncellemesiGerekir(g, numaralar)) continue;
                    String telefon = iletisimTelefonu(g);
                    g.aliciKimligiAta(numaralar.get(telefon));
                    if (g.misafirMi() && tamamlandi(g)) {
                        misafirNumaralari.add(telefon);
                        g.misafirTelefonunuSil();
                    }
                }
                return misafirNumaralari;
            });
            for (String n : silinecek) demoTelefonunuTemizle(n);
            kayitlar = DosyaIslemleri.yukle();
        }
        dolaplariYukle(kayitlar);
        return kayitlar.size();
    }

    /**
     * Önce doğrulanmış, yoksa beyan edilmiş iletişim numarasını seçer.
     */
    private static String iletisimTelefonu(Gonderi g) {
        return g.getTelefon() != null ? g.getTelefon() : g.getKayitTelefonu();
    }

    /**
     * Gönderinin TESLIM_EDILDI veya IADE_EDILDI durumunda olup olmadığını denetler.
     */
    private static boolean tamamlandi(Gonderi g) {
        return g.getDurum() == Durum.TESLIM_EDILDI || g.getDurum() == Durum.IADE_EDILDI;
    }

    /**
     * Eski gönderinin güncel telefon-hesap eşleştirmesine göre düzeltilmesi gerekip gerekmediğini
     * belirler.
     */
    private static boolean kimlikGuncellemesiGerekir(Gonderi g, Map<String, AliciHesabi> numaralar) {
        String n = iletisimTelefonu(g);
        if (n == null) return false;
        AliciHesabi h = numaralar.get(n);
        return h == null ? !g.misafirMi() || !g.getAliciHesabi().isEmpty() || tamamlandi(g)
                : g.misafirMi() || !h.hesapAdi().equals(g.getAliciHesabi());
    }

    /**
     * Kayıtlı hesapları depodan okur; yönetim ekranı telefonları maskelenmiş biçimde gösterir.
     */
    public List<AliciHesabi> kayitliHesaplar() throws IOException { return HesapDeposu.listele(); }

    /**
     * Kayıt formunda telefonla eşleşen üyeyi bulur; eşleşme yoksa gönderi misafire aittir.
     */
    public AliciHesabi telefonlaHesapBul(String telefon) throws IOException {
        return HesapDeposu.telefonlaBul(telefon);
    }

    /**
     * Tamamlanan misafir gönderisinin eski demo kanalındaki tam numarasını temizler.
     */
    private void demoTelefonunuTemizle(String telefon) {
        if (telefon == null) return;
        try { dogrulama.getSmsServisi().telefonBilgisiniSil(telefon); }
        catch (IOException hata) { System.err.println("Gönderi tamamlandı, ancak eski demo SMS kaydındaki numara temizlenemedi."); }
    }

    /**
     * Doğrulanan gönderiyi benzersiz bir takip numarasıyla dosyaya kaydeder.
     */
    public Gonderi kaydet(GonderiTuru tur, String alici, String aliciHesabi, String firma, Boyut boyut)
            throws IOException {
        if (tur == null) {
            throw new GecersizKargoException("Gönderi türü seçilmelidir.");
        }
        return DosyaIslemleri.kaydet(kayitlar -> tur.olustur(yeniTakipNo(kayitlar.keySet()),
                alici, aliciHesabi, firma, boyut));
    }

    /**
     * Boyut belirtilmediğinde yeni gönderiyi varsayılan küçük boyutla kaydeder.
     */
    public Gonderi kaydet(GonderiTuru tur, String alici, String aliciHesabi, String firma) throws IOException {
        return kaydet(tur, alici, aliciHesabi, firma, Boyut.KUCUK);
    }

    /**
     * Yönetim kaydında telefon beyan edilir, ancak alıcı SMS onayına kadar doğrulanmış sayılmaz.
     */
    public Gonderi kaydet(GonderiTuru tur, String alici, String aliciHesabi, String firma,
                         Boyut boyut, String telefon) throws IOException {
        if (tur == null) throw new GecersizKargoException("Gönderi türü seçilmelidir.");
        String n = Telefon.dogrula(telefon);
        AliciHesabi hesap = HesapDeposu.telefonlaBul(n);
        Gonderi g = DosyaIslemleri.kaydet(kayitlar -> {
            Gonderi yeni = tur.olustur(yeniTakipNo(kayitlar.keySet()),
                    hesap == null ? "Misafir" : hesap.ad(), hesap == null ? "" : hesap.hesapAdi(), firma, boyut);
            yeni.kayitTelefonuAta(n);
            yeni.aliciKimligiAta(hesap);
            return yeni;
        });
        bolgeSecimBildirimi(g);
        return g;
    }

    /**
     * Telefonlu gönderi kaydının boyut parametresi olmayan aşırı yüklemesidir; küçük boyutu
     * kullanır.
     */
    public Gonderi kaydet(GonderiTuru tur, String alici, String hesap, String firma,
                         String telefon) throws IOException {
        return kaydet(tur, alici, hesap, firma, Boyut.KUCUK, telefon);
    }

    /**
     * Hesap adı istenmeden telefonla yeni gönderi kaydı.
     */
    public Gonderi kaydet(GonderiTuru tur, String firma, Boyut boyut, String telefon) throws IOException {
        return kaydet(tur, "", "", firma, boyut, telefon);
    }

    /**
     * Hesap adı istenmeden, varsayılan küçük boyutla telefonlu gönderi kaydeder.
     */
    public Gonderi kaydet(GonderiTuru tur, String firma, String telefon) throws IOException {
        return kaydet(tur, firma, Boyut.KUCUK, telefon);
    }

    /**
     * Takip numarasıyla dosyadaki güncel gönderiyi bulur.
     */
    public Gonderi sorgula(String takipNo) throws IOException {
        return gonderiBul(DosyaIslemleri.yukle(), takipNo);
    }

    /**
     * Kayıtlı gönderiye mevcut teslimat noktalarından birini seçer.
     */
    public Gonderi noktaSec(String takipNo, String noktaNo)
            throws IOException, DolapDoluException {
        String nokta = noktaDogrula(noktaNo);
        return DosyaIslemleri.guncelle(kayitlar -> {
            Gonderi gonderi = gonderiBul(kayitlar, takipNo);
            gonderi.noktaSec(nokta);
            return gonderi;
        });
    }

    /**
     * Telefon sahipliğini doğrulamak için SMS başlatır; hesap zorunlu değildir.
     */
    public String aliciOnayiBaslat(String telefon) throws IOException {
        String n = Telefon.dogrula(telefon);
        return dogrulama.baslat("ALICI", n, "alıcı oturumu");
    }

    /**
     * Alıcı oturumu, yalnızca doğru SMS kodu kullanılarak oluşturulur.
     */
    public AliciOturumu aliciOturumuAc(String telefon, String id, String kod) throws IOException {
        String n = Telefon.dogrula(telefon);
        dogrulama.dogrula("ALICI", n, id, kod);
        AliciOturumu oturum = new AliciOturumu(n, HesapDeposu.telefonlaBul(n));
        aliciGonderileri(oturum);
        return oturum;
    }

    /**
     * Dışarıdan oluşturulamayan, süreli telefon oturumu.
     */
    public static final class AliciOturumu {
        private final String telefon;
        private final AliciHesabi hesap;
        private final LocalDateTime bitis;

        /**
         * Yalnız başarılı doğrulama ardından servis tarafından oluşturulur.
         */
        private AliciOturumu(String telefon, AliciHesabi hesap) {
            this.telefon = telefon;
            this.hesap = hesap;
            this.bitis = LocalDateTime.now().plusMinutes(30);
        }

        /**
         * Arayüzde sadece maskelenmiş telefon gösterilir.
         */
        public String maskeliTelefon() { return Telefon.maskele(telefon); }
        /**
         * Oturumun kalıcı hesapla eşleşip eşleşmediğini belirtir.
         */
        public boolean kayitliHesapMi() { return hesap != null; }
        /**
         * Alıcı ekranında hesap veya misafir oturumunun adını gösterir.
         */
        public String etiket() { return hesap == null ? "Misafir" : "Hesabım: " + hesap.ad(); }
    }

    /**
     * Her hassas alıcı çağrısında geçerli oturumu denetler.
     */
    private String oturumTelefonu(AliciOturumu oturum) {
        if (oturum == null || !LocalDateTime.now().isBefore(oturum.bitis))
            throw new GecersizKargoException("Alıcı oturumu sona erdi. Yeniden SMS ile doğrulayın.");
        return oturum.telefon;
    }

    /**
     * Doğrulanmış telefonla ilişkili gönderilerin, hesap gerektirmeyen listesi.
     */
    public List<Gonderi> aliciGonderileri(AliciOturumu oturum) throws IOException {
        String telefon = oturumTelefonu(oturum);
        Map<String, Gonderi> goruntu = DosyaIslemleri.yukle();
        // Aktif doğrulanmış oturum sadece aynı beyan edilmiş numarayla ilişkili yeni kargoları alabilir.
        boolean bekleyenVar = goruntu.values().stream().anyMatch(g -> telefon.equals(g.getKayitTelefonu()));
        if (bekleyenVar) {
            return DosyaIslemleri.degistir(kayitlar -> {
                for (Gonderi g : kayitlar.values())
                    if (telefon.equals(g.getKayitTelefonu())) {
                        g.telefonAta(telefon);
                        g.aliciKimligiAta(oturum.hesap);
                    }
                return telefonlaEslesenler(kayitlar, oturum);
            });
        }
        return telefonlaEslesenler(goruntu, oturum);
    }

    /**
     * Yalnız doğrulanmış telefona ait gönderileri ve kayıtlı üyenin tamamlanmış geçmişini seçer.
     */
    private List<Gonderi> telefonlaEslesenler(Map<String, Gonderi> kayitlar, AliciOturumu oturum) {
        return kayitlar.values().stream().filter(g -> oturum.telefon.equals(g.getTelefon())
                || (oturum.hesap != null && tamamlandi(g) && !g.misafirMi()
                && oturum.hesap.hesapAdi().equals(g.getAliciHesabi()))).toList();
    }

    /**
     * Kullanıcının kargo firmasıyla paylaşabileceği tek seferlik teslimat talebi üretir.
     */
    public Gonderi misafirTalebiOlustur(AliciOturumu oturum) throws IOException {
        String telefon = oturumTelefonu(oturum);
        return DosyaIslemleri.kaydet(kayitlar -> {
            String takip = yeniTakipNo(kayitlar.keySet());
            Gonderi talep = GonderiTuru.PAKET.olustur(takip,
                    oturum.hesap == null ? "Misafir" : oturum.hesap.ad(),
                    oturum.hesap == null ? "" : oturum.hesap.hesapAdi(),
                    "Henüz firma atanmadı", Boyut.KUCUK);
            talep.misafirTalebiOlustur(telefon, null);
            talep.aliciKimligiAta(oturum.hesap);
            return talep;
        });
    }

    /**
     * Taşıyıcı, doğrulanmış misafir referansını bir kez gerçek gönderiye dönüştürür.
     */
    public Gonderi talebiKaydet(String referans, GonderiTuru tur, String firma, Boyut boyut)
            throws IOException {
        if (tur == null) throw new GecersizKargoException("Gönderi türü seçilmeli.");
        Gonderi kaydedilen = DosyaIslemleri.degistir(kayitlar -> {
            Gonderi talep = gonderiBul(kayitlar, referans);
            if (talep.getDurum() != Durum.TALEP_OLUSTURULDU || talep.getTelefon() == null)
                throw new GecersizKargoException("Bu referans kullanılabilir bir teslimat talebi değil.");
            Gonderi g = tur.olustur(talep.getTakipNo(), talep.getAlici(), talep.getAliciHesabi(), firma, boyut);
            g.telefonBilgisiniYukle(talep.getTelefon(), talep.misafirMi());
            g.gecmisiYukle(talep.getGecmis());
            g.olayEkle("Kargo firması referansla gönderiyi kaydetti");
            // Eski kayıtta bir istasyon seçilmişse taşıyıcı kaydı sırasında bu seçim korunur.
            if (talep.getNoktaNo() != null) g.noktaSec(talep.getNoktaNo());
            kayitlar.replace(g.getTakipNo(), g);
            return g;
        });
        if (kaydedilen.getDurum() == Durum.KAYITLI) bolgeSecimBildirimi(kaydedilen);
        return kaydedilen;
    }

    /**
     * Eski kayda telefon bağlamak için görevli tarafından SMS süreci başlatılır.
     */
    public String telefonBaglamaBaslat(String takipNo, String telefon) throws IOException {
        Gonderi g = sorgula(takipNo);
        if (g.getKayitTelefonu() != null)
            throw new GecersizKargoException("Kayıtlı telefon alıcının kendi SMS oturumundan doğrulanmalıdır.");
        if (g.getTelefon() != null || g.getDurum() == Durum.TESLIM_EDILDI || g.getDurum() == Durum.IADE_EDILDI)
            throw new GecersizKargoException("Bu gönderiye yeni telefon bağlanamaz.");
        return dogrulama.baslat("BAGLA:" + g.getTakipNo(), Telefon.dogrula(telefon), "telefon bağlama");
    }

    /**
     * Doğru SMS kodunu doğrulayarak telefonu yalnızca boş kayda bağlar.
     */
    public Gonderi telefonBagla(String takipNo, String telefon, String id, String kod)
            throws IOException, DolapDoluException {
        String n = Telefon.dogrula(telefon);
        AliciHesabi hesap = HesapDeposu.telefonlaBul(n);
        Gonderi g = DosyaIslemleri.guncelle(kayitlar -> {
            Gonderi mevcut = gonderiBul(kayitlar, takipNo);
            if (mevcut.getKayitTelefonu() != null)
                throw new GecersizKargoException("Kayıtlı telefon alıcının kendi SMS oturumundan doğrulanmalıdır.");
            if (mevcut.getTelefon() != null) throw new GecersizKargoException("Telefon zaten bağlı.");
            dogrulama.dogrula("BAGLA:" + mevcut.getTakipNo(), n, id, kod);
            mevcut.telefonAta(n);
            mevcut.aliciKimligiAta(hesap);
            return mevcut;
        });
        if (g.getDurum() == Durum.YERLESTIRILDI) teslimBildirimGonder(g);
        else if (g.getDurum() == Durum.KAYITLI) bolgeSecimBildirimi(g);
        return g;
    }

    /**
     * Kaydı tamamlanan alıcıyı bölge seçmeye çağırır; bildirim hatası kaydı bozmaz.
     */
    private void bolgeSecimBildirimi(Gonderi g) {
        String telefon = g.getTelefon() != null ? g.getTelefon() : g.getKayitTelefonu();
        if (telefon == null) return;
        try {
            dogrulama.getSmsServisi().gonder(telefon,
                    "SmartBox gönderiniz kaydedildi. Referans: " + g.getTakipNo()
                    + ". Alıcı menüsünden telefonunuzu doğrulayarak 24 teslimat istasyonundan birini seçin.");
        } catch (IOException hata) {
            System.err.println("Gönderi kaydedildi ancak bölge seçim bildirimi oluşturulamadı.");
        }
    }

    /**
     * Alıcı teslimat noktasını kurye grubundan önce değiştirebilir.
     */
    public Gonderi aliciNoktaSec(AliciOturumu oturum, String takipNo, String noktaNo)
            throws IOException, DolapDoluException {
        String telefon = oturumTelefonu(oturum);
        String nokta = noktaDogrula(noktaNo);
        return DosyaIslemleri.guncelle(kayitlar -> {
            Gonderi g = alicininGonderisi(kayitlar, telefon, takipNo);
            g.noktaSec(nokta);
            return g;
        });
    }

    /**
     * Telefon sahipliğini değişiklikle aynı kilit altında kontrol eder.
     */
    private Gonderi alicininGonderisi(Map<String, Gonderi> kayitlar, String telefon, String takipNo) {
        Gonderi g = gonderiBul(kayitlar, takipNo);
        if (!telefon.equals(g.getTelefon())) throw new GecersizKargoException("Bu gönderi oturumunuza ait değil.");
        return g;
    }

    /**
     * Aktif teslim kodu yalnız doğrulanmış alıcıya gösterilir.
     */
    public Gonderi aliciTeslimBilgisi(AliciOturumu oturum, String takipNo) throws IOException {
        Gonderi g = alicininGonderisi(DosyaIslemleri.teslimKodlariniTamamla(), oturumTelefonu(oturum), takipNo);
        if (g.getDurum() != Durum.YERLESTIRILDI) throw new GecersizKargoException("Gönderinin etkin teslim kodu yok.");
        return g;
    }

    /**
     * Kargomatta ilk kodu sınırlar; ancak doğruysa kayıtlı telefona ikinci kod gönderir.
     */
    public TeslimOturumu teslimBaslat(String takipNo, String noktaNo, String ilkKod) throws IOException {
        String nokta = noktaDogrula(noktaNo);
        Gonderi g = sorgula(takipNo);
        g.teslimKosullariniDogrula(nokta, LocalDateTime.now());
        if (g.getTelefon() == null) throw new GecersizKargoException("Doğrulanmış telefon yok. SmartBox yönetimiyle görüşün.");
        String kod = ilkKod == null ? "" : ilkKod.strip();
        dogrulama.ilkKoduDenetle("TESLIM:" + g.getTakipNo(), DogrulamaServisi.esit(g.getTeslimKodu(), kod));
        String kapsam = "TESLIM:" + g.getTakipNo() + ":" + nokta;
        String id = dogrulama.baslat(kapsam, g.getTelefon(), "kargomat teslim", kod);
        return new TeslimOturumu(g.getTakipNo(), nokta, kod, g.getTelefon(), kapsam, id);
    }

    /**
     * Doğrudan oluşturulamayan ve ilk aşama tamamlandıktan sonra verilen teslim oturumu.
     */
    public static final class TeslimOturumu {
        private final String takipNo, nokta, ilkKod, telefon, kapsam, id;

        /**
         * Oturumu belirli gönderiye, konuma ve SMS isteğine bağlar.
         */
        private TeslimOturumu(String takipNo, String nokta, String ilkKod, String telefon, String kapsam, String id) {
            this.takipNo=takipNo; this.nokta=nokta; this.ilkKod=ilkKod;
            this.telefon=telefon; this.kapsam=kapsam; this.id=id;
        }

        /**
         * Hangi telefona SMS gittiğini gizlilikle gösterir.
         */
        public String maskeliTelefon() { return Telefon.maskele(telefon); }
    }

    /**
     * İkinci kod doğruysa tek kilitli gönderi işleminde teslimi tamamlar.
     */
    public Gonderi teslimTamamla(TeslimOturumu oturum, String smsKodu) throws IOException, DolapDoluException {
        if (oturum == null) throw new GecersizKargoException("Önce ilk teslim kodunu doğrulayın.");
        AliciHesabi hesap = HesapDeposu.telefonlaBul(oturum.telefon);
        Gonderi teslimEdilen = DosyaIslemleri.guncelle(kayitlar -> {
            Gonderi g = gonderiBul(kayitlar, oturum.takipNo);
            g.teslimKosullariniDogrula(oturum.nokta, LocalDateTime.now());
            if (!DogrulamaServisi.esit(g.getTeslimKodu(), oturum.ilkKod)
                    || !oturum.telefon.equals(g.getTelefon()))
                throw new GecersizKargoException("Teslim oturumu geçersiz.");
            dogrulama.dogrula(oturum.kapsam, oturum.telefon, oturum.id, smsKodu);
            g.aliciKimligiAta(hesap);
            g.teslimEt(oturum.nokta, oturum.ilkKod, LocalDateTime.now());
            return g;
        });
        if (teslimEdilen.misafirMi()) demoTelefonunuTemizle(oturum.telefon);
        return teslimEdilen;
    }

    /**
     * Gönderi kalıcı olarak yerleştirildikten sonra doğrulanmış telefona bilgi yollar.
     */
    private void teslimBildirimGonder(Gonderi g) {
        if (g.getTelefon() == null || g.getTeslimKodu() == null) return;
        try {
            dogrulama.getSmsServisi().gonder(g.getTelefon(), "SmartBox gönderiniz hazır. Referans: " + g.getTakipNo()
                    + " Nokta: " + g.getNoktaNo() + " İlk teslim kodu: " + g.getTeslimKodu()
                    + " Son teslim: " + Bicimlendirici.tarihSaat(g.getTeslimatKaydi().getSonTeslimZamani())
                    + ". Kargomatta ayrıca SMS onayı gerekir.");
        } catch (IOException hata) {
            System.err.println("Gönderi kaydedildi ancak SMS bildirimi oluşturulamadı. Alıcı doğrulanmış oturumundan kodu görebilir.");
        }
    }

    /**
     * Yaklaşan ve dolan süreleri, tek bir güncel veri görüntüsünden listeler.
     */
    public void sureleriYazdir() throws IOException {
        LocalDateTime simdi = LocalDateTime.now();
        int yaklasan = 0;
        int dolan = 0;
        for (Gonderi gonderi : DosyaIslemleri.yukle().values()) {
            if (gonderi.getDurum() != Durum.YERLESTIRILDI) continue;
            TeslimatKaydi kayit = gonderi.getTeslimatKaydi();
            String etiket;
            if (kayit.suresiDolduMu(simdi)) {
                etiket = "SÜRESİ DOLMUŞ";
                dolan++;
            } else if (kayit.suresiYaklastiMi(simdi)) {
                etiket = "SÜRESİ YAKLAŞIYOR";
                yaklasan++;
            } else {
                continue;
            }
            System.out.println(etiket + " | " + gonderi + " | Son teslim: "
                    + Bicimlendirici.tarihSaat(kayit.getSonTeslimZamani()));
        }
        System.out.println("Yaklaşan: " + yaklasan + " | Dolan: " + dolan);
    }

    /**
     * İade denetimi ve kalıcı durum değişikliği aynı kilit altında yapılır.
     */
    public Gonderi iadeEt(String takipNo, String noktaNo)
            throws IOException, DolapDoluException {
        String nokta = noktaDogrula(noktaNo);
        String[] misafirTelefonu = new String[1];
        Gonderi iade = DosyaIslemleri.guncelle(kayitlar -> {
            Gonderi gonderi = gonderiBul(kayitlar, takipNo);
            String telefon = iletisimTelefonu(gonderi);
            if (telefon != null) gonderi.aliciKimligiAta(HesapDeposu.telefonlaBul(telefon));
            if (gonderi.misafirMi()) misafirTelefonu[0] = telefon;
            gonderi.iadeEt(nokta, LocalDateTime.now());
            return gonderi;
        });
        demoTelefonunuTemizle(misafirTelefonu[0]);
        return iade;
    }

    /**
     * Tüm durumları ve doluluğu aynı kayıt görüntüsünden hesaplar.
     */
    public void durumOzetiYazdir() throws IOException {
        Map<String, Gonderi> kayitlar = DosyaIslemleri.yukle();
        Map<Durum, Long> sayilar = new java.util.EnumMap<>(Durum.class);
        for (Durum durum : Durum.values()) sayilar.put(durum, 0L);
        for (Gonderi gonderi : kayitlar.values()) {
            sayilar.merge(gonderi.getDurum(), 1L, Long::sum);
        }
        System.out.println("\nGönderi durum özeti | Toplam: " + kayitlar.size());
        for (Durum durum : Durum.values()) {
            System.out.println(durum + ": " + sayilar.get(durum));
        }
        dolaplariYukle(kayitlar).panelleriYazdir();
    }

    /**
     * Seçilmiş noktada en küçük uygun boş bölmeyi ayırır ve kaydı günceller.
     */
    public Gonderi dolabaYerlestir(String takipNo)
            throws IOException, DolapDoluException {
        return dolabaYerlestir(takipNo, sorgula(takipNo).getNoktaNo());
    }

    /**
     * Sabit kargomat oturumunun noktasıyla tekli yerleştirmeyi sınırlar.
     */
    public Gonderi dolabaYerlestir(String takipNo, String noktaNo) throws IOException, DolapDoluException {
        String nokta = noktaDogrula(noktaNo);
        Gonderi yerlesen = DosyaIslemleri.guncelle(kayitlar -> {
            Gonderi gonderi = gonderiBul(kayitlar, takipNo);
            if (gonderi.getDurum() != Durum.NOKTA_SECILDI) {
                throw new GecersizKargoException("Gönderi NOKTA_SECILDI durumunda olmalıdır.");
            }
            if (!nokta.equals(gonderi.getNoktaNo()))
                throw new GecersizKargoException("Bu gönderi başka teslimat noktasına ait.");
            if (gonderi.getKuryeKodu() != null) {
                throw new GecersizKargoException("Gruplu gönderiyi kargomat menüsünden yerleştirin.");
            }
            DolapYonetimi dolapYonetimi = dolaplariYukle(kayitlar);
            TeslimatKaydi kayit = dolapYonetimi.yerlestir(gonderi.getTakipNo(),
                    gonderi.getNoktaNo(), gonderi.getBoyut());
            // Tekli yerleştirme, önceden kuryeye atanmış gönderilerin kapasitesini tüketmemeli.
            bekleyenGrupKapasitesiniDogrula(kayitlar, dolapYonetimi, Set.of(nokta));
            gonderi.dolabaYerlestir(kayit);
            return gonderi;
        });
        teslimBildirimGonder(yerlesen);
        return yerlesen;
    }

    /**
     * Doğrulanan alanları, mevcut takip numarasıyla yeni bir kayıt nesnesine taşır.
     */
    public Gonderi duzelt(String takipNo, GonderiTuru tur, String alici, String hesap,
                         String firma, Boyut boyut) throws IOException {
        return duzelt(takipNo, tur, alici, hesap, firma, boyut, null);
    }

    /**
     * Henüz doğrulanmamış iletişim numarası, kayıt düzenlenirken düzeltilebilir.
     */
    public Gonderi duzelt(String takipNo, GonderiTuru tur, String alici, String hesap,
                         String firma, Boyut boyut, String telefon) throws IOException {
        String yeniTelefon = telefon == null ? null : Telefon.dogrula(telefon);
        AliciHesabi yeniHesap = HesapDeposu.telefonlaBul(yeniTelefon);
        if (tur == null) {
            throw new GecersizKargoException("Gönderi türü seçilmelidir.");
        }
        String[] eskiMisafirTelefonu = new String[1];
        Gonderi duzeltilen = DosyaIslemleri.degistir(kayitlar -> {
            Gonderi onceki = kayitliGonderi(kayitlar, takipNo);
            if (onceki.getTelefon() != null && yeniTelefon != null
                    && !onceki.getTelefon().equals(yeniTelefon))
                throw new GecersizKargoException("Doğrulanmış telefon değiştirilemez.");
            if (onceki.getTelefon() != null && !onceki.getAliciHesabi().equals(Gonderi.aliciHesabiDogrula(hesap)))
                throw new GecersizKargoException("Doğrulanmış teslim alıcısı değiştirilemez.");
            boolean telefonDegisti = yeniTelefon != null && onceki.getTelefon() == null;
            Gonderi yeni = tur.olustur(onceki.getTakipNo(),
                    telefonDegisti ? (yeniHesap == null ? "Misafir" : yeniHesap.ad()) : onceki.getAlici(),
                    telefonDegisti ? (yeniHesap == null ? "" : yeniHesap.hesapAdi()) : onceki.getAliciHesabi(),
                    firma, boyut);
            yeni.telefonBilgisiniYukle(onceki.getTelefon(), onceki.misafirMi());
            yeni.kayitTelefonunuYukle(onceki.getKayitTelefonu());
            yeni.gecmisiYukle(onceki.getGecmis());
            if (telefonDegisti) {
                if (onceki.misafirMi() && onceki.getKayitTelefonu() != null
                        && !onceki.getKayitTelefonu().equals(yeniTelefon))
                    eskiMisafirTelefonu[0] = onceki.getKayitTelefonu();
                yeni.kayitTelefonuAta(yeniTelefon);
                yeni.aliciKimligiAta(yeniHesap);
            }
            yeni.olayEkle("Gönderi bilgileri düzeltildi");
            kayitlar.replace(yeni.getTakipNo(), yeni);
            return yeni;
        });
        demoTelefonunuTemizle(eskiMisafirTelefonu[0]);
        if (yeniTelefon != null && duzeltilen.getKayitTelefonu() != null)
            bolgeSecimBildirimi(duzeltilen);
        return duzeltilen;
    }

    /**
     * Henüz nokta seçilmemiş gönderiyi kalıcı kayıtlardan siler.
     */
    public Gonderi sil(String takipNo) throws IOException {
        Gonderi silinen = DosyaIslemleri.degistir(kayitlar -> {
            Gonderi gonderi = kayitliGonderi(kayitlar, takipNo);
            return kayitlar.remove(gonderi.getTakipNo());
        });
        String telefon = iletisimTelefonu(silinen);
        if (telefon != null && HesapDeposu.telefonlaBul(telefon) == null) demoTelefonunuTemizle(telefon);
        return silinen;
    }

    /**
     * Taşıyıcı henüz kullanmamışsa alıcı kendi referansını iptal edebilir.
     */
    public void referansIptal(AliciOturumu oturum, String takipNo) throws IOException {
        String telefon = oturumTelefonu(oturum);
        Gonderi silinen = DosyaIslemleri.degistir(kayitlar -> {
            Gonderi talep = alicininGonderisi(kayitlar, telefon, takipNo);
            if (talep.getDurum() != Durum.TALEP_OLUSTURULDU)
                throw new GecersizKargoException("Yalnız kullanılmamış referans iptal edilebilir.");
            return kayitlar.remove(talep.getTakipNo());
        });
        if (silinen.misafirMi()) demoTelefonunuTemizle(telefon);
    }

    /**
     * Silme ve düzeltmeye açık tek durumu denetler.
     */
    private Gonderi kayitliGonderi(Map<String, Gonderi> kayitlar, String takipNo) {
        Gonderi gonderi = gonderiBul(kayitlar, takipNo);
        if (gonderi.getDurum() != Durum.KAYITLI) {
            throw new GecersizKargoException("Yalnızca KAYITLI gönderiler düzeltilebilir veya silinebilir.");
        }
        return gonderi;
    }

    /**
     * İsteğe bağlı metin ve alan filtrelerini uygulayıp seçilen ölçütle sıralar.
     */
    public List<Gonderi> ara(String metin, Durum durum, GonderiTuru tur, Boyut boyut,
                            String noktaNo, Siralama siralama) throws IOException {
        String aranan = metin.strip().toLowerCase(Locale.ROOT);
        String nokta = noktaNo.isBlank() ? null : noktaDogrula(noktaNo);
        List<Gonderi> sonuc = new ArrayList<>();
        for (Gonderi gonderi : DosyaIslemleri.yukle().values()) {
            if ((durum == null || durum == gonderi.getDurum())
                    && (tur == null || tur == gonderi.getTur())
                    && (boyut == null || boyut == gonderi.getBoyut())
                    && (nokta == null || nokta.equals(gonderi.getNoktaNo()))
                    && metinEslesir(gonderi, aranan)) {
                sonuc.add(gonderi);
            }
        }
        switch (siralama) {
            case TAKIP_NO -> Collections.sort(sonuc);
            case ALICI -> sonuc.sort(new Comparator<Gonderi>() {
                /**
                 * Alıcı adına göre sıralar; eşit adlarda takip numarasını kullanır.
                 */
                @Override
                public int compare(Gonderi bir, Gonderi iki) {
                    int sonuc = String.CASE_INSENSITIVE_ORDER.compare(bir.getAlici(), iki.getAlici());
                    return sonuc != 0 ? sonuc : bir.compareTo(iki);
                }
            });
            case BOYUT -> sonuc.sort(Comparator.comparing(Gonderi::getBoyut)
                    .thenComparing(Comparator.naturalOrder()));
            case ONCELIK -> sonuc.sort(Comparator.comparingInt(Gonderi::getDagitimOnceligi)
                    .reversed().thenComparing(Comparator.naturalOrder()));
        }
        return sonuc;
    }

    /**
     * Yalnızca belirli durumdaki gönderileri doğal takip numarası sırasında döndürür.
     */
    public List<Gonderi> ara(Durum durum) throws IOException {
        return ara("", durum, null, null, "", Siralama.TAKIP_NO);
    }

    /**
     * Kullanıcının seçebileceği liste sıralamaları.
     */
    public enum Siralama { TAKIP_NO, ALICI, BOYUT, ONCELIK }

    /**
     * Takip numarası, alıcı, hesap veya firmada serbest metin arar.
     */
    private boolean metinEslesir(Gonderi gonderi, String aranan) {
        return gonderi.getTakipNo().toLowerCase(Locale.ROOT).contains(aranan)
                || gonderi.getAlici().toLowerCase(Locale.ROOT).contains(aranan)
                || gonderi.getAliciHesabi().contains(aranan)
                || gonderi.getFirma().toLowerCase(Locale.ROOT).contains(aranan);
    }

    /**
     * Tek istasyondaki bekleyen gönderi adedi.
     */
    public record IstasyonAtamasi(String istasyon, int gonderiSayisi) { }

    /**
     * Bölgeye ait yeni kurye işi ve istasyon durakları; telefon veya teslim kodu içermez.
     */
    public record BolgeAtamasi(String bolge, String kuryeKodu, int gonderiSayisi,
                              List<IstasyonAtamasi> istasyonlar) {
        /**
         * Kurye durak listesini dışarıdan değiştirilmeye karşı korur.
         */
        public BolgeAtamasi { istasyonlar = List.copyOf(istasyonlar); }
    }

    /**
     * Kurye grubunun belirli bölgedeki duraklarını sabit istasyon sırasıyla özetler.
     */
    private BolgeAtamasi bolgeAtamasi(Bolge bolge, String kod, List<Gonderi> gonderiler) {
        List<IstasyonAtamasi> duraklar = new ArrayList<>();
        for (Istasyon i : Istasyon.tumu()) {
            if (i.bolge() != bolge) continue;
            int sayi = (int) gonderiler.stream().filter(g -> i.getNoktaNo().equals(g.getNoktaNo())).count();
            if (sayi > 0) duraklar.add(new IstasyonAtamasi(i.getNoktaNo(), sayi));
        }
        return new BolgeAtamasi(bolge.getAd(), kod, gonderiler.size(), duraklar);
    }

    /**
     * Atanamayanların sebepleri, operatörün sonraki işlemi planlamasına yardımcı olur.
     */
    public record OtomatikAtamaSonucu(List<BolgeAtamasi> gruplar, int atanan,
                                     int bolgeBekleyen, int telefonBekleyen, int kapasiteBekleyen) { }

    /**
     * Tek kilitli işlemde, bölge başına kapasiteye sığan bir kurye grubu oluşturur.
     * Dolu bölmeler ve önceden atanıp henüz yerleşmemiş gönderiler planlamada hesaba katılır.
     * Öncelik yüksekten düşüğe, eşitlikte kalıcı kayıt sırasıyla ilerlenir.
     * Sanal dolap atamaları yalnız planlamada kullanılır, fiziksel doluluk değişmez.
     */
    public OtomatikAtamaSonucu otomatikKuryeAta() throws IOException {
        return DosyaIslemleri.degistir(kayitlar -> {
            DolapYonetimi plan = dolaplariYukle(kayitlar);
            Map<Bolge, List<Gonderi>> adaylar = new java.util.LinkedHashMap<>();
            Set<String> kapasitesiYetersiz = new java.util.HashSet<>();
            int bolgeBekleyen = 0, telefonBekleyen = 0, kapasiteBekleyen = 0, atanan = 0;
            List<Gonderi> bekleyenGruplar = new ArrayList<>();
            for (Gonderi g : kayitlar.values()) {
                if (g.getDurum() != Durum.KAYITLI && g.getDurum() != Durum.NOKTA_SECILDI) continue;
                if (g.getKuryeKodu() != null) {
                    bekleyenGruplar.add(g);
                } else if (g.getTelefon() == null) {
                    telefonBekleyen++;
                } else if (g.getDurum() == Durum.KAYITLI) {
                    bolgeBekleyen++;
                } else {
                    Bolge bolge = Istasyon.bul(g.getNoktaNo()).bolge();
                    adaylar.computeIfAbsent(bolge, b -> new ArrayList<>()).add(g);
                }
            }
            Comparator<Gonderi> oncelik = Comparator.comparingInt(Gonderi::getDagitimOnceligi).reversed();
            bekleyenGruplar.sort(oncelik);
            for (Gonderi g : bekleyenGruplar) {
                try {
                    plan.yerlestir(g.getTakipNo(), g.getNoktaNo(), g.getBoyut());
                } catch (DolapDoluException hata) {
                    kapasitesiYetersiz.add(g.getNoktaNo());
                }
            }
            Set<String> kullanilanKodlar = new java.util.HashSet<>(grupla(kayitlar).keySet());
            List<BolgeAtamasi> sonuc = new ArrayList<>();
            for (Bolge bolge : Bolge.values()) {
                List<Gonderi> liste = adaylar.get(bolge);
                if (liste == null) continue;
                liste.sort(oncelik);
                List<Gonderi> secilen = new ArrayList<>();
                for (Gonderi g : liste) {
                    // Kapasite hesabı fiziksel istasyon bazında tutulduğu için bölgedeki diğer istasyon bağımsız değerlendirilir.
                    String nokta = g.getNoktaNo();
                    if (kapasitesiYetersiz.contains(nokta)) {
                        kapasiteBekleyen++;
                        continue;
                    }
                    try {
                        plan.yerlestir(g.getTakipNo(), nokta, g.getBoyut());
                        secilen.add(g);
                    } catch (DolapDoluException hata) {
                        kapasiteBekleyen++;
                    }
                }
                if (!secilen.isEmpty()) {
                    String kod;
                    do { kod = "K-" + yeniTakipNo(Set.of()); } while (!kullanilanKodlar.add(kod));
                    for (Gonderi g : secilen) g.kuryeGrubunaEkle(kod);
                    atanan += secilen.size();
                    sonuc.add(bolgeAtamasi(bolge, kod, secilen));
                }
            }
            return new OtomatikAtamaSonucu(List.copyOf(sonuc), atanan, bolgeBekleyen,
                    telefonBekleyen, kapasiteBekleyen);
        });
    }

    /**
     * Henüz yerleştirilmemiş kurye görevlerini bölge ve kod bazında yeniden listeler.
     */
    public List<BolgeAtamasi> aktifKuryeAtamalari() throws IOException {
        Map<String, Gonderi> kayitlar = DosyaIslemleri.yukle();
        List<BolgeAtamasi> sonuc = new ArrayList<>();
        for (Bolge bolge : Bolge.values()) {
            Map<String, List<Gonderi>> gruplar = new java.util.LinkedHashMap<>();
            for (Gonderi g : kayitlar.values())
                if (g.getDurum() == Durum.NOKTA_SECILDI && g.getKuryeKodu() != null
                        && Istasyon.bul(g.getNoktaNo()).bolge() == bolge)
                    gruplar.computeIfAbsent(g.getKuryeKodu(), kod -> new ArrayList<>()).add(g);
            for (Map.Entry<String, List<Gonderi>> kayit : gruplar.entrySet()) {
                sonuc.add(bolgeAtamasi(bolge, kayit.getKey(), kayit.getValue()));
            }
        }
        return List.copyOf(sonuc);
    }

    /**
     * Bir veya daha fazla noktası seçilmiş gönderiden yeni grup oluşturur.
     */
    public String grupOlustur(List<String> takipNumaralari) throws IOException, DolapDoluException {
        return DosyaIslemleri.degistir(kayitlar -> {
            Map<String, List<Gonderi>> gruplar = grupla(kayitlar);
            String kod;
            do {
                kod = "K-" + yeniTakipNo(Set.of());
            } while (gruplar.containsKey(kod));
            grubaBagla(kayitlar, takipNumaralari, kod);
            return kod;
        });
    }

    /**
     * Grubun ilk başarılı yerleştirmesinden önce gönderi ekler.
     */
    public void grubaEkle(String kuryeKodu, List<String> takipNumaralari) throws IOException, DolapDoluException {
        DosyaIslemleri.degistir(kayitlar -> {
            String kod = Gonderi.kuryeKoduDogrula(kuryeKodu);
            List<Gonderi> grup = grupBul(kayitlar, kod);
            for (Gonderi gonderi : grup) {
                if (gonderi.getDurum() != Durum.NOKTA_SECILDI) {
                    throw new GecersizKargoException("Dağıtımı başlayan gruba gönderi eklenemez.");
                }
            }
            grubaBagla(kayitlar, takipNumaralari, kod);
            return null;
        });
    }

    /**
     * Gönderileri gruba bağlar ve etkilenen istasyonların fiziksel ve planlanan kapasitesini
     * doğrular. Bir gönderi bile sığmazsa kilitli işlem hiçbir değişikliği kaydetmez.
     */
    private void grubaBagla(Map<String, Gonderi> kayitlar, List<String> takipNumaralari, String kod)
            throws IOException, DolapDoluException {
        if (takipNumaralari == null || takipNumaralari.isEmpty()) {
            throw new GecersizKargoException("En az bir takip numarası girin.");
        }
        Set<String> noktalar = new java.util.HashSet<>();
        for (String takipNo : takipNumaralari) {
            Gonderi gonderi = gonderiBul(kayitlar, takipNo);
            gonderi.kuryeGrubunaEkle(kod);
            noktalar.add(gonderi.getNoktaNo());
        }
        bekleyenGrupKapasitesiniDogrula(kayitlar, dolaplariYukle(kayitlar), noktalar);
    }

    /**
     * Gerçek doluluk üzerine etkilenen istasyonlardaki bekleyen kurye gönderilerini sanal
     * olarak yerleştirir. Plan yalnızca kapasite denetiminde kullanılır.
     */
    private void bekleyenGrupKapasitesiniDogrula(Map<String, Gonderi> kayitlar,
                                                 DolapYonetimi plan, Set<String> noktalar)
            throws DolapDoluException {
        for (Gonderi gonderi : kayitlar.values()) {
            if (gonderi.getDurum() != Durum.NOKTA_SECILDI || gonderi.getKuryeKodu() == null
                    || !noktalar.contains(gonderi.getNoktaNo())) continue;
            try {
                plan.yerlestir(gonderi.getTakipNo(), gonderi.getNoktaNo(), gonderi.getBoyut());
            } catch (DolapDoluException hata) {
                throw new DolapDoluException(gonderi.getNoktaNo()
                        + " istasyonunda mevcut ve planlanan gönderiler için uygun kapasite yetersiz. "
                        + "Gönderi sayısını azaltın, bekleyen atamayı geri alın veya dolap boşalmasını bekleyin.");
            }
        }
    }

    /**
     * Seçilen bekleyen gönderileri yalnız belirtilen kurye grubundan tek işlemde çıkarır.
     * Yerleştirilmiş gönderilere dokunmaz; kısmen tamamlanmış grupta da bekleyenler çıkarılabilir.
     */
    public List<Gonderi> gruptanCikar(String kuryeKodu, List<String> takipNumaralari) throws IOException {
        if (takipNumaralari == null || takipNumaralari.isEmpty())
            throw new GecersizKargoException("En az bir gönderi seçin.");
        String kod = Gonderi.kuryeKoduDogrula(kuryeKodu);
        return DosyaIslemleri.degistir(kayitlar -> {
            List<Gonderi> cikarilanlar = new ArrayList<>();
            for (String takipNo : takipNumaralari) {
                Gonderi gonderi = gonderiBul(kayitlar, takipNo);
                if (!kod.equals(gonderi.getKuryeKodu()))
                    throw new GecersizKargoException("Gönderi belirtilen aktif kurye grubuna ait değil.");
                gonderi.kuryeGrubundanCikar();
                cikarilanlar.add(gonderi);
            }
            return List.copyOf(cikarilanlar);
        });
    }

    /**
     * Kurye kodunun kapsadığı gönderileri güncel veriden listeler.
     */
    public List<Gonderi> grupListele(String kuryeKodu) throws IOException {
        List<Gonderi> grup = new ArrayList<>(grupBul(DosyaIslemleri.yukle(), Gonderi.kuryeKoduDogrula(kuryeKodu)));
        grup.sort(Comparator.comparingInt(Gonderi::getDagitimOnceligi).reversed());
        return List.copyOf(grup);
    }

    /**
     * Takip numarasını yalnızca ilgili kurye grubunda arar.
     */
    public Gonderi gruptaSorgula(String kuryeKodu, String takipNo) throws IOException {
        String numara = Gonderi.takipNoDogrula(takipNo);
        for (Gonderi gonderi : grupListele(kuryeKodu)) {
            if (gonderi.getTakipNo().equals(numara)) {
                return gonderi;
            }
        }
        throw new GecersizKargoException("Bu takip numarası grupta bulunamadı.");
    }

    /**
     * Kargomattaki bütün uygun atamaları hesaplayıp birlikte kaydeder.
     */
    public List<Gonderi> grubuYerlestir(String kuryeKodu, String noktaNo)
            throws IOException, DolapDoluException {
        String kod = Gonderi.kuryeKoduDogrula(kuryeKodu);
        String nokta = noktaDogrula(noktaNo);
        List<Gonderi> yerlesenler = DosyaIslemleri.degistir(kayitlar -> {
            List<Gonderi> bekleyenler = new ArrayList<>();
            for (Gonderi gonderi : grupBul(kayitlar, kod)) {
                if (gonderi.getDurum() == Durum.NOKTA_SECILDI && nokta.equals(gonderi.getNoktaNo())) {
                    bekleyenler.add(gonderi);
                }
            }
            if (bekleyenler.isEmpty()) {
                throw new GecersizKargoException("Bu noktada gruba ait bekleyen gönderi yok.");
            }

            // Kararlı sıralama, öncelik değeri eşit olan gönderilerin grup sırasını korur.
            bekleyenler.sort(Comparator.comparingInt(Gonderi::getDagitimOnceligi).reversed());
            DolapYonetimi dolaplar = dolaplariYukle(kayitlar);
            List<TeslimatKaydi> atamalar = new ArrayList<>();
            for (Gonderi gonderi : bekleyenler) {
                atamalar.add(dolaplar.yerlestir(gonderi.getTakipNo(), nokta, gonderi.getBoyut()));
            }
            for (int i = 0; i < bekleyenler.size(); i++) {
                bekleyenler.get(i).dolabaYerlestir(atamalar.get(i));
            }
            return bekleyenler;
        });
        for (Gonderi g : yerlesenler) teslimBildirimGonder(g);
        return yerlesenler;
    }

    /**
     * Kurye kodlarına karşılık gelen gönderileri dosya sırasıyla toplar.
     */
    private Map<String, List<Gonderi>> grupla(Map<String, Gonderi> kayitlar) {
        Map<String, List<Gonderi>> gruplar = new HashMap<>();
        for (Gonderi gonderi : kayitlar.values()) {
            if (gonderi.getKuryeKodu() != null) {
                gruplar.computeIfAbsent(gonderi.getKuryeKodu(), kod -> new ArrayList<>()).add(gonderi);
            }
        }
        return gruplar;
    }

    /**
     * Kod bilinmiyorsa boş grup yerine açıklayıcı hata döndürür.
     */
    private List<Gonderi> grupBul(Map<String, Gonderi> kayitlar, String kod) {
        List<Gonderi> grup = grupla(kayitlar).get(kod);
        if (grup == null) {
            throw new GecersizKargoException("Bu kurye koduyla grup bulunamadı.");
        }
        return grup;
    }

    /**
     * Konsol ve hizmet işlemlerinde kullanılan teslimat noktası doğrulaması.
     */
    private String noktaDogrula(String noktaNo) {
        return Istasyon.dogrula(noktaNo);
    }

    /**
     * Kalıcı kayıtlardan güncel dolap panellerini oluşturur.
     */
    public void panelleriYazdir() throws IOException {
        dolaplariYukle(DosyaIslemleri.yukle()).panelleriYazdir();
    }

    /**
     * Belirli kargomatın panelini gösterir.
     */
    public void panelleriYazdir(String noktaNo) throws IOException {
        dolaplariYukle(DosyaIslemleri.yukle()).noktaBul(noktaDogrula(noktaNo)).panelYazdir();
    }

    /**
     * Sembolsüz, bölüm bazlı doluluk görünümü.
     */
    public void metinPanelleriYazdir() throws IOException {
        for(TeslimatNoktasi n:dolaplariYukle(DosyaIslemleri.yukle()).getNoktalar()) n.metinPanelYazdir();
    }

    /**
     * Oturumun noktasına ait erişilebilir metin paneli.
     */
    public void metinPanelYazdir(String noktaNo) throws IOException {
        dolaplariYukle(DosyaIslemleri.yukle()).noktaBul(noktaDogrula(noktaNo)).metinPanelYazdir();
    }

    /**
     * Uygun boyuttaki boş bölmeleri gösterir; öneri rezervasyon değildir.
     */
    public void kapasiteOnerisi(Boyut boyut) throws IOException {
        DolapYonetimi d = dolaplariYukle(DosyaIslemleri.yukle());
        int enFazla = 0;
        List<String> onerilenler = new ArrayList<>();
        for (TeslimatNoktasi n : d.getNoktalar()) {
            int uygun = 0, tam = 0;
            for (Dolap dolap : n.getDolaplar()) {
                if (!dolap.doluMu() && boyutDegeri(dolap.getBoyut()) >= boyutDegeri(boyut)) {
                    uygun++;
                    if (dolap.getBoyut() == boyut) tam++;
                }
            }
            System.out.println(n.getNoktaNo() + ": " + uygun
                    + " uygun boş bölme (" + tam + " tam boyut).");
            if (uygun > enFazla) { enFazla = uygun; onerilenler.clear(); }
            if (uygun == enFazla && uygun > 0) onerilenler.add(n.getNoktaNo());
        }
        if (onerilenler.isEmpty()) System.out.println("Şu anda uygun boş bölme yok.");
        else System.out.println("Önerilen nokta: " + String.join(", ", onerilenler));
        System.out.println("Gösterilen doluluk günceldir; bölme rezervasyonu değildir.");
    }

    /**
     * Kayıtları tek bir ortak doğrulama üzerinden sorgular.
     */
    private Gonderi gonderiBul(Map<String, Gonderi> kayitlar, String takipNo) {
        String numara = Gonderi.takipNoDogrula(takipNo);
        Gonderi gonderi = kayitlar.get(numara);
        if (gonderi == null) {
            throw new GecersizKargoException("Bu takip numarasıyla kayıt bulunamadı.");
        }
        return gonderi;
    }

    /**
     * Yerleştirme kayıtlarından tam olarak önceki dolapları geri yükler.
     */
    private DolapYonetimi dolaplariYukle(Map<String, Gonderi> kayitlar) throws IOException {
        DolapYonetimi yonetim = new DolapYonetimi();
        for (Gonderi gonderi : kayitlar.values()) {
            if (gonderi.getDurum() != Durum.YERLESTIRILDI) {
                continue;
            }
            TeslimatKaydi kayit = gonderi.getTeslimatKaydi();
            if (kayit == null) {
                throw new IOException("Yerleştirme kaydı eksik: " + gonderi.getTakipNo());
            }
            try {
                TeslimatNoktasi nokta = yonetim.noktaBul(kayit.getNoktaNo());
                Dolap bulunan = null;
                for (Dolap dolap : nokta.getDolaplar()) {
                    if (dolap.getDolapNo().equals(kayit.getDolapNo())) {
                        bulunan = dolap;
                        break;
                    }
                }
                if (bulunan == null || boyutDegeri(bulunan.getBoyut()) < boyutDegeri(gonderi.getBoyut())) {
                    throw new IOException("Geçersiz dolap kaydı: " + kayit.getDolapNo());
                }
                bulunan.yerlestir(gonderi.getTakipNo());
            } catch (DolapDoluException | IllegalArgumentException hata) {
                throw new IOException("Dolap kaydı geri yüklenemedi: " + kayit.getDolapNo(), hata);
            }
        }
        return yonetim;
    }

    /**
     * Geri yüklemede dolap kapasitesini doğrular.
     */
    private int boyutDegeri(Boyut boyut) {
        return switch (boyut) {
            case KUCUK -> 1;
            case ORTA -> 2;
            case BUYUK -> 3;
        };
    }

    /**
     * Harf ve rakamı garanti eder, aynı numara varsa yeniden üretir.
     */
    private String yeniTakipNo(Set<String> kayitliNumaralar) {
        String takipNo;
        do {
            int harfYeri = rastgele.nextInt(TAKIP_UZUNLUGU);
            int rakamYeri = (harfYeri + 1 + rastgele.nextInt(TAKIP_UZUNLUGU - 1)) % TAKIP_UZUNLUGU;
            StringBuilder aday = new StringBuilder(TAKIP_UZUNLUGU);
            for (int sira = 0; sira < TAKIP_UZUNLUGU; sira++) {
                String kaynak = KARAKTERLER;
                if (sira == harfYeri) {
                    kaynak = HARFLER;
                } else if (sira == rakamYeri) {
                    kaynak = RAKAMLAR;
                }
                aday.append(kaynak.charAt(rastgele.nextInt(kaynak.length())));
            }
            takipNo = aday.toString();
        } while (kayitliNumaralar.contains(takipNo));
        return takipNo;
    }
}
