# SmartBox - 4. Tur Geliştirme Notları

- Geliştirici: Selman
- Çalışma dönemi: 16-20 Aralık 2026
- Görev: Alıcı, teslimat ve iade sistemi

## 1. Görevin Amacı

Alıcı hesabıyla gönderilerin yönetilmesi,
tek kullanımlık teslim koduyla kargoların
teslim alınması, teslim sürelerinin kontrolü
ve iade işlemlerinin gerçekleştirilmesi.

Eş zamanlı işlemlerde dolap güvenliğinin
sağlanması ve mevcut kalıcı veri sisteminin
yeni özelliklerle uyumlu hale getirilmesi.

## 2. Üçüncü Tur Devir Kabulü

- Test tarihi: 17 Aralık 2026
- Üçüncü tur kaynak kodları devralındı.
- N1/N2 ayrımı başarıyla test edildi.
- Kurye grubu oluşturuldu.
- Yeniden açılışta kurye kodu korundu.
- N1 ve N2 noktalarında toplu yerleştirme yapıldı.
- Yetersiz kapasitede toplu yerleştirme reddedildi.
- N1-B3 bölmesi boş kaldı.
- İki gönderinin NOKTA_SECILDI durumu korundu.
- Başarısız toplu atamada doluluk değişmedi.
- Sonuç: BAŞARILI.

## 3. Oluşturulan Sınıflar

### AliciKonsolu.java

- Paket: app
- Alıcı hesabıyla giriş sistemi oluşturuldu.
- Alıcıya özel konsol menüsü eklendi.
- Alıcının kendi gönderilerini listelemesi sağlandı.
- Dolap panellerini görüntüleme işlemi eklendi.
- Alıcıya özel teslimat noktası seçimi eklendi.
- Teslim kodunu görüntüleme işlemi eklendi.
- Son teslim zamanını görüntüleme işlemi eklendi.
- Kargoyu teslim alma işlemi eklendi.
- Mevcut KonsolGirdisi altyapısı yeniden kullanıldı.
- Oturumu kapatma işlemi eklendi.

## 4. Düzenlenen Mevcut Sınıflar

### KonsolMenu.java

- Ana menüye 9. seçenek olarak alıcı konsolu eklendi.
- Önceki rol konsolları korundu.
- Mevcut menü geçişleri korundu.

### KargoYonetimi.java

- aliciGirisi() metodu eklendi.
- aliciGonderileri() metodu eklendi.
- aliciNoktaSec() metodu eklendi.
- alicininGonderisi() sahiplik kontrolü eklendi.
- Hesap bilgilerinde tam eşleşme kullanıldı.
- Başka alıcıya ait gönderilerin değiştirilmesi engellendi.
- Sahiplik kontrolü ve kayıt güncellemesi aynı
  dosya işlemi içerisinde gerçekleştirildi.
- Teslim kodu doğrulama işlemleri eklendi.
- Teslimat noktası kontrolü eklendi.
- Teslim süresi kontrolü eklendi.
- Teslim edilen gönderinin dolabının yeniden
  kullanılabilmesi sağlandı.
- Önceki kurye grubu ve toplu yerleştirme
  işlemleri korundu.

### Durum.java

- Önceki gönderi durumları korundu.
- TESLIM_EDILDI durumu eklendi.
- Gönderinin teslim sürecinin enum üzerinden
  takip edilmesi sağlandı.

### Gonderi.java

- Teslim kodu bilgisi eklendi.
- Kontrollü teslim işlemi eklendi.
- Yanlış teslim kodu kontrolü eklendi.
- Yanlış teslimat noktası kontrolü eklendi.
- Teslim süresi kontrolü eklendi.
- Başarılı teslim sonrasında kodun tekrar
  kullanılabilmesi engellendi.

### TeslimatKaydi.java

- Son teslim zamanı hesaplama işlemi eklendi.
- Teslim süresinin kontrol edilmesi sağlandı.
- Mevcut yerleştirme zamanı bilgisi korundu.

### DosyaIslemleri.java

- Teslim kodunun kalıcı olarak saklanması sağlandı.
- Yeni gönderi durumlarının okunması ve
  yazılması için veri sistemi genişletildi.
