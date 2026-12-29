package com.cayadev.barrelworks.itest;

import com.cayadev.barrelworks.block.GunBenchBlock;
import com.cayadev.barrelworks.block.ModBlocks;
import com.cayadev.barrelworks.core.Attachment;
import com.cayadev.barrelworks.core.Gun;
import com.cayadev.barrelworks.core.GunState;
import com.cayadev.barrelworks.core.RangeScore;
import com.cayadev.barrelworks.entity.ModEntities;
import com.cayadev.barrelworks.gun.GunItem;
import com.cayadev.barrelworks.gun.TargetDummyEntity;
import com.cayadev.barrelworks.item.ModItems;
import com.cayadev.barrelworks.world.RangeBoardEntity;
import com.cayadev.barrelworks.world.TurretEntity;
import java.util.List;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.AABB;

/** Sunucu kapanıp açılınca her şey yerinde mi. Aynı dünya klasöründe iki ayrı sunucu olarak koşar. */
final class RestartRun {
    private static final int Y = GunRange.Y;
    private static final BlockPos BENCH = new BlockPos(2, Y, 0);
    private static final BlockPos TURRET = new BlockPos(4, Y, 0);
    private static final BlockPos BOARD = new BlockPos(6, Y, 0);
    private static final GunState WORN = GunState.defaultFor(Gun.TK4).withOptic(Attachment.Optic.HOLO).withFired(1234).withAmmo(17, true);

    private final Driver d;
    private final Bot a;

    RestartRun(Driver d, Bot a) {
        this.d = d;
        this.a = a;
    }

    private ServerLevel level() {
        return d.server.overworld();
    }

    /** Birinci sunucu: kurar, oyuncu çıkar, düzgün kapanır. */
    void before() throws Exception {
        d.console("gamerule spawn_mobs false");
        d.console("forceload add 0 0");
        d.run(() -> {
            GunRange.platform(level());
            a.join();
            a.player.setGameMode(GameType.SURVIVAL);
            a.player.teleportTo(level(), 0.5, Y, 0.5, Set.of(), 0, 0, true);
            level().setBlockAndUpdate(BENCH, ModBlocks.GUN_BENCH.get().defaultBlockState().setValue(GunBenchBlock.TIER, 3));
            level().setBlockAndUpdate(TURRET, ModBlocks.TURRET.get().defaultBlockState());
            ((TurretEntity) level().getBlockEntity(TURRET)).load(123);
            level().setBlockAndUpdate(BOARD, ModBlocks.RANGE_BOARD.get().defaultBlockState());
            RangeBoardEntity board = (RangeBoardEntity) level().getBlockEntity(BOARD);
            board.record("Defne", 310);
            board.record("Efe", 415);
            ItemStack gun = new ItemStack(ModItems.gun(Gun.TK4));
            GunItem.setState(gun, WORN);
            a.player.getInventory().setItem(3, gun);
            ItemStack vest = new ItemStack(ModItems.allArmor().get(1));
            vest.setDamageValue(77);
            a.player.setItemSlot(EquipmentSlot.CHEST, vest);
            TargetDummyEntity dummy = new TargetDummyEntity(ModEntities.TARGET_DUMMY.get(), level());
            dummy.setPos(8.5, Y, 3.5);
            level().addFreshEntity(dummy);
        });
        d.ticks(60);
        d.check("birinci sunucu kuruldu", true);
        d.run(a::leave);
        d.ticks(40);
    }

    /** İkinci sunucu: aynı oyuncu geri gelir. */
    void after() throws Exception {
        d.run(() -> {
            level().getChunk(0, 0);
            a.join();
        });
        d.ticks(60);
        d.check("tezgâhın kademesi kalır", () -> level().getBlockState(BENCH).is(ModBlocks.GUN_BENCH.get()) && level().getBlockState(BENCH).getValue(GunBenchBlock.TIER) == 3);
        d.check("taretin mermisi kalır", () -> level().getBlockEntity(TURRET) instanceof TurretEntity turret && turret.rounds() == 123);
        d.check("poligonun sıralaması kalır", () -> level().getBlockEntity(BOARD) instanceof RangeBoardEntity board
                && board.best().equals(List.of(new RangeScore.Entry("Efe", 415), new RangeScore.Entry("Defne", 310))));
        d.check("silahın mermisi, eklentisi ve yıpranması kalır", () -> WORN.equals(GunItem.state(a.player.getInventory().getItem(3))));
        d.check("zırh üstünde ve yıpranmasıyla kalır", () -> a.player.getItemBySlot(EquipmentSlot.CHEST).is(ModItems.allArmor().get(1)) && a.player.getItemBySlot(EquipmentSlot.CHEST).getDamageValue() == 77);
        d.check("hedef kuklası kalır", () -> level().getEntitiesOfClass(TargetDummyEntity.class, new AABB(BENCH).inflate(20)).size() == 1);
        d.run(a::leave);
    }
}
