package model;

import exception.GecersizKargoException;
import java.util.Locale;
import java.time.LocalDateTime;
import java.util.regex.Pattern;

/** Paket ve evrak kayıtlarının ortak kimliğini ve doğrulamalarını taşır. */
public abstract class Gonderi implements Comparable<Gonderi> {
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

    /** Yeni gönderiyi teslimat noktası bekleyen kayıt durumunda başlatır. */
    protected Gonderi(String takipNo, String alici, String aliciHesabi, String firma, Boyut boyut) {
        this.takipNo = takipNoDogrula(takipNo);
        this.durum = Durum.KAYITLI;
        setAlici(alici);
        setAliciHesabi(aliciHesabi);
        setFirma(firma);
        setBoyut(boyut);
    }

    /** Sorguda takip numarasının küçük harfle yazılmasına da izin verir. */
    public static String takipNoDogrula(String metin) {
        if (metin == null || !TAKIP_BICIMI.matcher(metin.strip()).matches()) {
            throw new GecersizKargoException("Takip numarası 10 karakter olmalı ve harf ile rakam içermeli.");
        }
        return metin.strip().toUpperCase(Locale.ROOT);
    }

    /** Sekme ve satır ayırıcılarını reddederek TSV alanlarını korur. */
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

    /** Dosya okuyucusunun satır kesilmesi saydığı karakterleri ayırır. */
    private static boolean ayiriciMi(int karakter) {
        return Character.isISOControl(karakter) || karakter == 0x2028 || karakter == 0x2029;
    }

    /** Alıcı adını kayıt öncesinde doğrular. */
    public static String aliciDogrula(String alici) {
        return metinDogrula(alici, "Alıcı adı");
    }

    /** Hesap adını doğrular ve dosyada kullanılan biçime getirir. */
    public static String aliciHesabiDogrula(String aliciHesabi) {
        String hesap = metinDogrula(aliciHesabi, "Alıcı hesabı");
        if (!HESAP_BICIMI.matcher(hesap).matches()) {
            throw new GecersizKargoException(
                    "Alıcı hesabı harf veya rakamla başlamalı ve en fazla 32 karakter olmalı.");
        }
        return hesap.toLowerCase(Locale.ROOT);
    }

    /** Kargo firması adını kayıt öncesinde doğrular. */
    public static String firmaDogrula(String firma) {
        return metinDogrula(firma, "Firma");
    }

    /** Doğrulanmış alıcı adını kaydeder. */
    public final void setAlici(String alici) {
        this.alici = aliciDogrula(alici);
    }

    /** Kullanıcı adını tek biçimde saklar. */
    public final void setAliciHesabi(String aliciHesabi) {
        this.aliciHesabi = aliciHesabiDogrula(aliciHesabi);
    }

    /** Doğrulanmış kargo firması adını kaydeder. */
    public final void setFirma(String firma) {
        this.firma = firmaDogrula(firma);
    }

    /** Gönderiye seçilen boyutu atar. */
    public final void setBoyut(Boyut boyut) {
        if (boyut == null) {
            throw new GecersizKargoException("Boyut seçilmelidir.");
        }
        this.boyut = boyut;
    }

    /** Gönderinin takip numarasını döndürür. */
    public String getTakipNo() { return takipNo; }

    /** Gönderinin durumunu döndürür. */
    public Durum getDurum() { return durum; }

    /** Seçilen teslimat noktasını döndürür. */
    public String getNoktaNo() { return noktaNo; }

    /** Gönderinin bağlı olduğu kurye grubunun kodunu döndürür. */
    public String getKuryeKodu() { return kuryeKodu; }

    /** Noktası seçilmiş gönderiyi bir kez kurye grubuna bağlar. */
    public void kuryeGrubunaEkle(String kod) {
        if (durum != Durum.NOKTA_SECILDI || kuryeKodu != null) {
            throw new GecersizKargoException("Yalnızca noktası seçilmiş ve grubu olmayan gönderi eklenebilir.");
        }
        kuryeKodu = kuryeKoduDogrula(kod);
    }

    /** Kurye kodunu kayıtta ve sorguda aynı biçime getirir. */
    public static String kuryeKoduDogrula(String kod) {
        String temiz = kod == null ? "" : kod.strip().toUpperCase(Locale.ROOT);
        if (!temiz.matches("K-[A-Z0-9]{10}")) {
            throw new GecersizKargoException("Geçersiz kurye kodu. Örnek biçim K-ABCDEF1234.");
        }
        return temiz;
    }

