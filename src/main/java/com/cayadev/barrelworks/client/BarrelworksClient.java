package com.cayadev.barrelworks.client;

import com.cayadev.barrelworks.Barrelworks;
import com.cayadev.barrelworks.block.GunBenchBlock;
import com.cayadev.barrelworks.compat.client.ClientSetup;
import com.cayadev.barrelworks.core.Gun;
import com.cayadev.barrelworks.block.ModBlocks;
import com.cayadev.barrelworks.entity.ModEntities;
import com.cayadev.barrelworks.gun.GunItem;
import com.cayadev.barrelworks.item.GuideItem;
import com.cayadev.barrelworks.item.ModItems;
import com.cayadev.barrelworks.item.ModParticles;
import com.cayadev.barrelworks.net.ActionPayload;
import com.cayadev.barrelworks.net.CombatEventPayload;
import com.cayadev.barrelworks.net.GunPayload;
import com.mojang.blaze3d.platform.InputConstants;
import com.cayadev.barrelworks.net.SmokePayload;
import net.minecraft.ChatFormatting;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.entity.PillagerRenderer;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.client.renderer.entity.state.IllagerRenderState;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.illager.AbstractIllager;
import net.minecraft.world.entity.monster.illager.Pillager;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.renderstate.RegisterRenderStateModifiersEvent;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import net.neoforged.neoforge.client.network.event.RegisterClientPayloadHandlersEvent;
import net.neoforged.neoforge.client.settings.IKeyConflictContext;
import net.neoforged.neoforge.client.settings.KeyConflictContext;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

/** İstemci tarafının kayıtları: tuşlar, ekran katmanı, çizerler, parçacıklar ve paketler. */
@Mod(value = Barrelworks.ID, dist = Dist.CLIENT)
public final class BarrelworksClient {
    /** Tuşlar yalnız bu modun silahı eldeyken çalışır; aynı tuşu kullanan başka modlarla çakışmaz. */
    private static final IKeyConflictContext HOLDING = new IKeyConflictContext() {
        @Override
        public boolean isActive() {
            return KeyConflictContext.IN_GAME.isActive() && holding();
        }

        @Override
        public boolean conflicts(IKeyConflictContext other) {
            return other == this;
        }
    };

    private static final KeyMapping.Category CATEGORY = new KeyMapping.Category(Barrelworks.id("main"));
    static final KeyMapping RELOAD = key("reload", InputConstants.KEY_R);
    static final KeyMapping ADS = key("ads", InputConstants.UNKNOWN.getValue());
    static final KeyMapping REFIT = key("refit", InputConstants.KEY_Z);
    static final KeyMapping FIRE_MODE = key("fire_mode", InputConstants.KEY_B);
    static final KeyMapping ROUND = key("round", InputConstants.KEY_X);
    static final KeyMapping INSPECT = key("inspect", InputConstants.KEY_Y);

    static final KeyMapping GOGGLES = new KeyMapping("key.barrelworks.goggles", KeyConflictContext.IN_GAME, InputConstants.Type.KEYBOARD, InputConstants.KEY_N, CATEGORY);
    static final KeyMapping VEST = new KeyMapping("key.barrelworks.vest", KeyConflictContext.IN_GAME, InputConstants.Type.KEYBOARD, InputConstants.KEY_H, CATEGORY);

    public BarrelworksClient(IEventBus modBus) {
        modBus.addListener(BarrelworksClient::registerKeys);
        modBus.addListener(BarrelworksClient::registerPayloads);
        modBus.addListener(BarrelworksClient::registerItemExtensions);
        modBus.addListener(BarrelworksClient::registerPoses);
        ClientSetup setup = new ClientSetup(modBus);
        setup.entity(ModEntities.RK7_ROCKET, ThrownItemRenderer::new);
        setup.entity(ModEntities.BL40_GRENADE, ThrownItemRenderer::new);
        setup.entity(ModEntities.TARGET_DUMMY, TargetDummyRenderer::new);
        setup.entity(ModEntities.RANGE_TARGET, TargetDummyRenderer::new);
        setup.entity(ModEntities.BOMB, BombRenderer::new);
        setup.block(ModBlocks.TURRET_ENTITY, TurretRenderer::new);
        setup.block(ModBlocks.GUN_RACK_ENTITY, GunRackRenderer::new);
        setup.block(ModBlocks.RANGE_BOARD_ENTITY, RangeBoardRenderer::new);
        setup.particle(ModParticles.SHELL_CASING, ShellCasingParticle::brass);
        setup.particle(ModParticles.SHELL_HULL, ShellCasingParticle::hull);
        setup.particle(ModParticles.GUN_SMOKE, GunParticle::smoke);
        setup.particle(ModParticles.IMPACT_DUST, GunParticle::dust);
        setup.particle(ModParticles.IMPACT_SPARK, GunParticle::spark);
        setup.hud(Barrelworks.id("gear"), GearView::render);
        setup.hud(Barrelworks.id("gun"), GunHud::render);
        setup.hideCrosshair(() -> GunHud.hidesCrosshair() || GearView.hidesCrosshair());
        NeoForge.EVENT_BUS.register(SmokeClouds.class);
        GunBenchBlock.opener = pos -> Minecraft.getInstance().gui.setScreen(new BenchScreen(pos.immutable()));
        GuideItem.opener = () -> Minecraft.getInstance().gui.setScreen(new GuideScreen());
        NeoForge.EVENT_BUS.register(BarrelworksClient.class);
        NeoForge.EVENT_BUS.register(GearView.class);
        NeoForge.EVENT_BUS.register(GunHud.class);
        NeoForge.EVENT_BUS.register(GunAnimator.class);
        NeoForge.EVENT_BUS.register(BulletHoleDecals.class);
        NeoForge.EVENT_BUS.register(GunFx.class);
        NeoForge.EVENT_BUS.register(ScopeVision.class);
    }

