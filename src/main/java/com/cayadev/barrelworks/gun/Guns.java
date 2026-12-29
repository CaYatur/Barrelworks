package com.cayadev.barrelworks.gun;

import com.cayadev.barrelworks.Barrelworks;
import com.cayadev.barrelworks.BarrelworksConfig;
import com.cayadev.barrelworks.bench.Workbench;
import com.cayadev.barrelworks.core.AmmoRules;
import com.cayadev.barrelworks.core.Attachment.Mag;
import com.cayadev.barrelworks.core.Attachment.Muzzle;
import com.cayadev.barrelworks.core.Attachment.Optic;
import com.cayadev.barrelworks.core.Attachment.Underbarrel;
import com.cayadev.barrelworks.core.BallisticsMath.HitZone;
import com.cayadev.barrelworks.core.DamageTable;
import com.cayadev.barrelworks.core.FireClock;
import com.cayadev.barrelworks.core.FireMode;
import com.cayadev.barrelworks.core.Gun;
import com.cayadev.barrelworks.core.GunState;
import com.cayadev.barrelworks.core.ReloadTimeline;
import com.cayadev.barrelworks.core.Round;
import com.cayadev.barrelworks.core.SpreadModel;
import com.cayadev.barrelworks.effect.ModEffects;
import com.cayadev.barrelworks.item.ModItems;
import com.cayadev.barrelworks.item.ModSounds;
import com.cayadev.barrelworks.net.CombatEventPayload;
import com.cayadev.barrelworks.net.GunPayload;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.entity.PartEntity;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * Sunucudaki silah motoru: atış, sapma, isabet, hasar, doldurma. İstemciden yalnız tuşlar gelir, karar hep buradadır.
 *
 * <p>Her silahın kendi atış saati var ({@link FireClock}), sapma istemcideki nişangâhla aynı hesaptan ({@link SpreadModel})
 * çıkar. Atış sesi, namlu alevi, mermi izi ve çarpma etkileri istemcide üretilir; sunucu yalnız olayı bildirir.
 */
public final class Guns {
    /** Geriye doğru saklanan konum, tick. */
    private static final int HISTORY = 12;
    private static final Identifier AIM_SLOW = Barrelworks.id("aim");
    static final ResourceKey<DamageType> BULLET = ResourceKey.create(Registries.DAMAGE_TYPE, Barrelworks.id("bullet"));
    static final ResourceKey<DamageType> ROCKET = ResourceKey.create(Registries.DAMAGE_TYPE, Barrelworks.id("rocket"));

    private static Guns instance;

    private static final class Hand {
        final ArrayDeque<AABB> past = new ArrayDeque<>();
        final Map<Gun, FireClock> clocks = new EnumMap<>(Gun.class);
        int burstLeft;
        double burstNext;
        long toldAt = Long.MIN_VALUE;
        Gun reloading;
        boolean tactical;
        int slot;
        long reloadStart;
        long reloadEnd;
        long nextShell;
        int reloadStage;
        long lastDryFire = Long.MIN_VALUE;
        double bloom;
        double speed;
        Vec3 lastPos;
        long adsSince;
        /** Yere düşmeyi bekleyen boş kovan. */
        int casings;
        boolean ads;
        boolean braced;
        /** Pilli dürbünün son saniyesinin başladığı an. */
        long scopeAt;
        GunPayload sent;

        FireClock clock(Gun gun) {
            return clocks.computeIfAbsent(gun, key -> FireClock.server());
        }
    }

    /** Bir atışın tek hedefe değen bütün mermileri. */
    private static final class Strike {
        double damage;
        double protection;
        int hits;
        int heads;
        double distance;
        Vec3 direction;
        final Set<HitZone> zones = EnumSet.noneOf(HitZone.class);

        void add(double damage, double protection, double distance, HitZone zone, Vec3 direction) {
            this.damage += damage;
            this.protection += protection;
            this.distance = distance;
            this.direction = direction;
            hits++;
            heads += zone == HitZone.HEAD ? 1 : 0;
            zones.add(zone);
        }

        HitZone zone() {
            return heads * 2 >= hits && heads > 0 ? HitZone.HEAD : zones.contains(HitZone.BODY) ? HitZone.BODY : zones.iterator().next();
        }
    }

    private final MinecraftServer server;
    private final Map<UUID, Hand> hands = new HashMap<>();
    /** Atış saatleri, tick. Sunucu yavaşlayınca gerçek zamana yetişir; yoksa hızlı silahların mermileri yutulurdu. */
    private double now;
    private long lastNanos = System.nanoTime();

