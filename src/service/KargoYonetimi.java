package service;

import exception.GecersizKargoException;
import exception.DolapDoluException;
import java.io.IOException;
import java.time.LocalDateTime;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Set;
import java.util.Map;
import java.util.Locale;
import model.Boyut;
import model.Dolap;
import model.Durum;
import model.TeslimatKaydi;
import model.TeslimatNoktasi;
import model.Gonderi;
import model.GonderiTuru;
import util.DosyaIslemleri;

/** Gönderi kaydı, sorgulama, nokta seçimi ve dolap atamasını yürütür. */
public final class KargoYonetimi {
    private static final int TAKIP_UZUNLUGU = 10;
    private static final String HARFLER = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
    private static final String RAKAMLAR = "0123456789";
    private static final String KARAKTERLER = HARFLER + RAKAMLAR;
    private final SecureRandom rastgele = new SecureRandom();

    /** Uygulama açılırken kalıcı kayıtların okunabildiğini doğrular. */
    public int kayitlariYukle() throws IOException {
        Map<String, Gonderi> kayitlar = DosyaIslemleri.teslimKodlariniTamamla();
        dolaplariYukle(kayitlar);
        return kayitlar.size();
    }

    /** Doğrulanan gönderiyi benzersiz bir takip numarasıyla dosyaya kaydeder. */
    public Gonderi kaydet(GonderiTuru tur, String alici, String aliciHesabi, String firma, Boyut boyut)
            throws IOException {
        if (tur == null) {
            throw new GecersizKargoException("Gönderi türü seçilmelidir.");
        }
        return DosyaIslemleri.kaydet(kayitlar -> tur.olustur(yeniTakipNo(kayitlar.keySet()),
                alici, aliciHesabi, firma, boyut));
    }

    /** Takip numarasıyla dosyadaki güncel gönderiyi bulur. */
    public Gonderi sorgula(String takipNo) throws IOException {
        return gonderiBul(DosyaIslemleri.yukle(), takipNo);
    }

    /** Kayıtlı gönderiye mevcut teslimat noktalarından birini seçer. */
    public Gonderi noktaSec(String takipNo, String noktaNo)
            throws IOException, DolapDoluException {
        String nokta = noktaDogrula(noktaNo);
        return DosyaIslemleri.guncelle(kayitlar -> {
            Gonderi gonderi = gonderiBul(kayitlar, takipNo);
            gonderi.noktaSec(nokta);
            return gonderi;
        });
    }

    /** Alıcı hesabının kayıtlı gönderilerde bulunmasını denetler. */
    public String aliciGirisi(String hesap) throws IOException {
        String kullanici = Gonderi.aliciHesabiDogrula(hesap);
        if (aliciGonderileri(kullanici).isEmpty()) {
            throw new GecersizKargoException("Bu alıcı hesabına ait gönderi bulunamadı.");
        }
        return kullanici;
    }

    /** Yalnızca hesabı tam eşleşen gönderileri listeler. */
    public List<Gonderi> aliciGonderileri(String hesap) throws IOException {
        String kullanici = Gonderi.aliciHesabiDogrula(hesap);
        List<Gonderi> sonuc = new ArrayList<>();
        for (Gonderi gonderi : DosyaIslemleri.yukle().values()) {
            if (kullanici.equals(gonderi.getAliciHesabi())) {
                sonuc.add(gonderi);
            }
        }
        return List.copyOf(sonuc);
    }

    /** Alıcı, sadece kendi kayıtlı gönderisine nokta seçebilir. */
    public Gonderi aliciNoktaSec(String hesap, String takipNo, String noktaNo)
            throws IOException, DolapDoluException {
        String kullanici = Gonderi.aliciHesabiDogrula(hesap);
        String nokta = noktaDogrula(noktaNo);
        return DosyaIslemleri.guncelle(kayitlar -> {
            Gonderi gonderi = alicininGonderisi(kayitlar, kullanici, takipNo);
            gonderi.noktaSec(nokta);
            return gonderi;
        });
    }