    /** Dolaba yerleştirme kaydını döndürür. */
    public TeslimatKaydi getTeslimatKaydi() { return teslimatKaydi; }

    /** Kayıtlı gönderiye teslimat noktası seçer. */
    public void noktaSec(String noktaNo) {
        if (durum != Durum.KAYITLI) {
            throw new GecersizKargoException("Sadece kayitli gonderiye nokta secilebilir.");
        }
        if (noktaNo == null || noktaNo.isBlank()) {
            throw new GecersizKargoException("Teslimat noktasi bos olamaz.");
        }
        this.noktaNo = noktaNo.strip().toUpperCase(Locale.ROOT);
        this.durum = Durum.NOKTA_SECILDI;
    }

    /** Başarılı dolap atamasını gönderiye işler. */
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
    }


    /** Teslim kodu genel sorgu çıktısına eklenmez. */
    public String getTeslimKodu() { return teslimKodu; }

    /** Yeni atamadan veya eski kayıtların geçişinden sonra bir kez kod tanımlar. */
    public void teslimKoduAta(String kod) {
        if (durum != Durum.YERLESTIRILDI || teslimKodu != null
                || kod == null || !kod.matches("[0-9]{6}")) {
            throw new GecersizKargoException("Teslim kodu atanamaz.");
        }
        teslimKodu = kod;
    }

    /** Doğru nokta, süre ve kod denetiminden sonra teslimi tamamlar. */
    public void teslimEt(String nokta, String kod, LocalDateTime simdi) {
        if (durum != Durum.YERLESTIRILDI) {
            throw new GecersizKargoException("Gönderi teslim alınabilir durumda değil.");
        }
        if (!noktaNo.equals(nokta)) {
            throw new GecersizKargoException("Yanlış teslimat noktası.");
        }
        if (teslimatKaydi.suresiDolduMu(simdi)) {
            throw new GecersizKargoException("Teslim süresi dolmuş.");
        }
        if (teslimKodu == null || !teslimKodu.equals(kod)) {
            throw new GecersizKargoException("Yanlış teslim kodu.");
        }
        teslimKodu = null;
        durum = Durum.TESLIM_EDILDI;
    }

    /** Dosyadan tamamlanmış teslim durumunu geri yükler; kod yeniden etkinleşmez. */
    public void teslimDurumunuYukle() {
        if (durum != Durum.YERLESTIRILDI || teslimKodu != null) {
            throw new GecersizKargoException("Teslim durumu geri yüklenemedi.");
        }
        durum = Durum.TESLIM_EDILDI;
    }

    /** Süresi dolmuş gönderiyi görevli işlemiyle iade eder. */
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
    }

    /** Kalıcı iade kaydını geri yükler; eski teslim kodunu etkinleştirmez. */
    public void iadeDurumunuYukle() {
        if (durum != Durum.YERLESTIRILDI || teslimKodu != null) {
            throw new GecersizKargoException("İade durumu geri yüklenemedi.");
        }
        durum = Durum.IADE_EDILDI;
    }

    /** Alıcının adını döndürür. */
    public String getAlici() { return alici; }

    /** Kayda bağlı hesap adını döndürür. */
    public String getAliciHesabi() { return aliciHesabi; }

    /** Kargo firmasının adını döndürür. */
    public String getFirma() { return firma; }

    /** Seçilen boyutu döndürür. */
    public Boyut getBoyut() { return boyut; }

    /** Alt sınıfın gönderi türünü döndürür. */
    public abstract GonderiTuru getTur();

    /** Doğal sıralamada takip numarasını kullanır. */
    @Override
    public final int compareTo(Gonderi diger) {
        return takipNo.compareTo(diger.takipNo);
    }

    /** Takip numarası eşleşen kayıtları aynı gönderi sayar. */
    @Override
    public final boolean equals(Object nesne) {
        return nesne instanceof Gonderi diger && takipNo.equals(diger.takipNo);
    }

    /** Takip numarasından sabit bir karma değeri üretir. */
    @Override
    public final int hashCode() {
        return takipNo.hashCode();
    }

    /** Gönderinin sorgu ekranında gösterilen alanlarını birleştirir. */
    @Override
    public String toString() {
        String bilgi = String.join(" | ", takipNo, alici, aliciHesabi, firma,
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
        return bilgi;
    }
}