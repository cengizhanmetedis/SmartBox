package model;

/**
 * Takip sorgusu yapan bileşenlerin ortak gönderi bilgilerine erişmesini sağlar.
 */
public interface TakipEdilebilir {
    /**
     * Gönderinin değişmez kimliğini döndürür.
     */
    String getTakipNo();

    /**
     * Teslimat sürecindeki güncel durumu döndürür.
     */
    Durum getDurum();

    /**
     * Seçilmiş teslimat noktasını döndürür; henüz seçilmediyse null olabilir.
     */
    String getNoktaNo();
}
