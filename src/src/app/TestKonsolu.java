package app;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * Eğitim amaçlı doğrulama ve eş zamanlılık testlerini gerçek gönderilerden ayırır.
 */
final class TestKonsolu {
    private final KonsolGirdisi girdi;

    /**
     * Ana konsolun ortak menü girişlerini kullanır.
     */
    TestKonsolu(KonsolGirdisi girdi) {
        this.girdi = girdi;
    }

    /**
     * Testleri çalıştırır; hiçbir seçenek gerçek gönderi dosyasını değiştirmez.
     */
    void calistir() {
        girdi.menu("Test ve simülasyon merkezi", "Ana konsola dön", new String[]{
                "Model, doğrulama ve istasyon testleri",
                "İki kuryenin aynı dolap için yarışması (Thread ve Runnable)"
        }, secim -> {
            switch (secim) {
                case 1 -> ModelDogrulamaTesti.calistir();
                case 2 -> yarisTestiCalistir();
                default -> throw new IllegalStateException("Beklenmeyen test seçimi.");
            }
        });
    }

    /**
     * Test JVM'sinin sınıf yolunu geçici çalışma dizininden bağımsız hale getirir.
     */
    private String mutlakSinifYolu() {
        return Arrays.stream(System.getProperty("java.class.path").split(Pattern.quote(File.pathSeparator), -1))
                .map(girdi -> Path.of(girdi.isEmpty() ? "." : girdi).toAbsolutePath().normalize().toString())
                .collect(Collectors.joining(File.pathSeparator));
    }

    /**
     * İkinci JVM'yi benzersiz boş dizinde başlatır; normal uygulamanın data klasörü kullanılmaz.
     */
    private void yarisTestiCalistir() throws IOException {
        Path gecici = Files.createTempDirectory("smartbox-yaris-");
        Process surec = null;
        try {
            Path java = Path.of(System.getProperty("java.home"), "bin", "java.exe");
            if (Files.notExists(java)) java = Path.of(System.getProperty("java.home"), "bin", "java");
            System.out.println("Yarış simülasyonu ayrı bir geçici veri dizininde başlatılıyor.");
            surec = new ProcessBuilder(java.toString(), "-Dfile.encoding=UTF-8", "-Dstdout.encoding=UTF-8",
                    "-Dstderr.encoding=UTF-8", "-cp", mutlakSinifYolu(), KuryeYarisTesti.class.getName())
                    .directory(gecici.toFile()).redirectErrorStream(true).start();
            try (BufferedReader okuyucu = new BufferedReader(
                    new InputStreamReader(surec.getInputStream(), StandardCharsets.UTF_8))) {
                String satir;
                while ((satir = okuyucu.readLine()) != null) System.out.println(satir);
            }
            if (surec.waitFor() != 0) throw new IOException("Yarış simülasyonu başarısız oldu.");
            System.out.println("Gerçek gönderi verileri değiştirilmedi.");
        } catch (InterruptedException hata) {
            Thread.currentThread().interrupt();
            throw new IOException("Yarış simülasyonu kesildi.", hata);
        } finally {
            if (surec != null && surec.isAlive()) surec.destroyForcibly();
            try {
                geciciDosyalariSil(gecici);
            } catch (IOException hata) {
                System.err.println("Geçici test dizini temizlenemedi: " + hata.getMessage());
            }
        }
    }

    /**
     * Yalnızca bu simülasyon için oluşturulmuş dizinin içeriklerini, sonra dizinin kendisini
     * kaldırır.
     */
    private void geciciDosyalariSil(Path gecici) throws IOException {
        List<Path> yollar;
        try (var agac = Files.walk(gecici)) {
            yollar = agac.sorted(Comparator.reverseOrder()).toList();
        }
        for (Path yol : yollar) Files.deleteIfExists(yol);
    }
}
