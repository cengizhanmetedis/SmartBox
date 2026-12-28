package model;

import java.util.ArrayList;
import java.util.List;

/**
 * Teslimat noktasını ve içerisindeki dolapları yönetir.
 */
public class TeslimatNoktasi {

    private final String noktaNo;
    private final Dolap[][] dolaplar;

    private final short satirSayisi;
    private final short sutunSayisi;
    private static final short VARSAYILAN_SUTUN_SAYISI = 3;

    /**
     * Üç boyut sınıfına ve standart sütun sayısına göre noktanın panelini kurar.
     */
    public TeslimatNoktasi(String noktaNo) {
        if (noktaNo == null || noktaNo.isBlank()) {
            throw new IllegalArgumentException(
                    "Nokta numarasi bos olamaz.");
        }

        this.noktaNo = Istasyon.dogrula(noktaNo);
        this.satirSayisi = (short) Boyut.values().length;
        this.sutunSayisi = VARSAYILAN_SUTUN_SAYISI;
        this.dolaplar = new Dolap[satirSayisi][sutunSayisi];

        dolaplariOlustur();
    }

    /**
     * Her panel satırında ilgili boyut dolaplarını oluşturur.
     */
    private void dolaplariOlustur() {

        for (int i = 0; i < satirSayisi * sutunSayisi; i++) {

            short satir = (short) (i / sutunSayisi);
            short sutun = (short) (i % sutunSayisi);

            switch (satir) {
                case 0:
                    dolaplar[satir][sutun] =
                            new KucukDolap(
                                    noktaNo + "-K" + (sutun + 1),
                                    satir, sutun);
                    break;

                case 1:
                    dolaplar[satir][sutun] =
                            new OrtaDolap(
                                    noktaNo + "-O" + (sutun + 1),
                                    satir, sutun);
                    break;

                case 2:
                    dolaplar[satir][sutun] =
                            new BuyukDolap(
                                    noktaNo + "-B" + (sutun + 1),
                                    satir, sutun);
                    break;
            }
        }
    }

    /**
     * Teslimat noktasının değişmez kimliği.
     */
    public String getNoktaNo() {
        return noktaNo;
    }

    /**
     * Panelde bulunan boyut satırlarının sayısını döndürür.
     */
    public short getSatirSayisi() {
        return satirSayisi;
    }

    /**
     * Her satırdaki dolap sütunlarının sayısını döndürür.
     */
    public short getSutunSayisi() {
        return sutunSayisi;
    }

    /**
     * Dolapları ortak bir koleksiyon olarak döndürür.
     */
    public List<Dolap> getDolaplar() {

        List<Dolap> liste = new ArrayList<>();

        for (Dolap[] satir : dolaplar) {
            for (Dolap dolap : satir) {
                liste.add(dolap);
            }
        }

        return List.copyOf(liste);
    }

    /**
     * Dolu bölmelerin sayısını hesaplar.
     */
    public int doluDolapSayisi() {

        int sayac = 0;

        for (Dolap dolap : getDolaplar()) {
            if (!dolap.doluMu()) {
                continue;
            }

            sayac++;
        }

        return sayac;
    }

    /**
     * Panelin toplam bölme kapasitesini hesaplar.
     */
    public int toplamDolapSayisi() {
        return satirSayisi * sutunSayisi;
    }

    /**
     * Noktanın yüzde olarak doluluk oranını hesaplar.
     */
    public float doluluk() {
        return (float) doluDolapSayisi()
                / toplamDolapSayisi() * 100;
    }

    /**
     * İki boyutlu dolap panelini konsola yazdırır.
     */
    public void panelYazdir() {

        System.out.println("\nTeslimat noktası: " + Istasyon.bul(noktaNo).getEtiket());

        for (Dolap[] satir : dolaplar) {

            for (Dolap dolap : satir) {

                DolapArayuzu panelDolabi = dolap;
                Character boyutKarakteri = panelDolabi.getPanelKodu();
                char durumKarakteri = panelDolabi.doluMu() ? 'X' : '-';

                System.out.printf("[%c%d:%c] ",
                        boyutKarakteri,
                        dolap.getSutun() + 1,
                        durumKarakteri);
            }

            System.out.println();
        }

        System.out.println("X: Dolu | -: Boş");
        for (Boyut boyut : Boyut.values()) {
            int bos=0, toplam=0;
            for(Dolap dolap:getDolaplar()) if(dolap.getBoyut()==boyut) {
                toplam++;
                if(!dolap.doluMu()) bos++;
            }
            String etiket = switch (boyut) {
                case KUCUK -> "Küçük";
                case ORTA -> "Orta";
                case BUYUK -> "Büyük";
            };
            System.out.println(etiket + ": " + bos + "/" + toplam + " boş bölme");
        }

        System.out.printf("Doluluk: %d/%d (%%%.2f)%n",
                doluDolapSayisi(),
                toplamDolapSayisi(),
                doluluk());
    }

    /**
     * Ekran okuyucu ve basit terminal için her bölmeyi tek satırla açıklar.
     */
    public void metinPanelYazdir() {
        System.out.println("Teslimat noktası: " + Istasyon.bul(noktaNo).getEtiket());
        for(Dolap d : getDolaplar()) {
            String boyut = switch(d.getBoyut()) {
                case KUCUK -> "Küçük";
                case ORTA -> "Orta";
                case BUYUK -> "Büyük";
            };
            System.out.println(d.getDolapNo() + ": " + boyut + ", " + (d.doluMu() ? "Dolu" : "Boş"));
        }
        System.out.println("Toplam: " + doluDolapSayisi() + " dolu, " +
                (toplamDolapSayisi()-doluDolapSayisi()) + " boş bölme.");
    }

    /**
     * Nokta kimliğini ve doluluk oranını özetler.
     */
    @Override
    public String toString() {
        return noktaNo + " | Doluluk: %" + doluluk();
    }
}
