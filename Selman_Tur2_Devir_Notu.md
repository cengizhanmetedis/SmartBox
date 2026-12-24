# SmartBox - 2. Tur Geliştirme Notları

- Geliştirici: Selman
- Tarih: 8-11 Aralık 2026
- Görev: Teslimat noktası ve dolap yönetimi

## 1. Görevin Amacı

Gönderilerin teslimat noktalarına yönlendirilmesi,
uygun dolaplara yerleştirilmesi ve dolap doluluk
durumlarının yönetilmesi.

## 2. Oluşturulan Sınıflar
### Dolap.java

- Paket: model
- Tür: Soyut sınıf (abstract class)
- Amaç: Küçük, orta ve büyük dolap türlerinin ortak
  özelliklerini tek bir sınıfta toplamak.

#### Tasarım kararları

- Kapsülleme için private alanlar kullanıldı.
- Dolap numarası ve konum bilgileri final tanımlandı.
- Konum bilgilerinde short veri tipi kullanıldı.
- Doluluk bilgisi takip numarası üzerinden kontrol edildi.
- getBoyut() metodu abstract olarak tanımlandı.
- Mevcut Boyut enum yapısı yeniden kullanıldı.
- toString() metodu override edildi.

#### Yönerge karşılığı

- Soyut sınıf
- Kapsülleme
- Kalıtım altyapısı
- Değişmez alanlar
- short veri tipi
- Metot overriding

### KucukDolap.java, OrtaDolap.java ve BuyukDolap.java

- Paket: model
- Üst sınıf: Dolap
- Amaç: Farklı boyutlardaki dolap bölmelerini temsil etmek.

#### Tasarım kararları

- extends anahtar kelimesi ile kalıtım kullanıldı.
- super() ile üst sınıfın yapıcısı çağrıldı.
- getBoyut() metodu her alt sınıfta override edildi.
- Mevcut Boyut enum yapısı yeniden kullanıldı.
- Ortak özellikler Dolap sınıfında tutularak kod
  tekrarının önüne geçildi.
- Farklı dolap türlerinin ortak Dolap referansı
  üzerinden yönetilebilmesi için altyapı oluşturuldu.

#### Yönerge karşılığı

- Kalıtım (Inheritance)
- Soyutlama (Abstraction)
- Metot overriding
- Polimorfizm altyapısı
- Kodun yeniden kullanılabilirliği

### DolapDoluException.java

- Paket: exception
- Exception sinifindan kalitim alindi.
- Checked exception olarak tanimlandi.
- Dolu dolaba kargo yerlestirilmesini engellemek
  icin kullanildi.
- Hata mesajinin ust sinifa aktarilmasinda
  super(mesaj) kullanildi.

### DolapArayuzu.java

- Paket: model
- Dolaplarin ortak davranislarini tanimlayan arayuzdur.
- getBoyut(), doluMu(), yerlestir() ve bosalt()
  metotlari tanimlandi.
- Dolap sinifi implements anahtar kelimesi ile
  bu arayuzu uygulayacak sekilde guncellendi.

### Dolap.java - Ek Gelistirmeler

- yerlestir() metodu eklendi.
- bosalt() metodu eklendi.
- Dolu bolmeye ikinci kargo yerlestirilmesi engellendi.
- Bos veya null takip numarasi kontrolu eklendi.
- Mevcut kargonun korunmasi saglandi.

#### Yönerge karşılığı

- Interface kullanimi
- implements anahtar kelimesi
- Checked exception
- throw ve throws kullanimi
- Metot overriding
- Kapsulleme

### TeslimatNoktasi.java

- Paket: model
- Amaç: Teslimat noktasındaki dolap bölmelerini
  oluşturmak, yönetmek ve görüntülemek.

#### Tasarım kararları

- Dolaplar 3x3 boyutunda iki boyutlu dizide tutuldu.
- Her noktada 3 küçük, 3 orta ve 3 büyük dolap
  oluşturuldu.
- Dolap numaraları nokta numarasıyla birleştirilerek
  benzersiz hale getirildi.
- Satır ve sütun hesabında bölme ve mod operatörü
  kullanıldı.
- Dolaplar ortak Dolap referansı üzerinden List
  koleksiyonunda yönetildi.
- Doluluk oranı float türünde hesaplandı.
- Panelde doluluk durumunu göstermek için char
  türünde X ve - karakterleri kullanıldı.
- Koleksiyonun yapısı List.copyOf() ile korundu.

