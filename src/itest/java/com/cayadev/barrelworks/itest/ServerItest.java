package com.cayadev.barrelworks.itest;

import com.cayadev.barrelworks.entity.ModEntities;
import com.cayadev.barrelworks.gun.TargetDummyEntity;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerStartedEvent;

/** Sunucu denemelerini başlatır. "silah" sahte oyuncularla, "istemci" gerçek istemciye sahne hazırlar. */
@Mod("barrelworks_itest")
public final class ServerItest {
    public ServerItest() {
        Map<String, Driver.Script> parts = new HashMap<>(Map.of(
                "silah", driver -> new GunRange(driver, new Bot(driver.server, "nisanci"), new Bot(driver.server, "hedef")).run(),
                "tezgah", driver -> new BenchRange(driver, new Bot(driver.server, "usta")).run(),
                "zirh", driver -> new ArmorRange(driver, new Bot(driver.server, "tetik"), new Bot(driver.server, "zirhli")).run(),
                "eklenti", driver -> new PartRange(driver, new Bot(driver.server, "ustabasi")).run(),
                "dunya", driver -> new WorldRange(driver, new Bot(driver.server, "gezgin")).run(),
                "bomba", driver -> new BombRange(driver, new Bot(driver.server, "atici"), new Bot(driver.server, "komsu")).run(),
                "istemci", ServerItest::client));
        parts.put("hayatta", driver -> new SurvivalRun(driver, new Bot(driver.server, "sifirdan")).run());
        parts.put("duello", driver -> new DuelRun(driver, new Bot(driver.server, "kirmizi"), new Bot(driver.server, "mavi")).run());
        parts.put("uzun", driver -> new LongRun(driver, List.of(new Bot(driver.server, "bir"), new Bot(driver.server, "iki"), new Bot(driver.server, "uc"), new Bot(driver.server, "dort"))).run());
        parts.put("yeniden1", driver -> new RestartRun(driver, new Bot(driver.server, "donen")).before());
        parts.put("yeniden2", driver -> new RestartRun(driver, new Bot(driver.server, "donen")).after());
        parts.put("saglam", driver -> new SafetyRun(driver, new Bot(driver.server, "supheci"), new Bot(driver.server, "ikinci")).run());
        parts.put("saha", driver -> new FieldRun(driver, new Bot(driver.server, "istihkam"), new Bot(driver.server, "yabanci")).run());
        parts.put("ikisi", driver -> new TogetherRun(driver, new Bot(driver.server, "ikili")).run());
        Driver.Script script = parts.get(System.getProperty("barrelworks.itest", ""));
        if (script != null) {
            NeoForge.EVENT_BUS.addListener((ServerStartedEvent event) -> {
                Driver driver = new Driver(event.getServer());
                NeoForge.EVENT_BUS.register(driver);
                driver.start(script);
            });
        }
    }

    private static ServerPlayer guest(Driver d) {
        return d.server.getPlayerList().getPlayerByName("Deneme");
    }

    private static void client(Driver d) throws Exception {
        // İstemci denemesinde beklenmeyen bir yaralanma olursa nedeni günlükte dursun.
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent event) -> {
            if (event.getEntity() instanceof ServerPlayer player && player == guest(d)) {
                d.note("yaralandı: " + event.getSource().type().msgId() + " " + event.getAmount() + " yer " + player.position() + " düşüş " + player.fallDistance
                        + " yerde " + player.onGround() + " kubbe " + com.cayadev.barrelworks.item.Gear.gliding(player));
            }
        });
        ServerLevel level = d.server.overworld();
        d.console("gamerule spawn_mobs false");
        d.console("gamerule advance_time false");
        d.console("time set 6000");
        d.console("gamerule send_command_feedback false");
        d.console("gamerule show_advancement_messages false");
        d.waitFor("istemci", 6000, () -> guest(d) != null);
        Stage.build(d);
        Bot model = new Bot(d.server, "nobetci");
        d.run(() -> {
            model.join();
            // Oyuncunun solunda, yandan görünecek yöne bakar; elindeki silah hep oyuncununkidir.
            model.player.teleportTo(level, -1.3, GunRange.Y, -1.7, java.util.Set.of(), -129.3F, 0, true);
            d.server.getPlayerList().op(guest(d).nameAndId());
            guest(d).setGameMode(GameType.CREATIVE);
            guest(d).teleportTo(level, 0.5, GunRange.Y, 0.5, java.util.Set.of(), -90, 0, true);
            for (int i = 0; i < 2; i++) {
                TargetDummyEntity dummy = new TargetDummyEntity(ModEntities.TARGET_DUMMY.get(), level);
                dummy.setPos(6.5, GunRange.Y, 0.5 + i * 3);
                dummy.setYRot(90);
                if (i == 1) {
                    dummy.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.NETHERITE_CHESTPLATE));
                }
                level.addFreshEntity(dummy);
            }
            // Üç kademe tezgâh, oyuncunun arkasında yan yana.
            for (int i = 0; i < 3; i++) {
                level.setBlockAndUpdate(new net.minecraft.core.BlockPos(-3, GunRange.Y, 1 + i * 2), com.cayadev.barrelworks.block.ModBlocks.GUN_BENCH.get().defaultBlockState()
                        .setValue(com.cayadev.barrelworks.block.GunBenchBlock.FACING, net.minecraft.core.Direction.EAST).setValue(com.cayadev.barrelworks.block.GunBenchBlock.TIER, i + 1));
            }
        });
        for (int i = 0; i < 6000 && d.get(() -> guest(d) != null); i++) {
            d.run(() -> {
                ItemStack held = guest(d) == null ? ItemStack.EMPTY : guest(d).getMainHandItem();
                if (!ItemStack.matches(held, model.player.getMainHandItem())) {
                    model.player.setItemInHand(InteractionHand.MAIN_HAND, held.copy());
                }
            });
            d.ticks(4);
        }
    }
}
