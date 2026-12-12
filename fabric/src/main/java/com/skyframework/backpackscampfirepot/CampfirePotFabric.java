package com.skyframework.backpackscampfirepot;

import com.skyframework.backpackscampfirepot.upgrade.CampfirePotUpgradeItem;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.p3pp3rf1y.sophisticatedcore.common.gui.UpgradeContainerRegistry;

public class CampfirePotFabric implements ModInitializer {
	@Override
	public void onInitialize() {
		CampfirePotMod.Config.load(FabricLoader.getInstance().getConfigDir());
		ServerLifecycleEvents.SERVER_STARTING.register(server -> CampfirePotMod.Config.load(FabricLoader.getInstance().getConfigDir()));
		CampfirePotMod.UPGRADE_ITEM = Registry.register(BuiltInRegistries.ITEM, CampfirePotMod.UPGRADE_ID, new CampfirePotUpgradeItem());
		UpgradeContainerRegistry.register(CampfirePotMod.UPGRADE_ID, CampfirePotMod.CONTAINER_TYPE);
		ItemGroupEvents.modifyEntriesEvent(CampfirePotMod.BASE_TAB).register(entries ->
				entries.addAfter(BuiltInRegistries.ITEM.get(CampfirePotMod.CREATIVE_ANCHOR), CampfirePotMod.UPGRADE_ITEM));
	}
}
