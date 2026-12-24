package service;

import exception.GecersizKargoException;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.channels.FileChannel;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.HexFormat;
import java.util.Locale;
import java.util.Properties;
import java.util.UUID;
import util.Telefon;

/**
 * Süreli, tek kullanımlık ve kapsam/telefon/oturuma bağlı SMS doğrulaması.
 */
public final class DogrulamaServisi {
    private static final Path DOSYA = Path.of("data", "dogrulamalar.properties");
    private static final long KOD_SURESI = 180;
    private static final long YENIDEN_GONDERME = 60;
    private static final long KILIT_SURESI = 300;
    private static final int SMS_DENEME_SINIRI = 3;
    private static final int ILK_DENEME_SINIRI = 5;
    private static final DogrulamaServisi INSTANCE = new DogrulamaServisi(new DemoSmsServisi());
    private final SmsServisi sms;
    private final SecureRandom rastgele = new SecureRandom();

    /**
     * Sağlayıcı değiştirilebilir; doğrulama mantığı aynı kalır.
     */
    private DogrulamaServisi(SmsServisi sms) { this.sms = sms; }

    /**
     * Uygulamanın tek DogrulamaServisi örneğini döndürür.
     */
    public static DogrulamaServisi getInstance() { return INSTANCE; }

    /**
     * Bildirimler ve doğrulama aynı SMS sağlayıcısını kullanır.
     */
    public SmsServisi getSmsServisi() { return sms; }

    /**
     * SMS kodu üretir, yalnız karmasını ve sınırları kalıcı olarak tutar.
     */
    public String baslat(String kapsam, String telefon, String amac) throws IOException {
        return baslat(kapsam, telefon, amac, null);
    }

    /**
     * İkinci teslim kodunun ilk kodla tesadüfen aynı olmasını da engeller.
     */
    public String baslat(String kapsam, String telefon, String amac, String haricKod) throws IOException {
        String n = Telefon.dogrula(telefon);
        String anahtar = "otp." + karma(kapsam + "|" + n) + ".";
        String id = UUID.randomUUID().toString();
        String aday;
        do {
            aday = String.format(Locale.ROOT, "%06d", rastgele.nextInt(1_000_000));
        } while (aday.equals(haricKod));
        final String kod = aday;
        long simdi = Instant.now().getEpochSecond();
        String hata = degistir(p -> {
            if (say(p, anahtar + "kilit") > simdi) return "Çok fazla yanlış deneme. Beş dakika sonra tekrar deneyin.";
            if (say(p, anahtar + "son") + YENIDEN_GONDERME > simdi) return "Yeni SMS için 60 saniyelik bekleme süresini tamamlayın.";
            p.setProperty(anahtar + "id", id);
            p.setProperty(anahtar + "hash", karma(id + "|" + kapsam + "|" + n + "|" + kod));
            p.setProperty(anahtar + "bitis", Long.toString(simdi + KOD_SURESI));
            p.setProperty(anahtar + "son", Long.toString(simdi));
            p.setProperty(anahtar + "deneme", "0");
            return null;
        });
        if (hata != null) throw new GecersizKargoException(hata);
        sms.gonder(n, "SmartBox " + amac + " doğrulama kodu: " + kod + " (3 dakika geçerli)");
        return id;
    }

    /**
     * Kodun kapsam, telefon ve challenge kimliğini doğrular; doğru kodu tüketir.
     */
    public void dogrula(String kapsam, String telefon, String id, String kod) throws IOException {
        String n = Telefon.dogrula(telefon), anahtar = "otp." + karma(kapsam + "|" + n) + ".";
        long simdi = Instant.now().getEpochSecond();
        String hata = degistir(p -> {
            if (say(p, anahtar + "kilit") > simdi) return "SMS doğrulaması geçici olarak kilitli.";
            if (!id.equals(p.getProperty(anahtar + "id")) || say(p, anahtar + "bitis") <= simdi)
                return "SMS oturumu geçersiz veya süresi dolmuş.";
            String verilen = karma(id + "|" + kapsam + "|" + n + "|" + (kod == null ? "" : kod.strip()));
            if (!esit(verilen, p.getProperty(anahtar + "hash", ""))) {
                long deneme = say(p, anahtar + "deneme") + 1;
                p.setProperty(anahtar + "deneme", Long.toString(deneme));
                if (deneme >= SMS_DENEME_SINIRI) {
                    p.setProperty(anahtar + "kilit", Long.toString(simdi + KILIT_SURESI));
                    p.remove(anahtar + "id");
                    p.remove(anahtar + "hash");
                    return "Üç hatalı SMS kodu. İşlem beş dakika kilitlendi.";
                }
                return "Yanlış SMS kodu. Kalan deneme: " + (SMS_DENEME_SINIRI-deneme);
            }
            p.remove(anahtar + "id");
            p.remove(anahtar + "hash");
            p.remove(anahtar + "bitis");
            p.remove(anahtar + "deneme");
            return null;
        });
        if (hata != null) throw new GecersizKargoException(hata);
    }

