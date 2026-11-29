package embinmc.mod.poosmp.item;

import embinmc.mod.poosmp.block.PooBlockTags;
import net.minecraft.world.item.ToolMaterial;

public interface PooToolMaterials {
    ToolMaterial RED_POO = new ToolMaterial(
            PooBlockTags.INCORRECT_FOR_RED_POO_TOOLS,
            4096, // durability
            10.0F, // speed (yarn: miningSpeedMultiplier)
            5.0f, // attack damage
            25, // enchantability
            PooItemTags.RED_POO_REPAIR_ITEMS
    );
    ToolMaterial POOP_STAR = new ToolMaterial(
        PooBlockTags.INCORRECT_FOR_POOP_STAR_TOOLS,
        8192, // durability
        12.0F, // speed (yarn: miningSpeedMultiplier)
        6.0f, // attack damage
        35, // enchantability
        PooItemTags.POOP_STAR_REPAIR_ITEMS
    );
}
