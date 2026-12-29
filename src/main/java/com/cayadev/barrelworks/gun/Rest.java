package com.cayadev.barrelworks.gun;

import com.cayadev.barrelworks.core.Bracing;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Oyuncu silahını bir bloğa dayamış mı. Sunucu ve istemci aynı yere bakar. */
public final class Rest {
    private Rest() {
    }

    public static boolean braced(Player player, double speed) {
        if (!player.onGround() || speed > Bracing.STILL || player.isPassenger()) {
            return false;
        }
        Level level = player.level();
        return Bracing.rests(player.getX(), player.getEyeY(), player.getZ(), player.getYRot(), (x, y, z) -> solid(level, x, y, z));
    }

    private static boolean solid(Level level, double x, double y, double z) {
        BlockPos pos = BlockPos.containing(x, y, z);
        VoxelShape shape = level.getBlockState(pos).getCollisionShape(level, pos);
        if (shape.isEmpty()) {
            // Çitin üstü kendi bloğundan yarım blok yukarı taşar.
            pos = pos.below();
            shape = level.getBlockState(pos).getCollisionShape(level, pos);
        }
        for (AABB box : shape.toAabbs()) {
            if (box.move(pos).contains(x, y, z)) {
                return true;
            }
        }
        return false;
    }
}
