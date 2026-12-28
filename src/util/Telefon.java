package util;

import exception.GecersizKargoException;

/**
 * Türkiye mobil telefonlarını tek biçimde saklar; gösterimde numarayı maskeler.
 */
public final class Telefon {
    /**
     * Yalnız statik telefon doğrulama ve maskeleme işlemleri sunar.
     */
    private Telefon() { }

    /**
     * Yerel 05..., 5... ve uluslararası +90 biçimlerini +905... biçimine çevirir.
     */
    public static String dogrula(String metin) {
        String n = metin == null ? "" : metin.strip().replaceAll("[ ()-]", "");
        if (n.matches("05[0-9]{9}")) n = "+90" + n.substring(1);
        else if (n.matches("5[0-9]{9}")) n = "+90" + n;
        else if (n.matches("905[0-9]{9}")) n = "+" + n;
        if (!n.matches("[+]905[0-9]{9}")) {
            throw new GecersizKargoException("Geçerli bir Türkiye mobil numarası girin (05XXXXXXXXX).");
        }
        return n;
    }

    /**
     * Telefonu operasyon ekranlarında açıkça göstermeden tanınabilir kılar.
     */
    public static String maskele(String telefon) {
        String n = dogrula(telefon);
        return "+90 5** *** ** " + n.substring(n.length() - 2);
    }
}
