package com.cayadev.barrelworks.item;

import com.cayadev.barrelworks.world.RemoteChargeEntity;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;

/** Kumanda: sağ tık, oyuncunun 64 blok içindeki bütün patlayıcılarını sırayla patlatır. */
public final class DetonatorItem extends Item {
    private static final int BEEP = 8;

    public DetonatorItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player user, InteractionHand hand) {
        if (user instanceof ServerPlayer player) {
            List<RemoteChargeEntity> charges = RemoteChargeEntity.near(player);
            level.playSound(null, player.blockPosition(), ModSounds.DETONATOR.get(), SoundSource.PLAYERS, 0.8F, 1);
            player.getCooldowns().addCooldown(player.getItemInHand(hand), 20);
            if (charges.isEmpty()) {
                player.sendOverlayMessage(Component.translatable("barrelworks.charge.none", RemoteChargeEntity.REACH).withStyle(ChatFormatting.RED));
                return InteractionResult.SUCCESS;
            }
            for (int i = 0; i < charges.size(); i++) {
                charges.get(i).signal(BEEP + Math.min(40, i * 2));
            }
        }
        return InteractionResult.SUCCESS;
    }
}
