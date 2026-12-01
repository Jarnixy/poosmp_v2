package embinmc.mod.poosmp.datagen.tag;

import embinmc.mod.poosmp.tag.PooEntityTags;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.entity.EntityType;
import org.jspecify.annotations.NonNull;

import java.util.concurrent.CompletableFuture;

public class PooSMPEntityTypeTagProvider extends FabricTagProvider.EntityTypeTagProvider {
    public PooSMPEntityTypeTagProvider(FabricDataOutput output, CompletableFuture<HolderLookup.Provider> registriesFuture) {
        super(output, registriesFuture);
    }

    @Override
    public String toString() {
        return "PooSMP: " + super.toString();
    }

    @Override
    protected void addTags(HolderLookup.@NonNull Provider provider) {
        this.valueLookupBuilder(PooEntityTags.IMMUNE_TO_EXPLOSIONS)
                .add(EntityType.HAPPY_GHAST)
                .add(EntityType.ITEM_FRAME)
                .add(EntityType.PAINTING)
                .add(EntityType.ITEM)
        ;
        this.valueLookupBuilder(PooEntityTags.IMMUNE_TO_EXPLOSIONS_WHEN_NAMED)
                .add(EntityType.PIG)
                .add(EntityType.WOLF)
                .add(EntityType.CAT)
        ;
        this.valueLookupBuilder(PooEntityTags.BOSSES)
                .add(EntityType.ENDER_DRAGON)
                .add(EntityType.WITHER)
                .add(EntityType.WARDEN)
                .add(EntityType.ELDER_GUARDIAN)
        ;
        this.valueLookupBuilder(EntityTypeTags.FROG_FOOD).add(EntityType.PLAYER);
    }
}
