package embinmc.mod.poosmp.item;

import embinmc.mod.poosmp.PooSMPMod;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ToolMaterial;
import pro.mikey.justhammers.HammerItem;

import java.util.List;

public interface PooHammers {
    Item RED_POO_HAMMER = hammer(PooItemKeys.RED_POO_HAMMER, ToolMaterial.DIAMOND, 5, 1, 1);
    Item RED_POO_IMPACT_HAMMER = hammer(PooItemKeys.RED_POO_IMPACT_HAMMER, ToolMaterial.DIAMOND, 5, 3, 2);
    Item RED_POO_REINFORCED_HAMMER = hammer(PooItemKeys.RED_POO_REINFORCED_HAMMER, ToolMaterial.DIAMOND, 7, 1, 3);
    Item RED_POO_REINFORCED_IMPACT_HAMMER = hammer(PooItemKeys.RED_POO_REINFORCED_IMPACT_HAMMER, ToolMaterial.DIAMOND, 7, 3, 4);
    Item RED_POO_DESTRUCTOR_HAMMER = hammer(PooItemKeys.RED_POO_DESTRUCTOR_HAMMER, ToolMaterial.DIAMOND, 9, 5, 5);
    Item DARK_MATTER_POO_HAMMER = hammer(PooItemKeys.DARK_MATTER_POO_HAMMER, ToolMaterial.NETHERITE, 11, 7, 6);

    List<Item> ALL = List.of(RED_POO_HAMMER, RED_POO_IMPACT_HAMMER, RED_POO_REINFORCED_HAMMER,
            RED_POO_REINFORCED_IMPACT_HAMMER, RED_POO_DESTRUCTOR_HAMMER, DARK_MATTER_POO_HAMMER);

    static void init() {
        PooSMPMod.LOGGER.info("Just Hammers found, making PooSMP hammers!!!");
    }

    private static Item hammer(ResourceKey<Item> key, ToolMaterial material, int radius, int depth, int level) {
        return Registry.register(BuiltInRegistries.ITEM, key, new HammerItem(new Item.Properties().setId(key), material, radius, depth, level));
    }
}
