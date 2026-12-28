package exception;

/**
 * Uygun boş dolap bulunamadığında oluşan özel hata.
 */
public class DolapDoluException extends Exception {

    private static final long serialVersionUID = 1L;

    /**
     * Uygun bölme bulunamadığını kullanıcıya açıklayan mesajı alır.
     */
    public DolapDoluException(String mesaj) {
        super(mesaj);
    }
}