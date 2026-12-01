package embinmc.mod.poosmp.datagen;

import embinmc.mod.poosmp.item.PooEnchantments;
import embinmc.mod.poosmp.PooSMPMod;
import embinmc.mod.poosmp.item.PooItemKeys;
import net.minecraft.advancements.criterion.EntityEquipmentPredicate;
import net.minecraft.advancements.criterion.ItemPredicate;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.random.WeightedList;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.enchantment.EnchantmentTarget;
import net.minecraft.world.item.enchantment.effects.AllOf;
import net.minecraft.world.item.enchantment.effects.ApplyMobEffect;
import net.minecraft.world.item.enchantment.effects.DamageImmunity;
import net.minecraft.world.item.enchantment.effects.EnchantmentAttributeEffect;
import net.minecraft.world.item.enchantment.effects.ExplodeEffect;
import net.minecraft.world.item.enchantment.effects.Ignite;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;
import net.minecraft.world.level.storage.loot.providers.number.EnchantmentLevelProvider;
import net.minecraft.world.phys.Vec3;
import java.util.Optional;
import embinmc.mod.poosmp.misc.Marriage;
import embinmc.mod.poosmp.misc.PooDamageTypes;
import embinmc.mod.poosmp.misc.PooRegistries;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricDynamicRegistryProvider;
import embinmc.mod.poosmp.tag.PooEntityTags;
import net.minecraft.advancements.criterion.DamageSourcePredicate;
import net.minecraft.advancements.criterion.EntityPredicate;
import net.minecraft.advancements.criterion.EntityTypePredicate;
import net.minecraft.advancements.criterion.TagPredicate;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderSet;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.damagesource.DamageScaling;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.enchantment.LevelBasedValue;
import net.minecraft.world.item.enchantment.effects.AddValue;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.DamageSourceCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemEntityPropertyCondition;
import org.jspecify.annotations.NonNull;

import java.util.List;
import java.util.concurrent.CompletableFuture;

public class PooSMPRegistriesProvider extends FabricDynamicRegistryProvider {
    protected PooSMPRegistriesProvider(FabricDataOutput dataOutput, CompletableFuture<HolderLookup.Provider> registriesFuture) {
        super(dataOutput, registriesFuture);
    }

    @Override
    protected void configure(HolderLookup.@NonNull Provider registries, @NonNull Entries entries) {
        entries.addAll(registries.lookupOrThrow(Registries.DAMAGE_TYPE));
        entries.addAll(registries.lookupOrThrow(Registries.ENCHANTMENT));
        entries.addAll(registries.lookupOrThrow(PooRegistries.Keys.SHOP_CATEGORY));
        entries.addAll(registries.lookupOrThrow(PooRegistries.Keys.MARRIAGE));
    }

    private static final int PORD_GREEN = 0x55FF55;

