package app;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import model.Durum;
import model.Gonderi;
import service.KargoYonetimi;

/** Dağıtım merkezinin kurye grubu hazırlama işlemlerini sunar. */
final class DagitimMerkeziKonsolu {
    private final KargoYonetimi kargoYonetimi;
    private final KonsolGirdisi girdi;

    /** Grup hazırlamak için ortak hizmeti ve konsol girdisini alır. */
    DagitimMerkeziKonsolu(KargoYonetimi kargoYonetimi, KonsolGirdisi girdi) {
        this.kargoYonetimi = kargoYonetimi;
        this.girdi = girdi;
    }

    /** Kullanıcı ana konsola dönene kadar grup hazırlama ekranını sunar. */
    void calistir() {
        girdi.menu("Dağıtım merkezi konsolu", "Ana konsola dön", new String[] {
                "Kurye grubu oluştur", "Kurye grubuna gönderi ekle", "Gruba uygun gönderileri listele"
        }, secim -> {
            switch (secim) {
                case 1 -> {
                    String kod = kargoYonetimi.grupOlustur(takipListesiOku());
                    System.out.println("Kurye kodu > " + kod);
                }
                case 2 -> {
                    String kod = girdi.satirOku("Kurye kodu");
                    kargoYonetimi.grubaEkle(kod, takipListesiOku());
                    System.out.println("Gönderiler gruba eklendi.");
                }
                case 3 -> grubaUygunlariListele();
                default -> throw new IllegalStateException("Beklenmeyen dağıtım menüsü seçimi.");
            }
        });
    }

    /** Noktası seçilmiş ve henüz gruba eklenmemiş gönderileri gösterir. */
    void grubaUygunlariListele() throws IOException {
        List<Gonderi> uygun = kargoYonetimi.ara("", Durum.NOKTA_SECILDI, null, null, "",
                KargoYonetimi.Siralama.TAKIP_NO);
        uygun.removeIf(gonderi -> gonderi.getKuryeKodu() != null);
        girdi.listeYaz(uygun);
    }

    /** Boşluk ve virgül ile ayrılan takip numaralarını okur. */
    private List<String> takipListesiOku() {
        String metin = girdi.satirOku("Takip numaraları (boşluk veya virgülle ayırın)").strip();
        return metin.isBlank() ? List.of() : Arrays.asList(metin.split("[,\\s]+"));
    }
}
