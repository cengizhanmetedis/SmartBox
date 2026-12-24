package model;

import exception.GecersizKargoException;
import java.util.HashMap;
import java.util.Map;
import java.util.StringJoiner;

/**
 * Tür seçimini ve kalıcı TSV değerini ilgili gönderi sınıfına bağlar.
 */
public enum GonderiTuru {
    PAKET(1, "Paket"),
    EVRAK(2, "Evrak"),
    HASSAS_PAKET(3, "Hassas paket"),
    ACIL_PAKET(4, "Acil paket");

    private final int menuKodu;
    private final String etiket;
    private static final Map<Integer, GonderiTuru> MENU_TURLERI;

    // Menü kodları sınıf yüklenirken bir kez hazırlanır; aynı kod iki türe atanamaz.
    static {
        Map<Integer, GonderiTuru> turler = new HashMap<>();
        for (GonderiTuru tur : values()) {
            if (turler.putIfAbsent(tur.menuKodu, tur) != null) {
                throw new IllegalStateException("Tekrarlanan gönderi türü menü kodu.");
            }
        }
        MENU_TURLERI = Map.copyOf(turler);
    }

    /**
     * Menü kodunu ve kullanıcıya gösterilen etiketi tanımlar.
     */
    GonderiTuru(int menuKodu, String etiket) {
        this.menuKodu = menuKodu;
        this.etiket = etiket;
    }

    /**
     * Kullanıcıya gösterilen Türkçe tür adını döndürür.
     */
    public String getEtiket() {
        return etiket;
    }

    /**
     * Menü ile model arasındaki eşleşmeyi tek bir noktadan doğrular.
     */
    public static GonderiTuru menuSecimi(int kod) {
        GonderiTuru tur = MENU_TURLERI.get(kod);
        if (tur == null) {
            throw new GecersizKargoException("Geçersiz gönderi türü.");
        }
        return tur;
    }

    /**
     * Menü metnini tanımlı türlerden ve kodlardan oluşturur.
     */
    public static String menuEtiketi() {
        StringJoiner secenekler = new StringJoiner(", ", "Tür (", ")");
        for (GonderiTuru tur : values()) {
            secenekler.add(tur.menuKodu + " " + tur.etiket);
        }
        return secenekler.toString();
    }

    /**
     * Kayıt ekranı ve dosya yükleyici aynı modeli oluşturur.
     */
    public Gonderi olustur(String takipNo, String alici, String aliciHesabi, String firma, Boyut boyut) {
        return switch (this) {
            case PAKET -> new Paket(takipNo, alici, aliciHesabi, firma, boyut);
            case EVRAK -> new Evrak(takipNo, alici, aliciHesabi, firma, boyut);
            case HASSAS_PAKET -> new HassasPaket(takipNo, alici, aliciHesabi, firma, boyut);
            case ACIL_PAKET -> new AcilPaket(takipNo, alici, aliciHesabi, firma, boyut);
        };
    }
}
