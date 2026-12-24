package model;

import exception.GecersizKargoException;
import java.util.Locale;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import util.Telefon;
import java.util.regex.Pattern;

/**
 * Paket ve evrak kayıtlarının ortak kimliğini ve doğrulamalarını taşır.
 */
public abstract class Gonderi implements TakipEdilebilir, Comparable<Gonderi> {
    private static final Pattern TAKIP_BICIMI =
            Pattern.compile("(?=[a-z0-9]*[a-z])(?=[a-z0-9]*[0-9])[a-z0-9]{10}",
                    Pattern.CASE_INSENSITIVE);
    private static final Pattern HESAP_BICIMI = Pattern.compile("[a-z0-9][a-z0-9._-]{0,31}", Pattern.CASE_INSENSITIVE);
    private static final int METIN_SINIRI = 80;

    private final String takipNo;
    private Durum durum;
    private String noktaNo;
    private String kuryeKodu;
    private TeslimatKaydi teslimatKaydi;
    private String teslimKodu;
    private String alici;
    private String aliciHesabi;
    private String firma;
    private Boyut boyut;
    private String telefon;
    private String kayitTelefonu;
    private boolean misafir;
    private final List<String> gecmis = new ArrayList<>();

    /**
     * Yeni gönderiyi teslimat noktası bekleyen kayıt durumunda başlatır.
     */
    protected Gonderi(String takipNo, String alici, String aliciHesabi, String firma, Boyut boyut) {
        this.takipNo = takipNoDogrula(takipNo);
        this.durum = Durum.KAYITLI;
        setAlici(alici);
        // Eski null hesap değerleri de misafir için kullanılan boş metne dönüştürülür.
        setAliciHesabi(aliciHesabi == null ? "" : aliciHesabi);
        setFirma(firma);
        setBoyut(boyut);
        olayEkle("Kayıt oluşturuldu");
    }

    /**
     * Sorguda takip numarasının küçük harfle yazılmasına da izin verir.
     */
    public static String takipNoDogrula(String metin) {
        if (metin == null || !TAKIP_BICIMI.matcher(metin.strip()).matches()) {
            throw new GecersizKargoException("Takip numarası 10 karakter olmalı ve harf ile rakam içermeli.");
        }
        return metin.strip().toUpperCase(Locale.ROOT);
    }

    /**
     * Sekme ve satır ayırıcılarını reddederek TSV alanlarını korur.
     */
    private static String metinDogrula(String deger, String alan) {
        if (deger == null || deger.isBlank() || deger.codePoints().anyMatch(Gonderi::ayiriciMi)) {
            throw new GecersizKargoException(alan + " boş olamaz ve kontrol karakteri içeremez.");
        }
        String temiz = deger.strip();
        if (temiz.codePointCount(0, temiz.length()) > METIN_SINIRI) {
            throw new GecersizKargoException(alan + " en fazla " + METIN_SINIRI + " karakter olabilir.");
        }
        return temiz;
    }

    /**
     * Dosya okuyucusunun satır kesilmesi saydığı karakterleri ayırır.
     */
    private static boolean ayiriciMi(int karakter) {
        return Character.isISOControl(karakter) || karakter == 0x2028 || karakter == 0x2029;
    }

    /**
     * Alıcı adını kayıt öncesinde doğrular.
     */
    public static String aliciDogrula(String alici) {
        return metinDogrula(alici, "Alıcı adı");
    }

    /**
     * Hesap isteğe bağlıdır; boşsa hesabı olmayan alıcı olarak saklanır.
     */
    public static String aliciHesabiDogrula(String aliciHesabi) {
        if (aliciHesabi == null) return "";
        if (aliciHesabi.codePoints().anyMatch(Gonderi::ayiriciMi)) {
            throw new GecersizKargoException("Alıcı hesabı kontrol karakteri içeremez.");
        }
        if (aliciHesabi.isBlank()) return "";
        String hesap = metinDogrula(aliciHesabi, "Alıcı hesabı");
        if (!HESAP_BICIMI.matcher(hesap).matches()) {
            throw new GecersizKargoException(
                    "Alıcı hesabı harf veya rakamla başlamalı ve en fazla 32 karakter olmalı.");
        }
        return hesap.toLowerCase(Locale.ROOT);
    }

    /**
     * Kargo firması adını kayıt öncesinde doğrular.
     */
    public static String firmaDogrula(String firma) {
        return metinDogrula(firma, "Firma");
    }

    /**
     * Null, boş, 80 karakterden uzun veya kontrol karakterli alıcı adını özel exception ile
     * reddeder.
     */
    public final void setAlici(String alici) {
        this.alici = aliciDogrula(alici);
    }

