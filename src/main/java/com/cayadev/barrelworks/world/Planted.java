package com.cayadev.barrelworks.world;

import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;

/** Yere konan patlayıcı: sahibini bilir, bir kez patlar. */
public abstract class Planted extends BlockEntity {
    private UUID owner;
    /** Patlamasına kalan tick; -1 beklemede. */
    protected int fuse = -1;

    protected Planted(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    void own(ServerPlayer player) {
        owner = player.getUUID();
        setChanged();
    }

    UUID owner() {
        return owner;
    }

    boolean ownedBy(ServerPlayer player) {
        return player.getUUID().equals(owner);
    }

    ServerPlayer ownerIn(ServerLevel level) {
        return owner == null ? null : level.getServer().getPlayerList().getPlayer(owner);
    }

    /** Birkaç tick sonra patlar; yan yana patlayıcılar aynı anda değil sırayla gider. */
    public void soon() {
        if (fuse < 0) {
            fuse = 3;
        }
    }

    /** Blok gider, patlama olur. Yol açtığı patlamalar bunu yeniden patlatmasın diye önce blok kalkar. */
    public final void burst(ServerLevel level) {
        if (isRemoved()) {
            return;
        }
        ServerPlayer by = ownerIn(level);
        level.removeBlock(worldPosition, false);
        blast(level, Vec3.atCenterOf(worldPosition), by);
    }

    protected abstract void blast(ServerLevel level, Vec3 at, ServerPlayer by);

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        if (owner != null) {
            output.putString("owner", owner.toString());
        }
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        String id = input.getStringOr("owner", "");
        owner = id.isEmpty() ? null : UUID.fromString(id);
    }
}