    /**
     * İlk teslim kodu ve görevli PIN'i için süreçler arası deneme sınırı uygular.
     */
    public void ilkKoduDenetle(String kapsam, boolean dogru) throws IOException {
        String a = "ilk." + karma(kapsam) + ".";
        long simdi = Instant.now().getEpochSecond();
        String hata = degistir(p -> {
            if (say(p, a + "kilit") > simdi) return "İşlem geçici olarak kilitli. Beş dakika sonra tekrar deneyin.";
            if (say(p, a + "kilit") != 0) {
                p.remove(a + "kilit");
                p.remove(a + "deneme");
            }
            if (dogru) { p.remove(a + "deneme"); return null; }
            long deneme = say(p, a + "deneme") + 1;
            p.setProperty(a + "deneme", Long.toString(deneme));
            if (deneme >= ILK_DENEME_SINIRI) {
                p.setProperty(a + "kilit", Long.toString(simdi + KILIT_SURESI));
                return "Beş hatalı kod. İşlem beş dakika kilitlendi.";
            }
            return "Yanlış kod. Kalan deneme: " + (ILK_DENEME_SINIRI - deneme);
        });
        if (hata != null) throw new GecersizKargoException(hata);
    }

    /**
     * İçerikleri sabit uzunlukta bir karma ile karşılaştırır.
     */
    private static String karma(String deger) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(deger.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException hata) {
            throw new IllegalStateException(hata);
        }
    }

    /**
     * Dize karşılaştırmasında MessageDigest'in güvenli karşılaştırmasını kullanır.
     */
    public static boolean esit(String bir, String iki) {
        if (bir == null || iki == null) return false;
        return MessageDigest.isEqual(bir.getBytes(StandardCharsets.UTF_8), iki.getBytes(StandardCharsets.UTF_8));
    }

    /**
     * Properties içinde verilen anahtarın long değerini okur; anahtar yoksa sıfır döndürür.
     */
    private static long say(Properties p, String alan) { return Long.parseLong(p.getProperty(alan, "0")); }

    /**
     * Kalıcı denemeleri ve challenge durumunu eş zamanlı işlemlerde korur.
     */
    private synchronized <T> T degistir(java.util.function.Function<Properties, T> islem) throws IOException {
        Files.createDirectories(DOSYA.getParent());
        try (FileChannel kanal = FileChannel.open(DOSYA.resolveSibling("dogrulamalar.lock"),
                StandardOpenOption.CREATE, StandardOpenOption.WRITE);
             var kilit = kanal.lock()) {
            if (!kilit.isValid()) throw new IOException("Doğrulama deposu kilitlenemedi.");
            Properties p = new Properties();
            if (Files.exists(DOSYA)) try (InputStream in = Files.newInputStream(DOSYA)) { p.load(in); }
            T sonuc = islem.apply(p);
            Path gecici = Files.createTempFile(DOSYA.getParent(), "dogrulamalar-", ".tmp");
            try {
                try (OutputStream out = Files.newOutputStream(gecici)) { p.store(out, "SmartBox demo doğrulama durumu"); }
                try { Files.move(gecici, DOSYA, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING); }
                catch (AtomicMoveNotSupportedException hata) { Files.move(gecici, DOSYA, StandardCopyOption.REPLACE_EXISTING); }
            } finally { Files.deleteIfExists(gecici); }
            return sonuc;
        }
    }
}