- Önceki TSV kayıtlarıyla uyumluluk korundu.
- Mevcut dosya kilitleme altyapısı korundu.

## 5. Kullanılan Java ve OOP Kavramları

- Kapsülleme (Encapsulation)
- Enum kullanımı
- Koleksiyonlar ve List kullanımı
- SecureRandom
- LocalDateTime
- DateTimeFormatter
- Exception yönetimi
- Metotlar üzerinden kontrollü durum geçişleri
- Sınıflar arasında görev dağılımı
- Dosya okuma ve yazma
- Kodun yeniden kullanılabilirliği

## 6. Algoritmalar ve Tasarım Kararları

### Alıcı giriş sistemi

- Alıcı hesabının sistemde kayıtlı olup olmadığı
  kontrol edildi.
- Sadece giriş yapılan hesaba ait gönderilerin
  listelenmesi sağlandı.
- Gönderi üzerinde işlem yapılmadan önce
  sahiplik kontrolü gerçekleştirildi.
- Başka alıcılara ait gönderilerin değiştirilmesi
  engellendi.
- Alıcı hesabıyla giriş, eğitim amaçlı hesap bazlı
  konsol girişidir; parola doğrulaması içermez.

### Teslim kodu ve teslim alma sistemi

- SecureRandom ile 6 haneli teslim kodu üretildi.
- TESLIM_EDILDI durumu eklendi.
- LocalDateTime ve plusDays() ile son teslim
  zamanı hesaplandı.
- DateTimeFormatter ile tarih biçimlendirmesi yapıldı.
- Yanlış teslimat noktası ve yanlış kod kontrolleri eklendi.
- Teslim süresi dolmuş gönderinin teslim alınması engellendi.
- Başarılı teslimden sonra kod geçersiz hale getirildi.
- Teslim edilen gönderinin dolabı yeniden
  kullanılabilir hale getirildi.
- Kod ve durum değişiklikleri kilitli dosya işlemi
  içerisinde gerçekleştirildi.

#### Tasarım kararları

- Teslim süresi 3 gün olarak belirlendi.
- Teslim kodu genel gönderi sorgularında gösterilmedi.
- Teslim kodu ilgili alıcı konsolunda görüntülendi.
- Başarısız teslim işlemlerinde mevcut gönderinin
  ve dolabın durumunun korunması hedeflendi.

### Süre aşımı ve iade sistemi

Durum: 3. aşama kod paketi hazırlandı.
Yerel kabul testleri henüz tamamlanmadı.

- IADE_EDILDI durumunun eklenmesi.
- LocalDateTime ile teslim sürelerinin karşılaştırılması.
- Son 24 saat için yaklaşan süre uyarısı.
- Yaklaşan ve dolan gönderilerin ayrı listelenmesi.
- Süresi dolmamış gönderinin iadesinin engellenmesi.
- Yanlış noktada iade yapılmasının engellenmesi.
- Görevli onayıyla iade işleminin gerçekleştirilmesi.
- İade sonrasında teslim kodunun geçersiz hale gelmesi.
- İade edilen gönderinin dolabının boşaltılması.
- EnumMap ile gönderi durumlarının sayılması.
- Durum ve doluluk özetinin oluşturulması.
- İade durumunun TSV dosyasına entegre edilmesi.
- Mevcut 12 sütunlu veri yapısının korunması.

#### Tasarım kararları

- Yaklaşan süre sınırı 24 saat olarak belirlendi.
- Süresi dolan gönderi, görevli iadeyi tamamlayana
  kadar dolabı işgal etmeye devam eder.
- İade işlemleri yönetim konsoluna eklenir.

## 7. Thread ve Eş Zamanlılık Yönetimi

Henüz tamamlanmadı.

## 8. Kalıcı Veri Yönetimi

- Mevcut TSV veri sistemi genişletildi.
- 7, 10 ve 11 sütunlu eski kayıtların
  desteklenmesi korundu.
- Yeni kayıt biçimi 12 sütunlu olarak düzenlendi.
- Teslim kodunun dosyada saklanması sağlandı.
- Teslim edilen gönderilerin doluluk hesabına
  dahil edilmemesi sağlandı.
