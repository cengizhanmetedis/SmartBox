package app;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;
import service.KargoYonetimi;

/**
 * SmartBox konsol uygulamasının giriş noktası.
 */
public final class Main {
    /**
     * Uygulama statik main metoduyla başladığından Main sınıfının yapıcısı dışarıya kapalıdır.
     */
    private Main() { }

    /**
     * TSV kayıtlarını yükler ve menüyü açar.
     */
    public static void main(String[] args) {
        KargoYonetimi kargoYonetimi = KargoYonetimi.getInstance();
        try (Scanner girdi = new Scanner(System.in, StandardCharsets.UTF_8)) {
            long kayitSayisi = kargoYonetimi.kayitlariYukle();
            System.out.println("SmartBox | Gönderi ve dağıtım yönetimi");
            System.out.println("Demo SMS modu: gerçek SMS gönderilmez. Görevli kodları yapılandırılabilir.");
            System.out.println("Her menüde 0 geri/çıkış; işlemlerde :iptal komutu kullanılabilir.");
            System.out.println("Yüklenen kayıt sayısı > " + kayitSayisi);
            new KonsolMenu(kargoYonetimi, girdi).calistir();
        } catch (IOException hata) {
            System.err.println("SmartBox başlatılamadı — " + hata.getMessage());
            System.exit(1);
        }
    }
}
