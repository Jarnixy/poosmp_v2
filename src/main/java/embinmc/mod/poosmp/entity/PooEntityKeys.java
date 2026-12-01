package embinmc.mod.poosmp.entity;

import embinmc.mod.poosmp.PooSMPMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;

public interface PooEntityKeys {
    ResourceKey<EntityType<?>> FLAMING_POO_BALL = create("flaming_poo_ball");

    private static ResourceKey<EntityType<?>> create(String id) {
        return ResourceKey.create(Registries.ENTITY_TYPE, PooSMPMod.id(id));
    }
}
