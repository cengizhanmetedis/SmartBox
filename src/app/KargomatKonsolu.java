package app;

import exception.DolapDoluException;
import java.io.IOException;
import java.util.List;
import model.Gonderi;
import service.KargoYonetimi;

/** Kargomatın dolap yerleştirme işlemlerini ve doluluk panellerini sunar. */
final class KargomatKonsolu {
    private final KargoYonetimi kargoYonetimi;
    private final KonsolGirdisi girdi;

    /** Yerleştirme için ortak hizmeti ve konsol girdisini alır. */
    KargomatKonsolu(KargoYonetimi kargoYonetimi, KonsolGirdisi girdi) {
        this.kargoYonetimi = kargoYonetimi;
        this.girdi = girdi;
    }

    /** Kullanıcı ana konsola dönene kadar kargomat işlemlerini sunar. */
    void calistir() {
        girdi.menu("Kargomat konsolu", "Ana konsola dön", new String[] {
                "Kurye grubunu toplu yerleştir", "Grupsuz gönderiyi tekli yerleştir", "Dolap panellerini göster"
        }, secim -> {
            switch (secim) {
                case 1 -> topluYerlestir();
                case 2 -> tekliYerlestir();
                case 3 -> panelleriGoster();
                default -> throw new IllegalStateException("Beklenmeyen kargomat menüsü seçimi.");
            }
        });
    }

    /** İki teslimat noktasının güncel dolap panellerini gösterir. */
    void panelleriGoster() throws IOException {
        kargoYonetimi.panelleriYazdir();
    }

    /** Kargomatın bulunduğu noktadaki gönderileri birlikte yerleştirir. */
    private void topluYerlestir() throws IOException, DolapDoluException {
        String nokta = girdi.satirOku("Kargomat noktası (N1/N2)");
        List<Gonderi> yerlesenler = kargoYonetimi.grubuYerlestir(girdi.satirOku("Kurye kodu"), nokta);
        System.out.println(yerlesenler.size() + " gönderi dolaba yerleştirildi.");
        girdi.listeYaz(yerlesenler);
    }

    /** Gönderiyi seçilen noktadaki en küçük uygun boş dolaba yerleştirir. */
    private void tekliYerlestir() throws IOException, DolapDoluException {
        Gonderi gonderi = kargoYonetimi.dolabaYerlestir(girdi.satirOku("Takip numarası"));
        System.out.println("Gönderi dolaba yerleştirildi.");
        System.out.println(gonderi);
    }
}
