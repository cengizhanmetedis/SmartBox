package app;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;
import service.KargoYonetimi;

/** SmartBox konsol uygulamasının giriş noktası. */
public final class Main {
    /** Giriş sınıfından nesne oluşturulmaz. */
    private Main() { }

    /** TSV kayıtlarını yükler ve menüyü açar. */
    public static void main(String[] args) {
        KargoYonetimi kargoYonetimi = new KargoYonetimi();
        try (Scanner girdi = new Scanner(System.in, StandardCharsets.UTF_8)) {
            int kayitSayisi = kargoYonetimi.kayitlariYukle();
            System.out.println("SmartBox | Gönderi ve dağıtım yönetimi");
            System.out.println("Yüklenen kayıt sayısı > " + kayitSayisi);
            new KonsolMenu(kargoYonetimi, girdi).calistir();
        } catch (IOException hata) {
            System.err.println("SmartBox başlatılamadı — " + hata.getMessage());
            System.exit(1);
        }
    }
}