    private static KeyMapping key(String name, int code) {
        return new KeyMapping("key.barrelworks." + name, HOLDING, InputConstants.Type.KEYBOARD, code, CATEGORY);
    }

    private static boolean holding() {
        return Minecraft.getInstance().player != null && GunItem.of(Minecraft.getInstance().player.getMainHandItem()) != null;
    }

    private static void registerKeys(RegisterKeyMappingsEvent event) {
        event.registerCategory(CATEGORY);
        for (KeyMapping key : new KeyMapping[] {RELOAD, ADS, REFIT, FIRE_MODE, ROUND, INSPECT, GOGGLES, VEST}) {
            event.register(key);
        }
    }

    /** Dışarıdan bakınca silah iki elle tutulur. */
    private static void registerItemExtensions(RegisterClientExtensionsEvent event) {
        IClientItemExtensions pose = new IClientItemExtensions() {
            @Override
            public HumanoidModel.ArmPose getArmPose(LivingEntity entity, InteractionHand hand, ItemStack stack) {
                if (hand != InteractionHand.MAIN_HAND) {
                    return null;
                }
                boolean aiming = entity == Minecraft.getInstance().player ? GunAnimator.isAiming() : entity.isCrouching();
                return aiming ? HumanoidModel.ArmPose.BOW_AND_ARROW : HumanoidModel.ArmPose.CROSSBOW_HOLD;
            }
        };
        for (Gun gun : Gun.values()) {
            event.registerItem(pose, ModItems.gun(gun));
        }
    }

    /** Silahlı yağmacı silahını arbalet gibi iki elle doğrultur. */
    private static void registerPoses(RegisterRenderStateModifiersEvent event) {
        event.registerEntityModifier(PillagerRenderer.class, (Pillager pillager, IllagerRenderState state) -> {
            if (GunItem.of(pillager.getMainHandItem()) != null) {
                state.armPose = AbstractIllager.IllagerArmPose.CROSSBOW_HOLD;
            }
        });
    }

    private static void registerPayloads(RegisterClientPayloadHandlersEvent event) {
        event.register(GunPayload.TYPE, (payload, context) -> GunHud.update(payload));
        event.register(SmokePayload.TYPE, (payload, context) -> SmokeClouds.update(payload));
        event.register(CombatEventPayload.TYPE, (payload, context) -> GunHud.handleCombatEvent(payload));
    }

    @SubscribeEvent
    public static void onTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        while (RELOAD.consumeClick()) {
            act(ActionPayload.RELOAD);
        }
        while (FIRE_MODE.consumeClick()) {
            act(ActionPayload.FIRE_MODE);
        }
        while (ROUND.consumeClick()) {
            act(ActionPayload.ROUND);
        }
        while (REFIT.consumeClick()) {
            if (holding() && mc.gui.screen() == null) {
                mc.gui.setScreen(new GunRefitScreen());
            }
        }
        while (GOGGLES.consumeClick()) {
            if (mc.player != null && mc.player.getItemBySlot(EquipmentSlot.HEAD).is(ModItems.NIGHT_GOGGLES.get())) {
                GearView.act(ActionPayload.GOGGLES);
            }
        }
        while (VEST.consumeClick()) {
            if (mc.player != null && mc.player.getItemBySlot(EquipmentSlot.CHEST).is(ModItems.AMMO_VEST.get())) {
                GearView.act(ActionPayload.VEST);
            }
        }
        while (INSPECT.consumeClick()) {
            GunAnimator.startInspect();
        }
    }

    private static void act(int action) {
        if (holding() && Minecraft.getInstance().player.connection.hasChannel(ActionPayload.TYPE)) {
            ClientPacketDistributor.sendToServer(new ActionPayload(action));
        }
    }

    @SubscribeEvent
    public static void onDisconnect(ClientPlayerNetworkEvent.LoggingOut event) {
        GunHud.clear();
        BulletHoleDecals.clear();
        SmokeClouds.clear();
    }

    /** Yeniden doğma ve dünya değişimi: sunucu silahın yarım kalan işlerini siler, istemci de baştan başlar. */
    @SubscribeEvent
    public static void onClone(ClientPlayerNetworkEvent.Clone event) {
        GunAnimator.clear();
        GunFx.clear();
    }

    @SubscribeEvent
    public static void onItemTooltip(ItemTooltipEvent event) {
        Identifier id = BuiltInRegistries.ITEM.getKey(event.getItemStack().getItem());
        String key = "tooltip.barrelworks." + id.getPath();
        if (id.getNamespace().equals(Barrelworks.ID) && Language.getInstance().has(key)) {
            event.getToolTip().add(Component.translatable(key).withStyle(ChatFormatting.GRAY));
        }
    }
}
