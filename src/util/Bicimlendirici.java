package util;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Konsol ekranları arasında ortak tarih gösterim biçimini sağlar.
 */
public final class Bicimlendirici {
    private static final DateTimeFormatter TARIH_SAAT = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss");

    /**
     * Yardımcı sınıftan nesne üretilmez.
     */
    private Bicimlendirici() { }

    /**
     * Bir tarih ve saati kullanıcı arayüzünde tutarlı bir biçimde gösterir.
     */
    public static String tarihSaat(LocalDateTime zaman) {
        return zaman.format(TARIH_SAAT);
    }
}
