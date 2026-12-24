SMARTBOX - Akıllı Kargo Teslimat & Dolap Yönetim Sistemi

BMT-209 Nesne Tabanlı Programlama | 2026-2027 Güz | 2. Şube

Gazi Üniversitesi, Teknoloji Fakültesi, Bilgisayar Mühendisliği

1. PROJE HAKKINDA

SmartBox, kargo alıcısı, kargo firması, dağıtım merkezi, kurye ve kargomat

işlemlerinin canlandırıldığı Java konsol uygulamasıdır. 12 temsilî bölge,

bölge başına 2 istasyon ve istasyon başına 9 bölme (3 küçük, 3 orta, 3 büyük)

bulunur. Toplam 24 istasyon ve 216 bölme vardır.

Gerçek dolap donanımı, kargo API'si veya SMS sağlayıcısı/operatörü kullanılmaz.

2. GEREKSİNİMLER

• JDK 21 veya üzeri (JRE tek başına derleme için yeterli değildir).

• IntelliJ IDEA veya bir terminal.

• Harici Java kütüphanesi, internet veya veritabanı gerekmez.

• 24.12.2026 tarihinde OpenJDK 26.0.1 ile --release 21 kullanılarak

derlendi ve JDK 26 üzerinde çalıştırıldı.

3. DERLEME VE ÇALIŞTIRMA

Tüm komutları SmartBox klasöründe çalıştırın. Önce java -version ve

javac -version ile JDK'nın PATH üzerinde bulunduğunu kontrol edin.

Windows PowerShell:

New-Item -ItemType Directory -Path out -Force | Out-Null

$sources = Get-ChildItem -Path src -Recurse -Filter *.java |

ForEach-Object { $_.FullName }

javac --release 21 -encoding UTF-8 -d out $sources

java -Dfile.encoding=UTF-8 -cp out app.Main

Linux/macOS (Bash):

mkdir -p out

find src -name '*.java' -print > sources.txt

javac --release 21 -encoding UTF-8 -d out @sources.txt

java -Dfile.encoding=UTF-8 -cp out app.Main

IntelliJ IDEA:

1. SmartBox klasörünü açınız; Project SDK olarak JDK 21+ seçimini yapınız.

2. Eğer gerekliyse src klasörünü Sources Root olarak işaretleyin.

3. src/app/Main.java dosyasındaki main metodunu çalıştırın.

4. Run Configuration'daki Working directory değerini SmartBox'a ayarlayın.

klasörü olduğundan emin olun.

Türkçe karakterlerin doğru görüntülenmesi için terminal ya da IDE'de UTF-8 kodlaması seçili olmalıdır. ANSI renkleri desteklenir.

başlık, uyarı ve hatalar desteklenen terminallerde renkli olarak gösterilebilir.

Renk, NO_COLOR ortam değişkeni veya SMARTBOX_RENK=0 ile kapatılabilir.

4. ANA MENÜ

5. Gönderi yönetimi (yetkili): kayıt, sorgu, filtreleme, sıralama,

düzeltme/silme (yalnız KAYITLI), süre takibi, iade, özet ve hesaplar.

6. Dağıtım merkezi (yetkili): manuel grup oluşturma, gruba ekleme,

bölge/kapasiteye göre otomatik kurye atama ve aktif görevler.

7. Kurye: kurye koduyla gruptaki gönderiler ve istasyon durakları.

8. Kargomat: görevli tekli yerleştirme veya sabit istasyonda toplu,

doluluk paneli, iki aşamalı teslim ve metinsel görünüm.

9. Alıcı / Misafir: telefon doğrulaması, kendi gönderileri, istasyon

seçimi, teslimat referansı ve ilk teslim kodu.

10. Kargo firması (yetkili): alıcının referansıyla kişisel bilgi

girmeden gönderi kaydı ve operasyon sorgusu.

11. Takip ve istasyon bilgileri: herkese açık durum ve doluluk sorgusu.

