package app;

import exception.DolapDoluException;
import exception.GecersizKargoException;
import java.io.IOException;
import java.util.List;
import model.Gonderi;
import service.KargoYonetimi;

/**
 * Kargomatın tüm işlemlerini seçilen fiziksel nokta ile sınırlar.
 */
final class KargomatKonsolu {
    private final KargoYonetimi kargoYonetimi;
    private final KonsolGirdisi girdi;

    /**
     * Kargomat işlemleri için ortak kargo hizmetini ve konsol girdisini alır.
     */
    KargomatKonsolu(KargoYonetimi kargoYonetimi, KonsolGirdisi girdi) {
        this.kargoYonetimi=kargoYonetimi; this.girdi=girdi;
    }

    /**
     * Fiziksel nokta oturum boyunca sabit kalır.
     */
    void calistir() throws IOException {
        String tanimli = System.getenv("SMARTBOX_KARGOMAT_NOKTA");
        String nokta;
        if (tanimli == null || tanimli.isBlank()) nokta=girdi.noktaOku();
        else nokta=model.Istasyon.dogrula(tanimli);
        girdi.menu("Kargomat | "+nokta, "Ana konsola dön", new String[]{
                "Kurye grubunu toplu yerleştir", "Grupsuz gönderiyi tekli yerleştir (görevli)",
                "Bu noktanın dolap paneli", "Kargomu teslim al (iki aşamalı)", "Dolapların metinsel görünümü"
        }, secim -> {
            switch(secim) {
                case 1 -> topluYerlestir(nokta);
                case 2 -> { RolGuvenligi.giris("YONETIM",girdi); tekliYerlestir(nokta); }
                case 3 -> kargoYonetimi.panelleriYazdir(nokta);
                case 4 -> teslimAl(nokta);
                case 5 -> kargoYonetimi.metinPanelYazdir(nokta);
                default -> throw new IllegalStateException("Beklenmeyen kargomat seçimi.");
            }
        });
    }

    /**
     * Teslimat ağındaki istasyonların dolap panellerini kullanıcı yetkisi gerektirmeden gösterir.
     */
    void panelleriGoster() throws IOException { kargoYonetimi.panelleriYazdir(); }

    /**
     * Kurye koduyla yalnız oturumun noktasındaki gönderileri işler.
     */
    private void topluYerlestir(String nokta) throws IOException, DolapDoluException {
        List<Gonderi> yerlesenler=kargoYonetimi.grubuYerlestir(girdi.kayitSatiriOku("Kurye kodu"),nokta);
        System.out.println(yerlesenler.size()+" gönderi dolaba yerleştirildi.");
        girdi.operasyonListeYaz(yerlesenler);
    }

    /**
     * Görevli tekli yerleştirme, diğer noktalara geçemez.
     */
    private void tekliYerlestir(String nokta) throws IOException, DolapDoluException {
        Gonderi g=kargoYonetimi.dolabaYerlestir(girdi.kayitSatiriOku("Takip numarası"),nokta);
        System.out.println("Gönderi dolaba yerleştirildi: "+g.operasyonOzeti());
    }

    /**
     * Doğru istasyon ve ilk teslim kodundan sonra SMS doğrulamasını ister; iki aşama da başarılıysa
     * teslim işlemini tamamlar.
     */
    private void teslimAl(String nokta) throws IOException, DolapDoluException {
        String takip=girdi.metinOku("Takip numarası",Gonderi::takipNoDogrula);
        String ilk=girdi.kayitSatiriOku("İlk teslim kodu");
        KargoYonetimi.TeslimOturumu oturum=kargoYonetimi.teslimBaslat(takip,nokta,ilk);
        System.out.println("İlk kod doğru. Dolap henüz açılmadı.");
        girdi.smsBilgisi(oturum.maskeliTelefon());
        for(int i=0;i<3;i++) {
            String sms=girdi.kayitSatiriOku("İkinci SMS doğrulama kodu");
            try {
                Gonderi g=kargoYonetimi.teslimTamamla(oturum,sms);
                System.out.println("Teslim başarılı. "+g.getTeslimatKaydi().getDolapNo()+" bölmesi boşaltıldı.");
                return;
            } catch(GecersizKargoException hata) {
                System.out.println("Uyarı — "+hata.getMessage());
                if(i==2 || hata.getMessage().contains("süresi") || hata.getMessage().contains("kilitli")) throw hata;
            }
        }
    }
}
