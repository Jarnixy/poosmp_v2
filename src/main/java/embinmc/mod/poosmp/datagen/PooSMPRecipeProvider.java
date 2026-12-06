package embinmc.mod.poosmp.datagen;

import com.tiviacz.travelersbackpack.init.ModTags;
import embinmc.mod.poosmp.PooSMPMod;
import embinmc.mod.poosmp.block.PooBlocks;
import embinmc.mod.poosmp.item.PooItemTags;
import embinmc.mod.poosmp.item.PooHammers;
import embinmc.mod.poosmp.item.PooItems;
import net.fabricmc.fabric.api.resource.conditions.v1.ResourceConditions;
import pro.mikey.justhammers.HammerItems;
import embinmc.mod.poosmp.item.component.ComponentApplicationRecipe;
import embinmc.mod.poosmp.item.component.PooComponents;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricRecipeProvider;
import net.fabricmc.fabric.api.tag.convention.v2.ConventionalItemTags;
import net.minecraft.ChatFormatting;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.recipes.*;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Unit;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Blocks;
import org.jspecify.annotations.NonNull;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;

public class PooSMPRecipeProvider extends FabricRecipeProvider {
    public PooSMPRecipeProvider(FabricDataOutput output, CompletableFuture<HolderLookup.Provider> registriesFuture) {
        super(output, registriesFuture);
    }

    @Override
    public @NonNull String getName() {
        return "PooSMP Recipe Provider";
    }