#### Metotlar

- dolaplariOlustur(): Dolap nesnelerini oluşturur.
- getDolaplar(): Dolap koleksiyonunu döndürür.
- doluDolapSayisi(): Dolu bölmeleri sayar.
- toplamDolapSayisi(): Toplam bölme sayısını verir.
- doluluk(): Noktanın doluluk yüzdesini hesaplar.
- panelYazdir(): İki boyutlu konsol panelini gösterir.

#### Yönerge karşılığı

- İki boyutlu dizi
- short, char ve float veri tipleri
- Explicit casting
- Mod operatörü
- for ve for-each döngüleri
- break ve continue
- Polimorfizm
- ArrayList ve kapsülleme

### TeslimatKaydi.java

- Paket: model
- Gönderinin takip numarası, teslimat noktası,
  dolap numarası ve yerleştirme zamanı saklandı.
- Alanlar private ve final olarak tanımlandı.
- LocalDateTime ile yerleştirme zamanı tutuldu.
- Constructor overloading uygulandı.
- this(...) ile constructor zincirleme kullanıldı.
- Dosyadan eski kayıtların yüklenebilmesi için
  tarih parametreli constructor oluşturuldu.
- Gonderi sınıfındaki takip numarası doğrulaması
  yeniden kullanıldı.

### DolapYonetimi.java

- Paket: service
- Paket içi erişim seviyesinde tanımlandı.
- N1 ve N2 teslimat noktaları oluşturuldu.
- noktaBul() ile numaradan teslimat noktası bulundu.
- uygunDolapBul() ile en küçük uygun boş dolabı
  seçen algoritma geliştirildi.
- Dolu ve yetersiz boyuttaki bölmeler atlandı.
- Uygun dolap bulunamadığında DolapDoluException
  fırlatıldı.
- Aynı takip numarasının birden fazla dolaba
  yerleştirilmesi engellendi.
- yerlestir() metodu ile TeslimatKaydi oluşturuldu.
- doluluk() ve doluluk(String noktaNo) metotları
  overload edildi.
- Ağ doluluğunda double, nokta doluluğunda
  float veri tipi kullanıldı.

#### Yönerge karşılığı

- Constructor overloading
- Method overloading
- Package-private erişim
- Checked exception
- double ve float veri tipleri
- for-each, break ve continue
- Koleksiyon kullanımı
- LocalDateTime
- Kapsülleme


## 3. Düzenlenen Mevcut Sınıflar

### DosyaIslemleri.java

- Mevcut 7 sütunlu TSV yapısı 10 sütuna genişletildi.
- noktaNo, dolapNo ve yerlestirmeZamani alanları eklendi.
- Eski kayıtlarla geriye dönük uyumluluk sağlandı.
- Yeni gönderi durumlarının dosyadan okunması sağlandı.
- TeslimatKaydi nesnesinin dosyadan yeniden
  oluşturulması sağlandı.
- LocalDateTime.parse() ile tarih bilgisi geri yüklendi.
- Mevcut gönderilerin güncellenebilmesi için
  guncelle() metodu eklendi.
- UTF-8 kodlama ve göreli dosya yolu korundu.
- Dosya kilitleme ve geçici dosya altyapısı korundu.
- Başarısız güncellemelerde mevcut dosyanın
  değiştirilmemesi sağlandı.

#### Tasarım kararı

Cengizhan'ın mevcut dosya sistemi yeniden
yazılmak yerine genişletildi. Eski verilerin
kaybolmasının önüne geçildi.

#### Yönerge karşılığı

- Dosya okuma ve yazma
- Kalıcı veri yönetimi
- Tarih işlemleri
- Exception yönetimi
- Geriye dönük uyumluluk

### KargoYonetimi.java

- Gönderi yönetimi ile dolap yönetimi birleştirildi.
- noktaSec() metodu eklendi.
- dolabaYerlestir() metodu eklendi.
- Geçersiz teslimat noktaları engellendi.
- Nokta seçilmeden dolaba yerleştirme engellendi.
- Aynı gönderinin tekrar yerleştirilmesi engellendi.
- En küçük uygun boş dolap algoritması kullanıldı.
- Yerleştirme bilgileri TSV dosyasına bağlandı.
- Kalıcı kayıtlardan dolap doluluk durumlarının
  geri oluşturulması sağlandı.
- Başarısız atamalarda mevcut kayıtların
  korunması sağlandı.
