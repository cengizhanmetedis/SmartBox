package service;

import exception.GecersizKargoException;
import java.io.IOException;
import java.security.SecureRandom;
import java.util.Set;
import model.Boyut;
import model.Gonderi;
import model.GonderiTuru;
import util.DosyaIslemleri;

/** Gönderi kaydını ve takip numarasıyla sorgulamayı yürütür. */
public final class KargoYonetimi {
    private static final int TAKIP_UZUNLUGU = 10;
    private static final String HARFLER = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
    private static final String RAKAMLAR = "0123456789";
    private static final String KARAKTERLER = HARFLER + RAKAMLAR;
    private final SecureRandom rastgele = new SecureRandom();

    /** Uygulama açılırken kalıcı kayıtların okunabildiğini doğrular. */
    public int kayitlariYukle() throws IOException {
        return DosyaIslemleri.yukle().size();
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
        String numara = Gonderi.takipNoDogrula(takipNo);
        Gonderi gonderi = DosyaIslemleri.yukle().get(numara);
        if (gonderi == null) {
            throw new GecersizKargoException("Bu takip numarasıyla kayıt bulunamadı.");
        }
        return gonderi;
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
