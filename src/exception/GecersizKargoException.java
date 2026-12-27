package exception;

/**
 * Gönderi alanı veya menü seçimi geçersiz olduğunda kullanıcıya açıklama taşır.
 */
public final class GecersizKargoException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    /**
     * Kullanıcıya gösterilecek açıklamayı alır.
     */
    public GecersizKargoException(String mesaj) {
        super(mesaj);
    }
}
