SmartBox — 3. tur: Rol konsolları

Gereksinim
JDK 21 veya üstü. Komutları src klasörünü içeren proje dizininde,
UTF-8 destekli bir terminalde çalıştırın.

Windows PowerShell
    chcp 65001
    $kaynaklar = Get-ChildItem src -Recurse -Filter *.java
    javac --release 21 -encoding UTF-8 -d out $kaynaklar.FullName
    java -cp out app.Main

Linux ve macOS
    find src -name '*.java' > sources.txt
    javac --release 21 -encoding UTF-8 -d out @sources.txt
    java -cp out app.Main

Ana konsol ve rol ekranları
  1. Gönderi yönetimi: kayıt, takip sorgusu, nokta seçimi, arama, düzeltme ve silme.
  2. Dağıtım merkezi: grup oluşturma, gruba ekleme ve uygun gönderileri listeleme.
  3. Kurye: kurye koduyla grup listeleme ve grup içi takip sorgusu.
  4. Kargomat: toplu veya tekli yerleştirme ve dolap panelleri.
  5–8. Hızlı sorgular: takip, dolap panelleri, gruba uygun gönderiler, kurye grubu.
  0. Çıkış.

Rol ekranlarında 0 ile ana konsola dönülür. İşlemden sonra aynı ekranda kalınır.
Bütün ekranlar aynı gönderi verisini kullanır. Rol seçimi bir kullanıcı girişi
veya erişim yetkisi kontrolü değildir.

N1/N2 kabul denemesi
1. Gönderi yönetiminde (1) kayıt işlemiyle (1) iki gönderi oluşturun.
   Aynı ekranda nokta seçimiyle (3) birini N1'e, diğerini N2'ye yönlendirin.
2. Ana konsola dönün. Dağıtım merkezinde (2) grup oluşturmayı (1) seçin
   ve takip numaralarını virgül veya boşlukla ayırarak girin.
   Gerekirse noktası seçilmiş bir gönderiyi aynı gruba ekleyebilirsiniz (2).
3. Kurye ekranında (3) grup listelemeyi (1) veya grup içi takip sorgusunu (2)
   seçip kurye kodunu kullanın.
4. Kargomatta (4) toplu yerleştirmeyi (1) seçip N1 ve kurye kodunu girin.
   N1 gönderileri yerleşmeli. Ana konsoldan kurye grubunu listelediğinizde (8)
   N2 gönderisi NOKTA_SECILDI durumunda görünmeli.
5. Uygulamayı kapatıp açın ve grubun aynı kodla açıldığını doğrulayın.
   Dolap panellerini ana konsolda (6) kontrol edin, sonra N2'yi kargomatta işleyin.

Kapasite denemesi
1. Kargomat ekranında tekli yerleştirmeyle (2) N1'de iki büyük bölmeyi doldurun.
2. N1'e yönlendirilmiş iki yeni büyük gönderiyi aynı kurye grubuna alın.
3. Kargomat ekranında toplu yerleştirmeyi (1) açıp N1 ve kurye kodunu girin.
4. Ana konsoldaki grup listesinde (8) iki gönderinin de beklediğini, panelde (6)
   son büyük bölmenin boş kaldığını doğrulayın.

Gönderi yönetimi
Yönetim ekranında arama (4), takip no, alıcı, hesap veya firma içinde arar.
Durum, tür, boyut ve nokta filtreleri birlikte uygulanabilir. Takip no, alıcı
ve boyut sıralanabilir. Düzeltme (5) ve silme (6) yalnızca KAYITLI gönderilere
açıktır. Formda :iptal ile vazgeçilebilir. Silme işlemi onay ister.

Kalıcı veri
Program UTF-8 data/gonderiler.tsv dosyasını kullanır. 7 ve 10 sütunlu kayıtları
okur. İlk başarılı değişiklikte 11 sütunlu biçime geçer. Eklenen kuryeKodu alanı
grup üyeliğini kaydeder. Bir grubun ilk başarılı toplu yerleştirmesi dağıtımı
başlatır ve daha sonra gruba gönderi eklenemez. Uygun bölme bulunamazsa hiçbir
atama diske yazılmaz.

Önceki tur notları 7_Aralik_Devir_Notu.md ve Selman_Tur2_Devir_Notu.md dosyalarındadır.
Bu turun kod eşleştirmesi ve test sonuçları 15_Aralik_Devir_Notu.md dosyasındadır.

