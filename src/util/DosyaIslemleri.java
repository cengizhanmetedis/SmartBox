package util;

import exception.GecersizKargoException;
import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.channels.FileChannel;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Scanner;
import java.util.function.Function;
import model.Boyut;
import model.Durum;
import model.Gonderi;
import model.GonderiTuru;

/** Gönderi kayıtlarını UTF-8 TSV dosyasına okur ve yazar. */
public final class DosyaIslemleri {
    private static final Path DOSYA = Path.of("data", "gonderiler.tsv");
    private static final String BASLIK = "takipNo\talici\taliciHesabi\tfirma\ttur\tboyut\tdurum";
    private static final int ALAN_SAYISI = 7;

    /** Dosya işlemleri için nesne oluşturulmaz. */
    private DosyaIslemleri() { }

    /** Veri dosyası henüz oluşmadıysa boş bir kayıt listesi döndürür. */
    public static Map<String, Gonderi> yukle() throws IOException {
        return kilitli(DosyaIslemleri::oku);
    }

    /** Açık dosya tanıtıcısının TSV değiştirilirken kalmaması için kilit altında okur. */
    private static Map<String, Gonderi> oku() throws IOException {
        Map<String, Gonderi> kayitlar = new LinkedHashMap<>();
        if (Files.notExists(DOSYA)) {
            return kayitlar;
        }

        try (Scanner okuyucu = new Scanner(DOSYA, StandardCharsets.UTF_8)) {
            if (!okuyucu.hasNextLine() || !BASLIK.equals(okuyucu.nextLine())) {
                throw new IOException("Gönderi dosyasının başlığı geçersiz.");
            }
            int satirNo = 1;
            while (okuyucu.hasNextLine()) {
                satirNo++;
                Gonderi gonderi = satirOku(okuyucu.nextLine(), satirNo);
                if (kayitlar.putIfAbsent(gonderi.getTakipNo(), gonderi) != null) {
                    throw new IOException(satirNo + ". satırda tekrarlanan takip numarası var.");
                }
            }
            if (okuyucu.ioException() != null) {
                throw okuyucu.ioException();
            }
        }
        return kayitlar;
    }

    /** Bir TSV satırını modele çevirir ve hatada satır numarasını bildirir. */
    private static Gonderi satirOku(String satir, int satirNo) throws IOException {
        String[] alan = satir.split("\t", -1);
        if (alan.length != ALAN_SAYISI || !Durum.KAYITLI.name().equals(alan[6])) {
            throw new IOException(satirNo + ". satırın alanları veya durumu geçersiz.");
        }

        try {
            return GonderiTuru.valueOf(alan[4]).olustur(alan[0], alan[1], alan[2], alan[3],
                    Boyut.valueOf(alan[5]));
        } catch (GecersizKargoException | IllegalArgumentException hata) {
            throw new IOException(satirNo + ". satırdaki gönderi geçersiz.", hata);
        }
    }

    /** Takip numarası ayrılana ve yeni satır yazılana kadar kayıtları kilitli tutar. */
    public static Gonderi kaydet(Function<Map<String, Gonderi>, Gonderi> olustur)
            throws IOException {
        return kilitli(() -> {
            Map<String, Gonderi> kayitlar = oku();
            Gonderi yeni = olustur.apply(kayitlar);
            if (kayitlar.putIfAbsent(yeni.getTakipNo(), yeni) != null) {
                throw new IOException("Takip numarası daha önce kullanılmış.");
            }
            yaz(kayitlar);
            return yeni;
        });
    }

    /** Okuma ve dosya değiştirme işlemlerini süreçler arasında sıraya alır. */
    private static synchronized <T> T kilitli(DosyaIslemi<T> islem) throws IOException {
        Files.createDirectories(DOSYA.getParent());
        Path kilitYolu = DOSYA.resolveSibling("gonderiler.lock");
        try (FileChannel kanal = FileChannel.open(kilitYolu, StandardOpenOption.CREATE,
                     StandardOpenOption.WRITE);
             var kilit = kanal.lock()) {
            if (!kilit.isValid()) {
                throw new IOException("Gönderi dosyası kilitlenemedi.");
            }
            return islem.calistir();
        }
    }

    /** Kilit altında çalışan dosya işleminin ortak imzası. */
    @FunctionalInterface
    private interface DosyaIslemi<T> {
        /** İşlemi çalıştırır ve sonucunu döndürür. */
        T calistir() throws IOException;
    }

    /** Tüm satırlar yazılana kadar önceki dosyayı yerinde tutar. */
    private static void yaz(Map<String, Gonderi> kayitlar) throws IOException {
        Path gecici = Files.createTempFile(DOSYA.getParent(), "gonderiler-", ".tmp");
        try {
            try (BufferedWriter yazici = new BufferedWriter(new FileWriter(gecici.toFile(),
                    StandardCharsets.UTF_8))) {
                yazici.write(BASLIK);
                yazici.newLine();
                for (Gonderi gonderi : kayitlar.values()) {
                    yazici.write(tsvSatiri(gonderi));
                    yazici.newLine();
                }
            }
            try {
                Files.move(gecici, DOSYA, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException hata) {
                Files.move(gecici, DOSYA, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(gecici);
        }
    }

    /** Model alanlarını dosya başlığındaki sırayla yazar. */
    private static String tsvSatiri(Gonderi gonderi) {
        return String.join("\t", gonderi.getTakipNo(), gonderi.getAlici(), gonderi.getAliciHesabi(),
                gonderi.getFirma(), gonderi.getTur().name(), gonderi.getBoyut().name(),
                gonderi.getDurum().name());
    }
}
