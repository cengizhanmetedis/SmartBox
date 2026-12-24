package app;

import java.util.Scanner;
import model.Gonderi;
import service.KargoYonetimi;

/**
 * Sekiz alt menüye yönlendiren ana konsoldur; yetki gerektiren ekranları açmadan önce rol kodunu
 * doğrular.
 */
final class KonsolMenu {
    private final KonsolGirdisi girdi;
    private final KargoYonetimi yonetimHizmeti;
    private final YonetimKonsolu yonetim;
    private final DagitimMerkeziKonsolu dagitim;
    private final KuryeKonsolu kurye;
    private final KargomatKonsolu kargomat;
    private final AliciKonsolu alici;
    private final KargoFirmasiKonsolu firma;
    private final TestKonsolu test;

    /**
     * Bütün ekranlar aynı girdi ve merkez hizmetini kullanır.
     */
    KonsolMenu(KargoYonetimi kargoYonetimi, Scanner tarayici) {
        girdi=new KonsolGirdisi(tarayici);yonetimHizmeti=kargoYonetimi;
        yonetim=new YonetimKonsolu(kargoYonetimi,girdi);
        dagitim=new DagitimMerkeziKonsolu(kargoYonetimi,girdi);
        kurye=new KuryeKonsolu(kargoYonetimi,girdi);
        kargomat=new KargomatKonsolu(kargoYonetimi,girdi);
        alici=new AliciKonsolu(kargoYonetimi,girdi);
        firma=new KargoFirmasiKonsolu(kargoYonetimi,girdi);
        test=new TestKonsolu(girdi);
    }

    /**
     * Sekiz alt menüye yönlendirir ve 0 seçildiğinde ana döngüyü sonlandırır.
     */
    void calistir() {
        try {
            girdi.menu("SmartBox | Ana konsol — DEMO SMS", "Çıkış", new String[]{
                "Gönderi yönetimi (yetkili)", "Dağıtım merkezi (yetkili)", "Kurye (grup kodu)",
                "Kargomat (sabit istasyon)", "Alıcı / Misafir (telefon doğrulaması)",
                "Kargo firması (referanslı kayıt, yetkili)", "Takip ve istasyon bilgileri",
                "Test ve simülasyon merkezi"
            }, secim -> {
                switch(secim) {
                    case 1 -> { RolGuvenligi.giris("YONETIM",girdi); yonetim.calistir(); }
                    case 2 -> { RolGuvenligi.giris("DAGITIM",girdi); dagitim.calistir(); }
                    case 3 -> kurye.calistir();
                    case 4 -> kargomat.calistir();
                    case 5 -> alici.calistir();
                    case 6 -> { RolGuvenligi.giris("KARGO",girdi); firma.calistir(); }
                    case 7 -> bilgiMenu();
                    case 8 -> test.calistir();
                    default -> throw new IllegalStateException("Beklenmeyen seçim.");
                }
            });
            System.out.println("SmartBox kapatıldı.");
        } catch(KonsolGirdisi.GirdiBitti hata) { System.out.println("\nGirdi sona erdi."); }
    }
    /**
     * Herkese açık takip ve doluluk işlemleri ayrı alt menüde bulunur.
     */
    private void bilgiMenu() {
        girdi.menu("Takip ve istasyon bilgileri", "Ana konsola dön", new String[]{
                "Takip numarasıyla gönderi durumu", "İstasyon panelleri ve kapasite", "Erişilebilir metin görünümü"
        }, secim -> {
            switch (secim) {
                case 1 -> {
                    Gonderi g = yonetimHizmeti.sorgula(girdi.kayitSatiriOku("Takip numarası veya referans"));
                    System.out.println("Referans: " + g.getTakipNo() + " | Durum: " + g.getDurum()
                            + (g.getNoktaNo() == null ? "" : " | İstasyon: " + g.getNoktaNo()));
                }
                case 2 -> kargomat.panelleriGoster();
                case 3 -> yonetimHizmeti.metinPanelleriYazdir();
                default -> throw new IllegalStateException("Beklenmeyen seçim.");
            }
        });
    }
}
