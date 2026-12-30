package com.cayadev.barrelworks.item;

import com.cayadev.barrelworks.Barrelworks;
import com.cayadev.barrelworks.core.Backstab;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ToolMaterial;

/** Savaş bıçağı: kılıçtan hızlı vurur, arkadan vurunca fazladan üç kalp götürür. Çelikle onarılır. */
public final class KnifeItem extends Item {
    private static final ToolMaterial STEEL = new ToolMaterial(BlockTags.INCORRECT_FOR_IRON_TOOL, 600, 6, 2, 14, TagKey.create(Registries.ITEM, Barrelworks.id("repairs_ballistic")));

    public KnifeItem(Properties properties) {
        super(properties.sword(STEEL, 2, -1.6F));
    }

    @Override
    public float getAttackDamageBonus(Entity target, float damage, DamageSource source) {
        if (!(target instanceof LivingEntity victim) || !(source.getEntity() instanceof LivingEntity attacker)
                || !Backstab.behind(victim.getYHeadRot(), attacker.getX() - victim.getX(), attacker.getZ() - victim.getZ())) {
            return 0;
        }
        if (!victim.level().isClientSide()) {
            victim.level().playSound(null, victim.blockPosition(), ModSounds.KNIFE_BACK.get(), SoundSource.PLAYERS, 1, 1);
        }
        return Backstab.BONUS;
    }
}
