package model;

import exception.DolapDoluException;

/** Dolapların gerçekleştirmesi gereken temel işlemler. */
public interface DolapArayuzu {

    Boyut getBoyut();

    boolean doluMu();

    void yerlestir(String takipNo) throws DolapDoluException;

    void bosalt();
}