- Mevcut takip numarası üretme ve sorgulama
  işlemleri korundu.

### KonsolMenu.java

- Teslimat noktası seçme işlemi eklendi.
- Otomatik dolap yerleştirme işlemi eklendi.
- Dolap panellerini gösterme işlemi eklendi.
- Menü seçim aralığı 0-5 olarak güncellendi.
- DolapDoluException hata yönetimine eklendi.
- Çoklu catch kullanıldı.
- Mevcut kayıt ve sorgulama işlemleri korundu.

#### Tasarım kararı

TSV dosyası kalıcı verinin ana kaynağı olarak
kullanıldı. Dolap doluluk durumları güncel
yerleştirme kayıtlarından oluşturuldu.

DolapYonetimi sınıfının paket içi erişim
özelliği korundu. KonsolMenu sınıfı dolap
işlemlerine KargoYonetimi üzerinden erişti.

## 4. Kullanılan Java ve OOP Kavramları

## 5. Algoritmalar ve Tasarım Kararları

## 6. Proje Yönergesiyle Eşleşen Gereksinimler

## 7. Test Senaryoları ve Sonuçları

### Teslimat noktası ve dolap paneli testi

- N1 ve N2 teslimat noktaları oluşturuldu.
- Her iki noktada 9 boş dolap görüntülendi.
- N1-K1 bölmesine örnek kargo yerleştirildi.
- N1 doluluk oranı %11,11 olarak hesaplandı.
- N2 doluluk oranı %0 olarak korundu.
- İki boyutlu panel doğru şekilde güncellendi.
- Sonuç: BAŞARILI.

### Otomatik dolap atama testi

- Test tarihi: 10 Aralık 2026, 00:11
- İlk üç orta boyutlu kargo N1-O1, N1-O2 ve
  N1-O3 dolaplarına yerleştirildi.
- Dördüncü orta boyutlu kargo N1-B1 dolabına
  otomatik olarak yerleştirildi.
- İki büyük kargo N1-B2 ve N1-B3 dolaplarına
  yerleştirildi.
- Uygun boş dolap kalmadığında
  DolapDoluException başarıyla yakalandı.
- N1 doluluğu: %66,67
- N2 doluluğu: %0,00
- Genel ağ doluluğu: %33,33
- Sonuç: BAŞARILI.

### Gönderi durum geçişi testi

- Test tarihi: 10 Aralık 2026, 00:24
- Gönderi KAYITLI durumunda oluşturuldu.
- N1 noktası seçilerek NOKTA_SECILDI durumuna geçildi.
- N2 noktasına yerleştirme girişimi reddedildi.
- Hata sonrasında gönderinin mevcut durumu korundu.
- N1-O1 dolabı ile teslimat kaydı oluşturuldu.
- Gönderi YERLESTIRILDI durumuna geçirildi.
- Yerleştirme zamanı doğru şekilde görüntülendi.
- Sonuç: BAŞARILI.

### Gerçek gönderi ve dolap entegrasyonu testi

- Test tarihi: 10 Aralık 2026
- Küçük boyutlu gerçek bir gönderi kullanıldı.
- N1 teslimat noktası seçildi.
- Gönderi otomatik olarak N1-K1 dolabına yerleştirildi.
- Gönderi YERLESTIRILDI durumuna geçirildi.
- Takip numarasıyla sorgulamada teslimat noktası,
  dolap numarası ve yerleştirme zamanı görüntülendi.
- Aynı gönderinin ikinci kez yerleştirilmesi engellendi.
- Sonuç: BAŞARILI.

### Dolu dolap kabul testi

- Test tarihi: 10 Aralık 2026
- N1 noktasına dört büyük boyutlu gönderi yönlendirildi.
- İlk gönderi N1-B1 dolabına yerleştirildi.
- İkinci gönderi N1-B2 dolabına yerleştirildi.
- Üçüncü gönderi N1-B3 dolabına yerleştirildi.
- Dördüncü gönderi için uygun boş dolap bulunamadı.
- DolapDoluException başarıyla yakalandı.
- Kullanıcıya uyarı mesajı gösterildi.
- Başarısız yerleştirme sonrasında gönderinin
  NOKTA_SECILDI durumu korundu.
- Mevcut dolaplara yeni gönderi atanmadı.
- Sonuç: BAŞARILI.

## 8. Karşılaşılan Sorunlar ve Çözümleri

## 9. Sonraki Tura Devir Notları
