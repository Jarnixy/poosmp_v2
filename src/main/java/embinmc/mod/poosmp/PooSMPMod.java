package embinmc.mod.poosmp;

import embinmc.mod.poosmp.item.RoyalCrown;
import embinmc.mod.poosmp.item.BoomboxItem;
import embinmc.mod.poosmp.item.BountyItems;
import embinmc.mod.poosmp.item.PooEnchantmentEvents;
import embinmc.mod.poosmp.entity.PooEntities;
import embinmc.mod.poosmp.item.PooHammers;
import net.fabricmc.loader.api.FabricLoader;

import embinmc.mod.poosmp.block.PooBlocks;
import embinmc.mod.poosmp.block.PooBlockEntities;
import embinmc.mod.poosmp.command.PooSMPCommands;
import embinmc.mod.poosmp.event.PooSMPEvents;
import embinmc.mod.poosmp.item.PooItemGroups;
import embinmc.mod.poosmp.item.PooItems;
import embinmc.mod.poosmp.item.component.ComponentApplicationRecipe;
import embinmc.mod.poosmp.item.component.PooComponents;
import embinmc.mod.poosmp.misc.*;
import embinmc.mod.poosmp.networking.PooMessages;
import net.fabricmc.api.ModInitializer;

import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class PooSMPMod implements ModInitializer {
	public static final String MOD_ID = "poosmp";

	// This logger is used to write text to the console and the log file.
	// It is considered best practice to use your mod id as the logger's name.
	// That way, it's clear which mod wrote info, warnings, and errors.
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
	public static final boolean JUST_HAMMERS_LOADED = FabricLoader.getInstance().isModLoaded("justhammers");
	public static final ResourceKey<Level> HYRULE = dimension("hyrule");
	public static final ResourceKey<Level> MISSINGNO = dimension("missingno");
	public static final ResourceKey<Level> DIMWORLD = dimension("dimworld");

	@Override
	public void onInitialize() {
		LOGGER.info("Welcome to PooSMP!");
		Registry.register(BuiltInRegistries.RECIPE_SERIALIZER, PooSMPMod.id("item_component_application"), ComponentApplicationRecipe.SERIALIZER);
		PooRegistries.acknowledge();
		PooSoundEvents.init();
		PooComponents.init();
		PooSMPGameRules.acknowledge();
		PooBlocks.init();
		PooEntities.init();
		PooItems.init();
		if (JUST_HAMMERS_LOADED) PooHammers.init();
		PooSMPEvents.register();
		PooEnchantmentEvents.register();
		BountyItems.register();
		BoomboxItem.register();
		RoyalCrown.register();
		PooItemGroups.register();
		PooSMPPoi.init();
		PooMessages.register();
		PooMessages.registerC2S();
		CommandRegistrationCallback.EVENT.register((dispatcher, commandBuildContext, commandSelection) -> {
			PooSMPCommands.register(dispatcher, commandBuildContext);
		});
		PooSMPVillagers.init();
		TradeConstructors.register_villager_trades();
		PooBlockEntities.init();
	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}

	public static ResourceKey<Level> dimension(String id) {
		return ResourceKey.create(Registries.DIMENSION, id(id));
	}
}
