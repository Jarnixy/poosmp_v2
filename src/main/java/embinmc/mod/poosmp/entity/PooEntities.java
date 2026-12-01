package embinmc.mod.poosmp.entity;

import embinmc.mod.poosmp.PooSMPMod;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;

public interface PooEntities {
    EntityType<FlamingPooBallEntity> FLAMING_POO_BALL = Registry.register(BuiltInRegistries.ENTITY_TYPE, PooEntityKeys.FLAMING_POO_BALL,
            EntityType.Builder.<FlamingPooBallEntity>of(FlamingPooBallEntity::new, MobCategory.MISC)
                    .sized(0.5f, 0.5f)
                    .clientTrackingRange(8)
                    .updateInterval(10)
                    .build(PooEntityKeys.FLAMING_POO_BALL));

    static void init() {
        PooSMPMod.LOGGER.info("Making PooSMP entities!!!");
    }
}
