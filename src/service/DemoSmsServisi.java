package service;

import java.io.IOException;
import java.nio.channels.FileChannel;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.LocalDateTime;
import util.Telefon;

/**
 * SmsServisi arayüzünün yerel eğitim uygulamasıdır; gerçek SMS yerine maskeli alıcı ve mesajı
 * demo_sms.txt dosyasına yazar.
 */
public final class DemoSmsServisi implements SmsServisi {
    private static final Path KUTU = Path.of("data", "demo_sms.txt");

    /**
     * Mesajı maskelenmiş telefonla, dosya kilidi altında demo kutusuna ekler.
     */
    @Override
    public synchronized void gonder(String telefon, String mesaj) throws IOException {
        Files.createDirectories(KUTU.getParent());
        String satir = LocalDateTime.now() + " | " + Telefon.maskele(telefon)
                + " | " + mesaj.replace('\r', ' ').replace('\n', ' ') + System.lineSeparator();
        try (FileChannel kanal = FileChannel.open(KUTU.resolveSibling("demo_sms.lock"),
                StandardOpenOption.CREATE, StandardOpenOption.WRITE); var kilit = kanal.lock()) {
            if (!kilit.isValid()) throw new IOException("Demo SMS kutusu kilitlenemedi.");
            Files.writeString(KUTU, satir, StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        }
    }

    /**
     * Önceki sürümlerde demo kutusuna yazılmış tam numaraları maskeler; mesaj ve kodları korur.
     */
    @Override
    public synchronized void telefonBilgisiniSil(String telefon) throws IOException {
        String numara = Telefon.dogrula(telefon);
        Files.createDirectories(KUTU.getParent());
        try (FileChannel kanal = FileChannel.open(KUTU.resolveSibling("demo_sms.lock"),
                StandardOpenOption.CREATE, StandardOpenOption.WRITE); var kilit = kanal.lock()) {
            if (!kilit.isValid()) throw new IOException("Demo SMS kutusu kilitlenemedi.");
            if (Files.notExists(KUTU)) return;
            String metin = Files.readString(KUTU, StandardCharsets.UTF_8);
            String yeni = metin.replace(" | " + numara + " | ", " | Misafir (numara kaldırıldı) | ");
            if (metin.equals(yeni)) return;
            Path gecici = Files.createTempFile(KUTU.getParent(), "demo_sms-", ".tmp");
            try {
                Files.writeString(gecici, yeni, StandardCharsets.UTF_8);
                try { Files.move(gecici, KUTU, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING); }
                catch (AtomicMoveNotSupportedException hata) { Files.move(gecici, KUTU, StandardCopyOption.REPLACE_EXISTING); }
            } finally { Files.deleteIfExists(gecici); }
        }
    }

    /**
     * Sağlayıcının kullanıcıya görünen adını döndürür.
     */
    @Override public String getSaglayiciAdi() { return "Yerel demo SMS kutusu"; }
    /**
     * Gerçek telefon ağına mesaj gönderilmediğini bildirir.
     */
    @Override public boolean demoMu() { return true; }
}
