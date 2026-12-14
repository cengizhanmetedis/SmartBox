# SmartBox 3. tur devir notu

## PR başlığı

3. tur kurye gruplarını ve toplu yerleştirmeyi ekle

## Değişiklikler

| İşlev | Sınıf ve metot |
|---|---|
| Dağıtım merkezi | `DagitimMerkeziKonsolu.calistir`, `KargoYonetimi.grupOlustur` ve `grubaEkle` |
| Kurye konsolu | `KuryeKonsolu.calistir`, `KargoYonetimi.grupListele` ve `gruptaSorgula` |
| Toplu yerleştirme | `KargomatKonsolu.topluYerlestir`, `KargoYonetimi.grubuYerlestir` ve mevcut `DolapYonetimi.yerlestir` |
| Yönetim | `YonetimKonsolu.calistir`, `KargoYonetimi.ara`, `duzelt` ve `sil` |
| Konsol geçişleri | `KonsolMenu.calistir` dört rol ekranını ve dört sorgu kısayolunu açar. `KonsolGirdisi.menu` menü döngüsünü ve ortak hata yönetimini yürütür. |
| Kalıcılık | `DosyaIslemleri.degistir`, `satirOku` ve `tsvSatiri`. Grup kodu, eski kayıtlar okunmaya devam edecek şekilde mevcut TSV'ye eklendi. |
| Sıralama ve gruplama | `Gonderi.compareTo` takip numarasını kullanır. `KargoYonetimi.ara` alıcı ve boyut için iki ayrı sıralama sunar. `grupla`, kurye kodlarını gönderi listeleriyle eşler. |

Başlangıç olarak Selman'ın 2. tur kaynakları kullanıldı. Bir grubun ilk başarılı toplu yerleştirmesi dağıtımın başlangıcı sayılır. Bundan önce göndermeye uygun kayıtlar eklenebilir. İlk nokta işlendikten sonra grubun diğer noktalarındaki gönderiler sırayla teslimat noktasında işlem görür.

`grubuYerlestir` aynı dosya kilidi altında güncel dolulukla geçici atamaları hesaplar. Her bölme bulunursa gönderi durumlarını değiştirir ve TSV'yi bir kez yazar. Kapasite hatasında güncelleme yazım adımına ulaşmaz.

## Kabul testleri

Temiz veri dizinlerinde gerçek konsol menüsü üzerinden çalıştırıldı. 25 Java dosyası JDK 26 ile `--release 21 -Xlint:all` kullanılarak uyarısız derlendi.

| Girdi | Gözlenen sonuç |
|---|---|
| Dört konsol, ana ekrana dönüş, hatalı seçim, form iptali ve girdi sonu | Rol ekranları kendi menüsünde kalıyor, 0 ana konsola dönüyor, girdi sonu uygulamayı kapatıyor. |
| Karışık N1/N2 grubu ve N1 kargomatı | N1'deki iki gönderi yerleşti. N2 gönderisi bekledi ve yeniden açılışta aynı kodla bulunup yalnızca N2'de yerleşti. |
| Grup dışı takip no, bilinmeyen kurye kodu, yanlış noktada tekrar | İşlemler uyarıyla reddedildi. |
| Noktası seçilmemiş veya tekrarlanan takip numarasıyla grup oluşturma | Grup işlemi reddedildi, TSV değişmedi. |
| Bir büyük bölme boşken iki büyük gönderi | İkisi de `NOKTA_SECILDI` kaldı. TSV'nin içeriği ve dolap paneli aynen korundu. |
| Arama, durum/tür/boyut/nokta filtresi ve sıralama | Beklenen kayıtlar döndü. Alıcı ve boyut sırası doğrulandı. |
| Kayıtlı gönderiyi düzeltme ve silme | Düzeltme takip numarasını korudu, silme onayla çalıştı. İptal edilen silme dosyayı değiştirmedi. Nokta seçilmiş veya yerleştirilmiş gönderi korunuyor. |
| 7 ve 10 sütunlu eski kayıtlarla yeniden açılış | Eski kayıtlar okundu. İlk başarılı değişiklikten sonra 11 sütunlu dosyada korundular. |
| İki konsolun aynı anda son uygun bölmeyi istemesi | Bir işlem kazandı, diğerinin gönderisi beklemede kaldı. |

## Selman'ın devir kabulü

README'deki **N1/N2 kabul denemesi** ile **Kapasite denemesi** bölümlerini çalıştır. Grup kodunun yeniden açılışta çalıştığını ve başarısız toplu atamada hiçbir gönderinin yerleşmediğini doğrula.

4. turun alıcı girişi, tek kullanımlık teslim kodu, süre ve iade adımları ekip planındaki sonraki devrin kapsamıdır.

