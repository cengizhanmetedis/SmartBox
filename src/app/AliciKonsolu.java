package app;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import model.Durum;
import exception.DolapDoluException;
import model.Gonderi;
import service.KargoYonetimi;

/** Alıcının kendi gönderileriyle işlem yaptığı konsol. */
final class AliciKonsolu {
    private final KargoYonetimi kargoYonetimi;
    private final KonsolGirdisi girdi;

    AliciKonsolu(KargoYonetimi kargoYonetimi, KonsolGirdisi girdi) {
        this.kargoYonetimi = kargoYonetimi;
        this.girdi = girdi;
    }

    /** Hesap adıyla giriş yapar; çıkışta oturum sona erer. */
    void calistir() throws IOException {
        String hesap = kargoYonetimi.aliciGirisi(
                girdi.metinOku("Alıcı hesabı", Gonderi::aliciHesabiDogrula));
        System.out.println("Alıcı girişi başarılı: " + hesap);
        girdi.menu("Alıcı konsolu | " + hesap, "Oturumu kapat", new String[] {
                "Kargolarımı listele", "Dolap panellerini göster", "Teslimat noktası seç",
                "Teslim kodu ve son teslim zamanı", "Kargomu teslim al"
        }, secim -> {
            switch (secim) {
                case 1 -> kargolariListele(hesap);
                case 2 -> kargoYonetimi.panelleriYazdir();
                case 3 -> noktaSec(hesap);
                case 4 -> teslimBilgisi(hesap);
                case 5 -> teslimAl(hesap);
                default -> throw new IllegalStateException("Beklenmeyen alıcı menüsü seçimi.");
            }
        });
    }

    private void kargolariListele(String hesap) throws IOException {
        for (Gonderi gonderi : kargoYonetimi.aliciGonderileri(hesap)) {
            System.out.println(gonderi);
            if (gonderi.getDurum() == Durum.YERLESTIRILDI) teslimBilgisiYaz(gonderi);
        }
    }

    private void teslimBilgisiYaz(Gonderi gonderi) {
        var kayit = gonderi.getTeslimatKaydi();
        System.out.println("Son teslim zamanı: " + kayit.getSonTeslimZamani()
                .format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss")));
        if (kayit.suresiDolduMu(LocalDateTime.now())) {
            System.out.println("Teslim süresi dolmuş.");
        } else {
            if (kayit.suresiYaklastiMi(LocalDateTime.now())) {
                System.out.println("Uyarı — Son teslim zamanına 24 saat veya daha az kaldı.");
            }
            System.out.println("Teslim kodu: " + gonderi.getTeslimKodu());
        }
    }

    private void teslimBilgisi(String hesap) throws IOException {
        String takip = girdi.metinOku("Takip numarası", Gonderi::takipNoDogrula);
        teslimBilgisiYaz(kargoYonetimi.aliciTeslimBilgisi(hesap, takip));
    }

    private void teslimAl(String hesap) throws IOException, DolapDoluException {
        String takip = girdi.metinOku("Takip numarası", Gonderi::takipNoDogrula);
        String nokta = girdi.kayitSatiriOku("Kargomat noktası (N1/N2)");
        String kod = girdi.kayitSatiriOku("Teslim kodu");
        Gonderi gonderi = kargoYonetimi.aliciTeslimAl(hesap, takip, nokta, kod);
        System.out.println("Gönderi teslim edildi. Dolap boşaltıldı.");
        System.out.println(gonderi);
    }

    private void noktaSec(String hesap) throws IOException, DolapDoluException {
        String takipNo = girdi.metinOku("Takip numarası", Gonderi::takipNoDogrula);
        String nokta = girdi.kayitSatiriOku("Teslimat noktası (N1/N2)");
        Gonderi gonderi = kargoYonetimi.aliciNoktaSec(hesap, takipNo, nokta);
        System.out.println("Teslimat noktası seçildi.");
        System.out.println(gonderi);
    }
}
