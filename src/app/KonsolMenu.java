package app;

import java.util.Scanner;
import service.KargoYonetimi;

/** Ana ekrandan rol konsollarına ve sık kullanılan sorgulara geçiş sağlar. */
final class KonsolMenu {
    private final KonsolGirdisi girdi;
    private final YonetimKonsolu yonetim;
    private final DagitimMerkeziKonsolu dagitim;
    private final KuryeKonsolu kurye;
    private final KargomatKonsolu kargomat;
    private final AliciKonsolu alici;

    /** Bütün ekranlar aynı klavye girdisini ve gönderi yönetim hizmetini kullanır. */
    KonsolMenu(KargoYonetimi kargoYonetimi, Scanner tarayici) {
        girdi = new KonsolGirdisi(tarayici);
        yonetim = new YonetimKonsolu(kargoYonetimi, girdi);
        dagitim = new DagitimMerkeziKonsolu(kargoYonetimi, girdi);
        kurye = new KuryeKonsolu(kargoYonetimi, girdi);
        kargomat = new KargomatKonsolu(kargoYonetimi, girdi);
        alici = new AliciKonsolu(kargoYonetimi, girdi);
    }

    /** Program kapanana kadar ana ekrana dönülebilir. */
    void calistir() {
        try {
            girdi.menu("SmartBox | Ana konsol", "Çıkış", new String[] {
                    "Gönderi yönetimi konsolu",
                    "Dağıtım merkezi konsolu",
                    "Kurye konsolu",
                    "Kargomat konsolu",
                    "Takip numarasıyla sorgula",
                    "Dolap panellerini göster",
                    "Gruba uygun gönderileri listele",
                    "Kurye grubunu listele",
                    "Alıcı konsolu"
            }, secim -> {
                switch (secim) {
                    case 1 -> yonetim.calistir();
                    case 2 -> dagitim.calistir();
                    case 3 -> kurye.calistir();
                    case 4 -> kargomat.calistir();
                    case 5 -> yonetim.sorgula();
                    case 6 -> kargomat.panelleriGoster();
                    case 7 -> dagitim.grubaUygunlariListele();
                    case 8 -> kurye.grupListele();
                    case 9 -> alici.calistir();
                    default -> throw new IllegalStateException("Beklenmeyen ana menü seçimi.");
                }
            });
            System.out.println("SmartBox kapatıldı.");
        } catch (KonsolGirdisi.GirdiBitti hata) {
            System.out.println("\nGirdi sona erdi.");
        }
    }
}

