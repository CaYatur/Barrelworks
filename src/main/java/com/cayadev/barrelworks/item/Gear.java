package com.cayadev.barrelworks.item;

import com.cayadev.barrelworks.Barrelworks;
import com.cayadev.barrelworks.BarrelworksConfig;
import com.cayadev.barrelworks.core.Camouflage;
import com.cayadev.barrelworks.core.Canopy;
import com.cayadev.barrelworks.gun.Supply;
import com.cayadev.barrelworks.world.RemoteChargeEntity;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.bus.api.SubscribeEvent;
import net.minecraft.util.TriState;
import net.neoforged.neoforge.event.entity.living.LivingEvent;
import net.neoforged.neoforge.event.entity.living.LivingFallEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/** Giyilen eşyaların sunucudaki işleri ve sunucunun kapattığı eşyalar. */
public final class Gear {
    private static final ResourceKey<DamageType> FIRE = ResourceKey.create(Registries.DAMAGE_TYPE, Barrelworks.id("molotov"));

    private Gear() {
    }

    // --- Gözlük

    /** Gözlüğü açar veya kapatır. Pili boşsa çantadan kızıltaş alır. */
    public static void goggles(ServerPlayer player) {
        ItemStack goggles = player.getItemBySlot(EquipmentSlot.HEAD);
        if (!goggles.is(ModItems.NIGHT_GOGGLES.get()) || !player.isAlive() || player.isSpectator()) {
            return;
        }
        boolean on = !Worn.on(goggles);
        if (on && (!BarrelworksConfig.allowed("night_goggles") || !charged(player, goggles))) {
            player.sendOverlayMessage(Component.translatable(BarrelworksConfig.allowed("night_goggles") ? "barrelworks.goggles.no_redstone" : "barrelworks.item.disabled").withStyle(ChatFormatting.RED));
            return;
        }
        Worn.turn(goggles, on);
        player.level().playSound(null, player.blockPosition(), on ? ModSounds.GOGGLES_ON.get() : ModSounds.GOGGLES_OFF.get(), SoundSource.PLAYERS, 0.6F, 1);
    }

    private static boolean charged(ServerPlayer player, ItemStack goggles) {
        if (GearItem.charge(goggles) > 0) {
            return true;
        }
        if (!player.getAbilities().instabuild && !Supply.takeOne(player.getInventory(), Items.REDSTONE)) {
            return false;
        }
        GearItem.charge(goggles, GearItem.CHARGE);
        return true;
    }

    // --- Paraşüt

    /** Havada zıplama tuşu: kubbe açılır. */
    public static void parachute(ServerPlayer player) {
        ItemStack chute = player.getItemBySlot(EquipmentSlot.CHEST);
        if (!chute.is(ModItems.PARACHUTE.get()) || Worn.on(chute) || !BarrelworksConfig.allowed("parachute") || !flies(player)
                || !player.level().noCollision(player, player.getBoundingBox().move(0, -1.5, 0))) {
            return;
        }
        Worn.turn(chute, true);
        player.resetFallDistance();
        slow(player);
        player.level().playSound(null, player.blockPosition(), ModSounds.PARACHUTE.get(), SoundSource.PLAYERS, 1, 1);
    }

    /**
     * Sunucu, oyuncunun hareketini her tick kendisi de yürütür ve sonra istemcinin yerine geri koyar. Süzüldüğünü bilmezse
     * serbest düşüş hızıyla yere değmiş sayar ve kubbe dört blok yukarıda toplanır.
     */
    private static void slow(ServerPlayer player) {
        net.minecraft.world.phys.Vec3 speed = player.getDeltaMovement();
        player.setDeltaMovement(speed.x, Math.max(speed.y, -0.2), speed.z);
    }

    private static boolean flies(LivingEntity player) {
        return player.isAlive() && !player.isSpectator() && !player.onGround() && !player.isInWater() && !player.isInLava() && !player.isPassenger() && !player.isFallFlying()
                && !(player instanceof Player user && user.getAbilities().flying);
    }

    /** Kubbesi açık mı. İstemci çizimi ve uçuşu da buna bakar. */
    public static boolean gliding(LivingEntity player) {
        ItemStack chute = player.getItemBySlot(EquipmentSlot.CHEST);
        return chute.is(ModItems.PARACHUTE.get()) && Worn.on(chute);
    }