- UTF-8 kodlama altyapısı korundu.
- Mevcut dosya kilitleme sistemi yeniden kullanıldı.
- Önceki turdaki kurye kodu ve grup bilgileri korundu.
- Son teslim zamanı yerleştirme zamanı üzerinden hesaplandı.

## 9. Proje Yönergesiyle Eşleşen Gereksinimler

### Tamamlanan ve test edilen işlevler

- Alıcı hesabıyla giriş
- Alıcıya özel gönderi listeleme
- Gönderi sahipliği kontrolü
- Alıcıya özel teslimat noktası seçme altyapısı
- Tek kullanımlık teslim kodu
- Son teslim zamanı
- Yanlış nokta kontrolü
- Yanlış teslim kodu kontrolü
- Kargoyu teslim alma
- Teslim sonrasında dolabın boşaltılması
- Teslim kodunun tekrar kullanımının engellenmesi

### Tamamlanacak veya kabul testi yapılacak işlevler

- Yaklaşan teslim sürelerinin listelenmesi
- Süre aşımı kontrolü
- İade işlemleri
- Durum ve doluluk özeti
- Thread
- Runnable
- synchronized
- join()
- Son kalıcı veri ve yeniden açılış testleri

## 10. Test Senaryoları ve Sonuçları

### Alıcı giriş sistemi - Test sonuçları

- Test tarihi: 17 Aralık 2026
- Geçerli alıcı hesabıyla giriş yapıldı.
- selman.test hesabı kullanıldı.
- Yalnızca ilgili alıcıya ait gönderiler listelendi.
- Ceren'e ait gönderi Selman'ın listesinde görünmedi.
- Başka alıcıya ait gönderinin değiştirilmesi engellendi.
- Kayıtlı olmayan hesapla giriş reddedildi.
- Sonuç: BAŞARILI.

### Teslim kodu ve teslim alma testi

- Altı haneli teslim kodu başarıyla üretildi.
- Son teslim zamanı 3 gün sonrası olarak hesaplandı.
- Yanlış teslimat noktası reddedildi.
- Yanlış teslim kodu reddedildi.
- Doğru nokta ve doğru kod ile teslim gerçekleştirildi.
- Gönderi TESLIM_EDILDI durumuna geçti.
- N1-O1 dolabı boşaltıldı.
- N1 doluluğu %33,33'ten %22,22'ye düştü.
- N2 doluluğu %11,11 olarak korundu.
- Ağ doluluğu %22,22'den %16,67'ye düştü.
- Kullanılmış teslim koduyla tekrar teslim engellendi.
- Diğer gönderilerin dolapları etkilenmedi.
- Sonuç: BAŞARILI.

### Süre aşımı ve iade testi

Henüz yerel kabul testi yapılmadı.

### Thread ve eş zamanlılık testi

Henüz gerçekleştirilmedi.

## 11. Karşılaşılan Sorunlar ve Çözümleri

### Git çalışma ortamı

- İkinci ve üçüncü tur branch'lerinin henüz
  main dalına birleştirilmediği görüldü.
- Üçüncü turun ikinci tur commit'i üzerine
  geliştirildiği Git geçmişinden doğrulandı.
- git worktree kullanılarak yeni bir çalışma
  klasörü oluşturuldu.
- SmartBox-Tur4 klasöründe selman-tur4
  branch'i üzerinden geliştirme başlatıldı.
- Önceki yerel çalışmalar korundu.

### Kaynak kodu kopyalama sorunu

- Uzun Java kodlarının kopyalanması sırasında
  eksik satırlar nedeniyle derleme hataları oluştu.
- Kaynak kodları ZIP dosyası içerisinde
  paket yapısına uygun şekilde hazırlandı.
- Java dosyaları doğrudan proje klasörüne aktarıldı.
- IntelliJ üzerinden yeniden derleme gerçekleştirildi.
- Alıcı konsolunun çalıştığı doğrulandı.

## 12. Sonraki Tura Devir Notları

Dördüncü turun kalan geliştirme ve kabul testleri
tamamlandıktan sonra doldurulacaktır.