    /**
     * Null ve biçim dışı kimlikleri reddeder; boş metin bilinçli olarak misafir hesabını temsil
     * eder.
     */
    public final void setAliciHesabi(String aliciHesabi) {
        if (aliciHesabi == null)
            throw new GecersizKargoException("Alıcı hesabı null olamaz; misafir için boş metin kullanın.");
        this.aliciHesabi = aliciHesabiDogrula(aliciHesabi);
    }

    /**
     * Null, boş, 80 karakterden uzun veya kontrol karakterli firma adını özel exception ile
     * reddeder.
     */
    public final void setFirma(String firma) {
        this.firma = firmaDogrula(firma);
    }

    /**
     * Boyut yalnızca tanımlı üç Boyut enum değerinden biri olabilir; null reddedilir.
     */
    public final void setBoyut(Boyut boyut) {
        if (boyut == null) {
            throw new GecersizKargoException("Boyut seçilmelidir.");
        }
        this.boyut = boyut;
    }

    /**
     * Gönderinin takip numarasını döndürür.
     */
    @Override
    public String getTakipNo() { return takipNo; }

    /**
     * Gönderinin durumunu döndürür.
     */
    @Override
    public Durum getDurum() { return durum; }

    /**
     * Seçilen teslimat noktasını döndürür.
     */
    @Override
    public String getNoktaNo() { return noktaNo; }

    /**
     * Gönderinin bağlı olduğu kurye grubunun kodunu döndürür.
     */
    public String getKuryeKodu() { return kuryeKodu; }

    /**
     * Noktası seçilmiş gönderiyi bir kez kurye grubuna bağlar.
     */
    public void kuryeGrubunaEkle(String kod) {
        if (durum != Durum.NOKTA_SECILDI || kuryeKodu != null) {
            throw new GecersizKargoException("Yalnızca noktası seçilmiş ve grubu olmayan gönderi eklenebilir.");
        }
        setKuryeKodu(kod);
        olayEkle("Kurye grubuna eklendi");
    }

    /**
     * Henüz yerleştirilmemiş gönderinin kurye atamasını kaldırır; istasyon seçimi korunur.
     */
    public void kuryeGrubundanCikar() {
        if (durum != Durum.NOKTA_SECILDI || kuryeKodu == null) {
            throw new GecersizKargoException("Yalnızca henüz yerleştirilmemiş, kuryeye atanmış gönderi gruptan çıkarılabilir.");
        }
        kuryeKodu = null;
        olayEkle("Kurye ataması geri alındı");
    }

    /**
     * Kurye kodunun null olmamasını ve K- ön ekinden sonra tam 10 harf/rakam içermesini denetler.
     */
    private void setKuryeKodu(String kod) {
        this.kuryeKodu = kuryeKoduDogrula(kod);
    }

    /**
     * Kurye kodunu kayıtta ve sorguda aynı biçime getirir.
     */
    public static String kuryeKoduDogrula(String kod) {
        String temiz = kod == null ? "" : kod.strip().toUpperCase(Locale.ROOT);
        if (!temiz.matches("K-[A-Z0-9]{10}")) {
            throw new GecersizKargoException("Geçersiz kurye kodu. Örnek biçim K-ABCDEF1234.");
        }
        return temiz;
    }

    /**
     * Dolaba yerleştirme kaydını döndürür.
     */
    public TeslimatKaydi getTeslimatKaydi() { return teslimatKaydi; }

    /**
     * Henüz kurye grubuna alınmamış kayıtlı gönderinin istasyonunu seçer veya değiştirir;
     * gerekiyorsa telefon doğrulamasını denetler.
     */
    public void noktaSec(String noktaNo) {
        if (kayitTelefonu != null && telefon == null)
            throw new GecersizKargoException("Alıcı telefonu SMS ile doğrulanmadan istasyon seçilemez.");
        if (durum == Durum.TALEP_OLUSTURULDU) {
            throw new GecersizKargoException("Önce kargo firması referansla gönderiyi kaydetmelidir.");
        }
        if (kuryeKodu != null || (durum != Durum.KAYITLI && durum != Durum.NOKTA_SECILDI)) {
            throw new GecersizKargoException("Kurye grubuna alınmış veya işlenmiş gönderinin istasyonu değiştirilemez.");
        }
        String eski = this.noktaNo;
        setNoktaNo(noktaNo);
        this.durum = Durum.NOKTA_SECILDI;
        if (!this.noktaNo.equals(eski)) olayEkle(eski == null ? "Teslimat noktası seçildi: " + this.noktaNo
                : "Teslimat noktası değiştirildi: " + eski + " -> " + this.noktaNo);
    }

