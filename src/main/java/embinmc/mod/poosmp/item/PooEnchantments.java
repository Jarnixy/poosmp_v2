package embinmc.mod.poosmp.item;

import embinmc.mod.poosmp.PooSMPMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;

public interface PooEnchantments {
    ResourceKey<Enchantment> MELEE_PROTECTION = create("melee_protection");
    ResourceKey<Enchantment> JUMPTASTIC = create("jumptastic");
    ResourceKey<Enchantment> ELURE = create("elure");
    ResourceKey<Enchantment> BOSSING_AROUND = create("bossing_around");
    ResourceKey<Enchantment> HOMING = create("homing");
    ResourceKey<Enchantment> PORD_ASPECT = create("pord_aspect");
    ResourceKey<Enchantment> LIFESTEAL = create("lifesteal");
    ResourceKey<Enchantment> EXECUTIONER = create("executioner");
    ResourceKey<Enchantment> RIFTSTRIKE = create("riftstrike");
    ResourceKey<Enchantment> PORD_FIT = create("pord_fit");
    ResourceKey<Enchantment> THORNS_OF_POO = create("thorns_of_poo");
    ResourceKey<Enchantment> FEATHERWEIGHT = create("featherweight");
    ResourceKey<Enchantment> BOUNCY = create("bouncy");
    ResourceKey<Enchantment> MAGNET = create("magnet");
    ResourceKey<Enchantment> REPLANT = create("replant");
    ResourceKey<Enchantment> VOLLEY = create("volley");
    ResourceKey<Enchantment> EXPLOSIVE_TIP = create("explosive_tip");
    ResourceKey<Enchantment> CURSE_OF_POO = create("curse_of_poo");
    ResourceKey<Enchantment> CURSE_OF_PORD = create("curse_of_pord");

    private static ResourceKey<Enchantment> create(String id) {
        return ResourceKey.create(Registries.ENCHANTMENT, PooSMPMod.id(id));
    }

    /** Level of the enchantment on the entity's equipment, in the slots the enchantment applies to. */
    static int level(LivingEntity entity, ResourceKey<Enchantment> key) {
        return entity.level().registryAccess().lookupOrThrow(Registries.ENCHANTMENT).get(key)
                .map(holder -> EnchantmentHelper.getEnchantmentLevel(holder, entity)).orElse(0);
    }

    static int level(Level level, ItemStack stack, ResourceKey<Enchantment> key) {
        return level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).get(key)
                .map(holder -> EnchantmentHelper.getItemEnchantmentLevel(holder, stack)).orElse(0);
    }

    interface Tags {
        TagKey<Enchantment> BANKER_LOW = TagKey.create(Registries.ENCHANTMENT, PooSMPMod.id("banker_tradeable/low"));
        TagKey<Enchantment> BANKER_MID = TagKey.create(Registries.ENCHANTMENT, PooSMPMod.id("banker_tradeable/mid"));
        TagKey<Enchantment> BANKER_HIGH = TagKey.create(Registries.ENCHANTMENT, PooSMPMod.id("banker_tradeable/high"));
    }
}
