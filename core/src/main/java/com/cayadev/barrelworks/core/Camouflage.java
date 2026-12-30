package com.cayadev.barrelworks.core;

/** Kamuflajın canavarlardan gizlemesi: hedef seçtikleri uzaklık bu kadarına iner. */
public final class Camouflage {
    public static final int PIECES = 3;

    private Camouflage() {
    }

    /**
     * @param pieces giyilen kamuflaj parçası, 0..3
     * @param speed  oyuncunun tick başına yürüdüğü blok; duran daha iyi gizlenir
     */
    public static double visibility(int pieces, double speed) {
        double worn = Math.clamp(pieces, 0, PIECES) / (double) PIECES;
        double still = Math.clamp(1 - speed / 0.22, 0, 1);
        return 1 - worn * (0.35 + 0.3 * still);
    }
}
