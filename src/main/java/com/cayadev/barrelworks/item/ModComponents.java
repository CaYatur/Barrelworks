package com.cayadev.barrelworks.item;

import com.cayadev.barrelworks.Barrelworks;
import com.cayadev.barrelworks.core.Attachment.Mag;
import com.cayadev.barrelworks.core.Attachment.Muzzle;
import com.cayadev.barrelworks.core.Attachment.Optic;
import com.cayadev.barrelworks.core.Attachment.Underbarrel;
import com.cayadev.barrelworks.core.FireMode;
import com.cayadev.barrelworks.core.GunState;
import com.cayadev.barrelworks.core.Paint;
import com.cayadev.barrelworks.core.Round;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.function.Supplier;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Eşyaların taşıdığı ek bilgiler. */
public final class ModComponents {
    public static final DeferredRegister.DataComponents TYPES = DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, Barrelworks.ID);

    private static final Codec<GunState> GUN_STATE_CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.INT.fieldOf("loaded").forGetter(GunState::loaded),
            Codec.BOOL.optionalFieldOf("chambered", false).forGetter(GunState::chambered),
            Codec.STRING.optionalFieldOf("fire_mode", "semi").xmap(FireMode::parse, FireMode::key).forGetter(GunState::fireMode),
            Codec.STRING.optionalFieldOf("optic", "iron").xmap(Optic::parse, Optic::key).forGetter(GunState::optic),
            Codec.STRING.optionalFieldOf("muzzle", "none").xmap(Muzzle::parse, Muzzle::key).forGetter(GunState::muzzle),
            Codec.STRING.optionalFieldOf("mag", "standard").xmap(Mag::parse, Mag::key).forGetter(GunState::mag),
            Codec.STRING.optionalFieldOf("underbarrel", "none").xmap(Underbarrel::parse, Underbarrel::key).forGetter(GunState::underbarrel),
            Codec.STRING.optionalFieldOf("round", "ball").xmap(Round::parse, Round::key).forGetter(GunState::round),
            Codec.STRING.optionalFieldOf("pick", "ball").xmap(Round::parse, Round::key).forGetter(GunState::pick),
            Codec.INT.optionalFieldOf("fired", 0).forGetter(GunState::fired),
            Codec.INT.optionalFieldOf("charge", 0).forGetter(GunState::charge)
    ).apply(instance, GunState::new));

    private static final StreamCodec<RegistryFriendlyByteBuf, GunState> GUN_STATE_STREAM = StreamCodec.of(
            (buf, state) -> {
                buf.writeVarInt(state.loaded());
                buf.writeBoolean(state.chambered());
                buf.writeVarInt(state.fireMode().ordinal());
                buf.writeVarInt(state.optic().ordinal());
                buf.writeVarInt(state.muzzle().ordinal());
                buf.writeVarInt(state.mag().ordinal());
                buf.writeVarInt(state.underbarrel().ordinal());
                buf.writeVarInt(state.round().ordinal());
                buf.writeVarInt(state.pick().ordinal());
                buf.writeVarInt(state.fired());
                buf.writeVarInt(state.charge());
            },
            buf -> new GunState(
                    buf.readVarInt(),
                    buf.readBoolean(),
                    FireMode.values()[Math.clamp(buf.readVarInt(), 0, FireMode.values().length - 1)],
                    Optic.values()[Math.clamp(buf.readVarInt(), 0, Optic.values().length - 1)],
                    Muzzle.values()[Math.clamp(buf.readVarInt(), 0, Muzzle.values().length - 1)],
                    Mag.values()[Math.clamp(buf.readVarInt(), 0, Mag.values().length - 1)],
                    Underbarrel.values()[Math.clamp(buf.readVarInt(), 0, Underbarrel.values().length - 1)],
                    Round.values()[Math.clamp(buf.readVarInt(), 0, Round.values().length - 1)],
                    Round.values()[Math.clamp(buf.readVarInt(), 0, Round.values().length - 1)],
                    buf.readVarInt(),
                    buf.readVarInt()
            )
    );

    /** Silahın tam durumu: şarjör, namlu içi (+1), ateş modu ve 4 eklenti yuvası. */
    public static final Supplier<DataComponentType<GunState>> GUN_STATE = TYPES.registerComponentType("gun_state",
            builder -> builder.persistent(GUN_STATE_CODEC).networkSynchronized(GUN_STATE_STREAM));

    /** Silahın boyası; boyasızda yoktur. Eşya modeli dokusunu buna göre seçer. */
    public static final Supplier<DataComponentType<Paint>> PAINT = TYPES.registerComponentType("paint",
            builder -> builder.persistent(Codec.STRING.xmap(Paint::parse, Paint::key)).networkSynchronized(ByteBufCodecs.STRING_UTF8.map(Paint::parse, Paint::key).cast()));

    /** Gözlük açık, paraşüt açık. */
    public static final Supplier<DataComponentType<Boolean>> ON = TYPES.registerComponentType("on",
            builder -> builder.persistent(Codec.BOOL).networkSynchronized(ByteBufCodecs.BOOL.cast()));

    /** Gözlüğün kalan pili, saniye. */
    public static final Supplier<DataComponentType<Integer>> CHARGE = TYPES.registerComponentType("charge",
            builder -> builder.persistent(Codec.INT).networkSynchronized(ByteBufCodecs.VAR_INT.cast()));

    private ModComponents() {
    }
}
