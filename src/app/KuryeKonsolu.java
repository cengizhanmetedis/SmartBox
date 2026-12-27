package app;

import java.io.IOException;
import service.KargoYonetimi;

/**
 * Kurye yalnız kendi grup kodu ile açılan oturuma erişir.
 */
final class KuryeKonsolu {
    private final KargoYonetimi kargoYonetimi;
    private final KonsolGirdisi girdi;

    /**
     * Kurye grubunun sorgulanması için ortak kargo hizmetini ve konsol girdisini alır.
     */
    KuryeKonsolu(KargoYonetimi kargoYonetimi,KonsolGirdisi girdi) {
        this.kargoYonetimi=kargoYonetimi;this.girdi=girdi;
    }

    /**
     * Grup kodu oturum boyunca sabittir.
     */
    void calistir() throws IOException {
        String kod=girdi.kayitSatiriOku("Kurye grup kodu");
        kargoYonetimi.grupListele(kod);
        girdi.menu("Kurye | "+kod,"Oturumu kapat",new String[]{"Öncelik sırasıyla gönderiler","Listeden gönderi seç","İstasyonlara göre bekleyen teslimatlar"}, secim -> {
            if(secim==1) girdi.operasyonListeYaz(kargoYonetimi.grupListele(kod));
            else if (secim==2) System.out.println(girdi.gonderiSec(kargoYonetimi.grupListele(kod)).operasyonOzeti());
            else istasyonlaraGoreListele(kod);
        });
    }

    /**
     * Grubun henüz teslim edilmemiş istasyon duraklarını ve gönderilerini gösterir.
     */
    private void istasyonlaraGoreListele(String kod) throws IOException {
        var bekleyen = kargoYonetimi.grupListele(kod).stream()
                .filter(g -> g.getDurum() == model.Durum.NOKTA_SECILDI).toList();
        if (bekleyen.isEmpty()) System.out.println("Bekleyen istasyon teslimatı yok.");
        for (model.Istasyon i : model.Istasyon.tumu()) {
            var liste = bekleyen.stream().filter(g -> i.getNoktaNo().equals(g.getNoktaNo())).toList();
            if (liste.isEmpty()) continue;
            System.out.println(i.getNoktaNo() + " | " + liste.size() + " gönderi");
            girdi.operasyonListeYaz(liste);
        }
    }

    /**
     * Ana menü kısayolu da grup kodu gerektirir.
     */
    void grupListele() throws IOException {
        girdi.operasyonListeYaz(kargoYonetimi.grupListele(girdi.kayitSatiriOku("Kurye kodu")));
    }
}