    /**
     * Nokta alanını yalnızca kontrollü durum geçişi sırasında doğrulayarak değiştirir.
     */
    private void setNoktaNo(String noktaNo) {
        if (noktaNo == null || noktaNo.isBlank())
            throw new GecersizKargoException("Teslimat istasyonu boş olamaz.");
        this.noktaNo = Istasyon.dogrula(noktaNo);
    }

    /**
     * Başarılı dolap atamasını gönderiye işler.
     */
    public void dolabaYerlestir(TeslimatKaydi kayit) {
        if (durum != Durum.NOKTA_SECILDI) {
            throw new GecersizKargoException("Once teslimat noktasi secilmelidir.");
        }
        if (kayit == null) {
            throw new GecersizKargoException("Teslimat kaydi bos olamaz.");
        }
        if (!takipNo.equals(kayit.getTakipNo())) {
            throw new GecersizKargoException("Takip numaralari eslesmiyor.");
        }
        if (!noktaNo.equals(kayit.getNoktaNo())) {
            throw new GecersizKargoException("Teslimat noktasi eslesmiyor.");
        }
        this.teslimatKaydi = kayit;
        this.durum = Durum.YERLESTIRILDI;
        olayEkle("Dolaba yerleştirildi: " + kayit.getDolapNo());
    }


    /**
     * Teslim kodu genel sorgu çıktısına eklenmez.
     */
    public String getTeslimKodu() { return teslimKodu; }

    /**
     * Yerleştirilmiş ve henüz kodu bulunmayan gönderiye altı haneli ilk teslim kodunu atar.
     */
    public void teslimKoduAta(String kod) {
        if (durum != Durum.YERLESTIRILDI || teslimKodu != null) {
            throw new GecersizKargoException("Teslim kodu atanamaz.");
        }
        setTeslimKodu(kod);
    }

    /**
     * Null değeri veya tam altı rakamdan oluşmayan teslim kodunu GecersizKargoException ile
     * reddeder.
     */
    private void setTeslimKodu(String kod) {
        if (kod == null || !kod.matches("[0-9]{6}"))
            throw new GecersizKargoException("Teslim kodu tam 6 rakam olmalıdır.");
        this.teslimKodu = kod;
    }

    /**
     * Durumu, noktayı ve süreyi kontrol eder; henüz durum değiştirmez.
     */
    public void teslimKosullariniDogrula(String nokta, LocalDateTime simdi) {
        if (durum != Durum.YERLESTIRILDI) {
            throw new GecersizKargoException("Gönderi teslim alınabilir durumda değil.");
        }
        if (!noktaNo.equals(nokta)) {
            throw new GecersizKargoException("Yanlış teslimat noktası.");
        }
        if (teslimatKaydi.suresiDolduMu(simdi)) {
            throw new GecersizKargoException("Teslim süresi dolmuş.");
        }
    }

    /**
     * İkinci aşama servisçe doğrulandıktan sonra doğru ilk kodla teslimi tamamlar.
     */
    public void teslimEt(String nokta, String kod, LocalDateTime simdi) {
        teslimKosullariniDogrula(nokta, simdi);
        if (telefon == null || teslimKodu == null || !teslimKodu.equals(kod)) {
            throw new GecersizKargoException("Doğrulanmış telefon ve geçerli teslim kodu gerekir.");
        }
        teslimKodu = null;
        durum = Durum.TESLIM_EDILDI;
        olayEkle("SMS onayıyla teslim edildi");
        misafirTelefonunuSil();
    }

    /**
     * Dosyadan tamamlanmış teslim durumunu geri yükler; kod yeniden etkinleşmez.
     */
    public void teslimDurumunuYukle() {
        if (durum != Durum.YERLESTIRILDI || teslimKodu != null) {
            throw new GecersizKargoException("Teslim durumu geri yüklenemedi.");
        }
        durum = Durum.TESLIM_EDILDI;
    }

    /**
     * Süresi dolmuş gönderiyi görevli işlemiyle iade eder.
     */
    public void iadeEt(String nokta, LocalDateTime simdi) {
        if (durum != Durum.YERLESTIRILDI) {
            throw new GecersizKargoException("Gönderi iade edilebilir durumda değil.");
        }
        if (!noktaNo.equals(nokta)) {
            throw new GecersizKargoException("Yanlış teslimat noktası.");
        }
        if (!teslimatKaydi.suresiDolduMu(simdi)) {
            throw new GecersizKargoException("Teslim süresi henüz dolmadı.");
        }
        teslimKodu = null;
        durum = Durum.IADE_EDILDI;
        olayEkle("Gönderi iade edildi");
        misafirTelefonunuSil();
    }

