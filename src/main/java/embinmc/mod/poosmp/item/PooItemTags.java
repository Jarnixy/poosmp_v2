package embinmc.mod.poosmp.item;

import embinmc.mod.poosmp.PooSMPMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

public interface PooItemTags {
    TagKey<Item> POOSMP_DISCS = create("poosmp_discs");
    TagKey<Item> RED_POO_REPAIR_ITEMS = create("red_poo_repair_items");
    TagKey<Item> BANK_NOTES = create("bank_notes");
    TagKey<Item> DOESNT_SHOW_SELL_VALUE_TOOLTIP = create("doesnt_show_sell_value_tooltip");
    TagKey<Item> MAKES_NETHER_BRICKS_RED = create("makes_nether_bricks_red");
    TagKey<Item> CONVERTIBLE_DISCS = create("convertible_discs");
    TagKey<Item> POOP_STAR_REPAIR_ITEMS = create("poop_star_repair_items");
    TagKey<Item> BOUNTY_ITEMS = create("bounty_items"); // see BountyItems

    TagKey<Item> RED_POO_SET =       create("red_poo_set");
    TagKey<Item> RED_POO_ARMOR_SET = create("red_poo_armor_set");
    TagKey<Item> RED_POO_TOOL_SET =  create("red_poo_tool_set");

    TagKey<Item> RED_POO_CONVERTIBLE_SWORD =      create("red_poo_convertibles/sword");
    TagKey<Item> RED_POO_CONVERTIBLE_PICKAXE =    create("red_poo_convertibles/pickaxe");
    TagKey<Item> RED_POO_CONVERTIBLE_AXE =        create("red_poo_convertibles/axe");
    TagKey<Item> RED_POO_CONVERTIBLE_SHOVEL =     create("red_poo_convertibles/shovel");
    TagKey<Item> RED_POO_CONVERTIBLE_HOE =        create("red_poo_convertibles/hoe");
    TagKey<Item> RED_POO_CONVERTIBLE_HELMET =     create("red_poo_convertibles/helmet");
    TagKey<Item> RED_POO_CONVERTIBLE_CHESTPLATE = create("red_poo_convertibles/chestplate");
    TagKey<Item> RED_POO_CONVERTIBLE_LEGGINGS =   create("red_poo_convertibles/leggings");
    TagKey<Item> RED_POO_CONVERTIBLE_BOOTS =      create("red_poo_convertibles/boots");

    TagKey<Item> POOP_STAR_SET =       create("poop_star_set");
    TagKey<Item> POOP_STAR_ARMOR_SET = create("poop_star_armor_set");
    TagKey<Item> POOP_STAR_TOOL_SET =  create("poop_star_tool_set");

    TagKey<Item> POOP_STAR_CONVERTIBLE_SWORD =      create("poop_star_convertibles/sword");
    TagKey<Item> POOP_STAR_CONVERTIBLE_PICKAXE =    create("poop_star_convertibles/pickaxe");
    TagKey<Item> POOP_STAR_CONVERTIBLE_AXE =        create("poop_star_convertibles/axe");
    TagKey<Item> POOP_STAR_CONVERTIBLE_SHOVEL =     create("poop_star_convertibles/shovel");
    TagKey<Item> POOP_STAR_CONVERTIBLE_HOE =        create("poop_star_convertibles/hoe");
    TagKey<Item> POOP_STAR_CONVERTIBLE_HELMET =     create("poop_star_convertibles/helmet");
    TagKey<Item> POOP_STAR_CONVERTIBLE_CHESTPLATE = create("poop_star_convertibles/chestplate");
    TagKey<Item> POOP_STAR_CONVERTIBLE_LEGGINGS =   create("poop_star_convertibles/leggings");
    TagKey<Item> POOP_STAR_CONVERTIBLE_BOOTS =      create("poop_star_convertibles/boots");

    TagKey<Item> ONE_OF_A_KIND = create("one_of_a_kind"); // only one can ever be crafted per world, see OneOfAKindData

    private static TagKey<Item> create(String id) {
        return TagKey.create(Registries.ITEM, PooSMPMod.id(id));
    }
}
