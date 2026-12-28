package repository;

import model.AliciHesabi;
import util.Telefon;
import java.io.IOException;
import java.nio.channels.FileChannel;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.*;

/**
 * Üç örnek hesabı ilk çalıştırmada oluşturur; mevcut hesap dosyasını asla sıfırlamaz.
 */
public final class HesapDeposu {
    private static final Path DOSYA = Path.of("data", "hesaplar.tsv");
    private static final String ESKI_BASLIK = "hesapAdi\tad\ttelefon";
    private static final String BASLIK = ESKI_BASLIK + "\tkayitTarihi";
    private static final List<AliciHesabi> ORNEKLER = List.of(
            new AliciHesabi("demo.ayse", "Demo Ayşe", "05550000001"),
            new AliciHesabi("demo.mert", "Demo Mert", "05550000002"),
            new AliciHesabi("demo.deniz", "Demo Deniz", "05550000003"));

    /**
     * Yalnızca statik depo işlemleri sunar; nesne oluşturulmaz.
     */
    private HesapDeposu() { }

    /**
     * Yeni dosyada kayıt tarihini saklar, eski üç sütunlu hesapları da aynen okuyabilir.
     */
    public static synchronized List<AliciHesabi> listele() throws IOException {
        Files.createDirectories(DOSYA.getParent());
        try (FileChannel kanal = FileChannel.open(DOSYA.resolveSibling("hesaplar.lock"),
                StandardOpenOption.CREATE, StandardOpenOption.WRITE); var kilit = kanal.lock()) {
            if (!kilit.isValid()) throw new IOException("Hesap deposu kilitlenemedi.");
            if (Files.notExists(DOSYA)) {
                Path gecici = Files.createTempFile(DOSYA.getParent(), "hesaplar-", ".tmp");
                try {
                    List<String> satirlar = new ArrayList<>();
                    satirlar.add(BASLIK);
                    for (AliciHesabi h : ORNEKLER)
                        satirlar.add(String.join("\t", h.hesapAdi(), h.ad(), h.telefon(),
                                h.kayitTarihi().toString()));
                    Files.write(gecici, satirlar, StandardCharsets.UTF_8);
                    try { Files.move(gecici, DOSYA, StandardCopyOption.ATOMIC_MOVE); }
                    catch (AtomicMoveNotSupportedException hata) { Files.move(gecici, DOSYA); }
                } finally { Files.deleteIfExists(gecici); }
            }
            List<String> satirlar = Files.readAllLines(DOSYA, StandardCharsets.UTF_8);
            if (satirlar.isEmpty() || (!BASLIK.equals(satirlar.get(0)) && !ESKI_BASLIK.equals(satirlar.get(0))))
                throw new IOException("Hesap dosyasının başlığı geçersiz.");
            boolean eskiBicim = ESKI_BASLIK.equals(satirlar.get(0));
            Set<String> kimlikler = new HashSet<>(), telefonlar = new HashSet<>();
            List<AliciHesabi> sonuc = new ArrayList<>();
            for (int i = 1; i < satirlar.size(); i++) {
                String[] alan = satirlar.get(i).split("\t", -1);
                if (alan.length != (eskiBicim ? 3 : 4))
                    throw new IOException("Hesap dosyasında geçersiz satır: " + (i + 1));
                try {
                    // Eski üç sütunlu kayıtta tarih bilinmediğinden null saklanır.
                    LocalDate tarih = eskiBicim || alan[3].isBlank() ? null : LocalDate.parse(alan[3]);
                    AliciHesabi h = new AliciHesabi(alan[0], alan[1], alan[2], tarih);
                    if (!kimlikler.add(h.hesapAdi()) || !telefonlar.add(h.telefon()))
                        throw new IOException("Tekrarlanan hesap veya telefon.");
                    sonuc.add(h);
                } catch (IllegalArgumentException | DateTimeParseException | exception.GecersizKargoException hata) {
                    throw new IOException("Geçersiz hesap kaydı: " + (i + 1), hata);
                }
            }
            return List.copyOf(sonuc);
        }
    }

    /**
     * Telefonu standart biçime getirip kayıtlı hesabı veya eşleşme yoksa null döndürür.
     */
    public static AliciHesabi telefonlaBul(String telefon) throws IOException {
        if (telefon == null) return null;
        String n = Telefon.dogrula(telefon);
        return listele().stream().filter(h -> h.telefon().equals(n)).findFirst().orElse(null);
    }
}
