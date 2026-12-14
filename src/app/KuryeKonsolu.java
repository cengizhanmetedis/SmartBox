package app;

import java.io.IOException;
import service.KargoYonetimi;

/** Kuryenin grup koduyla gerçekleştirdiği sorguları sunar. */
final class KuryeKonsolu {
    private final KargoYonetimi kargoYonetimi;
    private final KonsolGirdisi girdi;

    /** Kurye sorguları için ortak hizmeti ve konsol girdisini alır. */
    KuryeKonsolu(KargoYonetimi kargoYonetimi, KonsolGirdisi girdi) {
        this.kargoYonetimi = kargoYonetimi;
        this.girdi = girdi;
    }

    /** Kullanıcı ana konsola dönene kadar kurye sorgularını sunar. */
    void calistir() {
        girdi.menu("Kurye konsolu", "Ana konsola dön", new String[] {
                "Grup gönderilerini listele", "Grupta takip numarasıyla sorgula"
        }, secim -> {
            switch (secim) {
                case 1 -> grupListele();
                case 2 -> System.out.println(kargoYonetimi.gruptaSorgula(
                        girdi.satirOku("Kurye kodu"), girdi.satirOku("Takip numarası")));
                default -> throw new IllegalStateException("Beklenmeyen kurye menüsü seçimi.");
            }
        });
    }

    /** Kodla eşleşen grubun gönderilerini gösterir. */
    void grupListele() throws IOException {
        girdi.listeYaz(kargoYonetimi.grupListele(girdi.satirOku("Kurye kodu")));
    }
}

