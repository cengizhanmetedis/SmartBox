SmartBox — 7 Aralık kayıt prototipi

Gereksinim
Java 21 veya üstü. Komutları SmartBox klasöründe, UTF-8 destekli bir terminalde çalıştırın.

Windows PowerShell
    $kaynaklar = Get-ChildItem src -Recurse -Filter *.java
    javac --release 21 -encoding UTF-8 -d out $kaynaklar.FullName
    java -cp out app.Main

Linux ve macOS
    find src -name '*.java' > sources.txt
    javac --release 21 -encoding UTF-8 -d out @sources.txt
    java -cp out app.Main

İlk tur kabul testi
1. Ana menüden 1'i seçin. Alıcı adı olarak Deniz Kaya, hesap olarak deniz.kaya,
   firma olarak Örnek Kargo girin. Tür için 1 ve boyut için 2 yazın.
2. Kayıt özetini kontrol edin ve 1 ile onaylayın. Ekranda çıkan 10 karakterli
   takip numarasını alın. Durum KAYITLI olmalı.
3. 0 ile çıkın ve uygulamayı aynı klasörden yeniden başlatın.
4. 2'yi seçip aynı takip numarasını girin. Alıcı, hesap, firma, PAKET, ORTA ve
   KAYITLI bilgileri görünmeli.
5. Boş alıcı, geçersiz hesap veya boş firma girin. Uygulama aynı alanı yeniden
   sorar. Sayı alanında hatalı değer girilirse yine aynı alanda kalır.
6. Yeni bir form açıp herhangi bir adımda :iptal yazın veya özette 0 ile
   vazgeçin. Ana menüye dönülür ve bir takip numarası üretilmez.

Veri
İlk başarılı kayıtta data/gonderiler.tsv oluşturulur. Uygulama dosyayı açılışta
okur. Her satırda takip numarası, alıcı adı, alıcı hesabı, firma, tür, boyut
ve durum yer alır. Alıcı hesabı bu turda kayda yazılan kullanıcı adıdır.
İşlem sırasında kullanılan yerel veri ve derleme çıktıları Git dışında tutulur.

--------------------------------------------------
2. TUR - TESLIMAT NOKTASI VE DOLAP YONETIMI
Gelistirici: Selman
--------------------------------------------------

Eklenen ozellikler

- N1 ve N2 teslimat noktalari
- Kucuk, orta ve buyuk dolap bolmeleri
- Iki boyutlu dolap panelleri
- Takip numarasiyla teslimat noktasi secimi
- En kucuk uygun bos dolaba otomatik atama
- Nokta ve ag doluluk oranlarinin hesaplanmasi
- Dolu dolap hata yonetimi
- Kalici teslimat ve yerlestirme bilgileri
- Eski TSV kayitlariyla uyumluluk

Guncel ana menu

1. Gonderi kaydet
2. Takip numarasiyla sorgula
3. Teslimat noktasi sec
4. Gonderiyi dolaba yerlestir
5. Dolap panellerini goster
0. Cikis

Ikinci tur kabul testi

1. Yeni bir gonderi olusturun.
2. Takip numarasini not edin.
3. Menu 3 ile N1 veya N2 noktasini secin.
4. Menu 4 ile gonderiyi dolaba yerlestirin.
5. Menu 5 ile dolap panelini kontrol edin.
6. Programi kapatip yeniden baslatin.
7. Gonderinin durumunu ve dolulugu kontrol edin.
8. Ayni gonderiyi tekrar yerlestirmeyi deneyin.
9. Gecersiz teslimat noktasi secmeyi deneyin.
10. Uygun dolap kalmadiginda gonderinin
    NOKTA_SECILDI durumunda kaldigini kontrol edin.

Veri formati

gonderiler.tsv dosyasina uc yeni alan eklendi:

- noktaNo
- dolapNo
- yerlestirmeZamani

Eski 7 sutunlu kayitlar desteklenmektedir.
Yeni kayitlar 10 sutunlu formatta tutulmaktadir.

Teknik aciklamalar ve test sonuclari:
Selman_Tur2_Devir_Notu.md