    /** Sahiplik kontrolünü değişiklikle aynı dosya işlemi içinde yapar. */
    private Gonderi alicininGonderisi(Map<String, Gonderi> kayitlar,
                                    String hesap, String takipNo) {
        Gonderi gonderi = gonderiBul(kayitlar, takipNo);
        if (!hesap.equals(gonderi.getAliciHesabi())) {
            throw new GecersizKargoException("Bu gönderi alıcı hesabınıza ait değil.");
        }
        return gonderi;
    }

    /** Yalnızca gönderinin sahibine etkin teslim bilgisini döndürür. */
    public Gonderi aliciTeslimBilgisi(String hesap, String takipNo) throws IOException {
        String kullanici = Gonderi.aliciHesabiDogrula(hesap);
        Gonderi gonderi = alicininGonderisi(DosyaIslemleri.teslimKodlariniTamamla(), kullanici, takipNo);
        if (gonderi.getDurum() != Durum.YERLESTIRILDI) {
            throw new GecersizKargoException("Gönderinin etkin teslim kodu yok.");
        }
        return gonderi;
    }

    /** Sahiplik ve teslim kontrollerini kilitli TSV işlemi içinde yapar. */
    public Gonderi aliciTeslimAl(String hesap, String takipNo, String noktaNo, String kod)
            throws IOException, DolapDoluException {
        String kullanici = Gonderi.aliciHesabiDogrula(hesap);
        String nokta = noktaDogrula(noktaNo);
        return DosyaIslemleri.guncelle(kayitlar -> {
            Gonderi gonderi = alicininGonderisi(kayitlar, kullanici, takipNo);
            gonderi.teslimEt(nokta, kod == null ? "" : kod.strip(), LocalDateTime.now());
            // Dolaplar yalnızca YERLESTIRILDI kayıtlarından kurulur;
            // kalıcı durum değişince bölme sonraki okumada boş görünür.
            return gonderi;
        });
    }

