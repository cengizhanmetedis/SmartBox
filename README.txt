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
