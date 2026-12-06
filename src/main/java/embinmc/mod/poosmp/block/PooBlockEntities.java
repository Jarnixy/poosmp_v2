package embinmc.mod.poosmp.block;

import embinmc.mod.poosmp.PooSMPMod;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.entity.BlockEntityType;

public interface PooBlockEntities {
    BlockEntityType<BoomboxBlockEntity> BOOMBOX = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, PooSMPMod.id("boombox"),
        FabricBlockEntityTypeBuilder.create(BoomboxBlockEntity::new, PooBlocks.BOOMBOX).build());

    static void init() {
        PooSMPMod.LOGGER.info("Making PooSMP block entities!!!");
    }
}
