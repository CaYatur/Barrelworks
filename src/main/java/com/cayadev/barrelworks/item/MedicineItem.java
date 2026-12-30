package com.cayadev.barrelworks.item;

import com.cayadev.barrelworks.effect.ModEffects;
import java.util.function.Supplier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.level.Level;

/** Basılı tutularak kullanılan sağlık eşyası: sağlık çantası ve adrenalin iğnesi. */
public final class MedicineItem extends Item {
    public enum Kind {
        /** Dört saniyede beş kalp verir ve kanamayı durdurur; canı dolu ve kanaması olmayanda harcanmaz. */
        MEDKIT(80, 100, ItemUseAnimation.BRUSH, ModSounds.MEDKIT),
        /** Bir saniyede iğne: on saniye hızlı koşu, beş saniye can yenilenmesi. Yarım dakikada bir. */
        ADRENALINE(20, 600, ItemUseAnimation.BOW, ModSounds.ADRENALINE);

        private final int ticks;
        private final int wait;
        private final ItemUseAnimation pose;
        private final Supplier<SoundEvent> sound;

        Kind(int ticks, int wait, ItemUseAnimation pose, Supplier<SoundEvent> sound) {
            this.ticks = ticks;
            this.wait = wait;
            this.pose = pose;
            this.sound = sound;
        }
    }

    /** Çantanın verdiği can. */
    public static final float HEALS = 10;

    private final Kind kind;

    public MedicineItem(Kind kind, Properties properties) {
        super(properties);
        this.kind = kind;
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (kind == Kind.MEDKIT && player.getHealth() >= player.getMaxHealth() && !player.hasEffect(ModEffects.BLEEDING)) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide() && kind == Kind.MEDKIT) {
            level.playSound(null, player.blockPosition(), kind.sound.get(), SoundSource.PLAYERS, 0.8F, 1);
        }
        player.startUsingItem(hand);
        return InteractionResult.CONSUME;
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity user) {
        return kind.ticks;
    }

    @Override
    public ItemUseAnimation getUseAnimation(ItemStack stack) {
        return kind.pose;
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity user) {
        if (level.isClientSide()) {
            return stack;
        }
        if (kind == Kind.MEDKIT) {
            user.heal(HEALS);
            user.removeEffect(ModEffects.BLEEDING);
        } else {
            level.playSound(null, user.blockPosition(), kind.sound.get(), SoundSource.PLAYERS, 0.8F, 1);
            user.addEffect(new MobEffectInstance(MobEffects.SPEED, 200, 1));
            user.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 100, 1));
        }
        if (user instanceof Player player) {
            player.getCooldowns().addCooldown(stack, kind.wait);
        }
        stack.consume(1, user);
        return stack;
    }
}
