package util;

import exception.GecersizKargoException;
import exception.DolapDoluException;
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
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Scanner;
import java.security.SecureRandom;
import java.util.Locale;
import java.util.function.Function;
import model.Boyut;
import model.Durum;
import model.Gonderi;
import model.GonderiTuru;
import model.TeslimatKaydi;

/** Gönderi kayıtlarını UTF-8 TSV dosyasına okur ve yazar. */
public final class DosyaIslemleri {
    private static final Path DOSYA = Path.of("data", "gonderiler.tsv");
    private static final String ESKI_BASLIK = "takipNo\talici\taliciHesabi\tfirma\ttur\tboyut\tdurum";
    private static final String DOLAP_BASLIGI = ESKI_BASLIK + "\tnoktaNo\tdolapNo\tyerlestirmeZamani";
    private static final String KURYE_BASLIGI = DOLAP_BASLIGI + "\tkuryeKodu";
    private static final String BASLIK = KURYE_BASLIGI + "\tteslimKodu";
    private static final int ESKI_ALAN_SAYISI = 7;
    private static final int DOLAP_ALAN_SAYISI = 10;
    private static final int KURYE_ALAN_SAYISI = 11;
    private static final int ALAN_SAYISI = 12;
    private static final SecureRandom RASTGELE = new SecureRandom();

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
            if (!okuyucu.hasNextLine()) {
                throw new IOException("Gönderi dosyasının başlığı eksik.");
            }
            String baslik = okuyucu.nextLine();
            int alanSayisi = switch (baslik) {
                case ESKI_BASLIK -> ESKI_ALAN_SAYISI;
                case DOLAP_BASLIGI -> DOLAP_ALAN_SAYISI;
                case KURYE_BASLIGI -> KURYE_ALAN_SAYISI;
                case BASLIK -> ALAN_SAYISI;
                default -> throw new IOException("Gönderi dosyasının başlığı geçersiz.");
            };
            int satirNo = 1;
            while (okuyucu.hasNextLine()) {
                satirNo++;
                Gonderi gonderi = satirOku(okuyucu.nextLine(), satirNo, alanSayisi);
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
    private static Gonderi satirOku(String satir, int satirNo, int alanSayisi)
            throws IOException {
        String[] alan = satir.split("\t", -1);
        if (alan.length != alanSayisi) {
            throw new IOException(satirNo + ". satırın alan sayısı geçersiz.");
        }

        try {
            Gonderi gonderi = GonderiTuru.valueOf(alan[4]).olustur(
                    alan[0], alan[1], alan[2], alan[3], Boyut.valueOf(alan[5]));
            Durum durum = Durum.valueOf(alan[6]);
            String nokta = alanSayisi >= DOLAP_ALAN_SAYISI ? alan[7] : "";
            String dolap = alanSayisi >= DOLAP_ALAN_SAYISI ? alan[8] : "";
            String zaman = alanSayisi >= DOLAP_ALAN_SAYISI ? alan[9] : "";
            String kuryeKodu = alanSayisi >= KURYE_ALAN_SAYISI ? alan[10] : "";
            String teslimKodu = alanSayisi == ALAN_SAYISI ? alan[11] : "";
            if (durum != Durum.YERLESTIRILDI && !teslimKodu.isEmpty()) {
                throw new IllegalArgumentException("Etkin olmayan teslim kodu.");
            }

            switch (durum) {
                case KAYITLI -> {
                    if (!nokta.isEmpty() || !dolap.isEmpty() || !zaman.isEmpty() || !kuryeKodu.isEmpty()) {
                        throw new IllegalArgumentException("Kayıtlı gönderide teslimat bilgisi olamaz.");
                    }
                }
                case NOKTA_SECILDI -> {
                    noktaDogrula(nokta);
                    if (!dolap.isEmpty() || !zaman.isEmpty()) {
                        throw new IllegalArgumentException("Henüz yerleştirme yapılamaz.");
                    }
                    gonderi.noktaSec(nokta);
                    kuryeBagla(gonderi, kuryeKodu);
                }
                case YERLESTIRILDI, TESLIM_EDILDI, IADE_EDILDI -> {
                    noktaDogrula(nokta);
                    if (!dolap.matches(nokta + "-[KOB][1-3]")) {
                        throw new IllegalArgumentException("Dolap numarası geçersiz.");
                    }
                    gonderi.noktaSec(nokta);
                    kuryeBagla(gonderi, kuryeKodu);
                    gonderi.dolabaYerlestir(new TeslimatKaydi(gonderi.getTakipNo(),
                            nokta, dolap, LocalDateTime.parse(zaman)));
                    if (durum == Durum.TESLIM_EDILDI || durum == Durum.IADE_EDILDI) {
                        if (alanSayisi != ALAN_SAYISI) {
                            throw new IllegalArgumentException("Tamamlanmış teslim veya iade eski biçimde bulunamaz.");
                        }
                        if (durum == Durum.TESLIM_EDILDI) {
                            gonderi.teslimDurumunuYukle();
                        } else {
                            gonderi.iadeDurumunuYukle();
                        }
                    } else if (!teslimKodu.isEmpty()) {
                        gonderi.teslimKoduAta(teslimKodu);
                    } else if (alanSayisi == ALAN_SAYISI) {
                        throw new IllegalArgumentException("Teslim kodu eksik.");
                    }
                }
            }
            return gonderi;
        } catch (GecersizKargoException | IllegalArgumentException | DateTimeParseException hata) {
            throw new IOException(satirNo + ". satırdaki gönderi geçersiz.", hata);
        }
    }

    /** Eski yerleştirme kayıtlarına bir kez kod verir, özgün yerleştirme zamanını korur. */
    public static Map<String, Gonderi> teslimKodlariniTamamla() throws IOException {
        return kilitli(() -> {
            Map<String, Gonderi> kayitlar = oku();
            boolean degisti = false;
            for (Gonderi gonderi : kayitlar.values()) {
                if (gonderi.getDurum() == Durum.YERLESTIRILDI && gonderi.getTeslimKodu() == null) {
                    gonderi.teslimKoduAta(String.format(Locale.ROOT, "%06d", RASTGELE.nextInt(1_000_000)));
                    degisti = true;
                }
            }
            if (degisti) yaz(kayitlar);
            return kayitlar;
        });
    }

    /** Eski biçimlerde yeri olmayan kurye kodunu varsa geri yükler. */
    private static void kuryeBagla(Gonderi gonderi, String kod) {
        if (!kod.isEmpty()) {
            gonderi.kuryeGrubunaEkle(kod);
        }
    }

    private static void noktaDogrula(String nokta) {
        if (!"N1".equals(nokta) && !"N2".equals(nokta)) {
            throw new IllegalArgumentException("Teslimat noktası geçersiz.");
        }
    }

    /** Güncel kayıtları kilit altında okuyup değiştirir ve tek işlemde yazar. */
    public static Gonderi guncelle(KayitGuncelleme islem)
            throws IOException, DolapDoluException {
        return degistir(kayitlar -> {
            Gonderi gonderi = islem.uygula(kayitlar);
            if (gonderi == null || kayitlar.get(gonderi.getTakipNo()) != gonderi) {
                throw new IOException("Güncellenen gönderi kayıtlar arasında bulunamadı.");
            }
            return gonderi;
        });
    }

    /** Bir veya daha fazla değişikliği, bütün işlem başarılıysa tek yazımla kaydeder. */
    public static <T, E extends Exception> T degistir(KayitIslemi<T, E> islem)
            throws IOException, E {
        return kilitli(() -> {
            Map<String, Gonderi> kayitlar = oku();
            T sonuc = islem.uygula(kayitlar);
            yaz(kayitlar);
            return sonuc;
        });
    }

    /** Kilitli değişiklik işlevinin imzası. */
    @FunctionalInterface
    public interface KayitIslemi<T, E extends Exception> {
        T uygula(Map<String, Gonderi> kayitlar) throws IOException, E;
    }

    @FunctionalInterface
    public interface KayitGuncelleme {
        Gonderi uygula(Map<String, Gonderi> kayitlar)
                throws IOException, DolapDoluException;
    }

    /** Takip numarası ayrılana ve yeni satır yazılana kadar kayıtları kilitli tutar. */
    public static Gonderi kaydet(Function<Map<String, Gonderi>, Gonderi> olustur)
            throws IOException {
        return degistir(kayitlar -> {
            Gonderi yeni = olustur.apply(kayitlar);
            if (kayitlar.putIfAbsent(yeni.getTakipNo(), yeni) != null) {
                throw new IOException("Takip numarası daha önce kullanılmış.");
            }
            return yeni;
        });
    }

    /** Okuma ve dosya değiştirme işlemlerini süreçler arasında sıraya alır. */
    private static synchronized <T, E extends Exception> T kilitli(DosyaIslemi<T, E> islem)
            throws IOException, E {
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
    private interface DosyaIslemi<T, E extends Exception> {
        /** İşlemi çalıştırır ve sonucunu döndürür. */
        T calistir() throws IOException, E;
    }

    /** Tüm satırlar yazılana kadar önceki dosyayı yerinde tutar. */
    private static void yaz(Map<String, Gonderi> kayitlar) throws IOException {
        for (Gonderi gonderi : kayitlar.values()) {
            if (gonderi.getDurum() == Durum.YERLESTIRILDI && gonderi.getTeslimKodu() == null) {
                gonderi.teslimKoduAta(String.format(Locale.ROOT, "%06d", RASTGELE.nextInt(1_000_000)));
            }
        }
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
        TeslimatKaydi teslimat = gonderi.getTeslimatKaydi();
        return String.join("\t", gonderi.getTakipNo(), gonderi.getAlici(), gonderi.getAliciHesabi(),
                gonderi.getFirma(), gonderi.getTur().name(), gonderi.getBoyut().name(),
                gonderi.getDurum().name(),
                gonderi.getNoktaNo() == null ? "" : gonderi.getNoktaNo(),
                teslimat == null ? "" : teslimat.getDolapNo(),
                teslimat == null ? "" : teslimat.getYerlestirmeZamani().toString(),
                gonderi.getKuryeKodu() == null ? "" : gonderi.getKuryeKodu(),
                gonderi.getTeslimKodu() == null ? "" : gonderi.getTeslimKodu());
    }
}