    public static void enchantmentBootstrap(BootstrapContext<Enchantment> context) {
        HolderGetter<Enchantment> enchantments = context.lookup(Registries.ENCHANTMENT);
        HolderGetter<Item> items = context.lookup(Registries.ITEM);
        HolderGetter<EntityType<?>> entityTypes = context.lookup(Registries.ENTITY_TYPE);
        // double jump; behaviour lives in PooSMPClient. Treasure like mending
        registerCustomNameEnchantment(context, PooEnchantments.JUMPTASTIC, Component.literal("Jumptastic"),
                Enchantment.enchantment(Enchantment.definition(items.getOrThrow(ItemTags.FOOT_ARMOR_ENCHANTABLE),
                        2, 1, Enchantment.dynamicCost(25, 25), Enchantment.dynamicCost(75, 25), 4, EquipmentSlotGroup.FEET)));
        // better enchanting table rolls; behaviour lives in EnchantmentMenuMixin
        registerCustomNameEnchantment(context, PooEnchantments.ELURE, Component.literal("Elure"),
                Enchantment.enchantment(Enchantment.definition(items.getOrThrow(ItemTags.CHEST_ARMOR_ENCHANTABLE),
                        2, 3, Enchantment.dynamicCost(10, 10), Enchantment.dynamicCost(40, 10), 4, EquipmentSlotGroup.CHEST)));
        registerCustomNameEnchantment(context, PooEnchantments.BOSSING_AROUND, Component.literal("Bossing Around"),
                Enchantment.enchantment(Enchantment.definition(items.getOrThrow(ItemTags.SHARP_WEAPON_ENCHANTABLE),
                                5, 5, Enchantment.dynamicCost(5, 8), Enchantment.dynamicCost(25, 8), 2, EquipmentSlotGroup.MAINHAND))
                        .exclusiveWith(HolderSet.direct(enchantments.getOrThrow(Enchantments.SMITE), enchantments.getOrThrow(Enchantments.BANE_OF_ARTHROPODS)))
                        .withEffect(EnchantmentEffectComponents.DAMAGE, new AddValue(LevelBasedValue.perLevel(3.0F)),
                                LootItemEntityPropertyCondition.hasProperties(LootContext.EntityTarget.THIS,
                                        EntityPredicate.Builder.entity().entityType(EntityTypePredicate.of(entityTypes, PooEntityTags.BOSSES)))));
        // arrows steer toward what you aimed at; behaviour lives in AbstractArrowMixin
        registerCustomNameEnchantment(context, PooEnchantments.HOMING, Component.literal("Homing"),
                Enchantment.enchantment(Enchantment.definition(items.getOrThrow(ItemTags.BOW_ENCHANTABLE),
                        2, 1, Enchantment.constantCost(20), Enchantment.constantCost(50), 4, EquipmentSlotGroup.MAINHAND)));

        // ---- weapons ----
        registerCustomNameEnchantment(context, PooEnchantments.PORD_ASPECT, Component.literal("Pord Aspect").withColor(PORD_GREEN),
                Enchantment.enchantment(Enchantment.definition(items.getOrThrow(ItemTags.FIRE_ASPECT_ENCHANTABLE),
                                2, 2, Enchantment.dynamicCost(10, 20), Enchantment.dynamicCost(60, 20), 4, EquipmentSlotGroup.MAINHAND))
                        .exclusiveWith(HolderSet.direct(enchantments.getOrThrow(Enchantments.FIRE_ASPECT)))
                        // hot and cold at once: burn 4s/level + Slowness (level - 1) for 3s/level
                        .withEffect(EnchantmentEffectComponents.POST_ATTACK, EnchantmentTarget.ATTACKER, EnchantmentTarget.VICTIM,
                                AllOf.entityEffects(
                                        new Ignite(LevelBasedValue.perLevel(4.0F)),
                                        new ApplyMobEffect(HolderSet.direct(MobEffects.SLOWNESS), LevelBasedValue.perLevel(3.0F), LevelBasedValue.perLevel(3.0F), LevelBasedValue.perLevel(0.0F, 1.0F), LevelBasedValue.perLevel(0.0F, 1.0F))
                                ),
                                DamageSourceCondition.hasDamageSource(DamageSourcePredicate.Builder.damageType().isDirect(true))));
        // heals 10%/level of damage dealt; behaviour lives in PooEnchantmentEvents
        registerCustomNameEnchantment(context, PooEnchantments.LIFESTEAL, Component.literal("Lifesteal"),
                Enchantment.enchantment(Enchantment.definition(items.getOrThrow(ItemTags.SHARP_WEAPON_ENCHANTABLE),
                        2, 3, Enchantment.dynamicCost(15, 10), Enchantment.dynamicCost(65, 10), 4, EquipmentSlotGroup.MAINHAND)));
        // +30%/level damage to targets under 30% health; behaviour lives in LivingEntityMixin
        registerCustomNameEnchantment(context, PooEnchantments.EXECUTIONER, Component.literal("Executioner"),
                Enchantment.enchantment(Enchantment.definition(items.getOrThrow(ItemTags.AXES),
                        2, 3, Enchantment.dynamicCost(5, 10), Enchantment.dynamicCost(55, 10), 2, EquipmentSlotGroup.MAINHAND)));
        // Abyssal Riftblade only: 25% chance per hit to teleport the target; behaviour lives in PooEnchantmentEvents
        registerCustomNameEnchantment(context, PooEnchantments.RIFTSTRIKE, Component.literal("Riftstrike").withColor(0x2FD3C8),
                Enchantment.enchantment(Enchantment.definition(HolderSet.direct(items.getOrThrow(PooItemKeys.ABYSSAL_RIFTBLADE)),
                        2, 1, Enchantment.constantCost(20), Enchantment.constantCost(50), 4, EquipmentSlotGroup.MAINHAND)));

        // ---- armor ----
        // full armor is the official pord outfit: Speed + Strength while wearing all four pieces
        LootItemCondition.Builder fullArmor = LootItemEntityPropertyCondition.hasProperties(LootContext.EntityTarget.THIS,
                EntityPredicate.Builder.entity().equipment(EntityEquipmentPredicate.Builder.equipment()
                        .head(ItemPredicate.Builder.item().of(items, ItemTags.HEAD_ARMOR))
                        .chest(ItemPredicate.Builder.item().of(items, ItemTags.CHEST_ARMOR))
                        .legs(ItemPredicate.Builder.item().of(items, ItemTags.LEG_ARMOR))
                        .feet(ItemPredicate.Builder.item().of(items, ItemTags.FOOT_ARMOR))));
        registerCustomNameEnchantment(context, PooEnchantments.PORD_FIT, Component.literal("Pord Fit").withColor(PORD_GREEN),
                Enchantment.enchantment(Enchantment.definition(items.getOrThrow(ItemTags.CHEST_ARMOR_ENCHANTABLE),
                                2, 1, Enchantment.constantCost(20), Enchantment.constantCost(50), 4, EquipmentSlotGroup.CHEST))
                        .withEffect(EnchantmentEffectComponents.TICK, new ApplyMobEffect(HolderSet.direct(MobEffects.SPEED), LevelBasedValue.constant(2), LevelBasedValue.constant(2), LevelBasedValue.constant(0), LevelBasedValue.constant(0)), fullArmor)
                        .withEffect(EnchantmentEffectComponents.TICK, new ApplyMobEffect(HolderSet.direct(MobEffects.STRENGTH), LevelBasedValue.constant(2), LevelBasedValue.constant(2), LevelBasedValue.constant(0), LevelBasedValue.constant(0)), fullArmor));
        // 30%/level chance: attacker gets Nausea + Poison
        registerCustomNameEnchantment(context, PooEnchantments.THORNS_OF_POO, Component.literal("Thorns of Poo"),
                Enchantment.enchantment(Enchantment.definition(items.getOrThrow(ItemTags.ARMOR_ENCHANTABLE),
                                2, 3, Enchantment.dynamicCost(10, 20), Enchantment.dynamicCost(60, 20), 4, EquipmentSlotGroup.ARMOR))
                        .withEffect(EnchantmentEffectComponents.POST_ATTACK, EnchantmentTarget.VICTIM, EnchantmentTarget.ATTACKER,
                                AllOf.entityEffects(
                                        new ApplyMobEffect(HolderSet.direct(MobEffects.NAUSEA), LevelBasedValue.perLevel(5.0F), LevelBasedValue.perLevel(5.0F), LevelBasedValue.constant(0), LevelBasedValue.constant(0)),
                                        new ApplyMobEffect(HolderSet.direct(MobEffects.POISON), LevelBasedValue.perLevel(2.0F), LevelBasedValue.perLevel(2.0F), LevelBasedValue.constant(0), LevelBasedValue.constant(0))
                                ),
                                LootItemRandomChanceCondition.randomChance(EnchantmentLevelProvider.forEnchantmentLevel(LevelBasedValue.perLevel(0.3F)))));
        // +10% speed and +25% knockback resistance per level
        registerCustomNameEnchantment(context, PooEnchantments.FEATHERWEIGHT, Component.literal("Featherweight"),
                Enchantment.enchantment(Enchantment.definition(items.getOrThrow(ItemTags.LEG_ARMOR_ENCHANTABLE),
                                5, 2, Enchantment.dynamicCost(5, 10), Enchantment.dynamicCost(35, 10), 2, EquipmentSlotGroup.LEGS))
                        .withEffect(EnchantmentEffectComponents.ATTRIBUTES, new EnchantmentAttributeEffect(PooSMPMod.id("enchantment.featherweight_speed"),
                                Attributes.MOVEMENT_SPEED, LevelBasedValue.perLevel(0.1F), AttributeModifier.Operation.ADD_MULTIPLIED_BASE))
                        .withEffect(EnchantmentEffectComponents.ATTRIBUTES, new EnchantmentAttributeEffect(PooSMPMod.id("enchantment.featherweight_knockback"),
                                Attributes.KNOCKBACK_RESISTANCE, LevelBasedValue.perLevel(0.25F), AttributeModifier.Operation.ADD_VALUE)));
        // no fall damage; the bounce itself lives in PooSMPClient (sneak to land normally)
        registerCustomNameEnchantment(context, PooEnchantments.BOUNCY, Component.literal("Bouncy"),
                Enchantment.enchantment(Enchantment.definition(items.getOrThrow(ItemTags.FOOT_ARMOR_ENCHANTABLE),
                                2, 1, Enchantment.constantCost(15), Enchantment.constantCost(45), 4, EquipmentSlotGroup.FEET))
                        .withEffect(EnchantmentEffectComponents.DAMAGE_IMMUNITY, DamageImmunity.INSTANCE,
                                DamageSourceCondition.hasDamageSource(DamageSourcePredicate.Builder.damageType().tag(TagPredicate.is(DamageTypeTags.IS_FALL)))));

        // ---- tools ----
        // behaviour lives in BlockMixin
        registerCustomNameEnchantment(context, PooEnchantments.MAGNET, Component.literal("Magnet"),
                Enchantment.enchantment(Enchantment.definition(items.getOrThrow(ItemTags.MINING_ENCHANTABLE),
                        2, 1, Enchantment.constantCost(15), Enchantment.constantCost(45), 4, EquipmentSlotGroup.MAINHAND)));
        // behaviour lives in PooEnchantmentEvents
        registerCustomNameEnchantment(context, PooEnchantments.REPLANT, Component.literal("Replant"),
                Enchantment.enchantment(Enchantment.definition(items.getOrThrow(ItemTags.HOES),
                        2, 1, Enchantment.constantCost(10), Enchantment.constantCost(40), 2, EquipmentSlotGroup.MAINHAND)));

        // ---- bows ----
        // multishot for bows: +2 arrows per level
        registerCustomNameEnchantment(context, PooEnchantments.VOLLEY, Component.literal("Volley"),
                Enchantment.enchantment(Enchantment.definition(items.getOrThrow(ItemTags.BOW_ENCHANTABLE),
                                2, 3, Enchantment.dynamicCost(15, 10), Enchantment.dynamicCost(45, 10), 4, EquipmentSlotGroup.MAINHAND))
                        .withEffect(EnchantmentEffectComponents.PROJECTILE_COUNT, new AddValue(LevelBasedValue.perLevel(2.0F)))
                        .withEffect(EnchantmentEffectComponents.PROJECTILE_SPREAD, new AddValue(LevelBasedValue.perLevel(10.0F))));
        // crossbow bolts explode on impact, no block damage
        ExplodeEffect boom = new ExplodeEffect(true, Optional.empty(), Optional.empty(), Optional.empty(), Vec3.ZERO,
                LevelBasedValue.constant(2.5F), false, Level.ExplosionInteraction.NONE,
                ParticleTypes.EXPLOSION, ParticleTypes.EXPLOSION_EMITTER, WeightedList.of(), SoundEvents.GENERIC_EXPLODE);
        registerCustomNameEnchantment(context, PooEnchantments.EXPLOSIVE_TIP, Component.literal("Explosive Tip"),
                Enchantment.enchantment(Enchantment.definition(items.getOrThrow(ItemTags.CROSSBOW_ENCHANTABLE),
                                1, 1, Enchantment.constantCost(25), Enchantment.constantCost(75), 8, EquipmentSlotGroup.MAINHAND))
                        .withEffect(EnchantmentEffectComponents.HIT_BLOCK, boom)
                        .withEffect(EnchantmentEffectComponents.POST_ATTACK, EnchantmentTarget.ATTACKER, EnchantmentTarget.VICTIM, boom,
                                DamageSourceCondition.hasDamageSource(DamageSourcePredicate.Builder.damageType().isDirect(false))));

        // ---- curses ----
        // ~once a minute the held item falls out of your hand; behaviour lives in PooEnchantmentEvents
        registerCustomNameEnchantment(context, PooEnchantments.CURSE_OF_POO, Component.literal("Curse of Poo"),
                Enchantment.enchantment(Enchantment.definition(items.getOrThrow(ItemTags.VANISHING_ENCHANTABLE),
                        1, 1, Enchantment.constantCost(25), Enchantment.constantCost(50), 8, EquipmentSlotGroup.MAINHAND)));
        // constant swaying (Nausea) while worn
        registerCustomNameEnchantment(context, PooEnchantments.CURSE_OF_PORD, Component.literal("Curse of Pord"),
                Enchantment.enchantment(Enchantment.definition(items.getOrThrow(ItemTags.ARMOR_ENCHANTABLE),
                                1, 1, Enchantment.constantCost(25), Enchantment.constantCost(50), 8, EquipmentSlotGroup.ARMOR))
                        .withEffect(EnchantmentEffectComponents.TICK, new ApplyMobEffect(HolderSet.direct(MobEffects.NAUSEA),
                                LevelBasedValue.constant(10), LevelBasedValue.constant(10), LevelBasedValue.constant(0), LevelBasedValue.constant(0))));
        registerCustomNameEnchantment(context, PooEnchantments.MELEE_PROTECTION,
                Component.literal("Melee Protection").withColor(0xFF6600),
                Enchantment.enchantment(
                                Enchantment.definition(
                                        items.getOrThrow(ItemTags.ARMOR_ENCHANTABLE),
                                        2, // weight
                                        4, // max level
                                        Enchantment.dynamicCost(5, 8), // min cost
                                        Enchantment.dynamicCost(13, 8), // max cost
                                        4, // anvil cost
                                        EquipmentSlotGroup.ARMOR
                                )
                        )
                        .exclusiveWith(enchantments.getOrThrow(EnchantmentTags.ARMOR_EXCLUSIVE))
                        .withEffect(
                                EnchantmentEffectComponents.DAMAGE_PROTECTION,
                                new AddValue(LevelBasedValue.perLevel(2.0F)),
                                DamageSourceCondition.hasDamageSource(
                                        DamageSourcePredicate.Builder.damageType()
                                                .tag(TagPredicate.is(PooDamageTypes.Tags.IS_MELEE))
                                                .tag(TagPredicate.isNot(DamageTypeTags.BYPASSES_INVULNERABILITY))
                                )
                        )
        );
    }

    public static void registerCustomNameEnchantment(
            @NonNull BootstrapContext<Enchantment> entries, ResourceKey<Enchantment> key,
            Component name, Enchantment.Builder builder
    ) {
        entries.register(key, new Enchantment(name, builder.definition, builder.exclusiveSet, builder.effectMapBuilder.build()));
    }

    public static void damageTypeBootstrap(BootstrapContext<DamageType> context) {
        context.register(PooDamageTypes.SUICIDE_COMMAND, new DamageType("poosmp.suicide", DamageScaling.WHEN_CAUSED_BY_LIVING_NON_PLAYER, 0f));
    }

    public static void marriageBootstrap(BootstrapContext<Marriage> context) {
        context.register(Marriage.EMBIN_AND_DDE, new Marriage(List.of("Embin", "ddededodediamant")));
        context.register(Marriage.CUBEY, new Marriage(List.of("_thecubic_", "JeremyGamer13", "meeoooowwwwwww")));
    }

    @Override
    public @NonNull String getName() {
        return "PooSMP Registry Entry Provider";
    }
}