12. Test ve simülasyon merkezi: model ve eş zamanlı kurye testi.

13. Çıkış.

Alt menülerde sıfır değerinin dönmesi, form girişinde iptal işlemiyle vazgeçilebilmesi.

Kullanıcı tarafından hatalı sayı girişi durumunda, program tarafından kullanıcı uyarılacak ve yeniden giriş istenecektir.

5. DEMO ROLLERİ VE TELEFONLAR

Varsayılan eğitim PIN'leri:

Gönderi yönetimi: 1111

Dağıtım merkezi: 2222

Kargo firması: 3333

SMARTBOX_YONETIM_PIN, SMARTBOX_DAGITIM_PIN ve SMARTBOX_KARGO_PIN

ortam değişkenleri ile değiştirilebilir. SMARTBOX_KARGOMAT_NOKTA ile

sabit istasyon önceden atanabilir (örnek: Kızılay-1).

İlk kez açılışta hesap dosyası mevcut değilse şu üç sentetik örnek oluşacaktır:

05550000001 demo.ayse Demo Ayşe

05550000002 demo.mert Demo Mert

05550000003 demo.deniz Demo Deniz

Misafir Örneğin; 05550000009. Hesap adı yazılmıyor. Telefon otomatik

eşleştirilir; doğrulanmış telefon kayıtlı değilse misafir oturumudur.

Var olan hesap dosyası sıfırlanmaz.

Fiziksel telefona SMS gelmiyor. Kod, data/demo_sms.txt dosyasında maskeli olarak yer alıyor.

telefon ile gösteriliyor. Her yeni SMS en son satırlardan okunmalıdır.

SMS kodunun geçerlilik süresi 3 dakika olup, tekrar gönderim yapabilmek için 60 saniye beklemek gerekir. 3 kez yanlış girildiğinde bloke olur.

SMS denemesi 5 dakika boyunca kilitlenir. İlk teslim kodunu/yetki PIN'ini almak için

5 yanlış denemelik bir sınırlama ve 5 dakikalık bir kilitlenme süresi vardır. Alıcının oturum süresi ise 30 dakikadır.

6. ÖRNEK UÇTAN UCA DEMO

A) Görevli ile doğrudan kayıt

1. Ana menü 1 > PIN 1111 > Gönderi kaydet.

Örnek telefon 05550000001, firma Demo Kargo, tür Paket,

boyut Orta girin; kaydı onaylayın. Takip numarasını not edin.

2. Ana menü 5 > aynı telefon > data/demo_sms.txt içindeki yeni SMS

kodu. Hesap otomatik eşleşir; kayıtlı gönderi görünür.

3. Taleplerim ve kargolarım > ilgili gönderi > istasyon seç.

Örneğin Kızılay-1 (liste numarası 1). Ana menüye dönün.

B) Alternatif: referanslı kayıt

1. Ana menü, seçenek 5 > misafir numarası 05550000009 > demo sms doğrulama.

Teslimat referansı oluşturun ve referansı not edin.

2. 6 ana menüye girin > PIN'inizi 3333 olarak girin > Kayıt işlemini referans yoluyla tamamlamak için; firmanın adını, türünü ve boyutunu belirtin.

Referans sadece bir defa kullanılabilir. Alıcı tekrar oturum açarsa, yeni bir referans üretilir.

açtığında oluşturulan gönderinin istasyonunu seçer.

Aynı numara için yeni SMS alabilmeniz için 60 saniyelik bir süre geçmesi gerekiyor.

C) Dağıtım, teslim etme ve yerleştirme (her iki kayıt için)

Manuel kurye grubunu 1. Ana menü, 2 > PIN 2222, Manuel kurye grubu oluştur şeklinde yapabilir ve buradan listeyi görebilirsiniz.

gönderiyi seçin. Kurye kodunu not edin.

