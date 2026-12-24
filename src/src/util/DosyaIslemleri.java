package util;

import exception.GecersizKargoException;
import exception.DolapDoluException;
import java.io.BufferedWriter;
import java.io.File;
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
import java.util.Map;
import java.util.Scanner;
import java.security.SecureRandom;
import java.util.Locale;
import java.util.function.Function;
import model.Boyut;
import model.Istasyon;
import model.Durum;
import model.Gonderi;
import model.GonderiTuru;
import model.TeslimatKaydi;
import repository.GenericDepo;

/**
 * Gönderi kayıtlarını UTF-8 TSV dosyasına okur ve yazar.
 */
public final class DosyaIslemleri {
    private static final Path DOSYA = Path.of("data" + File.separator + "gonderiler.tsv");
    private static final String ESKI_BASLIK = "takipNo\talici\taliciHesabi\tfirma\ttur\tboyut\tdurum";
    private static final String DOLAP_BASLIGI = ESKI_BASLIK + "\tnoktaNo\tdolapNo\tyerlestirmeZamani";
    private static final String KURYE_BASLIGI = DOLAP_BASLIGI + "\tkuryeKodu";
    private static final String TESLIM_BASLIGI = KURYE_BASLIGI + "\tteslimKodu";
    private static final String DOGRULAMA_BASLIGI = TESLIM_BASLIGI + "\ttelefon\tmisafir\tgecmis";
    private static final String BASLIK = DOGRULAMA_BASLIGI + "\tkayitTelefonu";
    private static final int ESKI_ALAN_SAYISI = 7;
    private static final int DOLAP_ALAN_SAYISI = 10;
    private static final int KURYE_ALAN_SAYISI = 11;
    private static final int TESLIM_ALAN_SAYISI = 12;
    private static final int DOGRULAMA_ALAN_SAYISI = 15;
    private static final int ALAN_SAYISI = 16;
    private static final SecureRandom RASTGELE = new SecureRandom();

    /**
     * Dosya işlemleri için nesne oluşturulmaz.
     */
    private DosyaIslemleri() { }

    /**
     * Veri dosyası henüz oluşmadıysa boş bir kayıt listesi döndürür.
     */
    public static Map<String, Gonderi> yukle() throws IOException {
        return kilitli(DosyaIslemleri::oku);
    }

    /**
     * Açık dosya tanıtıcısının TSV değiştirilirken kalmaması için kilit altında okur.
     */
    private static Map<String, Gonderi> oku() throws IOException {
        GenericDepo<Gonderi> depo = new GenericDepo<>();
        if (Files.notExists(DOSYA)) {
            return depo.kopya();
        }

        try (Scanner okuyucu = new Scanner(DOSYA.toFile(), StandardCharsets.UTF_8)) {
            if (!okuyucu.hasNextLine()) {
                throw new IOException("Gönderi dosyasının başlığı eksik.");
            }
            String baslik = okuyucu.nextLine();
            int alanSayisi = switch (baslik) {
                case ESKI_BASLIK -> ESKI_ALAN_SAYISI;
                case DOLAP_BASLIGI -> DOLAP_ALAN_SAYISI;
                case KURYE_BASLIGI -> KURYE_ALAN_SAYISI;
                case TESLIM_BASLIGI -> TESLIM_ALAN_SAYISI;
                case DOGRULAMA_BASLIGI -> DOGRULAMA_ALAN_SAYISI;
                case BASLIK -> ALAN_SAYISI;
                default -> throw new IOException("Gönderi dosyasının başlığı geçersiz.");
            };
            int satirNo = 1;
            while (okuyucu.hasNextLine()) {
                satirNo++;
                Gonderi gonderi = satirOku(okuyucu.nextLine(), satirNo, alanSayisi);
                if (!depo.ekle(gonderi)) {
                    throw new IOException(satirNo + ". satırda tekrarlanan takip numarası var.");
                }
            }
            if (okuyucu.ioException() != null) {
                throw okuyucu.ioException();
            }
        }
        return depo.kopya();
    }

    /**
     * Bir TSV satırını modele çevirir ve hatada satır numarasını bildirir.
     */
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
            if (!nokta.isEmpty()) nokta = Istasyon.dogrula(nokta);
            if (!dolap.isEmpty()) dolap = Istasyon.dolapDogrula(nokta, dolap);
            String zaman = alanSayisi >= DOLAP_ALAN_SAYISI ? alan[9] : "";
            String kuryeKodu = alanSayisi >= KURYE_ALAN_SAYISI ? alan[10] : "";
            String teslimKodu = alanSayisi >= TESLIM_ALAN_SAYISI ? alan[11] : "";
            String telefon = alanSayisi >= DOGRULAMA_ALAN_SAYISI ? alan[12] : "";
            String kayitTelefonu = alanSayisi == ALAN_SAYISI ? alan[15] : "";
            boolean misafir = alanSayisi >= DOGRULAMA_ALAN_SAYISI && "true".equals(alan[13]);
            if (alanSayisi >= DOGRULAMA_ALAN_SAYISI && !"true".equals(alan[13]) && !"false".equals(alan[13]))
                throw new IllegalArgumentException("Misafir alanı geçersiz.");
            if (durum != Durum.YERLESTIRILDI && !teslimKodu.isEmpty()) {
                throw new IllegalArgumentException("Etkin olmayan teslim kodu.");
            }

