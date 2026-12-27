package model;

import util.Telefon;
import exception.GecersizKargoException;
import java.time.LocalDate;

/**
 * Gönderilerden bağımsız kalıcı alıcı hesabı. Telefon SMS ile giriş kimliğidir.
 * Dört bileşen değişmezdir; kayıt tarihi eski dosyalarda bilinmiyorsa null olabilir.
 */
public record AliciHesabi(String hesapAdi, String ad, String telefon, LocalDate kayitTarihi) {
    /**
     * Yeni hesabı oluşturulduğu gün ile birlikte kaydeder.
     */
    public AliciHesabi(String hesapAdi, String ad, String telefon) {
        this(hesapAdi, ad, telefon, LocalDate.now());
    }

    /**
     * Hesabın kimliğini, adını ve telefonunu doğrular; geçmiş kayıt tarihini değiştirmez.
     */
    public AliciHesabi {
        hesapAdi = Gonderi.aliciHesabiDogrula(hesapAdi);
        if (hesapAdi.isEmpty()) throw new GecersizKargoException("Hesap kimliği boş olamaz.");
        ad = Gonderi.aliciDogrula(ad);
        telefon = Telefon.dogrula(telefon);
    }

    /**
     * Hesap bilgisini, telefonun tamamını göstermeden ve kayıt tarihini belirterek özetler.
     */
    @Override
    public String toString() {
        return hesapAdi + " | " + ad + " | " + Telefon.maskele(telefon)
                + " | Kayıt tarihi: " + (kayitTarihi == null ? "Bilinmiyor (eski kayıt)" : kayitTarihi);
    }
}