2. Ana Menü 3 > Kurye Kodu; Duraklar Ve Gönderileri Görüntüleme.

3. Ana menü 4 > aynı istasyon > Kurye grubunu toplu yerleştir;

Kurye numarasını giriniz. En küçük boş istasyon seçimini yapınız.

bölme atanır. Grubun diğer istasyonları ayrı işlenir.

4. Ana sayfa 5 > sesli doğrulama > bir gönderi > bir teslimata ilk kez başlama

kod ve teslimat süresi. İlk kodu not edin. Oturumu kapatın.

5. Ana menü 4 > doğru istasyon > Kargomu teslim al; takip numarası

ve ilk teslimatın kodunu girin. Demodan yeni ikinci SMS kodunu getirin ve kutuya girin.

sonrasında girin. İki kod farklı bir şekildedir. Teslimat başarıyla gerçekleştirildiğinde bölme işlemi yapın.

yeniden boş görünür; teslim kodu geçersizleşir.

6.Programı 0 ile kapatıp tekrar açın. Ana menü 7 > takip

numarasıyla sorgula; TESLIM_EDILDI durumunu doğrulayın.

Misafir telefon bölgesi teslim veya iade bittikten sonra teslimden

açı; kayıtlı alıcı hesabı ve hesap dosyası saklı tutulur.

Normal teslimat süresi, dolaba koyulduktan sonra 3 gün sürmektedir.

Son 24 saat içinde uyarıyı aldığımızda teslimat süresi dolmuş kargo ile teslimatı gerçekleştiremeyiz;

dolap, görevli iadesi tamamlanıncaya kadar dolu kalır (ana menü 1 > 8).

7. VERİ DOSYALARI

Göreli data/ dizini çalışma sırasında otomatik oluşturulur:

gonderiler.tsv gönderi kayıtları (UTF-8, 16 sütun)

hesaplar.tsv örnek/kalıcı alıcı hesapları

demo_sms.txt yerel SMS ve bildirim simülasyonu

dogrulamaları .properties SMS doğrulama karmaları, süre ve deneme sınırı

*.lock süreçler arası dosya kilitleri

*.tmp güvenli yazma sırasında geçici dosyalar

Eski 7, 10, 11, 12 ve 15 sütunluk gönderi biçimleri de okunabiliyor.

Mevcut iş verilerini silmeyin. Temiz demo için yeni, boş bir çalışma

klasöründe derlenmiş sınıfların mutlak yolunu kullanarak app.Main başlatın.

Program sentetik hesapları otomatik oluşturur. Aktif kodlar ve telefonlar

yerel dosyalarda tutulduğundan data klasörünü gerçek kullanıcı verisiyle

paylaşmayın. Bu uygulama üretim güvenliği sağlamaz.

8. TESTLER

Ana menü 8 > 1: model doğrulama, 12 bölge/24 istasyon/216 bölme, kayıtlı

hesaplar, setter doğrulamaları ve dolu dolap hatası.

Ana menü 8 > 2: ayrı geçici dizinde Thread ve Runnable ile iki kurye

son uygun bölme için yarışır. Bir başarılı, bir reddedilen işlem beklenir;

asıl uygulama verileri değiştirilmez.

24.12.2026 kabul testi: Java 21 hedefli derleme, hatalı menü girişi,

model ve yarış, kayıtlı/misafir hesap, referans, sahiplik, iki aşamalı

teslim, yanlış nokta/kod, tekrar teslim, veri kalıcılığı, kapasite

yetersizliğinde toplu işlemin korunması, süre aşımı ve iade testleri geçti.

9. PAKETLER

app giriş, rol konsolları ve simülasyonlar

model gönderi/dolap hiyerarşileri, istasyon ve teslimat modelleri

repository generic depo ve hesap kayıtları

hizmet gönderi, dolap, SMS ve doğrulama iş mantığı

util dosya I/O, telefon ve tarih yardımcıları

exception özel checked/unchecked hatalar