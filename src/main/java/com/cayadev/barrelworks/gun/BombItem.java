package com.cayadev.barrelworks.gun;

import com.cayadev.barrelworks.BarrelworksConfig;
import com.cayadev.barrelworks.core.Bomb;
import com.cayadev.barrelworks.item.ModSounds;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Sağ tıkla atılan bomba. Eğilerek atınca yakına düşer. */
public final class BombItem extends Item {
    private final Bomb bomb;

    public BombItem(Bomb bomb, Properties properties) {
        super(properties);
        this.bomb = bomb;
    }

    public Bomb bomb() {
        return bomb;
    }

    @Override
    public InteractionResult use(Level level, Player user, InteractionHand hand) {
        ItemStack stack = user.getItemInHand(hand);
        if (user instanceof ServerPlayer player) {
            if (!BarrelworksConfig.BOMBS.get() || !Guns.allowed(player.level())) {
                player.sendOverlayMessage(Component.translatable("barrelworks.bomb.disabled").withStyle(ChatFormatting.RED));
                return InteractionResult.FAIL;
            }
            level.playSound(null, player.getX(), player.getY(), player.getZ(), ModSounds.GRENADE_PIN.get(), SoundSource.PLAYERS, 0.9F, 1);
            BombEntity.toss(player.level(), player, bomb);
            player.getCooldowns().addCooldown(stack, Bomb.WAIT);
            if (!player.getAbilities().instabuild) {
                stack.shrink(1);
            }
        }
        return InteractionResult.SUCCESS;
    }
}
