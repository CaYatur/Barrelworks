package com.cayadev.barrelworks.gun;

import com.cayadev.barrelworks.core.Bomb;
import com.cayadev.barrelworks.core.SmokeCloud;
import com.cayadev.barrelworks.core.SmokePuffs;
import com.cayadev.barrelworks.net.SmokePayload;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/** Dağılmamış sis bulutları. Silahlı yağmacı ve taret, oyuncular gibi sisin arkasını göremez. */
public final class Smoke {
    private record Live(ResourceKey<Level> where, SmokeCloud cloud) {
    }

    private static final List<Live> LIVE = new ArrayList<>();
    /** Görüşün bundan azı geçiyorsa hedef seçilmez. */
    private static final double HIDDEN = 0.25;

    private Smoke() {
    }

    static void add(ServerLevel level, Vec3 at) {
        LIVE.add(new Live(level.dimension(), new SmokeCloud(at.x, at.y - 0.5, at.z, Bomb.SMOKE_RADIUS, 0, Bomb.SMOKE_TICKS)));
        level.players().forEach(Smoke::send);
    }

    public static boolean hides(ServerLevel level, Vec3 from, Vec3 to) {
        for (Live live : LIVE) {
            if (live.where == level.dimension() && SmokePuffs.clarity(live.cloud, live.cloud.ageTicks(), from.x, from.y, from.z, to.x, to.y, to.z) < HIDDEN) {
                return true;
            }
        }
        return false;
    }

    public static int count() {
        return LIVE.size();
    }

    @SubscribeEvent
    public static void onTick(ServerTickEvent.Post event) {
        if (LIVE.isEmpty()) {
            return;
        }
        LIVE.replaceAll(live -> new Live(live.where, live.cloud.ticked()));
        LIVE.removeIf(live -> live.cloud.expired());
        // Yeni gelen ve dünya değiştiren oyuncu da görsün diye arada bir yeniden gider.
        if (event.getServer().getTickCount() % 10 == 0 || LIVE.isEmpty()) {
            event.getServer().getPlayerList().getPlayers().forEach(Smoke::send);
        }
    }

    @SubscribeEvent
    public static void onStopped(ServerStoppedEvent event) {
        LIVE.clear();
    }

    private static void send(ServerPlayer player) {
        if (player.connection.hasChannel(SmokePayload.TYPE)) {
            PacketDistributor.sendToPlayer(player, new SmokePayload(LIVE.stream().filter(live -> live.where == player.level().dimension()).map(Live::cloud).toList()));
        }
    }
}
