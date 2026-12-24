package model;

/**
 * Çankaya mahallelerinden esinlenen 12 örnek SmartBox hizmet bölgesi.
 * Mahalleler temsilidir; resmi idari sınır veya gerçek istasyon konumu değildir.
 * Kaynak: https://www.cankaya.bel.tr/rehber/muhtarlarimiz/muhtarlarimiz
 */
public enum Bolge {
    KIZILAY(1, "Kızılay", "Kızılay, Kocatepe, Sağlık, Fidanlık"),
    BAHCELIEVLER(2, "Bahçelievler", "Bahçelievler, Yukarı Bahçelievler, Emek, Anıttepe"),
    CEBECI(3, "Cebeci", "Cebeci, Öncebeci, Çamlıtepe, Topraklık"),
    AYRANCI(4, "Ayrancı", "Ayrancı, Aziziye, Remzi Oğuz Arık, Güvenevler"),
    ESAT(5, "Esat", "Büyük Esat, Barbaros, Gaziosmanpaşa, Kazım Özalp"),
    YILDIZ(6, "Yıldız", "Birlik, Kırkkonaklar, Yıldızevler, Sancak"),
    OVECLER(7, "Öveçler", "Öveçler, Aşağı Öveçler, Yukarı Öveçler, Cevizlidere"),
    SOKULLU(8, "Sokullu", "Sokullu Mehmetpaşa, Aydınlar, Naci Çakır, İlker"),
    ORAN(9, "Oran", "Or-An, İlkbahar, Hilal, Yukarı Dikmen"),
    BALGAT(10, "Balgat", "Balgat, Oğuzlar, Çukurambar, Söğütözü, Mustafa Kemal"),
    CAYYOLU(11, "Çayyolu", "Beytepe, Üniversiteler, Koru, Mutlukent, Çayyolu"),
    YASAMKENT(12, "Yaşamkent", "Yaşamkent, Alacaatlı, Konutkent, Ahmet Taner Kışlalı");

    private final int eskiNumara;
    private final String ad;
    private final String mahalleler;

    /**
     * Bölgenin eski dosya kimliğini, görünen adını ve temsilî mahallelerini bir kez tanımlar.
     */
    Bolge(int eskiNumara, String ad, String mahalleler) {
        this.eskiNumara = eskiNumara;
        this.ad = ad;
        this.mahalleler = mahalleler;
    }

    /**
     * Eski Bölge1-Bölge12 dosyalarının taşınmasında ve istasyon liste sırasında kullanılır.
     */
    public int getEskiNumara() { return eskiNumara; }
    /**
     * Bölgenin Türkçe görünen adını döndürür.
     */
    public String getAd() { return ad; }
    /**
     * Bölgenin örnek hizmet alanındaki mahalle adlarını döndürür.
     */
    public String getMahalleler() { return mahalleler; }
    /**
     * Bölge ve mahalle bilgisini konsolda okunabilir biçimde birleştirir.
     */
    public String getEtiket() { return ad + " (" + mahalleler + ")"; }
}
