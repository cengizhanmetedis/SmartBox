package repository;

import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import model.Gonderi;

/**
 * Gönderi tipine sınırlandırılmış, takip numarasıyla erişilen geçici kayıt deposu.
 * Dosya yükleyicisi her okumada yeni depo kurar; kalıcı verinin tek kaynağı TSV'dir.
 */
public final class GenericDepo<T extends Gonderi> {
    private final Map<String, T> kayitlar = new LinkedHashMap<>();
    private final Set<T> kimlikler = new HashSet<>();

    /**
     * Gönderiyi, eşitlik ve hashCode tabanlı HashSet denetimiyle bir kez ekler.
     * LinkedHashMap ise takip numarasıyla erişimi ve dosya sırasını korur.
     */
    public boolean ekle(T gonderi) {
        Objects.requireNonNull(gonderi, "Gönderi boş olamaz.");
        if (!kimlikler.add(gonderi)) {
            return false;
        }
        kayitlar.put(gonderi.getTakipNo(), gonderi);
        return true;
    }

    /**
     * Depodaki kayıtları bağımsız ve sıralı bir haritaya aktarır.
     */
    public Map<String, T> kopya() {
        return new LinkedHashMap<>(kayitlar);
    }
}