    /**
     * Kalıcı iade kaydını geri yükler; eski teslim kodunu etkinleştirmez.
     */
    public void iadeDurumunuYukle() {
        if (durum != Durum.YERLESTIRILDI || teslimKodu != null) {
            throw new GecersizKargoException("İade durumu geri yüklenemedi.");
        }
        durum = Durum.IADE_EDILDI;
    }

    /**
     * Teslim yetkisine bağlı telefon; normal liste çıktısına eklenmez.
     */
    public String getTelefon() { return telefon; }

    /**
     * Kayıtta beyan edilmiş, henüz SMS ile doğrulanmamış numara; teslim yetkisi vermez.
     */
    public String getKayitTelefonu() { return kayitTelefonu; }

    /**
     * Görevlinin beyan edilen numarayı yeni veya henüz doğrulanmamış kayda yazması.
     */
    public void kayitTelefonuAta(String numara) {
        if (durum != Durum.KAYITLI || telefon != null)
            throw new GecersizKargoException("Doğrulanmış veya işlenmiş kaydın telefonu değiştirilemez.");
        String n = Telefon.dogrula(numara);
        if (!n.equals(kayitTelefonu)) {
            kayitTelefonu = n;
            olayEkle("Alıcı telefonu kaydedildi, SMS doğrulaması bekleniyor");
        }
    }

    /**
     * TSV'deki bekleyen numarayı olay geçmişi üretmeden geri yükler.
     */
    public void kayitTelefonunuYukle(String numara) {
        if (numara == null || numara.isBlank()) {
            kayitTelefonu = null;
            return;
        }
        if (durum != Durum.KAYITLI || telefon != null)
            throw new GecersizKargoException("Bekleyen telefon bilgisi bu gönderi durumuyla uyumsuz.");
        kayitTelefonu = Telefon.dogrula(numara);
    }

    /**
     * Bu gönderinin kalıcı alıcı hesabı bulunmadığını belirtir.
     */
    public boolean misafirMi() { return misafir; }

    /**
     * Telefon eşleştirmesiyle hesap kimliğini belirler; misafir için hesap kimliği tutulmaz.
     */
    public void aliciKimligiAta(AliciHesabi hesap) {
        misafir = hesap == null;
        setAliciHesabi(hesap == null ? "" : hesap.hesapAdi());
        if (hesap != null) setAlici(hesap.ad());
    }

    /**
     * Teslim veya iade sonrasında misafir gönderisinin doğrulanmış ve beyan edilmiş telefon
     * alanlarını temizler.
     */
    public void misafirTelefonunuSil() {
        if (misafir && (telefon != null || kayitTelefonu != null)) {
            telefon = null;
            kayitTelefonu = null;
            olayEkle("Misafir telefon bilgisi kaldırıldı");
        }
    }

    /**
     * Yalnızca bir kez, SMS doğrulaması yapılmış numarayı kayda bağlar.
     */
    public void telefonAta(String telefon) {
        if (this.telefon != null) throw new GecersizKargoException("Gönderide doğrulanmış telefon zaten var.");
        if (durum == Durum.TESLIM_EDILDI || durum == Durum.IADE_EDILDI)
            throw new GecersizKargoException("Tamamlanmış gönderiye telefon bağlanamaz.");
        String n = Telefon.dogrula(telefon);
        if (kayitTelefonu != null && !kayitTelefonu.equals(n))
            throw new GecersizKargoException("Doğrulanan telefon, kayıttaki numarayla eşleşmiyor.");
        this.telefon = n;
        kayitTelefonu = null;
        olayEkle("Telefon doğrulandı");
    }

    /**
     * Hesaplı veya misafir alıcının taşıyıcıya vereceği ortak referansı oluşturur.
     */
    public void misafirTalebiOlustur(String telefon, String nokta) {
        if (durum != Durum.KAYITLI || this.telefon != null)
            throw new GecersizKargoException("Misafir talebi oluşturulamaz.");
        telefonAta(telefon);
        if (nokta != null && !nokta.isBlank()) setNoktaNo(nokta);
        durum = Durum.TALEP_OLUSTURULDU;
        olayEkle("Teslimat referansı oluşturuldu");
    }

