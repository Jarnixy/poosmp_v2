package embinmc.mod.poosmp.misc;

import com.mojang.serialization.Codec;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Remembers which one-per-server items have already been crafted on this world. */
public class OneOfAKindData extends SavedData {
    public static final Codec<OneOfAKindData> CODEC = Identifier.CODEC.listOf()
            .xmap(list -> new OneOfAKindData(new HashSet<>(list)), data -> List.copyOf(data.crafted));
    public static final SavedDataType<OneOfAKindData> TYPE = new SavedDataType<>("poosmp_one_of_a_kind", OneOfAKindData::new, CODEC, null);
    private final Set<Identifier> crafted;

    public OneOfAKindData() {
        this(new HashSet<>());
    }

    private OneOfAKindData(Set<Identifier> crafted) {
        this.crafted = crafted;
    }

    public static OneOfAKindData get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(TYPE);
    }

    public boolean isCrafted(Item item) {
        return this.crafted.contains(BuiltInRegistries.ITEM.getKey(item));
    }

    public void markCrafted(Item item) {
        this.crafted.add(BuiltInRegistries.ITEM.getKey(item));
        this.setDirty();
    }
}
