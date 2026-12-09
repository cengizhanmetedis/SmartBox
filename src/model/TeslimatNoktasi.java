package model;

import java.util.ArrayList;
import java.util.List;

/** Teslimat noktasını ve içerisindeki dolapları yönetir. */
public class TeslimatNoktasi {

    private final String noktaNo;
    private final Dolap[][] dolaplar;

    private static final int SATIR = 3;
    private static final int SUTUN = 3;

    public TeslimatNoktasi(String noktaNo) {
        if (noktaNo == null || noktaNo.isBlank()) {
            throw new IllegalArgumentException(
                    "Nokta numarasi bos olamaz.");
        }

        this.noktaNo = noktaNo;
        this.dolaplar = new Dolap[SATIR][SUTUN];

        dolaplariOlustur();
    }

    private void dolaplariOlustur() {

        for (int i = 0; i < SATIR * SUTUN; i++) {

            short satir = (short) (i / SUTUN);
            short sutun = (short) (i % SUTUN);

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

    public String getNoktaNo() {
        return noktaNo;
    }

    /** Dolapları ortak bir koleksiyon olarak döndürür. */
    public List<Dolap> getDolaplar() {

        List<Dolap> liste = new ArrayList<>();

        for (Dolap[] satir : dolaplar) {
            for (Dolap dolap : satir) {
                liste.add(dolap);
            }
        }

        return List.copyOf(liste);
    }

    /** Dolu bölmelerin sayısını hesaplar. */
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

    public int toplamDolapSayisi() {
        return SATIR * SUTUN;
    }

    /** Noktanın yüzde olarak doluluk oranını hesaplar. */
    public float doluluk() {
        return (float) doluDolapSayisi()
                / toplamDolapSayisi() * 100;
    }

    /** İki boyutlu dolap panelini konsola yazdırır. */
    public void panelYazdir() {

        System.out.println("\nTeslimat noktasi: " + noktaNo);

        for (Dolap[] satir : dolaplar) {

            for (Dolap dolap : satir) {

                char boyutKarakteri = switch (dolap.getBoyut()) {
                    case KUCUK -> 'K';
                    case ORTA -> 'O';
                    case BUYUK -> 'B';
                };

                char durumKarakteri =
                        dolap.doluMu() ? 'X' : '-';

                System.out.printf("[%c%d:%c] ",
                        boyutKarakteri,
                        dolap.getSutun() + 1,
                        durumKarakteri);
            }

            System.out.println();
        }

        System.out.println("X: Dolu | -: Bos");

        System.out.printf("Doluluk: %d/%d (%%%.2f)%n",
                doluDolapSayisi(),
                toplamDolapSayisi(),
                doluluk());
    }

    @Override
    public String toString() {
        return noktaNo + " | Doluluk: %" + doluluk();
    }
}