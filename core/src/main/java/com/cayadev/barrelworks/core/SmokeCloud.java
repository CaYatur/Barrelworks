package com.cayadev.barrelworks.core;

/** Beyaz sis bulutunun yeri ve yaşı. Körlük vermez; görüşü {@link SmokePuffs} yumakları kapatır, içeriden ve dışarıdan aynı ölçüde. */
public record SmokeCloud(double x, double y, double z, double radius, int ageTicks, int maxTicks) {
    /** Yumakların boylarının ölçüldüğü yarıçap. */
    static final double DEFAULT_RADIUS = 14.0;

    public boolean expired() {
        return ageTicks >= maxTicks;
    }

    public SmokeCloud ticked() {
        return new SmokeCloud(x, y, z, radius, ageTicks + 1, maxTicks);
    }
}
