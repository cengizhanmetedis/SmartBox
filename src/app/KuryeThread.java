package app;

/**
 * Thread kalıtımıyla oluşturulan kurye iş parçacığı; ortak görevi tekrar yazmaz.
 */
final class KuryeThread extends Thread {
    private final Runnable gorev;

    /**
     * Yürütülecek görevi ve iş parçacığı adını tanımlar.
     */
    KuryeThread(Runnable gorev, String ad) {
        super(ad);
        this.gorev = java.util.Objects.requireNonNull(gorev);
    }

    /**
     * Kurye görevini bu Thread nesnesinin çalışma akışında yürütür.
     */
    @Override
    public void run() {
        gorev.run();
    }
}
