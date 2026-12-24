package app;

import exception.DolapDoluException;
import exception.GecersizKargoException;
import java.io.IOException;
import java.util.List;
import java.util.Scanner;
import java.util.function.UnaryOperator;
import model.Gonderi;

/** Konsolların ortak menü, girdi doğrulama ve listeleme işlemlerini yürütür. */
final class KonsolGirdisi {
    private static final String IPTAL_KOMUTU = ":iptal";
    private final Scanner tarayici;

    /** Açık olan tek klavye tarayıcısını kullanır. */
    KonsolGirdisi(Scanner tarayici) {
        this.tarayici = tarayici;
    }

    /** Başarılı veya hatalı bir işlemden sonra aynı ekranı yeniden gösterir. */
    void menu(String baslik, String cikis, String[] secenekler, MenuIslemi islem) {
        while (true) {
            System.out.println("\n" + baslik);
            for (int i = 0; i < secenekler.length; i++) {
                System.out.println((i + 1) + ". " + secenekler[i]);
            }
            System.out.println("0. " + cikis);
            int secim = sayiOku("Seçim", 0, secenekler.length, this::satirOku);
            if (secim == 0) {
                return;
            }
            try {
                islem.uygula(secim);
            } catch (IslemIptal hata) {
                System.out.println("İşlem iptal edildi.");
            } catch (GecersizKargoException | DolapDoluException hata) {
                System.out.println("Uyarı — " + hata.getMessage());
            } catch (IOException hata) {
                System.out.println("Dosya hatası — " + hata.getMessage());
            }
        }
    }

    /** Hatalı metin girildiğinde yalnızca o alanı tekrar sorar. */
    String metinOku(String etiket, UnaryOperator<String> dogrula) {
        while (true) {
            String deger = kayitSatiriOku(etiket);
            try {
                return dogrula.apply(deger);
            } catch (GecersizKargoException hata) {
                System.out.println("Uyarı — " + hata.getMessage());
            }
        }
    }

    /** İptal komutunu gönderi formunda değerlendirir. */
    String kayitSatiriOku(String etiket) {
        String deger = satirOku(etiket);
        if (IPTAL_KOMUTU.equalsIgnoreCase(deger.strip())) {
            throw new IslemIptal();
        }
        return deger;
    }

    /** Liste boş olduğunda sonuç mesajı, dolu olduğunda gönderi satırlarını gösterir. */
    void listeYaz(List<? extends Gonderi> gonderiler) {
        if (gonderiler.isEmpty()) {
            System.out.println("Eşleşen gönderi yok.");
            return;
        }
        for (Gonderi gonderi : gonderiler) {
            System.out.println(gonderi);
        }
    }

    /** Hatalı seçimde aynı alanı tekrar sorar. */
    int sayiOku(String etiket, int altSinir, int ustSinir, UnaryOperator<String> oku) {
        while (true) {
            try {
                int deger = Integer.valueOf(oku.apply(etiket).strip());
                if (deger >= altSinir && deger <= ustSinir) {
                    return deger;
                }
            } catch (NumberFormatException hata) {
                System.out.println("Uyarı — Bir tam sayı girin.");
                continue;
            }
            System.out.println("Uyarı — " + altSinir + " ile " + ustSinir + " arasında bir seçim yapın.");
        }
    }

    /** Girdi akışı biterse yarım kalan işlemi iptal eder. */
    String satirOku(String etiket) {
        System.out.print(etiket + " > ");
        if (!tarayici.hasNextLine()) {
            throw new GirdiBitti();
        }
        return tarayici.nextLine();
    }

    /** Menü seçimine bağlı işlem. */
    @FunctionalInterface
    interface MenuIslemi {
        void uygula(int secim) throws IOException, DolapDoluException;
    }

    /** Formun veya onayın iptal edildiğini menüye bildirir. */
    static final class IslemIptal extends RuntimeException {
        private static final long serialVersionUID = 1L;
    }

    /** Girdi akışının kapandığını ana menüye bildirir. */
    static final class GirdiBitti extends RuntimeException {
        private static final long serialVersionUID = 1L;
    }
}