    @Override
    protected @NonNull RecipeProvider createRecipeProvider(HolderLookup.@NonNull Provider registryLookup, @NonNull RecipeOutput exporter) {
        return new RecipeProvider(registryLookup, exporter) {
            final HolderLookup.RegistryLookup<Item> items = this.registries.lookupOrThrow(Registries.ITEM);

            @Override
            public void buildRecipes() {
                this.smithingComponentApplication();
                this.shapedSpecial(RecipeCategory.MISC, PooItems.BANKERS_TABLE)
                        .pattern("##")
                        .pattern("33")
                        .pattern("33")
                        .define('#', PooItemTags.BANK_NOTES)
                        .define('3', ItemTags.PLANKS)
                        .unlockedBy("has_bank_note", this.has(PooItemTags.BANK_NOTES))
                        .save(this.output);
                this.specialStick(PooItems.BIOME_STICK, ItemTags.DIRT, ItemTags.DIRT);
                this.shapedSpecial(RecipeCategory.MISC, PooItems.BLANK_MUSIC_DISC, 1)
                        .pattern("###")
                        .pattern("#3#")
                        .pattern("###")
                        .define('#', Items.IRON_NUGGET)
                        .define('3', Items.GOLD_NUGGET)
                        .unlockedBy(getHasName(Items.GOLD_NUGGET), this.has(Items.GOLD_NUGGET))
                        .save(this.output);
                this.specialStick(PooItems.BOOM_STICK, Items.GUNPOWDER, Items.DIAMOND);
                this.specialStick(PooItems.COW_STICK, Items.LEATHER, Items.DIAMOND);
                this.shapedSpecial(RecipeCategory.BUILDING_BLOCKS, PooItems.DDE_BLOCK, 8)
                        .pattern("###")
                        .pattern("#3#")
                        .pattern("###")
                        .define('#', PooItems.POOP_BLOCK)
                        .define('3', PooItems.DIAMOND_SHARD)
                        .unlockedBy(getHasName(PooItems.DIAMOND_SHARD), this.has(PooItems.DIAMOND_SHARD))
                        .save(this.output);
                this.shapedSpecial(RecipeCategory.MISC, Items.DIAMOND)
                        .pattern("###")
                        .pattern("###")
                        .pattern("###")
                        .define('#', PooItems.DIAMOND_SHARD)
                        .unlockedBy(getHasName(PooItems.DIAMOND_SHARD), this.has(PooItems.DIAMOND_SHARD))
                        .save(this.output, "poosmp:diamond_from_diamond_shards");
                this.simpleConversion(PooItems.DIAMOND_SHARD, 9, Items.DIAMOND);
                this.carpet(PooItems.DIM_MOSS_CARPET, PooItems.DIM_MOSS_BLOCK);
                this.shapedSpecial(RecipeCategory.MISC, PooItems.ENCHANTED_TOTEM_OF_HEALTH)
                        .pattern("###")
                        .pattern("#3#")
                        .pattern("###")
                        .define('#', Items.DIAMOND)
                        .define('3', PooItems.TOTEM_OF_HEALTH)
                        .unlockedBy(getHasName(PooItems.TOTEM_OF_HEALTH), this.has(PooItems.TOTEM_OF_HEALTH))
                        .save(this.output);
                this.shapedSpecial(RecipeCategory.MISC, PooItems.ENCHANTED_TOTEM_OF_REACH)
                        .pattern("###")
                        .pattern("#3#")
                        .pattern("###")
                        .define('#', Items.DIAMOND)
                        .define('3', PooItems.TOTEM_OF_REACH)
                        .unlockedBy(getHasName(PooItems.TOTEM_OF_REACH), this.has(PooItems.TOTEM_OF_REACH))
                        .save(this.output);
                this.simpleCornerless(RecipeCategory.BUILDING_BLOCKS, PooItems.FAKE_DIRT, 4, Items.GLOW_INK_SAC, Items.DIRT);
                this.simpleCornerless(RecipeCategory.BUILDING_BLOCKS, PooItems.FAKE_GRASS_BLOCK, 4, Items.GLOW_INK_SAC, Items.GRASS_BLOCK);
                this.simpleCornerless(RecipeCategory.BUILDING_BLOCKS, PooItems.FAKE_STONE, 4, Items.GLOW_INK_SAC, Items.STONE);
                this.shapedSpecial(RecipeCategory.MISC, PooItems.FILL_ARMOR_TRIM_TEMPLATE)
                        .pattern("3#3")
                        .pattern("3#3")
                        .pattern("333")
                        .define('3', Items.COPPER_INGOT)
                        .define('#', PooItems.DIAMOND_SHARD)
                        .unlockedBy(getHasName(Items.COPPER_INGOT), this.has(Items.COPPER_INGOT))
                        .save(this.output);
                ResourceKey<Recipe<?>> trimRecipeId = ResourceKey.create(Registries.RECIPE, PooSMPMod.id("fill_armor_trim_smithing_template_smithing_trim"));
                this.trimSmithing(PooItems.FILL_ARMOR_TRIM_TEMPLATE, ResourceKey.create(Registries.TRIM_PATTERN, PooSMPMod.id("fill")), trimRecipeId);
                this.specialStick(PooItems.FROG_STICK, Items.SLIME_BALL, Items.NETHERITE_SCRAP);
                this.shapedSpecial(RecipeCategory.MISC, PooItems.FUN_STICK)
                        .pattern("###")
                        .pattern("#3#")
                        .pattern("###")
                        .define('#', Items.COPPER_NUGGET)
                        .define('3', ConventionalItemTags.WOODEN_RODS)
                        .unlockedBy(getHasName(Items.COPPER_NUGGET), this.has(Items.COPPER_NUGGET))
                        .save(this.output);
                this.simpleCornerless(RecipeCategory.REDSTONE, PooItems.GEAR, 2, Items.IRON_NUGGET, Items.IRON_INGOT);
                this.shapedSpecial(RecipeCategory.BUILDING_BLOCKS, Items.GLASS)
                        .define('#', PooItems.GLASS_SHARD)
                        .pattern("###")
                        .pattern("###")
                        .pattern("###")
                        .unlockedBy(getHasName(PooItems.GLASS_SHARD), this.has(PooItems.GLASS_SHARD))
                        .save(this.output, "poosmp:glass_from_glass_shards");
                this.shapedSpecial(RecipeCategory.REDSTONE, PooItems.DEHEED_ANNOYANCE)
                        .pattern("###")
                        .pattern("#3#")
                        .pattern("###")
                        .define('#', ConventionalItemTags.LEATHERS)
                        .define('3', PooItems.ANNOYANCE_SUS)
                        .unlockedBy(getHasName(PooItems.ANNOYANCE_SUS), this.has(PooItems.ANNOYANCE_SUS))
                        .save(this.output);
                this.shapedSpecial(RecipeCategory.MISC, PooItems.ITEM_FORCING_BACKPACK_UPGRADE)
                        .pattern("4#4")
                        .pattern("#3#")
                        .pattern("4#4")
                        .define('3', Items.NETHER_STAR)
                        .define('#', Items.AMETHYST_SHARD)
                        .define('4', ConventionalItemTags.LEATHERS)
                        .unlockedBy(getHasName(Items.NETHER_STAR), this.has(Items.NETHER_STAR))
                        .save(this.output);
                this.shapedSpecial(RecipeCategory.MISC, PooItems.JUMPSCARE_STICK)
                        .pattern("###")
                        .pattern("#3#")
                        .pattern("###")
                        .define('#', Items.REDSTONE)
                        .define('3', ConventionalItemTags.WOODEN_RODS)
                        .unlockedBy(getHasName(Items.REDSTONE), this.has(Items.REDSTONE))
                        .save(this.output);
                this.specialStick(PooItems.ZAP_STICK, Items.COPPER_INGOT, PooItems.DIAMOND_SHARD);
                this.shapedSpecial(RecipeCategory.REDSTONE, PooItems.MAGIC_DEVICE)
                        .pattern(" 4 ")
                        .pattern("535")
                        .pattern("#6#")
                        .define('3', Items.REDSTONE)
                        .define('4', Items.IRON_INGOT)
                        .define('6', Items.GUNPOWDER)
                        .define('5', PooItems.SCREW)
                        .define('#', PooItems.GEAR)
                        .unlockedBy(getHasName(PooItems.GEAR), this.has(PooItems.GEAR))
                        .save(this.output);
                this.simpleCornerless(RecipeCategory.BUILDING_BLOCKS, PooItems.MISSINGNO_BLOCK, 16, Items.STONE, PooItems.DIAMOND_SHARD);
                this.shapedSpecial(RecipeCategory.MISC, Items.NETHERITE_UPGRADE_SMITHING_TEMPLATE)
                        .pattern("#2#")
                        .pattern("#3#")
                        .pattern("###")
                        .define('#', Items.NETHERRACK)
                        .define('3', Items.NETHERITE_SCRAP)
                        .define('2', Items.DIAMOND)
                        .unlockedBy(getHasName(Items.NETHERITE_SCRAP), this.has(Items.NETHERITE_SCRAP))
                        .save(this.output, "poosmp:netherite_upgrade_smithing_template");
                this.simpleConversion(PooItems.NULL_SHARD, 4, PooItems.MISSINGNO_BLOCK);
                this.specialStick(PooItems.NULL_STICK, PooItems.NULL_SHARD, PooItems.NULL_SHARD);
                this.shapedSpecial(RecipeCategory.MISC, PooItems.POOP_BLOCK)
                        .define('#', ItemTags.DIRT)
                        .pattern("##")
                        .pattern("##")
                        .unlockedBy(getHasName(Items.DIRT), this.has(ItemTags.DIRT))
                        .save(this.output);
                this.shapedSpecial(RecipeCategory.MISC, PooItems.POOP_BLOCK)
                        .define('#', PooItems.POOPLET)
                        .pattern("##")
                        .pattern("##")
                        .unlockedBy(getHasName(PooItems.POOP_BLOCK), this.has(PooItems.POOP_BLOCK))
                        .save(this.output, "poosmp:poop_block_from_pooplets");
                this.smeltingPro(PooItems.POOP_BRICK, PooItems.POOPLET, 100, 2f);
                poopBrickSlab: {
                    this.slab(RecipeCategory.BUILDING_BLOCKS, PooBlocks.POOP_BRICK_SLAB, PooBlocks.POOP_BRICKS);
                    this.stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, PooBlocks.POOP_BRICKS, PooBlocks.POOP_BRICK_SLAB, 2);
                }
                poopBrickStairs: {
                    this.stairs(PooBlocks.POOP_BRICK_STAIRS, PooBlocks.POOP_BRICKS);
                    this.stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, PooBlocks.POOP_BRICKS, PooBlocks.POOP_BRICK_STAIRS);
                }
                poopBrickWall: {
                    this.wall(RecipeCategory.BUILDING_BLOCKS, PooBlocks.POOP_BRICK_WALL, PooBlocks.POOP_BRICKS);
                    this.stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, PooBlocks.POOP_BRICKS, PooBlocks.POOP_BRICK_WALL);
                }
                this.shapedSpecial(RecipeCategory.BUILDING_BLOCKS, PooItems.POOP_BRICKS)
                        .define('#', PooItems.POOP_BRICK)
                        .pattern("##")
                        .pattern("##")
                        .unlockedBy(getHasName(PooItems.POOP_BRICK), this.has(PooItems.POOP_BRICK))
                        .save(this.output);
                this.specialStick(PooItems.POOP_STICK, PooItems.POOP_BLOCK, PooItems.DIAMOND_SHARD);
                this.simpleConversion(PooItems.POOPLET, 4, PooItems.POOP_BLOCK);
                this.shapedSpecial(RecipeCategory.BUILDING_BLOCKS, PooItems.RED_NETHER_BRICK, 8)
                        .pattern("###")
                        .pattern("#3#")
                        .pattern("###")
                        .define('#', Items.NETHER_BRICK)
                        .define('3', PooItemTags.MAKES_NETHER_BRICKS_RED)
                        .unlockedBy(getHasName(Items.NETHER_BRICK), this.has(Items.NETHER_BRICK))
                        .save(this.output);
                this.fenceBuilderPro(PooBlocks.RED_NETHER_BRICK_FENCE, Blocks.RED_NETHER_BRICKS, PooItems.RED_NETHER_BRICK, 6)
                        .unlockedBy(getHasName(Blocks.RED_NETHER_BRICKS), this.has(Blocks.RED_NETHER_BRICKS))
                        .save(this.output);
                this.shapedSpecial(RecipeCategory.BUILDING_BLOCKS, Items.RED_NETHER_BRICKS)
                        .pattern("##")
                        .pattern("##")
                        .define('#', PooItems.RED_NETHER_BRICK)
                        .unlockedBy(getHasName(PooItems.RED_NETHER_BRICK), this.has(PooItems.RED_NETHER_BRICK))
                        .save(this.output, "poosmp:red_nether_bricks");
                this.convertSmithing(PooItems.RED_POO_UPGRADE_TEMPLATE, this.tag(PooItemTags.RED_POO_CONVERTIBLE_SWORD), PooItems.RED_POO_SWORD, PooItemTags.RED_POO_REPAIR_ITEMS);
                this.convertSmithing(PooItems.RED_POO_UPGRADE_TEMPLATE, this.tag(PooItemTags.RED_POO_CONVERTIBLE_PICKAXE), PooItems.RED_POO_PICKAXE, PooItemTags.RED_POO_REPAIR_ITEMS);
                this.convertSmithing(PooItems.RED_POO_UPGRADE_TEMPLATE, this.tag(PooItemTags.RED_POO_CONVERTIBLE_AXE), PooItems.RED_POO_AXE, PooItemTags.RED_POO_REPAIR_ITEMS);
                this.convertSmithing(PooItems.RED_POO_UPGRADE_TEMPLATE, this.tag(PooItemTags.RED_POO_CONVERTIBLE_SHOVEL), PooItems.RED_POO_SHOVEL, PooItemTags.RED_POO_REPAIR_ITEMS);
                this.convertSmithing(PooItems.RED_POO_UPGRADE_TEMPLATE, this.tag(PooItemTags.RED_POO_CONVERTIBLE_HOE), PooItems.RED_POO_HOE, PooItemTags.RED_POO_REPAIR_ITEMS);
                this.convertSmithing(PooItems.RED_POO_UPGRADE_TEMPLATE, this.tag(PooItemTags.RED_POO_CONVERTIBLE_HELMET), PooItems.RED_POO_HELMET, PooItemTags.RED_POO_REPAIR_ITEMS);
                this.convertSmithing(PooItems.RED_POO_UPGRADE_TEMPLATE, this.tag(PooItemTags.RED_POO_CONVERTIBLE_CHESTPLATE), PooItems.RED_POO_CHESTPLATE, PooItemTags.RED_POO_REPAIR_ITEMS);
                this.convertSmithing(PooItems.RED_POO_UPGRADE_TEMPLATE, this.tag(PooItemTags.RED_POO_CONVERTIBLE_LEGGINGS), PooItems.RED_POO_LEGGINGS, PooItemTags.RED_POO_REPAIR_ITEMS);
                this.convertSmithing(PooItems.RED_POO_UPGRADE_TEMPLATE, this.tag(PooItemTags.RED_POO_CONVERTIBLE_BOOTS), PooItems.RED_POO_BOOTS, PooItemTags.RED_POO_REPAIR_ITEMS);
                this.smeltingPro(PooItems.RED_POO_INGOT, PooItems.RAW_RED_POO, 120, 15f);
                this.nineBlockStorageRecipes(
                        RecipeCategory.MISC, PooItems.RED_POO_INGOT,
                        RecipeCategory.BUILDING_BLOCKS, PooItems.RED_POO_BLOCK,
                        "poosmp:red_poo_block", null,
                        "poosmp:red_poo_ingot_from_block", null
                );
                this.simpleCornerless(RecipeCategory.REDSTONE, PooItems.RIGGED_STONE, 1, Items.STONE, Items.GUNPOWDER);
                this.shapedSpecial(RecipeCategory.MISC, PooItems.RING)
                        .pattern("3#3")
                        .pattern("# #")
                        .pattern("3#3")
                        .define('#', Items.IRON_NUGGET)
                        .define('3', Items.QUARTZ)
                        .unlockedBy(getHasName(Items.QUARTZ), this.has(Items.QUARTZ))
                        .save(this.output);
                this.shapedSpecial(RecipeCategory.MISC, PooItems.SCREW)
                        .pattern("#")
                        .pattern("3")
                        .pattern("3")
                        .define('#', Items.IRON_INGOT)
                        .define('3', Items.IRON_NUGGET)
                        .unlockedBy(getHasName(Items.IRON_NUGGET), this.has(Items.IRON_NUGGET))
                        .save(this.output);
                this.specialStick(PooItems.SERVER_SAYS_WHAT_STICK, PooItems.DIAMOND_SHARD, Items.DIAMOND);
                this.smeltingPro(PooItems.ANNOYANCE_SUS, PooItems.POOP_BLOCK, 60, 20f);
                this.shapedSpecial(RecipeCategory.MISC, PooItems.TOTEM_OF_HEALTH)
                        .pattern("343")
                        .pattern(" # ")
                        .define('#', PooItems.RED_NETHER_BRICK)
                        .define('3', Items.DIAMOND)
                        .define('4', Items.ENCHANTED_GOLDEN_APPLE)
                        .unlockedBy(getHasName(Items.ENCHANTED_GOLDEN_APPLE), this.has(Items.ENCHANTED_GOLDEN_APPLE))
                        .save(this.output);
                this.shapedSpecial(RecipeCategory.MISC, PooItems.TOTEM_OF_REACH)
                        .pattern("4")
                        .pattern("3")
                        .pattern("#")
                        .define('#', Items.DIAMOND)
                        .define('3', Items.GOLDEN_APPLE)
                        .define('4', Items.PISTON)
                        .unlockedBy(getHasName(Items.GOLDEN_APPLE), this.has(Items.GOLDEN_APPLE))
                        .save(this.output);
                this.specialStick(PooItems.VILLAGER_STICK, Items.EMERALD, Items.NETHERITE_SCRAP);
                this.specialStick(PooItems.WARP_STICK, Items.ENDER_EYE, Items.DIAMOND);
                this.shapedSpecial(RecipeCategory.MISC, PooItems.WEDDING_RING)
                        .pattern("3")
                        .pattern("#")
                        .define('3', Items.DIAMOND)
                        .define('#', PooItems.RING)
                        .unlockedBy(getHasName(PooItems.RING), this.has(PooItems.RING))
                        .save(this.output);
                this.specialStick(PooItems.WIND_STICK, Items.BREEZE_ROD, PooItems.DIAMOND_SHARD);
                this.specialStick(PooItems.ZOMBIE_STICK, Items.ROTTEN_FLESH, Items.DIAMOND);
                this.discStonecutting(PooItems.DISC_TRIFECTA_CAP);
                this.discStonecutting(PooItems.DISC_BUTTERFLIES_INSTRUMENTAL);
                this.discStonecutting(PooItems.DISC_BUDDY_HOLLY);
                this.discStonecutting(PooItems.DISC_STEREO_MADNESS);
                this.discStonecutting(PooItems.DISC_NOT_LIKE_US);
                this.discStonecutting(PooItems.DISC_RESISTANCE_INSTR);
                this.discStonecutting(PooItems.DISC_BLISS_INSTRUMENTAL);
                this.discStonecutting(PooItems.DISC_ENDLESSLY_INSTRUMENTAL);
                this.discStonecutting(PooItems.DISC_ENDLESSLY);
                this.discStonecutting(PooItems.DISC_ENDLESSLY_STEREO);
                this.discStonecutting(PooItems.DISC_STORY_OF_UNDERTALE);
                // hurt sm64 not having a recipe is intentional
                this.discStonecutting(PooItems.DISC_SKIBIDI_PENGUINMOD_SONG);
                this.shapedSpecial(RecipeCategory.FOOD, Items.ENCHANTED_GOLDEN_APPLE)
                    .pattern("4#4")
                    .pattern("#3#")
                    .pattern("4#4")
                    .define('#', Items.GOLD_BLOCK)
                    .define('4', Items.DIAMOND_BLOCK)
                    .define('3', Items.GOLDEN_APPLE)
                    .unlockedBy(getHasName(Items.GOLD_BLOCK), this.has(Items.GOLD_BLOCK))
                    .save(this.output, "poosmp:enchanted_golden_apple");
                this.convertSmithing(PooItems.POOP_STAR_UPGRADE_TEMPLATE, this.tag(PooItemTags.POOP_STAR_CONVERTIBLE_SWORD),      PooItems.POOP_STAR_SWORD,      PooItemTags.POOP_STAR_REPAIR_ITEMS);
                this.convertSmithing(PooItems.POOP_STAR_UPGRADE_TEMPLATE, this.tag(PooItemTags.POOP_STAR_CONVERTIBLE_PICKAXE),    PooItems.POOP_STAR_PICKAXE,    PooItemTags.POOP_STAR_REPAIR_ITEMS);
                this.convertSmithing(PooItems.POOP_STAR_UPGRADE_TEMPLATE, this.tag(PooItemTags.POOP_STAR_CONVERTIBLE_AXE),        PooItems.POOP_STAR_AXE,        PooItemTags.POOP_STAR_REPAIR_ITEMS);
                this.convertSmithing(PooItems.POOP_STAR_UPGRADE_TEMPLATE, this.tag(PooItemTags.POOP_STAR_CONVERTIBLE_SHOVEL),     PooItems.POOP_STAR_SHOVEL,     PooItemTags.POOP_STAR_REPAIR_ITEMS);
                this.convertSmithing(PooItems.POOP_STAR_UPGRADE_TEMPLATE, this.tag(PooItemTags.POOP_STAR_CONVERTIBLE_HOE),        PooItems.POOP_STAR_HOE,        PooItemTags.POOP_STAR_REPAIR_ITEMS);
                this.convertSmithing(PooItems.POOP_STAR_UPGRADE_TEMPLATE, this.tag(PooItemTags.POOP_STAR_CONVERTIBLE_HELMET),     PooItems.POOP_STAR_HELMET,     PooItemTags.POOP_STAR_REPAIR_ITEMS);
                this.convertSmithing(PooItems.POOP_STAR_UPGRADE_TEMPLATE, this.tag(PooItemTags.POOP_STAR_CONVERTIBLE_CHESTPLATE), PooItems.POOP_STAR_CHESTPLATE, PooItemTags.POOP_STAR_REPAIR_ITEMS);
                this.convertSmithing(PooItems.POOP_STAR_UPGRADE_TEMPLATE, this.tag(PooItemTags.POOP_STAR_CONVERTIBLE_LEGGINGS),   PooItems.POOP_STAR_LEGGINGS,   PooItemTags.POOP_STAR_REPAIR_ITEMS);
                this.convertSmithing(PooItems.POOP_STAR_UPGRADE_TEMPLATE, this.tag(PooItemTags.POOP_STAR_CONVERTIBLE_BOOTS),      PooItems.POOP_STAR_BOOTS,      PooItemTags.POOP_STAR_REPAIR_ITEMS);
                this.shapedSpecial(RecipeCategory.MISC, PooItems.POOP_STAR_CORE)
                    .pattern("4#4")
                    .pattern("#3#")
                    .pattern("4#4")
                    .define('3', PooItems.RAW_RED_POO)
                    .define('#', Items.POPPED_CHORUS_FRUIT)
                    .define('4', Items.NETHER_STAR)
                    .unlockedBy(getHasName(Items.NETHER_STAR), this.has(Items.NETHER_STAR))
                    .save(this.output);
                this.shapedSpecial(RecipeCategory.MISC, PooItems.POOP_STAR)
                    .pattern("424")
                    .pattern("#3#")
                    .pattern("424")
                    .define('3', PooItems.POOP_STAR_CORE)
                    .define('4', Items.NETHER_STAR)
                    .define('#', Items.SHULKER_SHELL)
                    .define('2', Items.ENDER_EYE)
                    .unlockedBy(getHasName(PooItems.POOP_STAR_CORE), this.has(PooItems.POOP_STAR_CORE))
                    .save(this.output);
                this.nineBlockStorageRecipes(
                    RecipeCategory.MISC, PooItems.DARK_MATTER_POO_INGOT,
                    RecipeCategory.BUILDING_BLOCKS, PooItems.DARK_MATTER_POO_BLOCK,
                    "poosmp:dark_matter_poo_block", null,
                    "poosmp:dark_matter_poo_ingot_from_block", null
                );
                this.shapeless(RecipeCategory.MISC, PooItems.DARK_MATTER_POO_INGOT)
                    .requires(PooItems.RED_POO_INGOT)
                    .requires(Items.ECHO_SHARD)
                    .unlockedBy(getHasName(Items.ECHO_SHARD), this.has(Items.ECHO_SHARD))
                    .save(this.output);
                this.shapeless(RecipeCategory.COMBAT, PooItems.FLAMING_POO_BALL, 8)
                    .requires(PooItems.RED_POO_INGOT)
                    .requires(Items.FLINT_AND_STEEL)
                    .unlockedBy(getHasName(PooItems.RED_POO_INGOT), this.has(PooItems.RED_POO_INGOT))
                    .save(this.output);

