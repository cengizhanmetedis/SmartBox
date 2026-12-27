SmartBox - 4. Tur Geliştirme ve Devir Notu
- Geliştirici: Selman
- Çalışma dönemi: 16-20 Aralık 2026
- Çalışma dalı: selman-tur4
- Temel alınan dal: tur3-rol-konsollari (7105a62)
- Görev: Alıcı, teslimat, iade ve eş zamanlı kurye işlemleri
- Durum: Geliştirme ve temel kabul testleri tamamlandı; son kalıcılık kontrolü ve GitHub teslimi bekleniyor.
1. Görevin Amacı
Alıcının kendi hesabıyla giriş yapması, gönderilerini ve doluluk bilgilerini görmesi, teslimat noktası seçmesi ve tek kullanımlık kodla kargosunu teslim alması amaçlandı. Yaklaşan ve dolan teslim süreleri, görevli iadesi, durum özeti ve eş zamanlı kurye işlemleri mevcut SmartBox altyapısına eklendi.
2. Üçüncü Tur Devir Kabulü
- 17 Aralık 2026 tarihinde üçüncü tur kaynakları devralındı.
- N1 ve N2 noktalarına ait iki gönderi aynı kurye grubuna alındı.
- N1'deki yerleştirme sırasında N2 gönderisi NOKTA_SECILDI durumunda kaldı.
- Program yeniden açıldıktan sonra aynı kurye koduyla grup sorgulandı ve N2 yerleştirmesi tamamlandı.
- N1'de bir büyük dolap boşken iki büyük gönderinin toplu ataması reddedildi.
- İki gönderi de NOKTA_SECILDI durumunda, N1-B3 bölmesi boş kaldı.
- Sonuç: BAŞARILI.
3. Oluşturulan Sınıflar
AliciKonsolu.java (app)
- Hesap adıyla giriş ve oturum kapatma işlemlerini yönetir.
- calistir() alıcı menüsünü açar.
- kargolariListele() alıcının kendi gönderilerini gösterir.
- noktaSec() ilgili gönderiye teslimat noktası seçer.
- teslimBilgisi() ve teslimBilgisiYaz() teslim kodunu, son teslim zamanını ve süre uyarısını gösterir.
- teslimAl() takip numarası, nokta ve teslim koduyla teslim işlemini başlatır.
- Mevcut KonsolGirdisi altyapısı yeniden kullanılır.
KuryeYarisTesti.java (app)
- İki kurye grubunun son uygun dolap için eş zamanlı yarışını test eder.
- KuryeGorevi iç sınıfı Runnable arayüzünü uygular.
- gonderiHazirla() örnek gönderileri oluşturur ve N1'e yönlendirir.
- main() test verilerini hazırlar, iş parçacıklarını başlatır ve kalıcı sonuçları doğrular.
- Mevcut veri dosyası bulunan dizinde çalışmayı reddeder.
4. Düzenlenen Mevcut Sınıflar
KonsolMenu.java
- Ana menüye 9. seçenek olarak alıcı konsolu eklendi. Önceki rol ekranları ve sorgular korundu.
YonetimKonsolu.java
- 7: Yaklaşan ve dolan teslim süreleri.
- 8: Süresi dolan gönderiyi iade et.
- 9: Durum ve doluluk özeti.
- İade işlemi kullanıcı onayına bağlandı.
KargoYonetimi.java
- aliciGirisi() kayıtlı hesabı doğrular; aliciGonderileri() hesaba ait kayıtları listeler.
- aliciNoktaSec() nokta seçer; alicininGonderisi() sahiplik kontrolünü yapar.
- aliciTeslimBilgisi() teslim bilgisini ilgili alıcıya döndürür.
- aliciTeslimAl() sahiplik ve teslim kontrollerini kilitli dosya işlemi içinde yürütür.
- sureleriYazdir() yaklaşan ve dolan gönderileri listeler.
- iadeEt() kontrollü iade işlemini gerçekleştirir.
- durumOzetiYazdir() EnumMap ile durum sayılarını ve dolap panellerini gösterir.
- dolaplariYukle() yalnızca YERLESTIRILDI durumundaki gönderilerden doluluk oluşturur.
- Önceki kurye grubu, toplu yerleştirme ve gönderi yönetimi işlevleri korundu.
Durum.java
- TESLIM_EDILDI ve IADE_EDILDI durumları eklendi. Önceki üç durum korundu.
Gonderi.java
- teslimKodu alanı, getTeslimKodu() ve teslimKoduAta() eklendi.
- teslimEt() durum, nokta, süre ve kod kontrollerinden sonra teslimi tamamlar.
- iadeEt() durum, nokta ve süre kontrollerinden sonra iadeyi tamamlar.
- teslimDurumunuYukle() ve iadeDurumunuYukle() tamamlanmış kayıtları geri yükler.
- Teslim veya iade tamamlandığında kod null yapılır. Genel toString() çıktısına teslim kodu eklenmez.
TeslimatKaydi.java
- TESLIM_SURESI_GUN sabiti 3 olarak tanımlandı.
- getSonTeslimZamani() yerleştirme tarihine üç gün ekler.
- suresiDolduMu() ve suresiYaklastiMi() tarih karşılaştırmalarını yapar.
- Önceki yapıcı metotlar ve yerleştirme zamanı korundu.
DosyaIslemleri.java
- TSV biçimi 11 sütundan 12 sütuna genişletildi.
- satirOku() ve tsvSatiri() yeni durum ve teslim kodu alanını destekler.
- teslimKodlariniTamamla() eski yerleştirilmiş kayıtlara eksik teslim kodunu bir kez atar.
- yaz() yeni yerleştirmeler için eksik teslim kodlarını üretir ve kayıtları dosyaya yazar.
- Mevcut kilitli(), guncelle() ve degistir() altyapısı korundu.
5. Kullanılan Java ve OOP Kavramları
Kavram	Uygulamadaki karşılığı
Kapsülleme	private alanlar ve kontrollü durum değiştirme metotları
Enum	Durum, Boyut ve GonderiTuru
Koleksiyonlar	List, Map, EnumMap
Rastgele sayı	SecureRandom ve altı haneli teslim kodu
Tarih işlemleri	LocalDateTime, plusDays(), plusHours(), isBefore(), isAfter()
Tarih biçimlendirme	DateTimeFormatter, dd.MM.yyyy HH:mm:ss
Özel hata ve çoklu catch	DolapDoluException, GecersizKargoException ve ortak hata yönetimi
Eş zamanlılık	Thread, Runnable, synchronized, join(), CountDownLatch
Dosya işlemleri	UTF-8 TSV, FileChannel, try-with-resources ve geçici dosya
Yeniden kullanım	Önceki dolap hiyerarşisi, KargoYonetimi ve KonsolGirdisi
6. Algoritmalar ve Tasarım Kararları
Alıcı giriş sistemi
- Girilen hesap kayıtlı gönderiler üzerinden doğrulanır; yalnızca ilgili hesabın gönderileri listelenir.
- Gönderiye müdahale etmeden önce sahiplik kontrolü yapılır.
- Nokta seçimi sonrası mevcut kurye grubu altyapısı kullanılabilir.
- Bu, eğitim amaçlı hesap bazlı konsol girişidir; parola doğrulaması veya gerçek erişim yetkilendirmesi içermez.
Teslim kodu ve teslim alma sistemi
- SecureRandom ile başında sıfır bulunabilen altı haneli kod üretilir.
- Kod, ilgili gönderinin teslim işlemi için kullanılır; genel takip sorgusunda gösterilmez.
- Teslim için gönderinin YERLESTIRILDI durumunda olması, doğru alıcı, doğru nokta, geçerli süre ve doğru kod gerekir.
- Başarılı teslimde durum TESLIM_EDILDI olur ve kod geçersizleşir.
- Doluluk yalnızca YERLESTIRILDI kayıtlarından hesaplandığı için bölme yeniden kullanılabilir.
- Başarısız işlemler kalıcı güncellemeye ulaşmaz.
Süre aşımı ve iade sistemi
- Teslim süresi yerleştirme zamanından itibaren üç gün olarak belirlendi.
- Son 24 saat, yaklaşan teslim süresi olarak kabul edildi.
- Süre dolduğunda alıcı teslim işlemi yapamaz; dolap iade tamamlanana kadar dolu kalır.
- Yönetim konsolunda görevli onayıyla iade yapılır. Yanlış nokta, erken iade ve uygun olmayan durumlar reddedilir.
- Başarılı iadede durum IADE_EDILDI olur, kod geçersizleşir ve bölme boş görünür.
- Üç günlük süre, 24 saatlik uyarı sınırı ve iade menüsünün konumu bu turdaki tasarım kararlarıdır.
7. Thread ve Eş Zamanlılık Yönetimi
- N1-B1 ve N1-B2 doluyken N1-B3 için iki ayrı kurye grubu yarıştırıldı.
- KuryeGorevi implements Runnable ile iki görev, iki Thread nesnesine verildi.
- start() ile görevler başlatıldı. CountDownLatch ortak başlangıç sağladı.
- Mevcut DosyaIslemleri.kilitli() static synchronized metodu ve FileChannel kilidi kullanıldı. Okuma, uygun dolap seçimi ve yazma aynı kritik bölümde yürütüldü.
- join() ile iki görevin tamamlanması beklendi.
- Kapasitesi yetersiz kalan görev DolapDoluException ile reddedildi.
- Yarış sonrası veriler yeniden okunarak tek kazanan, tek reddedilen ve doğru dolap ataması doğrulandı.
- Test, asıl proje verilerinden ayrı boş bir geçici dizinde yürütüldü.
8. Kalıcı Veri Yönetimi
- Veri dosyası: data/gonderiler.tsv (UTF-8).
- Eski 7, 10 ve 11 sütunlu biçimler desteklenir. Yeni biçim 12 sütunludur.
- Alan sırası: takipNo, alici, aliciHesabi, firma, tur, boyut, durum, noktaNo, dolapNo, yerlestirmeZamani, kuryeKodu, teslimKodu.
- Eski yerleştirmelerin zamanı korunarak eksik kodları tamamlanır.
- Son teslim zamanı ayrı sütun yerine yerleştirme zamanından hesaplanır.
- Teslim ve iade sonrasında geçmiş yerleştirme bilgisi korunur, kod alanı boş bırakılır.
- Dosya kilitleme, geçici dosyaya yazma ve desteklendiğinde atomik değiştirme mekanizması korunur.
- Teslim kodu TSV'de açık metin tutulur; üretim ortamında ek güvenlik önlemleri gerekir.
- Yerel test verileri, IDE ayarları, ZIP arşivleri ve derleme çıktıları teslim commit'ine alınmayacaktır.
9. Proje Yönergesiyle Eşleşen Gereksinimler
4. tur gereksinimi	Kod karşılığı	Yerel kabul
Alıcı girişi ve kendi kargolarını görme	AliciKonsolu, aliciGirisi(), aliciGonderileri()	Başarılı
Doluluk ve nokta seçimi	panelleriYazdir(), aliciNoktaSec()	Panel ve sahiplik kontrolü başarılı; geçerli alıcı nokta seçimi ayrıca doğrulanacak
Tek kullanımlık kod ve son teslim zamanı	teslimKodu, TeslimatKaydi	Başarılı
Yanlış nokta/kod ve tekrar kullanımı reddetme	teslimEt()	Başarılı
Geçerli teslimde bölmeyi boşaltma	TESLIM_EDILDI, dolaplariYukle()	Başarılı
Yaklaşan ve dolan süreler, iade, özet	sureleriYazdir(), iadeEt(), durumOzetiYazdir()	Başarılı
Thread, Runnable, synchronized, join()	KuryeYarisTesti, DosyaIslemleri	Başarılı
Son kalıcılık kontrolü ve PR teslimi	TSV, GitHub	Bekliyor
10. Test Senaryoları ve Sonuçları
Alıcı giriş sistemi - 17 Aralık 2026
- selman.test hesabıyla giriş yapıldı ve yalnızca ilgili gönderi listelendi.
- Ceren'e ait gönderi listelenmedi; başka alıcının gönderisini değiştirme girişimi reddedildi.
- Kayıtlı olmayan hesapla giriş engellendi.
- Sonuç: BAŞARILI.
Teslim kodu ve teslim alma - 17 Aralık 2026
- Altı haneli teslim kodu ve üç günlük son teslim zamanı görüntülendi.
- Yanlış nokta ve doğru noktada yanlış kod reddedildi.
- Doğru nokta ve kod ile RQSKHOY08Z numaralı gönderi TESLIM_EDILDI durumuna geçti.
- N1-O1 bölmesi boşaldı. Aynı kodla tekrar teslim reddedildi.
- N1 doluluğu %33,33'ten %22,22'ye; ağ doluluğu %22,22'den %16,67'ye düştü.
- N2 doluluğu %11,11 olarak korundu.
- Sonuç: BAŞARILI.
Süre aşımı ve iade - 17/18 Aralık 2026
- Asıl projede yedi gönderi doğru sayıldı ve erken iade girişimi reddedildi.
- Ayrı geçici test dizininde TEST000101 ve TEST000102 oluşturuldu.
- TEST000101 süresi dolmuş, TEST000102 süresi yaklaşıyor olarak listelendi.
- Görevli onayıyla TEST000101 iade edildi ve IADE_EDILDI durumuna geçti.
- N1-O1 boşaldı. N1 doluluğu %0, N2 doluluğu %11,11 ve ağ doluluğu %5,56 oldu.
- Asıl proje verileri bu testte değiştirilmedi.
- Sonuç: BAŞARILI.
Thread ve eş zamanlılık - 18 Aralık 2026
- N1'de iki büyük dolap dolduruldu ve son uygun bölme B3 bırakıldı.
- İki kurye grubu eş zamanlı başlatıldı.
- Kurye 1 N1-B3'e yerleşti; Kurye 2 kapasite nedeniyle reddedildi.
- Reddedilen gönderi NOKTA_SECILDI durumunda kaldı.
- Tek başarılı ve tek reddedilen işlem görüldü; aynı dolaba iki gönderi atanmadı.
- N1 doluluğu %22,22'den %33,33'e yükseldi. N2 %0, ağ %16,67 oldu.
- Kalıcı kayıtlar yeniden okunarak sonuçlar doğrulandı.
- Konsol sonucu: YARIŞ TESTİ: BAŞARILI.
Son kalıcı veri kontrolü
- Önceki yeniden açılışta teslim edilmiş kaydın korunduğu görüldü.
- Son sürümde asıl projeyi yeniden açarak yedi gönderinin ve doluluk değerlerinin korunması ayrıca doğrulanacak.
- Beklenen: KAYITLI 1, NOKTA_SECILDI 2, YERLESTIRILDI 3, TESLIM_EDILDI 1, IADE_EDILDI 0; ağ doluluğu %16,67.
- Süresi dolmuş kodla teslimin reddedilmesi ve iade sonrası ayrı yeniden açılış testi, son yerel kabulde ayrıca doğrulanabilir.
11. Karşılaşılan Sorunlar ve Çözümleri
- Önceki turlar main dalına birleştirilmemişti. Git geçmişinde üçüncü turun ikinci tur üzerine kurulduğu doğrulandı.
- git worktree ile SmartBox-Tur4 klasörü ve selman-tur4 dalı oluşturuldu; önceki çalışma dizini korundu.
- Uzun Java kodları kopyalanırken eksik satırlar nedeniyle derleme sorunu yaşandı. Paket yapısı korunmuş ZIP dosyalarıyla doğrudan dosya aktarımı yapıldı.
- Süre aşımı testi için bilgisayar saati değiştirilmedi; geçmiş tarihli veriler ayrı geçici dizinde oluşturuldu.
- Kurye yarış testi de ayrı ve boş geçici dizinde çalıştırılarak asıl kayıtlar korundu.
12. Sonraki Tura Devir Notları
- Alıcı, teslim, iade ve eş zamanlı kurye işlevleri güncel kaynaklara eklendi.
- JDK 21 veya üstü kullanılmalıdır. Yarış testi app.KuryeYarisTesti sınıfıyla boş bir çalışma dizininde çalıştırılmalıdır.
- Önceki turların rol konsolları ve toplu yerleştirme mantığı korunmuştur.
- README.txt kullanım ve test bilgileriyle güncellenmeli; son kalıcılık kontrolü tamamlanmalıdır.
- Commit, push ve Pull Request işlemleri henüz gerçekleştirilmemiştir. PR, Cengizhan'ın incelemesine ve kabul testine sunulacaktır.
- Temiz klasörde derleme ve uçtan uca final kabulü, sonraki ekip kontrolünde gerçekleştirilmelidir.