    private Guns(MinecraftServer server) {
        this.server = server;
    }

    /** Sunucu çalışmıyorken null. */
    public static Guns get() {
        return instance;
    }

    @SubscribeEvent
    public static void onStarted(ServerStartedEvent event) {
        instance = new Guns(event.getServer());
    }

    @SubscribeEvent
    public static void onStopped(ServerStoppedEvent event) {
        instance = null;
    }

    @SubscribeEvent
    public static void onTick(ServerTickEvent.Post event) {
        if (instance != null) {
            instance.tick();
        }
    }

    @SubscribeEvent
    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        if (instance != null) {
            instance.hands.remove(event.getEntity().getUUID());
        }
    }

    @SubscribeEvent
    public static void onRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (instance != null) {
            instance.hands.remove(event.getEntity().getUUID());
        }
    }

    @SubscribeEvent
    public static void onDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (instance != null) {
            instance.hands.remove(event.getEntity().getUUID());
        }
    }

    private Hand hand(ServerPlayer player) {
        return hands.computeIfAbsent(player.getUUID(), key -> new Hand());
    }

    private static boolean allowed(ServerLevel level) {
        return !BarrelworksConfig.DISABLED_DIMENSIONS.get().contains(level.dimension().identifier().toString());
    }

    /** Sunucu bu oyuncunun atışını şu an kabul eder mi. İstemci aynı cevaba bakar, boşuna alev ve ses üretmez. */
    private static boolean ready(ServerPlayer player) {
        return player.isAlive() && !player.isSpectator() && !player.isSleeping() && allowed(player.level());
    }

    /** Silah neden çalışmıyor: sessizce yok saymak yerine oyuncuya yazılır, en çok iki saniyede bir. */
    private void refuse(ServerPlayer player) {
        Hand hand = hand(player);
        long time = server.getTickCount();
        if (allowed(player.level()) || hand.toldAt != Long.MIN_VALUE && time - hand.toldAt < 40) {
            return;
        }
        hand.toldAt = time;
        player.sendOverlayMessage(Component.translatable("barrelworks.gun.disabled_here").withStyle(ChatFormatting.RED));
    }

    /** Doldurunca takılacak mermi çeşidi; yedek yoksa null. */
    private static Round choice(ServerPlayer player, Gun gun, GunState state) {
        return AmmoRules.choose(gun, state, creative(player), Supply.counts(player.getInventory(), gun.ammo()));
    }

    private static int reserve(ServerPlayer player, Gun gun, Round round) {
        return Supply.count(player.getInventory(), gun.ammo(), round);
    }

    private static boolean creative(ServerPlayer player) {
        return player.getAbilities().instabuild;
    }

    // --- Nişan

    public void setAds(ServerPlayer player, boolean ads) {
        Hand hand = hand(player);
        if (hand.ads != ads) {
            hand.ads = ads;
            hand.adsSince = server.getTickCount();
        }
    }

    /** Nişana geçiş, 0 kalça .. 1 tam nişan. */
    private double aiming(Hand hand, Gun gun, GunState state) {
        if (!hand.ads) {
            return 0;
        }
        double ticks = gun.adsTicks() / state.optic().adsSpeedMult();
        return Math.clamp((server.getTickCount() - hand.adsSince + 1) / ticks, 0, 1);
    }

    /** Nişan alan oyuncu yavaş yürür. */
    private static void slow(ServerPlayer player, boolean slow) {
        AttributeInstance speed = player.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speed == null || slow == (speed.getModifier(AIM_SLOW) != null)) {
            return;
        }
        speed.removeModifier(AIM_SLOW);
        if (slow) {
            speed.addTransientModifier(new AttributeModifier(AIM_SLOW, -0.22, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
        }
    }

    // --- Her tick

    private void tick() {
        long nanos = System.nanoTime();
        now += Math.clamp((nanos - lastNanos) / 5e7, 1, 40);
        lastNanos = nanos;
        for (ServerPlayer player : List.copyOf(server.getPlayerList().getPlayers())) {
            Hand hand = hand(player);
            Gun held = GunItem.of(player.getMainHandItem());
            Vec3 at = player.position();
            if (hand.lastPos != null && hand.lastPos.distanceToSqr(at) > 64) {
                hand.past.clear();
            }
            hand.speed = hand.lastPos == null ? 0 : Math.min(1, at.subtract(hand.lastPos).horizontalDistance());
            hand.lastPos = at;
            hand.braced = hand.ads && held != null && Rest.braced(player, hand.speed);
            hand.bloom = SpreadModel.decay(hand.bloom);
            hand.past.addFirst(player.getBoundingBox());
            while (hand.past.size() > HISTORY) {
                hand.past.removeLast();
            }
            if (ready(player)) {
                tickHeld(player, hand, held);
                tickReload(player, hand);
                tickBurst(player, hand);
                tickScope(player, hand, held);
            } else {
                hand.reloading = null;
                hand.burstLeft = 0;
                hand.clocks.values().forEach(FireClock::drop);
            }
            slow(player, held != null && hand.ads);
            send(player, hand);
        }
    }

    /** Ağ takılınca birlikte gelen atışlar silahın kendi hızında çıkar. Silah değişti veya doldurma başladıysa düşer. */
    private void tickHeld(ServerPlayer player, Hand hand, Gun held) {
        for (Map.Entry<Gun, FireClock> entry : hand.clocks.entrySet()) {
            FireClock timer = entry.getValue();
            if (entry.getKey() != held || hand.reloading != null) {
                timer.drop();
                continue;
            }
            while (timer.release(now)) {
                double before = timer.wait(now);
                shoot(player);
                if (timer.wait(now) <= before) {
                    timer.drop();
                }
            }
        }
    }

    /** Gece ve termal dürbün, bakarken saniyede bir pil harcar; pil bitince çantadan bir kızıltaş alır. */
    private void tickScope(ServerPlayer player, Hand hand, Gun held) {
        long time = server.getTickCount();
        GunState state = held == null ? null : GunItem.state(player.getMainHandItem());
        if (state == null || !state.optic().powered() || aiming(hand, held, state) < 0.8) {
            hand.scopeAt = time;
            return;
        }
        if (state.charge() > 0 && time - hand.scopeAt < 20) {
            return;
        }
        hand.scopeAt = time;
        int left = state.charge() - 1;
        if (left < 0) {
            if (!creative(player) && !Supply.takeOne(player.getInventory(), Items.REDSTONE)) {
                return;
            }
            left = GunState.CHARGE;
        }
        GunItem.setState(player.getMainHandItem(), state.withCharge(left));
    }

    /** Silah ömrünü doldurduysa ateş etmez ve nedenini yazar. */
    private boolean jammed(ServerPlayer player, Gun gun, GunState state, Hand hand) {
        if (!BarrelworksConfig.GUN_WEAR.get() || creative(player) || !state.jammed(gun)) {
            return false;
        }
        player.sendOverlayMessage(Component.translatable("barrelworks.gun.jammed").withStyle(ChatFormatting.RED));
        dryFire(player, hand);
        return true;
    }

    private static GunState worn(ServerPlayer player, GunState state) {
        return creative(player) || !BarrelworksConfig.GUN_WEAR.get() ? state : state.withFired(state.fired() + 1);
    }

    private void tickBurst(ServerPlayer player, Hand hand) {
        if (hand.burstLeft <= 0 || now < hand.burstNext) {
            return;
        }
        ItemStack stack = player.getMainHandItem();
        Gun gun = GunItem.of(stack);
        GunState state = GunItem.state(stack);
        if (gun == null || state.fireMode() != FireMode.BURST || hand.reloading != null || state.totalRounds() <= 0 || jammed(player, gun, state, hand)) {
            hand.burstLeft = 0;
            return;
        }
        hand.burstLeft--;
        hand.burstNext = now + Math.max(1, Math.round(gun.ticksPerShot()));
        GunState after = worn(player, state.consumeRound(gun));
        GunItem.setState(stack, after);
        fire(player, gun, after, hand);
    }

    private void send(ServerPlayer player, Hand hand) {
        if (!player.connection.hasChannel(GunPayload.TYPE)) {
            return;
        }
        ItemStack stack = player.getMainHandItem();
        boolean ready = ready(player);
        GunPayload next = !ready ? GunPayload.OFF : GunItem.of(stack) == null ? GunPayload.IDLE
                : new GunPayload(GunItem.loaded(stack), hand.reloading == null ? -1 : hand.tactical ? 1 : 0, true);
        if (!next.equals(hand.sent)) {
            hand.sent = next;
            PacketDistributor.sendToPlayer(player, next);
        }
    }

    // --- Ateş modu ve eklentiler

    public void cycleFireMode(ServerPlayer player) {
        ItemStack stack = player.getMainHandItem();
        Gun gun = GunItem.of(stack);
        if (gun == null || gun.fireModes().size() <= 1 || player.isSpectator()) {
            return;
        }
        GunState state = GunItem.state(stack);
        FireMode next = state.fireMode().next(gun.fireModes());
        GunItem.setState(stack, state.withFireMode(next));
        sound(player, ModSounds.FIRE_MODE_CLICK.get(), 0.7F, 1.0F);
        player.sendOverlayMessage(Component.translatable("barrelworks.gun.firemode_set",
                Component.translatable("barrelworks.firemode." + next.key())).withStyle(ChatFormatting.AQUA));
    }

    /** Sıradaki mermi çeşidini ister; silah dolu bile olsa yeni çeşitle doldurmaya başlar. */
    public void cycleRound(ServerPlayer player) {
        ItemStack stack = player.getMainHandItem();
        Gun gun = GunItem.of(stack);
        if (gun == null || player.isSpectator() || !gun.ammo().varied()) {
            return;
        }
        GunState state = GunItem.state(stack);
        Round next = AmmoRules.next(gun, state, creative(player), Supply.counts(player.getInventory(), gun.ammo()));
        if (next == state.pick()) {
            player.sendOverlayMessage(Component.translatable("barrelworks.gun.no_other_round").withStyle(ChatFormatting.GRAY));
            return;
        }
        GunItem.setState(stack, state.withPick(next));
        hand(player).reloading = null;
        player.sendOverlayMessage(Component.translatable("barrelworks.gun.round_set",
                Component.translatable("barrelworks.round." + next.key())).withStyle(ChatFormatting.AQUA));
        if (next != state.round()) {
            reload(player);
        }
    }

    private static <T> T pick(T[] values, int index) {
        return index >= 0 && index < values.length ? values[index] : null;
    }

    /** Eklentiyi takar veya çıkarır. Takılan çantadan alınır, çıkan çantaya döner; yaratıcı modda bedavadır. */
    public void refit(ServerPlayer player, int slot, int value) {
        ItemStack stack = player.getMainHandItem();
        Gun gun = GunItem.of(stack);
        if (gun == null || player.isSpectator()) {
            return;
        }
        GunState state = GunItem.state(stack);
        GunState next = switch (slot) {
            case 0 -> {
                Optic optic = pick(Optic.values(), value);
                yield optic != null && gun.supportsOptic(optic) ? state.withOptic(optic) : state;
            }
            case 1 -> {
                Muzzle muzzle = pick(Muzzle.values(), value);
                yield muzzle != null && gun.takesParts() && (muzzle != Muzzle.SUPPRESSOR || gun.supportsSuppressor()) ? state.withMuzzle(muzzle) : state;
            }
            case 2 -> {
                Mag mag = pick(Mag.values(), value);
                yield mag != null && gun.takesParts() ? state.withMag(gun, mag) : state;
            }
            case 3 -> {
                Underbarrel under = pick(Underbarrel.values(), value);
                yield under != null && (under == Underbarrel.NONE || gun.supportsUnderbarrel()) ? state.withUnderbarrel(under) : state;
            }
            default -> state;
        };
        if (!next.equals(state)) {
            if (!creative(player)) {
                Item wanted = ModItems.attachment(part(next, slot));
                if (wanted != null && !Supply.takeOne(player.getInventory(), wanted)) {
                    player.sendOverlayMessage(Component.translatable("barrelworks.gun.no_part", new ItemStack(wanted).getHoverName()).withStyle(ChatFormatting.RED));
                    return;
                }
                Item removed = ModItems.attachment(part(state, slot));
                if (removed != null) {
                    Workbench.give(player, new ItemStack(removed));
                }
                // Küçük şarjöre sığmayan mermi de çantaya döner.
                int spare = state.totalRounds() - next.totalRounds();
                if (spare > 0) {
                    Workbench.give(player, new ItemStack(ModItems.ammo(gun.ammo(), state.round()), spare));
                }
            }
            hand(player).reloading = null;
            GunItem.setState(stack, next);
            sound(player, ModSounds.ATTACH_SNAP.get(), 0.85F, 1.0F);
        }
    }

    /** Yuvadaki eklentinin anahtarı. */
    private static String part(GunState state, int slot) {
        return switch (slot) {
            case 0 -> state.optic().key();
            case 1 -> state.muzzle().key();
            case 2 -> state.mag().key();
            default -> state.underbarrel().key();
        };
    }

    // --- Doldurma

    /** Silah değiştiyse, saat geri gittiyse veya süresi çoktan dolduysa yarım kalan doldurma düşer; silah kilitlenmez. */
    private static void dropStale(ServerPlayer player, Hand hand) {
        long clock = player.level().getGameTime();
        if (hand.reloading != null && (GunItem.of(player.getMainHandItem()) != hand.reloading || player.getInventory().getSelectedSlot() != hand.slot
                || clock < hand.reloadStart || clock > hand.reloadEnd + 40)) {
            hand.reloading = null;
        }
    }

    public void reload(ServerPlayer player) {
        ItemStack stack = player.getMainHandItem();
        Gun gun = GunItem.of(stack);
        if (gun == null) {
            return;
        }
        if (!ready(player)) {
            refuse(player);
            return;
        }
        GunState state = GunItem.state(stack);
        Hand hand = hand(player);
        dropStale(player, hand);
        Round round = choice(player, gun, state);
        GunState ready = round == null ? state : AmmoRules.unloaded(state, round);
        if (hand.reloading != null || ready.room(gun) <= 0) {
            return;
        }
        if (round == null || !AmmoRules.canReload(gun, ready, creative(player), reserve(player, gun, round))) {
            player.sendOverlayMessage(Component.translatable("barrelworks.gun.no_ammo", new ItemStack(ModItems.ammo(gun.ammo())).getHoverName())
                    .withStyle(ChatFormatting.RED));
            dryFire(player, hand);
            return;
        }
        long clock = player.level().getGameTime();
        hand.reloading = gun;
        hand.tactical = state.totalRounds() > 0;
        hand.slot = player.getInventory().getSelectedSlot();
        hand.reloadStart = clock;
        hand.reloadStage = 0;
        hand.burstLeft = 0;
        if (gun.shellByShell()) {
            int each = state.effectiveShellTicks(gun);
            hand.reloadEnd = clock + (long) ready.room(gun) * each;
            hand.nextShell = clock + each;
        } else {
            hand.reloadEnd = clock + state.effectiveReloadTicks(gun, hand.tactical);
        }
    }

    private static void dryFire(ServerPlayer player, Hand hand) {
        long clock = player.level().getGameTime();
        if (AmmoRules.dryFireDue(clock, hand.lastDryFire)) {
            hand.lastDryFire = clock;
            sound(player, ModSounds.EMPTY.get(), 0.6F, 1.0F);
        }
    }

    private static void tickReload(ServerPlayer player, Hand hand) {
        if (hand.reloading == null) {
            return;
        }
        ItemStack stack = player.getMainHandItem();
        if (GunItem.of(stack) != hand.reloading || player.getInventory().getSelectedSlot() != hand.slot) {
            hand.reloading = null;
            return;
        }
        Gun gun = hand.reloading;
        GunState state = GunItem.state(stack);
        long clock = player.level().getGameTime();
        if (gun.shellByShell()) {
            if (clock >= hand.nextShell) {
                shell(player, hand, stack, gun, state, clock);
            }
            return;
        }

        // Sesler, istemcideki el hareketiyle aynı anlarda çalar.
        ReloadTimeline line = ReloadTimeline.of(gun, hand.tactical);
        double done = (clock - hand.reloadStart) / (double) Math.max(1, hand.reloadEnd - hand.reloadStart);
        if (hand.reloadStage == 0 && done >= Math.min(line.out(), line.in())) {
            hand.reloadStage = 1;
            if (line.out() <= 1) {
                sound(player, ModSounds.MAG_OUT.get(), 0.8F, 1.0F);
            }
        }
        if (hand.reloadStage == 1 && done >= line.in()) {
            hand.reloadStage = 2;
            sound(player, gun.isLauncher() ? ModSounds.RELOAD.get() : ModSounds.MAG_IN.get(), 0.9F, 1.0F);
        }
        if (hand.reloadStage == 2 && line.chambers() && done >= line.chamber()) {
            hand.reloadStage = 3;
            sound(player, ModSounds.BOLT_RELEASE.get(), 0.9F, 1.0F);
        }
        if (clock < hand.reloadEnd) {
            return;
        }
        hand.reloading = null;
        Round round = choice(player, gun, state);
        if (round == null) {
            return;
        }
        // Çeşit değiştiyse silahtaki mermi çantaya döner.
        GunState ready = AmmoRules.unloaded(state, round);
        if (ready != state && !creative(player) && state.totalRounds() > 0) {
            Workbench.give(player, new ItemStack(ModItems.ammo(gun.ammo(), state.round()), state.totalRounds()));
        }
        int rounds = creative(player) ? ready.room(gun) : Supply.take(player.getInventory(), gun.ammo(), round, ready.room(gun));
        GunItem.setState(stack, ready.reloaded(gun, rounds));
    }

    /** Pompalıya tek fişek. Ateş edilerek kesilebilir, takılan fişek takılı kalır. */
    private static void shell(ServerPlayer player, Hand hand, ItemStack stack, Gun gun, GunState state, long clock) {
        if (state.room(gun) <= 0 || !creative(player) && Supply.take(player.getInventory(), gun.ammo(), Round.BALL, 1) == 0) {
            hand.reloading = null;
            return;
        }
        GunState next = state.addOneShell(gun);
        GunItem.setState(stack, next);
        sound(player, ModSounds.SHOTGUN_SHELL.get(), 0.8F, 0.97F + player.getRandom().nextFloat() * 0.08F);
        if (AmmoRules.canReload(gun, next, creative(player), reserve(player, gun, Round.BALL))) {
            hand.nextShell = clock + state.effectiveShellTicks(gun);
            return;
        }
        hand.reloading = null;
        if (!hand.tactical) {
            sound(player, ModSounds.SHOTGUN_PUMP.get(), 0.85F, 1.0F);
        }
    }

    // --- Atış

    public void shoot(ServerPlayer player) {
        ItemStack stack = player.getMainHandItem();
        Gun gun = GunItem.of(stack);
        if (gun == null) {
            return;
        }
        if (!ready(player)) {
            refuse(player);
            return;
        }
        Hand hand = hand(player);
        dropStale(player, hand);
        GunState state = GunItem.state(stack);
        if (hand.reloading != null) {
            // Pompalı doldururken tetik doldurmayı keser ve hemen ateş eder.
            if (!gun.shellByShell() || state.loaded() == 0) {
                return;
            }
            hand.reloading = null;
        }
        FireClock timer = hand.clock(gun);
        double rate = gun.ticksPerShot();
        if (!timer.ready(now)) {
            timer.hold(now, rate);
            return;
        }
        if (jammed(player, gun, state, hand)) {
            timer.delay(now, AmmoRules.DRY_FIRE_INTERVAL);
            return;
        }
        if (state.totalRounds() <= 0) {
            timer.delay(now, AmmoRules.DRY_FIRE_INTERVAL);
            dryFire(player, hand);
            reload(player);
            return;
        }
        boolean burst = state.fireMode() == FireMode.BURST;
        timer.fired(now, burst ? gun.burstTicks(rate) : rate);
        GunState after = worn(player, state.consumeRound(gun));
        GunItem.setState(stack, after);
        if (burst && after.totalRounds() > 0) {
            hand.burstLeft = gun.burstSize() - 1;
            hand.burstNext = now + Math.max(1, Math.round(rate));
        }
        fire(player, gun, after, hand);
    }

    /** Her oyuncunun, ateş edenin ekranındaki kutusu. */
    private Map<UUID, AABB> seen(ServerPlayer shooter) {
        int back = Math.clamp(shooter.connection.latency() / 50 + 1, 0, HISTORY - 1);
        Map<UUID, AABB> seen = new HashMap<>();
        for (ServerPlayer player : shooter.level().players()) {
            Hand hand = hands.get(player.getUUID());
            if (hand != null && !hand.past.isEmpty()) {
                int skip = Math.min(back, hand.past.size() - 1);
                Iterator<AABB> past = hand.past.iterator();
                AABB box = past.next();
                while (skip-- > 0) {
                    box = past.next();
                }
                seen.put(player.getUUID(), box);
            }
        }
        return seen;
    }

    private void fire(ServerPlayer player, Gun gun, GunState state, Hand hand) {
        ServerLevel level = player.level();
        Vec3 eye = player.getEyePosition();
        Vec3 look = Vec3.directionFromRotation(player.getXRot(), player.getYRot());
        Vec3 right = look.cross(new Vec3(0, 1, 0));
        right = right.lengthSqr() < 1e-4 ? Vec3.directionFromRotation(0, player.getYRot() + 90) : right.normalize();
        Vec3 up = right.cross(look);
        double ads = aiming(hand, gun, state);
        Vec3 muzzle = eye.add(look.scale(gun.sidearm() ? 0.75 : 1.05)).add(right.scale(0.24 * (1 - ads))).add(0, -0.12, 0);

        if (gun.isLauncher()) {
            RocketEntity.spawn(level, player);
            Vec3 back = eye.subtract(look.scale(0.8));
            level.sendParticles(ParticleTypes.LARGE_SMOKE, back.x, back.y, back.z, 12, 0.25, 0.25, 0.25, 0.08);
            level.sendParticles(ParticleTypes.FLAME, back.x, back.y, back.z, 8, 0.15, 0.15, 0.15, 0.05);
            shotFx(level, player, gun, state, muzzle, muzzle);
            return;
        }

        double spread = SpreadModel.degrees(gun, state, ads, hand.speed, player.onGround(), player.isShiftKeyDown(), player.isSprinting(), hand.bloom, hand.braced);
        hand.bloom = SpreadModel.afterShot(gun, hand.bloom);
        player.setSprinting(player.isSprinting() && gun.sidearm());

        Map<UUID, AABB> seen = seen(player);
        Map<Entity, Strike> strikes = new LinkedHashMap<>();
        Vec3 end = muzzle.add(look.scale(24));
        for (int i = 0; i < gun.pellets(); i++) {
            // Sapma dairenin içine eşit dağılır; pompalının ilk saçması ortadan gider.
            double angle = level.getRandom().nextDouble() * Math.PI * 2;
            double radius = gun.pellets() > 1 && i == 0 ? 0 : Math.tan(Math.toRadians(spread)) * Math.sqrt(level.getRandom().nextDouble());
            Vec3 dir = look.add(right.scale(Math.cos(angle) * radius)).add(up.scale(Math.sin(angle) * radius)).normalize();
            List<BlockHitResult> marks = new ArrayList<>(2);
            Ballistics.ShotHit hit = Ballistics.trace(level, player, gun, state.round(), eye, dir, seen, marks);
            if (i == 0) {
                end = hit.end();
            }
            marks.forEach(mark -> mark(level, player, gun, mark));
            if (hit.target() != null) {
                double protection = hit.target() instanceof LivingEntity living ? ArmorValues.protection(living, hit.zone()) : 0;
                double damage = DamageTable.bullet(gun, hit.distance(), hit.zone()) * hit.penetration()
                        * state.round().damage() * state.round().passes(gun.ammo(), protection);
                strikes.computeIfAbsent(hit.target(), key -> new Strike()).add(damage, protection, hit.distance(), hit.zone(), dir);
            }
        }
        strikes.forEach((target, strike) -> strike(player, gun, target, strike));
        casing(player, gun, hand);
        shotFx(level, player, gun, state, muzzle, end);
    }

    /** Kovanlar beşer beşer yere düşer; tek tek düşseydi uzun taramada yüzlerce eşya olurdu. */
    private static void casing(ServerPlayer player, Gun gun, Hand hand) {
        if (!gun.ammo().varied() || creative(player) || !BarrelworksConfig.DROP_CASINGS.get() || ++hand.casings < 5) {
            return;
        }
        Vec3 side = Vec3.directionFromRotation(0, player.getYRot() + 90);
        ItemEntity item = new ItemEntity(player.level(), player.getX() + side.x * 0.5, player.getY() + 0.9, player.getZ() + side.z * 0.5,
                new ItemStack(ModItems.CASING.get(), hand.casings), side.x * 0.1, 0.12, side.z * 0.1);
        item.setPickUpDelay(20);
        player.level().addFreshEntity(item);
        hand.casings = 0;
    }

    /** Ayarlardaki çarpanlar: genel hasar ve bosslara azaltma. */
    static double scaled(Entity target, double damage) {
        Entity whole = target instanceof PartEntity<?> part ? part.getParent() : target;
        return damage * BarrelworksConfig.DAMAGE.get() * (Ballistics.tagged(whole, Ballistics.BOSSES) ? BarrelworksConfig.BOSS_DAMAGE.get() : 1);
    }

    private static DamageSource source(ServerLevel level, ResourceKey<DamageType> type, Entity direct, Entity shooter) {
        return new DamageSource(level.registryAccess().lookupOrThrow(Registries.DAMAGE_TYPE).getOrThrow(type), direct, shooter);
    }

    static DamageSource rocket(ServerLevel level, Entity rocket, Entity shooter) {
        return source(level, ROCKET, rocket, shooter);
    }

    private static void strike(ServerPlayer shooter, Gun gun, Entity target, Strike strike) {
        ServerLevel level = shooter.level();
        float damage = (float) scaled(target, strike.damage);
        if (target instanceof TargetDummyEntity dummy) {
            dummy.record(shooter, damage, strike.protection / strike.hits, strike.zone());
            hitmarker(shooter, strike.zone() == HitZone.HEAD ? CombatEventPayload.HIT_HEADSHOT : CombatEventPayload.HIT_BODY);
            return;
        }
        DamageSource source = source(level, BULLET, shooter, shooter);
        if (!(target instanceof LivingEntity victim)) {
            if (target.hurtServer(level, source, damage)) {
                hitmarker(shooter, target.isAlive() ? CombatEventPayload.HIT_BODY : CombatEventPayload.HIT_KILL);
            }
            return;
        }
        // Her mermi işler; merminin kendisi de sonraki kılıç darbesine karşı koruma vermez.
        var cooldown = victim.damageCooldownTime;
        victim.damageCooldownTime = 0;
        float before = victim.getHealth();
        boolean hurt = victim.hurtServer(level, source, damage);
        victim.damageCooldownTime = cooldown;
        if (!hurt) {
            return;
        }
        ModEffects.wound(victim, before - victim.getHealth());
        strike.zones.forEach(zone -> ArmorValues.wear(victim, zone, level.getGameTime()));
        // Tarama hedefi yerine çivilemesin diye yalnız yakındaki pompalı iter, değen saçma kadar.
        if (gun.weaponClass() == Gun.WeaponClass.SHOTGUN && strike.distance < gun.nearBlocks()) {
            double push = 0.65 * strike.hits / gun.pellets();
            victim.push(strike.direction.x * push, 0.08, strike.direction.z * push);
            victim.syncVelocity = true;
        }
        if (victim instanceof ServerPlayer player) {
            hurtFrom(player, shooter.position(), damage);
        }
        boolean head = strike.zone() == HitZone.HEAD;
        level.sendParticles(ParticleTypes.CRIT, victim.getX(), victim.getY(head ? 0.9 : 0.55), victim.getZ(), head ? 10 : 5, 0.25, 0.25, 0.25, 0.12);
        hitmarker(shooter, victim.isDeadOrDying() ? CombatEventPayload.HIT_KILL : head ? CombatEventPayload.HIT_HEADSHOT : CombatEventPayload.HIT_BODY);
    }

    // --- Bildirimler

    private static void mark(ServerLevel level, ServerPlayer player, Gun gun, BlockHitResult mark) {
        Vec3 at = mark.getLocation();
        BlockPos block = mark.getBlockPos();
        int size = switch (gun.weaponClass()) {
            case SHOTGUN -> CombatEventPayload.MARK_PELLET;
            case PISTOL, SMG -> CombatEventPayload.MARK_LIGHT;
            case SNIPER -> CombatEventPayload.MARK_HEAVY;
            default -> CombatEventPayload.MARK_RIFLE;
        };
        CombatEventPayload hole = CombatEventPayload.bulletHole(at.x, at.y, at.z, mark.getDirection().ordinal(), size, block.getX(), block.getY(), block.getZ());
        for (ServerPlayer viewer : level.players()) {
            if (viewer == player || viewer.distanceToSqr(at) <= 128 * 128) {
                tell(viewer, hole);
            }
        }
    }

    /** Atışı duyabilecek ve görebilecek herkese bildirir. Ateş eden kendi sesini ve alevini beklemeden üretir. */
    private static void shotFx(ServerLevel level, ServerPlayer player, Gun gun, GunState state, Vec3 muzzle, Vec3 end) {
        CombatEventPayload shot = CombatEventPayload.shotFx(player.getId(), gun.key(), state.suppressed(), state.round() == Round.TRACER, muzzle.x, muzzle.y, muzzle.z, end.x, end.y, end.z);
        double reach = state.heardFrom();
        for (ServerPlayer viewer : level.players()) {
            if (viewer.distanceToSqr(player) <= reach * reach) {
                tell(viewer, shot);
            }
        }
    }

    private static void tell(ServerPlayer player, CombatEventPayload event) {
        if (player.connection.hasChannel(CombatEventPayload.TYPE)) {
            PacketDistributor.sendToPlayer(player, event);
        }
    }

    static void hurtFrom(ServerPlayer victim, Vec3 from, float damage) {
        tell(victim, CombatEventPayload.damageDir(from.x, from.z, damage));
    }

    static void hitmarker(ServerPlayer shooter, int tier) {
        tell(shooter, CombatEventPayload.hitmarker(tier));
        SoundEvent sound = switch (tier) {
            case CombatEventPayload.HIT_HEADSHOT -> ModSounds.HIT_HEADSHOT.get();
            case CombatEventPayload.HIT_KILL -> ModSounds.HIT_KILL.get();
            default -> ModSounds.HIT_BODY.get();
        };
        shooter.connection.send(new ClientboundSoundPacket(BuiltInRegistries.SOUND_EVENT.wrapAsHolder(sound), SoundSource.PLAYERS,
                shooter.getX(), shooter.getY(), shooter.getZ(), 0.85F, 1.0F, shooter.getRandom().nextLong()));
    }

    private static void sound(ServerPlayer player, SoundEvent sound, float volume, float pitch) {
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(), sound, SoundSource.PLAYERS, volume, pitch);
    }
}
