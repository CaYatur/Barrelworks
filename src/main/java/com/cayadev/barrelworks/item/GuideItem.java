package com.cayadev.barrelworks.item;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;

/** Saha rehberi: sağ tıkla açılan kitap. */
public final class GuideItem extends Item {
    /** Ekranı açar; yalnız istemcide doldurulur. */
    public static Runnable opener = () -> {
    };

    public GuideItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (level.isClientSide()) {
            opener.run();
        }
        return InteractionResult.SUCCESS;
    }
}
