package app;

import java.io.IOException;
import model.Boyut;
import model.Gonderi;
import model.GonderiTuru;
import service.KargoYonetimi;

/**
 * Kargo firması, alıcının oluşturduğu teslimat referansını kullanarak kişisel veri girmeden gönderi
 * kaydeder.
 */
final class KargoFirmasiKonsolu {
    private final KargoYonetimi yonetim;
    private final KonsolGirdisi girdi;

    /**
     * Kargo kayıt hizmetini ve ortak klavye girdisini bu konsola bağlar.
     */
    KargoFirmasiKonsolu(KargoYonetimi yonetim,KonsolGirdisi girdi) {
        this.yonetim=yonetim;this.girdi=girdi;
    }

    /**
     * Kurumsal kayıt rolü, yalnız referans ve operasyon bilgilerini görür.
     */
    void calistir() {
        girdi.menu("Kargo firması | Referanslı gönderi", "Ana konsola dön", new String[]{
            "Teslimat referansıyla gönderi kaydet", "Referansla operasyon durumu sorgula"
        }, secim -> {
            if(secim==1) kaydet();
            else System.out.println(yonetim.sorgula(girdi.kayitSatiriOku("Teslimat referansı")).operasyonOzeti());
        });
    }

    /**
     * Teslimat referansını, firma adını, gönderi türünü ve boyutunu okuyarak taşıyıcı kaydını
     * oluşturur; alıcı kimliği istenmez.
     */
    private void kaydet() throws IOException {
        String ref=girdi.metinOku("Teslimat referansı",Gonderi::takipNoDogrula);
        String firma=girdi.metinOku("Firma",Gonderi::firmaDogrula);
        GonderiTuru tur=girdi.turOku();
        Boyut boyut=girdi.boyutOku();
        if(girdi.sayiOku("Onay (1 Kaydet, 0 Vazgeç)",0,1,girdi::kayitSatiriOku)==0) throw new KonsolGirdisi.IslemIptal();
        Gonderi g=yonetim.talebiKaydet(ref,tur,firma,boyut);
        System.out.println("Referanslı gönderi kaydedildi: "+g.operasyonOzeti());
        if (g.getDurum() == model.Durum.KAYITLI)
            System.out.println("Alıcının teslimat istasyonu seçimi bekleniyor.");
    }
}