                RecipeOutput hammers = PooSMPRecipeProvider.this.withConditions(this.output, ResourceConditions.allModsLoaded("justhammers"));
                this.hammer(hammers, PooHammers.RED_POO_HAMMER, PooItems.RED_POO_INGOT, Items.STICK);
                this.hammer(hammers, PooHammers.RED_POO_IMPACT_HAMMER, PooItems.RED_POO_INGOT, HammerItems.IMPACT_CORE.get());
                this.hammer(hammers, PooHammers.RED_POO_REINFORCED_HAMMER, PooItems.RED_POO_INGOT, HammerItems.REINFORCED_CORE.get());
                this.hammer(hammers, PooHammers.RED_POO_REINFORCED_IMPACT_HAMMER, PooItems.RED_POO_BLOCK, HammerItems.REINFORCED_IMPACT_CORE.get());
                this.hammer(hammers, PooHammers.RED_POO_DESTRUCTOR_HAMMER, PooItems.RED_POO_BLOCK, HammerItems.DESTRUCTOR_CORE.get());
                this.shapedSpecial(RecipeCategory.TOOLS, PooHammers.DARK_MATTER_POO_HAMMER)
                    .pattern("###")
                    .pattern("#3#")
                    .pattern("###")
                    .define('#', PooItems.DARK_MATTER_POO_BLOCK)
                    .define('3', PooHammers.RED_POO_DESTRUCTOR_HAMMER)
                    .unlockedBy(getHasName(PooHammers.RED_POO_DESTRUCTOR_HAMMER), this.has(PooHammers.RED_POO_DESTRUCTOR_HAMMER))
                    .save(hammers);
                this.shapedSpecial(RecipeCategory.COMBAT, PooItems.ABYSSAL_RIFTBLADE)
                    .pattern(" a ")
                    .pattern("cbc")
                    .pattern(" b ")
                    .define('a', PooItems.POOP_STAR_CORE)
                    .define('b', PooItems.WARP_STICK)
                    .define('c', PooItems.RED_POO_BLOCK)
                    .unlockedBy(getHasName(PooItems.POOP_STAR_CORE), this.has(PooItems.POOP_STAR_CORE))
                    .save(this.output);
                this.shapedSpecial(RecipeCategory.TOOLS, PooItems.BOOST_THERMOMETER_COLD)
                    .pattern("aba")
                    .pattern("cac")
                    .pattern("ada")
                    .define('a', Items.BLUE_ICE)
                    .define('b', Items.FLINT_AND_STEEL)
                    .define('c', Items.WATER_BUCKET)
                    .define('d', Items.OBSIDIAN)
                    .unlockedBy(getHasName(Items.BLUE_ICE), this.has(Items.BLUE_ICE))
                    .save(this.output);
                this.shapeless(RecipeCategory.MISC, PooItems.ABYSSAL_GEM_FRAGMENT, 9)
                    .requires(PooItems.ABYSSAL_RIFTBLADE)
                    .unlockedBy(getHasName(PooItems.ABYSSAL_RIFTBLADE), this.has(PooItems.ABYSSAL_RIFTBLADE))
                    .save(this.output);
                this.shapedSpecial(RecipeCategory.COMBAT, PooItems.ABYSSAL_DAGGER)
                    .pattern("a")
                    .pattern("b")
                    .define('a', PooItems.ABYSSAL_GEM_FRAGMENT)
                    .define('b', Items.STICK)
                    .unlockedBy(getHasName(PooItems.ABYSSAL_GEM_FRAGMENT), this.has(PooItems.ABYSSAL_GEM_FRAGMENT))
                    .save(this.output);
                // one per server (ShapedRecipeMixin): 8 nether stars, 2 ominous vaults, an end ship, 72 ancient debris and a broken-down Riftblade
                this.shapedSpecial(RecipeCategory.COMBAT, PooItems.ABYSSAL_CROWN)
                    .pattern("hdh")
                    .pattern("npn")
                    .pattern("f f")
                    .define('h', Items.HEAVY_CORE)
                    .define('d', Items.DRAGON_HEAD)
                    .define('n', Items.NETHERITE_BLOCK)
                    .define('p', PooItems.POOP_STAR)
                    .define('f', PooItems.ABYSSAL_GEM_FRAGMENT)
                    .unlockedBy(getHasName(PooItems.POOP_STAR), this.has(PooItems.POOP_STAR))
                    .save(this.output);
            }

            // hardcoded, don't care
            public void smithingComponentApplication() {
                HolderLookup.RegistryLookup<Item> items = this.registries.lookupOrThrow(Registries.ITEM);
                ComponentApplicationRecipe recipe = new ComponentApplicationRecipe(
                        Ingredient.of(items.getOrThrow(ModTags.CUSTOM_TRAVELERS_BACKPACK)),
                        Ingredient.of(PooItems.ITEM_FORCING_BACKPACK_UPGRADE),
                        Optional.of(Ingredient.of(items.getOrThrow(ConventionalItemTags.LEATHERS))),
                        DataComponentPatch.builder()
                                .set(PooComponents.FORCE_ALLOW_IN_BACKPACK, Unit.INSTANCE)
                                .set(DataComponents.LORE, new ItemLore(List.of(
                                        Component.literal("Upgraded with: ")
                                                .withStyle(ChatFormatting.GRAY)
                                                .append(
                                                        Component.literal("Item Forcing Upgrade")
                                                                .withStyle(ChatFormatting.YELLOW)
                                                )
                                )))
                                .build()
                );
                ResourceKey<Recipe<?>> key = ResourceKey.create(Registries.RECIPE, PooSMPMod.id("backpack_item_forcing_upgrade_transform"));
                this.output.accept(key, recipe, null);
            }

            public void stairs(ItemLike stair, ItemLike stairMaterial) {
                this.stairBuilder(stair, Ingredient.of(stairMaterial))
                        .unlockedBy(getHasName(stairMaterial), this.has(stairMaterial))
                        .save(this.output);
            }

            public RecipeBuilder fenceBuilderPro(ItemLike fence, Ingredient main, Ingredient stick, int get) {
                return this.shaped(RecipeCategory.DECORATIONS, fence, get)
                        .define('W', main)
                        .define('#', stick)
                        .pattern("W#W")
                        .pattern("W#W");
            }

            public RecipeBuilder fenceBuilderPro(ItemLike fence, ItemLike main, ItemLike stick, int get) {
                return this.fenceBuilderPro(fence, Ingredient.of(main), Ingredient.of(stick), get);
            }

            public void specialStick(Item stick, ItemLike edge, ItemLike corner) {
                this.shapedSpecial(RecipeCategory.TOOLS, stick)
                        .pattern("4#4")
                        .pattern("#3#")
                        .pattern("4#4")
                        .define('3', ConventionalItemTags.WOODEN_RODS)
                        .define('#', edge)
                        .define('4', corner)
                        .unlockedBy(getHasName(Items.STICK), this.has(Items.STICK))
                        .save(this.output);
            }

            public void specialStick(Item stick, TagKey<Item> edge, TagKey<Item> corner) {
                this.shapedSpecial(RecipeCategory.TOOLS, stick)
                        .pattern("4#4")
                        .pattern("#3#")
                        .pattern("4#4")
                        .define('3', ConventionalItemTags.WOODEN_RODS)
                        .define('#', edge)
                        .define('4', corner)
                        .unlockedBy(getHasName(Items.STICK), this.has(Items.STICK))
                        .save(this.output);
            }

            public SpecialShapedBuilder shapedSpecial(RecipeCategory category, ItemStack result) {
                return new SpecialShapedBuilder(this.items, category, result);
            }

            public SpecialShapedBuilder shapedSpecial(RecipeCategory category, ItemLike result, int count) {
                return new SpecialShapedBuilder(this.items, category, new ItemStack(result, count));
            }

            public SpecialShapedBuilder shapedSpecial(RecipeCategory category, ItemLike result) {
                return this.shapedSpecial(category, result, 1);
            }

            public void smeltingPro(ItemLike result, ItemLike input, int ticks, float xp) {
                SimpleCookingRecipeBuilder.smelting(Ingredient.of(input), RecipeCategory.MISC, result, xp, ticks)
                        .unlockedBy(getHasName(input), this.has(input))
                        .save(this.output);
            }

            public void simpleConversion(ItemLike result, int amount, ItemLike input) {
                this.shapeless(RecipeCategory.MISC, result, amount)
                        .requires(input)
                        .unlockedBy(getHasName(input), this.has(input))
                        .save(this.output);
            }

            public void simpleCornerless(RecipeCategory category, ItemLike result, int amount, ItemLike center, ItemLike edges) {
                this.shapedSpecial(category, result, amount)
                        .pattern(" # ")
                        .pattern("#3#")
                        .pattern(" # ")
                        .define('3', center)
                        .define('#', edges)
                        .unlockedBy(getHasName(center), this.has(center))
                        .save(this.output);
            }

            public void convertSmithing(Item upgrade, Ingredient input, Item output, TagKey<Item> material) {
                SmithingTransformRecipeBuilder.smithing(
                        Ingredient.of(upgrade),
                        input,
                        this.tag(material),
                        RecipeCategory.TOOLS,
                        output
                )
                .unlocks("has_smithing_ingredient", this.has(material))
                .save(this.output, "poosmp:" + getItemName(output) + "_smithing");
            }

            public void discStonecutting(ItemLike resultingDisc) {
                SingleItemRecipeBuilder.stonecutting(this.tag(PooItemTags.CONVERTIBLE_DISCS), RecipeCategory.MISC, resultingDisc, 1)
                    .unlockedBy(getHasName(resultingDisc), this.has(resultingDisc))
                    .save(this.output, "poosmp:disc_stonecutting/" + getItemName(resultingDisc).split("/")[1]);
            }

            public void hammer(RecipeOutput output, Item hammer, ItemLike head, ItemLike core) {
                this.shapedSpecial(RecipeCategory.TOOLS, hammer)
                    .pattern("aca")
                    .pattern(" ba")
                    .pattern(" b ")
                    .define('a', head)
                    .define('b', Items.STICK)
                    .define('c', core)
                    .unlockedBy(getHasName(head), this.has(head))
                    .save(output);
            }
        };
    }
}