    /**
     * Dosya ve doğrulanmış taşıyıcı kaydı dönüşümünde özel telefon bilgisini aktarır.
     */
    public void telefonBilgisiniYukle(String telefon, boolean misafir) {
        this.telefon = telefon == null || telefon.isBlank() ? null : Telefon.dogrula(telefon);
        this.misafir = misafir;
    }

    /**
     * Kalıcı olay dizisini yazım sırasıyla döndürür.
     */
    public List<String> getGecmis() { return List.copyOf(gecmis); }

    /**
     * Olay açıklamasını yerel tarih ve saat ile geçmişe ekler; ayırıcı karakterleri denetler.
     * Çağıran metot kişisel bilgi veya gizli kod eklememelidir.
     */
    public final void olayEkle(String olay) {
        if (olay == null || olay.isBlank() || olay.contains(";") || olay.contains("\t")
                || olay.contains("\r") || olay.contains("\n"))
            throw new GecersizKargoException("Geçersiz işlem geçmişi olayı.");
        gecmis.add(LocalDateTime.now() + " | " + olay);
    }

    /**
     * Dosyadan gelen geçmişi kullanır; eski kayıtlara sahte zaman eklemez.
     */
    public void gecmisiYukle(List<String> olaylar) {
        gecmis.clear();
        gecmis.addAll(olaylar);
    }

    /**
     * Taşıyıcı ve herkese açık görünümde kimlik/telefon/kod paylaşılmaz.
     */
    public String operasyonOzeti() {
        if (durum == Durum.TALEP_OLUSTURULDU)
            return takipNo + " | Kargo firması kaydı bekleniyor";
        return takipNo + " | " + getTur().getEtiket() + " | " + boyut + " | " + durum
                + (noktaNo == null ? " | İstasyon seçimi bekleniyor" : " | İstasyon: " + noktaNo)
                + (durum == Durum.NOKTA_SECILDI
                    ? (kuryeKodu == null ? " | Kurye ataması bekleniyor" : " | Kurye atandı") : "")
                + " | Öncelik: " + getDagitimOnceligi() + " | " + getTasimaTalimat();
    }

    /**
     * Alıcının adını döndürür.
     */
    public String getAlici() { return alici; }

    /**
     * Kayda bağlı hesap adını döndürür.
     */
    public String getAliciHesabi() { return aliciHesabi; }

    /**
     * Kargo firmasının adını döndürür.
     */
    public String getFirma() { return firma; }

    /**
     * Seçilen boyutu döndürür.
     */
    public Boyut getBoyut() { return boyut; }

    /**
     * Alt sınıfın gönderi türünü döndürür.
     */
    public abstract GonderiTuru getTur();

    /**
     * Her gönderi türü kendi taşıma kurallarını tanımlar.
     */
    public abstract String getTasimaTalimat();

    /**
     * Türlerin dağıtım önceliğini karşılaştırılabilir bir değer olarak döndürür.
     */
    public abstract byte getDagitimOnceligi();

    /**
     * Alt sınıflara açılan ortak taşıma notu biçimlendirmesi.
     */
    protected final String islemNotu(String talimat) {
        return getTur().getEtiket() + ": " + talimat;
    }

    /**
     * Doğal sıralamada takip numarasını kullanır.
     */
    @Override
    public final int compareTo(Gonderi diger) {
        return takipNo.compareTo(diger.takipNo);
    }

    /**
     * Takip numarası eşleşen kayıtları aynı gönderi sayar.
     */
    @Override
    public final boolean equals(Object nesne) {
        return nesne instanceof Gonderi diger && takipNo.equals(diger.takipNo);
    }

    /**
     * Takip numarasından sabit bir karma değeri üretir.
     */
    @Override
    public final int hashCode() {
        return takipNo.hashCode();
    }

    /**
     * Gönderi kimliğini, alıcı hesabını, durumunu ve varsa dolap/kurye bilgilerini özetler; telefon
     * ve teslim kodu bu çıktıda yer almaz.
     */
    @Override
    public String toString() {
        String bilgi = String.join(" | ", takipNo, alici, aliciHesabi.isEmpty() ? "Hesap yok" : aliciHesabi, firma,
                getTur().name(), boyut.name(), durum.name());
        if (noktaNo != null) {
            bilgi += " | Nokta: " + noktaNo;
        }
        if (kuryeKodu != null) {
            bilgi += " | Kurye: " + kuryeKodu;
        }
        if (teslimatKaydi != null) {
            bilgi += " | Dolap: " + teslimatKaydi.getDolapNo();
            bilgi += " | Yerlestirme zamani: " + teslimatKaydi.getYerlestirmeZamani();
        }
        return bilgi + " | Taşıma: " + getTasimaTalimat();
    }
}
