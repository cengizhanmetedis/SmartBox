package model;

import exception.GecersizKargoException;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

/**
 * Bölge ile fiziksel kargomatı ayrı tutan değişmez kimlik.
 * Bir bölgedeki iki istasyon bağımsız dolap kapasitesine sahiptir.
 */
public final class Istasyon {
    public static final int BOLGE_BASINA = 2;
    private static final List<Istasyon> TUMU = olustur();
    private final Bolge bolge;
    private final int numara;
    private final String noktaNo;
    private final int listeNumarasi;

    /**
     * Bölge ve sıra numarasından bir kez, birbirinden farklı iki sabit erişim kimliği üretir.
     */
    public Istasyon(Bolge bolge, int numara) {
        if (bolge == null)
            throw new GecersizKargoException("İstasyonun bölgesi zorunludur.");
        if (numara < 1 || numara > BOLGE_BASINA)
            throw new GecersizKargoException("İstasyon numarası 1 veya 2 olmalıdır.");
        this.bolge = bolge;
        this.numara = numara;
        this.noktaNo = bolge.getAd() + "-" + numara;
        this.listeNumarasi = (bolge.getEskiNumara() - 1) * BOLGE_BASINA + numara;
    }

    /**
     * Bölgelerin her birinde iki ayrı istasyon oluşturan değişmez kataloğu kurar.
     */
    private static List<Istasyon> olustur() {
        List<Istasyon> liste = new ArrayList<>();
        for (Bolge bolge : Bolge.values())
            for (int i = 1; i <= BOLGE_BASINA; i++) liste.add(new Istasyon(bolge, i));
        return List.copyOf(liste);
    }

    /**
     * Ağdaki istasyonların değiştirilemez listesini döndürür.
     */
    public static List<Istasyon> tumu() { return TUMU; }
    /**
     * İstasyonun hizmet bölgesini döndürür.
     */
    public Bolge getBolge() { return bolge; }
    /**
     * Bölge içindeki 1 veya 2 numaralı fiziksel istasyonu ayırt eder.
     */
    public int getNumara() { return numara; }
    /**
     * Önceki record erişim biçimini kullanan bileşenlerle uyumluluğu korur.
     */
    public Bolge bolge() { return getBolge(); }
    /**
     * Önceki record erişim biçiminde bölge içi numarayı döndürür.
     */
    public int numara() { return getNumara(); }
    /**
     * Kalıcı gönderi kayıtlarında kullanılan değişmez istasyon kimliğini döndürür.
     */
    public String getNoktaNo() { return noktaNo; }
    /**
     * Konsol seçimi için ağ genelinde benzersiz, 1-24 arası numarayı döndürür.
     */
    public int getListeNumarasi() { return listeNumarasi; }
    /**
     * İstasyon adı ile temsilî mahallelerini açıklayan kullanıcı etiketini üretir.
     */
    public String getEtiket() { return getNoktaNo() + " | Bölge: " + bolge.getAd() + " (" + bolge.getMahalleler() + ")"; }

    /**
     * Türkçe/ASCII yazım farklarını ve isteğe bağlı tireyi tolere eder.
     */
    private static String karsilastirmaBicimi(String deger) {
        if (deger == null) return "";
        return Normalizer.normalize(deger.strip().toLowerCase(Locale.ROOT), Normalizer.Form.NFD)
                .replaceAll("\\p{M}+", "").replace('ı', 'i').replaceAll("[\\s-]+", "");
    }

    /**
     * Liste numarası, istasyon adı veya eski BölgeX / N1-N2 kimliğini çözer.
     */
    public static Istasyon bul(String deger) {
        String ham = deger == null ? "" : deger.strip();
        String temiz = karsilastirmaBicimi(ham);
        for (Istasyon i : TUMU) {
            if (ham.equals(Integer.toString(i.getListeNumarasi()))
                    || temiz.equals(karsilastirmaBicimi(i.getNoktaNo()))) return i;
            if (i.numara == 1 && (temiz.equals("bolge" + i.bolge.getEskiNumara())
                    || (i.bolge.getEskiNumara() <= 2 && temiz.equals("n" + i.bolge.getEskiNumara()))))
                return i;
        }
        throw new GecersizKargoException("1-24 arasında liste numarası veya Kızılay-1 gibi istasyon adı girin.");
    }

    /**
     * Doğrulanmış istasyonun tek biçimli, kalıcı kimliğini döndürür.
     */
    public static String dogrula(String deger) { return bul(deger).getNoktaNo(); }

    /**
     * Eski N1/N2 ve BölgeX dolaplarını aynı bölgenin birinci istasyonuna taşır.
     */
    public static String dolapDogrula(String nokta, String dolap) {
        if (dolap == null)
            throw new GecersizKargoException("Dolap numarası boş olamaz.");
        int ayrac = dolap.lastIndexOf('-');
        if (ayrac <= 0 || !dolap.substring(ayrac + 1).matches("[KOB][1-3]")
                || !dogrula(dolap.substring(0, ayrac)).equals(dogrula(nokta))) {
            throw new GecersizKargoException("Dolap numarası geçersiz.");
        }
        return dogrula(nokta) + dolap.substring(ayrac);
    }

    /**
     * Aynı bölge ve numara aynı fiziksel istasyonu temsil eder.
     */
    @Override
    public boolean equals(Object nesne) {
        return nesne instanceof Istasyon diger && bolge == diger.bolge && numara == diger.numara;
    }

    /**
     * Değişmez istasyon kimliği için eşitlikle uyumlu hash değeri üretir.
     */
    @Override
    public int hashCode() { return Objects.hash(bolge, numara); }

    /**
     * İstasyonun liste numarasını ve kullanıcıya gösterilen bölge bilgisini özetler.
     */
    @Override
    public String toString() { return listeNumarasi + ". " + getEtiket(); }
}