    @SubscribeEvent
    public static void onTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        if (gliding(player)) {
            if (flies(player)) {
                player.resetFallDistance();
                slow(player);
            } else {
                ItemStack chute = player.getItemBySlot(EquipmentSlot.CHEST);
                Worn.turn(chute, false);
                chute.hurtAndBreak(1, player, EquipmentSlot.CHEST);
            }
        }
        ItemStack head = player.getItemBySlot(EquipmentSlot.HEAD);
        if (player.tickCount % 20 == 0 && head.is(ModItems.NIGHT_GOGGLES.get()) && Worn.on(head)) {
            GearItem.charge(head, GearItem.charge(head) - 1);
            if (!BarrelworksConfig.allowed("night_goggles") || !charged(player, head)) {
                Worn.turn(head, false);
                player.level().playSound(null, player.blockPosition(), ModSounds.GOGGLES_OFF.get(), SoundSource.PLAYERS, 0.6F, 1);
            }
        }
    }

    @SubscribeEvent
    public static void onFall(LivingFallEvent event) {
        if (event.getEntity() instanceof Player player && gliding(player)) {
            event.setCanceled(true);
        }
    }

    // --- Maske ve kamuflaj

    /** Maske, molotofun alevindeki hasarın yarısını keser. */
    @SubscribeEvent
    public static void onHurt(LivingIncomingDamageEvent event) {
        LivingEntity victim = event.getEntity();
        ItemStack mask = victim.getItemBySlot(EquipmentSlot.HEAD);
        if (event.getSource().is(FIRE) && mask.is(ModItems.GAS_MASK.get()) && BarrelworksConfig.allowed("gas_mask")) {
            event.setAmount(event.getAmount() * 0.5F);
            if (victim.level() instanceof ServerLevel) {
                mask.hurtAndBreak(1, victim, EquipmentSlot.HEAD);
            }
        }
    }

    public static int camouflage(LivingEntity wearer) {
        int pieces = 0;
        for (EquipmentSlot slot : new EquipmentSlot[] {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS}) {
            if (ModItems.CAMO.stream().anyMatch(piece -> wearer.getItemBySlot(slot).is(piece.get()))) {
                pieces++;
            }
        }
        return pieces;
    }

    @SubscribeEvent
    public static void onSeen(LivingEvent.LivingVisibilityEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && BarrelworksConfig.allowed("camo_jacket")) {
            int pieces = camouflage(player);
            if (pieces > 0) {
                event.modifyVisibility(Camouflage.visibility(pieces, player.getKnownMovement().horizontalDistance()));
            }
        }
    }

    // --- Sunucunun kapattığı eşyalar

    private static boolean off(ItemStack stack) {
        Identifier id = BuiltInRegistries.ITEM.getKey(stack.getItem());
        return id.getNamespace().equals(Barrelworks.ID) && !BarrelworksConfig.allowed(id.getPath());
    }

    private static void tell(Player player) {
        if (player instanceof ServerPlayer user) {
            user.sendOverlayMessage(Component.translatable("barrelworks.item.disabled").withStyle(ChatFormatting.RED));
        }
    }

    @SubscribeEvent
    public static void onUse(PlayerInteractEvent.RightClickItem event) {
        if (off(event.getItemStack())) {
            event.setCanceled(true);
            event.setCancellationResult(InteractionResult.FAIL);
            tell(event.getEntity());
        }
    }

    @SubscribeEvent
    public static void onUseOn(PlayerInteractEvent.RightClickBlock event) {
        if (off(event.getItemStack())) {
            event.setUseItem(TriState.FALSE);
        }
    }

    @SubscribeEvent
    public static void onAttack(AttackEntityEvent event) {
        if (event.getEntity().getMainHandItem().is(ModItems.COMBAT_KNIFE.get()) && !BarrelworksConfig.allowed("combat_knife")) {
            event.setCanceled(true);
            tell(event.getEntity());
        }
    }

    @SubscribeEvent
    public static void onStopped(ServerStoppedEvent event) {
        RemoteChargeEntity.forget();
    }

    /** Uçuş, istemcide hesaplanır: oyuncunun hareketini orası yürütür. */
    public static void glide(Player player, double forward, boolean dive) {
        net.minecraft.world.phys.Vec3 speed = player.getDeltaMovement();
        net.minecraft.world.phys.Vec3 look = net.minecraft.world.phys.Vec3.directionFromRotation(0, player.getYRot());
        player.setDeltaMovement(Canopy.glide(speed.x, look.x, forward), Canopy.fall(speed.y, dive), Canopy.glide(speed.z, look.z, forward));
    }
}
