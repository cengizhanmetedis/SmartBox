package service;

import java.io.IOException;

/**
 * Gerçek sağlayıcı ile demo gönderimini birbirinden ayıran SMS sözleşmesi.
 */
public interface SmsServisi {
    /**
     * Mesajı yalnız belirtilen telefonun kanalına iletir.
     */
    void gonder(String telefon, String mesaj) throws IOException;

    /**
     * Yerel sağlayıcıdaki eski tam numara kayıtlarını anonimleştirir.
     */
    default void telefonBilgisiniSil(String telefon) throws IOException { }

    /**
     * Kullanıcıya gösterilecek sağlayıcı adı.
     */
    String getSaglayiciAdi();

    /**
     * Gönderimin fiziksel SMS yerine simülasyon olup olmadığını bildirir.
     */
    boolean demoMu();
}
