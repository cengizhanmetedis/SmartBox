package service;

import exception.GecersizKargoException;
import exception.DolapDoluException;
import java.io.IOException;
import java.security.SecureRandom;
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
        Map<String, Gonderi> kayitlar = DosyaIslemleri.yukle();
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
    } /** Kayıtlı gönderiye mevcut teslimat noktalarından birini seçer. */
    public Gonderi noktaSec(String takipNo, String noktaNo)
            throws IOException, DolapDoluException {
        String nokta = noktaNo == null ? "" : noktaNo.strip().toUpperCase(Locale.ROOT);
        if (!"N1".equals(nokta) && !"N2".equals(nokta)) {
            throw new GecersizKargoException("Teslimat noktası N1 veya N2 olmalıdır.");
        }
        return DosyaIslemleri.guncelle(kayitlar -> {
            Gonderi gonderi = gonderiBul(kayitlar, takipNo);
            gonderi.noktaSec(nokta);
            return gonderi;
        });
    }

    /** Seçilmiş noktada en küçük uygun boş bölmeyi ayırır ve kaydı günceller. */
    public Gonderi dolabaYerlestir(String takipNo)
            throws IOException, DolapDoluException {
        return DosyaIslemleri.guncelle(kayitlar -> {
            Gonderi gonderi = gonderiBul(kayitlar, takipNo);
            if (gonderi.getDurum() != Durum.NOKTA_SECILDI) {
                throw new GecersizKargoException("Gönderi NOKTA_SECILDI durumunda olmalıdır.");
            }
            DolapYonetimi dolapYonetimi = dolaplariYukle(kayitlar);
            TeslimatKaydi kayit = dolapYonetimi.yerlestir(gonderi.getTakipNo(),
                    gonderi.getNoktaNo(), gonderi.getBoyut());
            gonderi.dolabaYerlestir(kayit);
            return gonderi;
        });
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
            }TeslimatKaydi kayit = gonderi.getTeslimatKaydi();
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