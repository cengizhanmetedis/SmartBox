package app;

import java.io.IOException;
import service.DogrulamaServisi;

/**
 * Operasyon rollerini birbirinden ayırır; demo PIN'leri ortamdan değiştirilebilir.
 */
final class RolGuvenligi {
    /**
     * Yalnızca statik rol doğrulama işlemlerine izin vermek için yapıcı dışarıya kapalıdır.
     */
    private RolGuvenligi() { }

    /**
     * Rol kodunu doğrular ve kalıcı deneme sınırını uygular.
     */
    static void giris(String rol, KonsolGirdisi girdi) throws IOException {
        String yeni = System.getenv("SMARTBOX_" + rol + "_PIN");
        // Varsayılan rol PIN'leri yerel eğitim simülasyonu içindir; ortam değişkeniyle değiştirilebilir.
        String beklenen = yeni != null && !yeni.isBlank() ? yeni : switch (rol) {
            case "YONETIM" -> "1111";
            case "DAGITIM" -> "2222";
            case "KARGO" -> "3333";
            default -> throw new IllegalArgumentException("Geçersiz rol.");
        };
        String kod = girdi.kayitSatiriOku(rol + " yetki kodu");
        DogrulamaServisi.getInstance().ilkKoduDenetle("ROL:" + rol, DogrulamaServisi.esit(beklenen, kod));
        System.out.println("Rol oturumu doğrulandı: " + rol);
    }
}