    /** Yaklaşan ve dolan süreleri, tek bir güncel veri görüntüsünden listeler. */
    public void sureleriYazdir() throws IOException {
        LocalDateTime simdi = LocalDateTime.now();
        var bicim = java.time.format.DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss");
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
                    + kayit.getSonTeslimZamani().format(bicim));
        }
        System.out.println("Yaklaşan: " + yaklasan + " | Dolan: " + dolan);
    }

    /** İade denetimi ve kalıcı durum değişikliği aynı kilit altında yapılır. */
    public Gonderi iadeEt(String takipNo, String noktaNo)
            throws IOException, DolapDoluException {
        String nokta = noktaDogrula(noktaNo);
        return DosyaIslemleri.guncelle(kayitlar -> {
            Gonderi gonderi = gonderiBul(kayitlar, takipNo);
            gonderi.iadeEt(nokta, LocalDateTime.now());
            return gonderi;
        });
    }

    /** Tüm durumları ve doluluğu aynı kayıt görüntüsünden hesaplar. */
    public void durumOzetiYazdir() throws IOException {
        Map<String, Gonderi> kayitlar = DosyaIslemleri.yukle();
        var sayilar = new java.util.EnumMap<Durum, Integer>(Durum.class);
        for (Durum durum : Durum.values()) sayilar.put(durum, 0);
        for (Gonderi gonderi : kayitlar.values()) {
            sayilar.merge(gonderi.getDurum(), 1, Integer::sum);
        }
        System.out.println("\nGönderi durum özeti | Toplam: " + kayitlar.size());
        for (Durum durum : Durum.values()) {
            System.out.println(durum + ": " + sayilar.get(durum));
        }
        dolaplariYukle(kayitlar).panelleriYazdir();
    }

    /** Seçilmiş noktada en küçük uygun boş bölmeyi ayırır ve kaydı günceller. */
    public Gonderi dolabaYerlestir(String takipNo)
            throws IOException, DolapDoluException {
        return DosyaIslemleri.guncelle(kayitlar -> {
            Gonderi gonderi = gonderiBul(kayitlar, takipNo);
            if (gonderi.getDurum() != Durum.NOKTA_SECILDI) {
                throw new GecersizKargoException("Gönderi NOKTA_SECILDI durumunda olmalıdır.");
            }
            if (gonderi.getKuryeKodu() != null) {
                throw new GecersizKargoException("Gruplu gönderiyi kargomat menüsünden yerleştirin.");
            }
            DolapYonetimi dolapYonetimi = dolaplariYukle(kayitlar);
            TeslimatKaydi kayit = dolapYonetimi.yerlestir(gonderi.getTakipNo(),
                    gonderi.getNoktaNo(), gonderi.getBoyut());
            gonderi.dolabaYerlestir(kayit);
            return gonderi;
        });
    }

    /** Doğrulanan alanları, mevcut takip numarasıyla yeni bir kayıt nesnesine taşır. */
    public Gonderi duzelt(String takipNo, GonderiTuru tur, String alici, String hesap,
                         String firma, Boyut boyut) throws IOException {
        return DosyaIslemleri.degistir(kayitlar -> {
            Gonderi onceki = kayitliGonderi(kayitlar, takipNo);
            Gonderi yeni = tur.olustur(onceki.getTakipNo(), alici, hesap, firma, boyut);
            kayitlar.replace(yeni.getTakipNo(), yeni);
            return yeni;
        });
    }

    /** Henüz nokta seçilmemiş gönderiyi kalıcı kayıtlardan siler. */
    public Gonderi sil(String takipNo) throws IOException {
        return DosyaIslemleri.degistir(kayitlar -> {
            Gonderi gonderi = kayitliGonderi(kayitlar, takipNo);
            return kayitlar.remove(gonderi.getTakipNo());
        });
    }

    /** Silme ve düzeltmeye açık tek durumu denetler. */
    private Gonderi kayitliGonderi(Map<String, Gonderi> kayitlar, String takipNo) {
        Gonderi gonderi = gonderiBul(kayitlar, takipNo);
        if (gonderi.getDurum() != Durum.KAYITLI) {
            throw new GecersizKargoException("Yalnızca KAYITLI gönderiler düzeltilebilir veya silinebilir.");
        }
        return gonderi;
    }

    /** İsteğe bağlı metin ve alan filtrelerini uygulayıp seçilen ölçütle sıralar. */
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
            case ALICI -> sonuc.sort(Comparator.comparing(Gonderi::getAlici, String.CASE_INSENSITIVE_ORDER)
                    .thenComparing(Comparator.naturalOrder()));
            case BOYUT -> sonuc.sort(Comparator.comparing(Gonderi::getBoyut)
                    .thenComparing(Comparator.naturalOrder()));
        }
        return sonuc;
    }

    /** Kullanıcının seçebileceği liste sıralamaları. */
    public enum Siralama { TAKIP_NO, ALICI, BOYUT }

    /** Takip numarası, alıcı, hesap veya firmada serbest metin arar. */
    private boolean metinEslesir(Gonderi gonderi, String aranan) {
        return gonderi.getTakipNo().toLowerCase(Locale.ROOT).contains(aranan)
                || gonderi.getAlici().toLowerCase(Locale.ROOT).contains(aranan)
                || gonderi.getAliciHesabi().contains(aranan)
                || gonderi.getFirma().toLowerCase(Locale.ROOT).contains(aranan);
    }

    /** Bir veya daha fazla noktası seçilmiş gönderiden yeni grup oluşturur. */
    public String grupOlustur(List<String> takipNumaralari) throws IOException {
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

    /** Grubun ilk başarılı yerleştirmesinden önce gönderi ekler. */
    public void grubaEkle(String kuryeKodu, List<String> takipNumaralari) throws IOException {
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

    /** Listedeki her gönderiyi grubun koduna bağlar. */
    private void grubaBagla(Map<String, Gonderi> kayitlar, List<String> takipNumaralari, String kod) {
        if (takipNumaralari.isEmpty()) {
            throw new GecersizKargoException("En az bir takip numarası girin.");
        }
        for (String takipNo : takipNumaralari) {
            gonderiBul(kayitlar, takipNo).kuryeGrubunaEkle(kod);
        }
    }

    /** Kurye kodunun kapsadığı gönderileri güncel veriden listeler. */
    public List<Gonderi> grupListele(String kuryeKodu) throws IOException {
        return grupBul(DosyaIslemleri.yukle(), Gonderi.kuryeKoduDogrula(kuryeKodu));
    }

    /** Takip numarasını yalnızca ilgili kurye grubunda arar. */
    public Gonderi gruptaSorgula(String kuryeKodu, String takipNo) throws IOException {
        String numara = Gonderi.takipNoDogrula(takipNo);
        for (Gonderi gonderi : grupListele(kuryeKodu)) {
            if (gonderi.getTakipNo().equals(numara)) {
                return gonderi;
            }
        }
        throw new GecersizKargoException("Bu takip numarası grupta bulunamadı.");
    }

    /** Kargomattaki bütün uygun atamaları hesaplayıp birlikte kaydeder. */
    public List<Gonderi> grubuYerlestir(String kuryeKodu, String noktaNo)
            throws IOException, DolapDoluException {
        String kod = Gonderi.kuryeKoduDogrula(kuryeKodu);
        String nokta = noktaDogrula(noktaNo);
        return DosyaIslemleri.degistir(kayitlar -> {
            List<Gonderi> bekleyenler = new ArrayList<>();
            for (Gonderi gonderi : grupBul(kayitlar, kod)) {
                if (gonderi.getDurum() == Durum.NOKTA_SECILDI && nokta.equals(gonderi.getNoktaNo())) {
                    bekleyenler.add(gonderi);
                }
            }
            if (bekleyenler.isEmpty()) {
                throw new GecersizKargoException("Bu noktada gruba ait bekleyen gönderi yok.");
            }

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
    }

    /** Kurye kodlarına karşılık gelen gönderileri dosya sırasıyla toplar. */
    private Map<String, List<Gonderi>> grupla(Map<String, Gonderi> kayitlar) {
        Map<String, List<Gonderi>> gruplar = new LinkedHashMap<>();
        for (Gonderi gonderi : kayitlar.values()) {
            if (gonderi.getKuryeKodu() != null) {
                gruplar.computeIfAbsent(gonderi.getKuryeKodu(), kod -> new ArrayList<>()).add(gonderi);
            }
        }
        return gruplar;
    }

    /** Kod bilinmiyorsa boş grup yerine açıklayıcı hata döndürür. */
    private List<Gonderi> grupBul(Map<String, Gonderi> kayitlar, String kod) {
        List<Gonderi> grup = grupla(kayitlar).get(kod);
        if (grup == null) {
            throw new GecersizKargoException("Bu kurye koduyla grup bulunamadı.");
        }
        return grup;
    }

    /** Konsol ve hizmet işlemlerinde kullanılan teslimat noktası doğrulaması. */
    private String noktaDogrula(String noktaNo) {
        String nokta = noktaNo == null ? "" : noktaNo.strip().toUpperCase(Locale.ROOT);
        if (!"N1".equals(nokta) && !"N2".equals(nokta)) {
            throw new GecersizKargoException("Teslimat noktası N1 veya N2 olmalıdır.");
        }
        return nokta;
    }

    /** Kalıcı kayıtlardan güncel dolap panellerini oluşturur. */
    public void panelleriYazdir() throws IOException {
        dolaplariYukle(DosyaIslemleri.yukle()).panelleriYazdir();
    }

    /** Kayıtları tek bir ortak doğrulama üzerinden sorgular. */
    private Gonderi gonderiBul(Map<String, Gonderi> kayitlar, String takipNo) {
        String numara = Gonderi.takipNoDogrula(takipNo);
        Gonderi gonderi = kayitlar.get(numara);
        if (gonderi == null) {
            throw new GecersizKargoException("Bu takip numarasıyla kayıt bulunamadı.");
        }
        return gonderi;
    }

    /** Yerleştirme kayıtlarından tam olarak önceki dolapları geri yükler. */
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

    /** Geri yüklemede dolap kapasitesini doğrular. */
    private int boyutDegeri(Boyut boyut) {
        return switch (boyut) {
            case KUCUK -> 1;
            case ORTA -> 2;
            case BUYUK -> 3;
        };
    }

    /** Harf ve rakamı garanti eder, aynı numara varsa yeniden üretir. */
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