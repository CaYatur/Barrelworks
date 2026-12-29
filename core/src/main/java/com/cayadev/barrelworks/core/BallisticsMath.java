package com.cayadev.barrelworks.core;

/** İsabet bölgesi, ince blok delme ve mermi düşüşü hesabı. */
public final class BallisticsMath {
    public static final double SOFT_BLOCK_PENETRATION_MULT = 0.65;
    public static final double LIMB_MULTIPLIER = 0.80;

    private BallisticsMath() {
    }

    public enum HitZone {
        HEAD,
        BODY,
        LIMB
    }

    /** Vuruş Y koordinatına göre Kafa (>=%72), Gövde (%36..%72) veya Uzuv (<%36) sınıflandırması. */
    public static HitZone classifyHitZone(double minY, double maxY, double hitY) {
        double height = Math.max(0.001, maxY - minY);
        double rel = (hitY - minY) / height;
        if (rel >= 0.72) {
            return HitZone.HEAD;
        }
        if (rel <= 0.36) {
            return HitZone.LIMB;
        }
        return HitZone.BODY;
    }

    /** İsabet bölgesine göre hasar çarpanı. */
    public static double zoneMultiplier(Gun gun, HitZone zone) {
        return switch (zone) {
            case HEAD -> gun.headshotMultiplier();
            case BODY -> 1.0;
            case LIMB -> LIMB_MULTIPLIER;
        };
    }

    /** İnce/yumuşak bloktan geçen merminin kalan hasar çarpanı (en fazla 1 blok delme). */
    public static double penetrationMultiplier(int penetratedSoftBlocks) {
        if (penetratedSoftBlocks <= 0) {
            return 1.0;
        }
        return Math.pow(SOFT_BLOCK_PENETRATION_MULT, penetratedSoftBlocks);
    }

    /** Adımlı mermi yörüngesinde t adımındaki yerçekimi düşüşü (blok). */
    public static double gravityDropAtDistance(Gun gun, double distance) {
        if (distance <= 0 || gun.muzzleVelocity() <= 0 || gun.gravityDrop() <= 0) {
            return 0.0;
        }
        double flightSeconds = distance / gun.muzzleVelocity();
        return 0.5 * gun.gravityDrop() * flightSeconds * flightSeconds;
    }
}
