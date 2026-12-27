package app;

import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.List;
import model.Durum;
import model.Gonderi;
import service.KargoYonetimi;

/**
 * Dağıtım merkezinin kurye grubu hazırlama işlemlerini sunar.
 */
final class DagitimMerkeziKonsolu {
    private final KargoYonetimi kargoYonetimi;
    private final KonsolGirdisi girdi;

    /**
     * Grup hazırlamak için ortak hizmeti ve konsol girdisini alır.
     */
    DagitimMerkeziKonsolu(KargoYonetimi kargoYonetimi, KonsolGirdisi girdi) {
        this.kargoYonetimi = kargoYonetimi;
        this.girdi = girdi;
    }

    /**
     * Kullanıcı ana konsola dönene kadar grup hazırlama ekranını sunar.
     */
    void calistir() {
        girdi.menu("Dağıtım merkezi konsolu", "Ana konsola dön", new String[] {
                "Kurye grubu oluştur (elle)", "Kurye grubuna gönderi ekle", "Gruba uygun gönderileri listele",
                "Bölgelere göre otomatik kuryeye ata", "Aktif kurye atamalarını listele",
                "Kurye atamasını geri al"
        }, secim -> {
            switch (secim) {
                case 1 -> {
                    String kod = kargoYonetimi.grupOlustur(takipListesiOku());
                    System.out.println("Kurye kodu > " + kod);
                }
                case 2 -> {
                    String kod = girdi.kayitSatiriOku("Kurye kodu");
                    kargoYonetimi.grubaEkle(kod, takipListesiOku());
                    System.out.println("Gönderiler gruba eklendi.");
                }
                case 3 -> grubaUygunlariListele();
                case 4 -> girdi.otomatikAtamaYaz(kargoYonetimi.otomatikKuryeAta());
                case 5 -> girdi.kuryeAtamalariYaz(kargoYonetimi.aktifKuryeAtamalari());
                case 6 -> girdi.kuryeAtamasiniGeriAl(kargoYonetimi);
                default -> throw new IllegalStateException("Beklenmeyen dağıtım menüsü seçimi.");
            }
        });
    }

    /**
     * Noktası seçilmiş ve henüz gruba eklenmemiş gönderileri gösterir.
     */
    void grubaUygunlariListele() throws IOException {
        girdi.operasyonListeYaz(uygunlar());
    }

    /**
     * Gruba alınmamış gönderileri aciliyet sırasına göre hazırlar.
     */
    private List<Gonderi> uygunlar() throws IOException {
        List<Gonderi> uygun = new ArrayList<>(kargoYonetimi.ara("", Durum.NOKTA_SECILDI, null, null, "", KargoYonetimi.Siralama.ONCELIK));
        uygun.removeIf(gonderi -> gonderi.getKuryeKodu() != null);
        return uygun;
    }

    /**
     * Boşluk ve virgül ile ayrılan takip numaralarını okur.
     */
    private List<String> takipListesiOku() throws IOException {
        List<Gonderi> adaylar=uygunlar();
        if(adaylar.isEmpty()) throw new exception.GecersizKargoException("Gruba uygun gönderi yok.");
        for(int i=0;i<adaylar.size();i++) System.out.println((i+1)+". "+adaylar.get(i).operasyonOzeti());
        String deger=girdi.kayitSatiriOku("Liste numaraları veya takip numaraları (virgül/boşluk; 0: İptal)").strip();
        if(deger.equals("0")) throw new KonsolGirdisi.IslemIptal();
        Set<String> secilen=new LinkedHashSet<>();
        for(String parca:deger.split("[,\\s]+")) {
            String takip;
            if(parca.matches("[0-9]+")) {
                try {
                    int i=Integer.parseInt(parca);
                    if(i<1||i>adaylar.size()) throw new NumberFormatException();
                    takip=adaylar.get(i-1).getTakipNo();
                } catch(NumberFormatException hata) { throw new exception.GecersizKargoException("Geçersiz liste numarası."); }
            } else takip=Gonderi.takipNoDogrula(parca);
            if(!secilen.add(takip)) throw new exception.GecersizKargoException("Aynı gönderi iki kez seçilemez.");
        }
        return new ArrayList<>(secilen);
    }
}
