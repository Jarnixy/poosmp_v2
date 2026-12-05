package embinmc.mod.poosmp.item;

import com.google.common.collect.Maps;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;

import java.util.Map;

public interface PooArmorMaterials {
    ArmorMaterial RED_POO = new ArmorMaterial(
            40, makeDefense(4, 7, 8, 4, 16),
            25, SoundEvents.ARMOR_EQUIP_DIAMOND, 4.5f, 0.1f,
            PooItemTags.RED_POO_REPAIR_ITEMS, PooEquipmentAssets.RED_POO
    );
    ArmorMaterial POOP_STAR = new ArmorMaterial(
        50, makeDefense(4, 7, 8, 4, 18),
        35, SoundEvents.ARMOR_EQUIP_DIAMOND, 5.5f, 0.1f,
        PooItemTags.POOP_STAR_REPAIR_ITEMS, PooEquipmentAssets.POOP_STAR
    );
    // helmet only: 5 armor (netherite 3), 5 toughness (netherite 3), 1100 durability (netherite 407).
    // Its equipment asset is never drawn: the crown overrides EQUIPPABLE to render its 3D item model instead.
    ArmorMaterial ABYSSAL_CROWN = new ArmorMaterial(
        100, makeDefense(0, 0, 0, 5, 0),
        35, SoundEvents.ARMOR_EQUIP_NETHERITE, 5.0f, 0.2f,
        PooItemTags.POOP_STAR_REPAIR_ITEMS, PooEquipmentAssets.ABYSSAL_CROWN
    );

    private static Map<ArmorType, Integer> makeDefense(int boots, int leggings, int chestplate, int helmet, int body) {
        return Maps.newEnumMap(Map.of(
                ArmorType.BOOTS, boots,
                ArmorType.LEGGINGS, leggings,
                ArmorType.CHESTPLATE, chestplate,
                ArmorType.HELMET, helmet,
                ArmorType.BODY, body
        ));
    }
}
