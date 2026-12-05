package embinmc.mod.poosmp.item.component;

import com.mojang.serialization.Codec;
import embinmc.mod.poosmp.PooSMPMod;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.Unit;

import java.util.function.Consumer;

public interface PooComponents {
    static void init() {
        PooSMPMod.LOGGER.info("Creating PooSMP Item Components");
    }

    private static <T> DataComponentType<T> register(String id, Consumer<DataComponentType.Builder<T>> builder) {
        DataComponentType.Builder<T> component = DataComponentType.builder();
        builder.accept(component);
        return Registry.register(
                BuiltInRegistries.DATA_COMPONENT_TYPE,
                PooSMPMod.id(id),
                component.build()
        );
    }

    private static DataComponentType<Unit> registerUnit(String id) {
        return register(id, builder -> builder.persistent(Unit.CODEC).networkSynchronized(Unit.STREAM_CODEC));
    }

    private static <T> DataComponentType<T> registerBasic(String id, Codec<T> codec) {
        return register(id, builder -> builder.persistent(codec));
    }

    private static <T> DataComponentType<T> registerBasic(String id, Codec<T> codec, StreamCodec<? super RegistryFriendlyByteBuf, T> streamCodec) {
        return register(id, builder -> builder.persistent(codec).networkSynchronized(streamCodec));
    }

    //DataComponentType<EitherHolder<Biome>> SELECTED_BIOME = register("selected_biome", builder -> {
    //    builder.persistent(EitherHolder.codec(Registries.BIOME, RegistryFixedCodec.create(Registries.BIOME)));
    //    builder.networkSynchronized(EitherHolder.streamCodec(Registries.BIOME, ByteBufCodecs.holderRegistry(Registries.BIOME)));
    //});
    DataComponentType<Boolean> MARRIED = register("married", builder -> {
        builder.persistent(Codec.BOOL);
        builder.networkSynchronized(ByteBufCodecs.BOOL);
    });
    DataComponentType<Boolean> FROM_CREATIVE = register("from_creative", builder -> {
        builder.persistent(Codec.BOOL);
        builder.networkSynchronized(ByteBufCodecs.BOOL);
    });

    DataComponentType<DimensionWarperComponent> DIMENSION_WARPER = registerBasic("warp_dimension", DimensionWarperComponent.CODEC, DimensionWarperComponent.STREAM_CODEC);
    DataComponentType<Unit> JUMPSCARE_STICK = registerUnit("jumpscare_stick");
    DataComponentType<Unit> FUN_STICK = registerUnit("fun_stick");
    DataComponentType<Unit> FORCE_ALLOW_IN_BACKPACK = registerUnit("force_allow_in_backpack");
    DataComponentType<RequestedDiscComponent> REQUESTED_DISC = registerBasic("requested_disc", RequestedDiscComponent.CODEC);
    DataComponentType<Unit> SERVER_SAYS_WHAT = registerUnit("server_says_what");
    DataComponentType<Unit> WIND_SHOOTER = registerUnit("wind_shooter");
    DataComponentType<Unit> LIGHTNING_SUMMONER = registerUnit("lightning_summoner");
    DataComponentType<Unit> POOP_STICK = registerUnit("poop_stick");
    DataComponentType<BiomeStickComponent> BIOME_TRANSFORMER = registerBasic("biome_transformer", BiomeStickComponent.CODEC, BiomeStickComponent.STREAM_CODEC);
    DataComponentType<Unit> BOOM_STICK = registerUnit("boom_stick");
    DataComponentType<Unit> EXPLOSION_SPAWNER = registerUnit("explosion_spawner");
    DataComponentType<MobSummonerComponent> MOB_SUMMONER = registerBasic("mob_summoner", MobSummonerComponent.CODEC, MobSummonerComponent.STREAM_CODEC);
    DataComponentType<WeddingRing> WEDDING_RING = registerBasic("wedding_ring", WeddingRing.CODEC, WeddingRing.STREAM_CODEC);
    DataComponentType<Unit> FORCE_MARRIED = registerUnit("force_married");
    DataComponentType<DecodeExceptionComponent> DECODE_EXCEPTION = registerBasic("decode_exception", DecodeExceptionComponent.CODEC, DecodeExceptionComponent.STREAM_CODEC);
    DataComponentType<Double> CHEQUE = registerBasic("cheque", Codec.doubleRange(0.01D, Double.MAX_VALUE), ByteBufCodecs.DOUBLE);
    DataComponentType<Integer> CROWN_REIGN_TICKS = registerBasic("crown_reign_ticks", Codec.INT, ByteBufCodecs.VAR_INT); // worn time since the last death
    DataComponentType<String> BOOMBOX_URL = registerBasic("boombox_url", Codec.STRING, ByteBufCodecs.STRING_UTF8); // a files.catbox.moe mp3
    DataComponentType<Long> BOOMBOX_PLAYING_UNTIL = registerBasic("boombox_playing_until", Codec.LONG, ByteBufCodecs.VAR_LONG); // game time the song ends
}
