# SmartBox 7 Aralık devir notu

## Teslim kapsamı

| Gereksinim | Kod | Sonuç |
|---|---|---|
| Paket ve evrak kaydı, boyut ve alıcı hesabı | `Gonderi`, `Paket`, `Evrak`, `KonsolMenu.kaydet` | İki tür de nokta seçmeden `KAYITLI` olarak oluşturuldu. |
| Alıcı, firma, hesap, tür ve boyut doğrulaması | `Gonderi` setter'ları ve `KonsolMenu.sayiOku` | Geçersiz metin ve sayı girdilerinde sadece ilgili alan yeniden soruldu. Yarım girişler TSV'yi değiştirmedi. |
| Benzersiz ve harf-rakam içeren takip numarası | `KargoYonetimi.yeniTakipNo` ve `DosyaIslemleri.kaydet` | Her numarada harf ve rakam bulundu. Aynı numara ikinci kez kaydedilemez. |
| TSV ve yeniden açılışta sorgu | `DosyaIslemleri.yukle`, `KargoYonetimi.sorgula` ve `README.txt` | Paket ve evrak yeniden açılışta aynı bilgilerle bulundu. Küçük harfle sorgu da çalıştı. |

## Kayıt formuna eklenenler

| Ekleme | Kod | Doğrulama |
|---|---|---|
| Kayıt özeti ve onay | `KonsolMenu.ozetGoster` ve `KonsolMenu.kaydet` | Alıcı, hesap, firma, tür ve boyut özette görüldü. Takip numarası 1 ile onaylandıktan sonra gösterildi. |
| Alanı yeniden sorma | `KonsolMenu.metinOku` ve `Gonderi` doğrulama metotları | Boş alıcı adı, geçersiz hesap ve sekmeli firma adı aynı alanda düzeltildi. Model ve form aynı kuralları uyguluyor. |
| Formdan vazgeçme | `KonsolMenu.kayitSatiriOku` | Altı adımın her birinde `:iptal` çalıştı. Özette 0 ile vazgeçmek ve onaydan önce girdinin kapanması da TSV'yi değiştirmedi. |

## Test çıktısı

Java 21 hedefiyle 11 Java dosyası uyarısız derlendi. Aşağıdaki iki satır,
program kapatılıp yeniden açıldıktan sonra yönetim menüsündeki sorguda görüldü.

```text
0WE4SN8LM0 | Deniz Kaya | deniz.kaya | Örnek Kargo | PAKET | ORTA | KAYITLI
8DN97O3VWH | Ece Demir | ece | İkinci Firma | EVRAK | BUYUK | KAYITLI
```

Takip numaraları her kayıtta yeniden üretilir. Bilinmeyen numara uyarı verdi.
Bozuk TSV başlığında uygulama hata vererek durdu ve dosya içeriği korundu.
Aynı klasörde sekiz konsol eşzamanlı kayıt yaptığında sekiz kaydın tamamı
farklı takip numaralarıyla dosyaya yazıldı.

## Teknik not

Kayıt verisi `data/gonderiler.tsv` dosyasında UTF-8 olarak tutulur.
`DosyaIslemleri`, mevcut kayıtları kilit altında okuyup yeni dosyayı tüm
satırlar yazıldıktan sonra devreye alır. Takip numarası, değiştirilmediği için
gönderinin eşitlik ve karma değerinde kullanılır. Alıcı hesabı, bu turda kayıt
satırına yazılan ve küçük harfe çevrilen kullanıcı adıdır.

Selman, `README.txt` içindeki kayıt, çıkış, yeniden açılış ve sorgu adımlarını
takip ederek kendi kabul çıktısını alabilir.