            switch (durum) {
                case TALEP_OLUSTURULDU -> {
                    if (telefon.isEmpty() || !dolap.isEmpty() || !zaman.isEmpty() || !kuryeKodu.isEmpty())
                        throw new IllegalArgumentException("Misafir talebi geçersiz.");
                    gonderi.misafirTalebiOlustur(telefon, nokta);
                }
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
                    gonderi.noktaSec(nokta);
                    kuryeBagla(gonderi, kuryeKodu);
                    gonderi.dolabaYerlestir(new TeslimatKaydi(gonderi.getTakipNo(),
                            nokta, dolap, LocalDateTime.parse(zaman)));
                    if (durum == Durum.TESLIM_EDILDI || durum == Durum.IADE_EDILDI) {
                        if (alanSayisi < TESLIM_ALAN_SAYISI) {
                            throw new IllegalArgumentException("Tamamlanmış teslim veya iade eski biçimde bulunamaz.");
                        }
                        if (durum == Durum.TESLIM_EDILDI) {
                            gonderi.teslimDurumunuYukle();
                        } else {
                            gonderi.iadeDurumunuYukle();
                        }
                    } else if (!teslimKodu.isEmpty()) {
                        gonderi.teslimKoduAta(teslimKodu);
                    } else if (alanSayisi >= TESLIM_ALAN_SAYISI) {
                        throw new IllegalArgumentException("Teslim kodu eksik.");
                    }
                }
            }
            gonderi.telefonBilgisiniYukle(telefon, misafir);
            gonderi.kayitTelefonunuYukle(kayitTelefonu);
            if (misafir && durum != Durum.TESLIM_EDILDI && durum != Durum.IADE_EDILDI
                    && telefon.isEmpty() && kayitTelefonu.isEmpty())
                throw new IllegalArgumentException("Etkin misafir gönderide telefon eksik.");
            gonderi.gecmisiYukle(alanSayisi >= DOGRULAMA_ALAN_SAYISI && !alan[14].isEmpty()
                    ? java.util.List.of(alan[14].split(";", -1)) : java.util.List.of());
            return gonderi;
        } catch (GecersizKargoException | IllegalArgumentException | DateTimeParseException hata) {
            throw new IOException(satirNo + ". satırdaki gönderi geçersiz.", hata);
        }
    }

    /**
     * Eski yerleştirme kayıtlarına bir kez kod verir, özgün yerleştirme zamanını korur.
     */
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

    /**
     * Eski biçimlerde yeri olmayan kurye kodunu varsa geri yükler.
     */
    private static void kuryeBagla(Gonderi gonderi, String kod) {
        if (!kod.isEmpty()) {
            gonderi.kuryeGrubunaEkle(kod);
        }
    }

    /**
     * Dosyadaki nokta numarasının desteklenen ağ noktalarından biri olduğunu denetler.
     */
    private static void noktaDogrula(String nokta) {
        Istasyon.dogrula(nokta);
    }

    /**
     * Güncel kayıtları kilit altında okuyup değiştirir ve tek işlemde yazar.
     */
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

    /**
     * Bir veya daha fazla değişikliği, bütün işlem başarılıysa tek yazımla kaydeder.
     */
    public static <T, E extends Exception> T degistir(KayitIslemi<T, E> islem)
            throws IOException, E {
        return kilitli(() -> {
            Map<String, Gonderi> kayitlar = oku();
            T sonuc = islem.uygula(kayitlar);
            yaz(kayitlar);
            return sonuc;
        });
    }

    /**
     * Kilit altında güncel gönderi haritasını değiştirip sonuç üreten genel işlevsel arayüz.
     */
    @FunctionalInterface
    public interface KayitIslemi<T, E extends Exception> {
        /**
         * Güncel kayıt haritası üzerinde işlemi yürütür.
         */
        T uygula(Map<String, Gonderi> kayitlar) throws IOException, E;
    }

    /**
     * Kilit altında tek gönderiyi güncelleyen ve değiştirilmiş kaydı döndüren işlevsel arayüz.
     */
    @FunctionalInterface
    public interface KayitGuncelleme {
        /**
         * Güncellenen gönderiyi döndürür.
         */
        Gonderi uygula(Map<String, Gonderi> kayitlar)
                throws IOException, DolapDoluException;
    }

    /**
     * Takip numarası ayrılana ve yeni satır yazılana kadar kayıtları kilitli tutar.
     */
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

    /**
     * Okuma ve dosya değiştirme işlemlerini süreçler arasında sıraya alır.
     */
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

    /**
     * Dosya kilidi altında yürütülen ve sonucu geri döndüren genel işlevsel arayüz.
     */
    @FunctionalInterface
    private interface DosyaIslemi<T, E extends Exception> {
        /**
         * İşlemi çalıştırır ve sonucunu döndürür.
         */
        T calistir() throws IOException, E;
    }

    /**
     * Tüm satırlar yazılana kadar önceki dosyayı yerinde tutar.
     */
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

    /**
     * Model alanlarını dosya başlığındaki sırayla yazar.
     */
    private static String tsvSatiri(Gonderi gonderi) {
        TeslimatKaydi teslimat = gonderi.getTeslimatKaydi();
        return String.join("\t", gonderi.getTakipNo(), gonderi.getAlici(), gonderi.getAliciHesabi(),
                gonderi.getFirma(), gonderi.getTur().name(), gonderi.getBoyut().name(),
                gonderi.getDurum().name(),
                gonderi.getNoktaNo() == null ? "" : gonderi.getNoktaNo(),
                teslimat == null ? "" : teslimat.getDolapNo(),
                teslimat == null ? "" : teslimat.getYerlestirmeZamani().toString(),
                gonderi.getKuryeKodu() == null ? "" : gonderi.getKuryeKodu(),
                gonderi.getTeslimKodu() == null ? "" : gonderi.getTeslimKodu(),
                gonderi.getTelefon() == null ? "" : gonderi.getTelefon(),
                Boolean.toString(gonderi.misafirMi()), String.join(";", gonderi.getGecmis()),
                gonderi.getKayitTelefonu() == null ? "" : gonderi.getKayitTelefonu());
    }
}
