package embinmc.mod.poosmp.misc;

import com.mojang.serialization.Codec;
import embinmc.mod.poosmp.item.PooItemTags;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Remembers which #poosmp:one_of_a_kind items have already been crafted on this world. */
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

    /** Called from ItemStackMixin for every craft (crafting table and crafter). */
    public static void claim(ItemStack stack, Level level, @Nullable Player crafter) {
        if (!stack.is(PooItemTags.ONE_OF_A_KIND) || !(level instanceof ServerLevel serverLevel)) return;
        OneOfAKindData data = get(serverLevel.getServer());
        if (data.isCrafted(stack.getItem())) { // two tables showed the result at the same moment: only the first one counts
            stack.setCount(0);
            if (crafter instanceof ServerPlayer serverPlayer) serverPlayer.sendSystemMessage(Component.literal("Someone already crafted the only one.").withStyle(ChatFormatting.RED));
            return;
        }
        data.markCrafted(stack.getItem());
        Component who = crafter != null ? crafter.getDisplayName() : Component.literal("A crafter");
        Component message = Component.literal("✦ ").append(who).append(" crafted the only ").append(stack.getHoverName()).append(".")
            .append(stack.is(PooItemTags.BOUNTY_ITEMS) ? " Kill them to take it." : "");
        serverLevel.getServer().getPlayerList().broadcastSystemMessage(message.copy().withStyle(ChatFormatting.LIGHT_PURPLE), false);
    }
}
