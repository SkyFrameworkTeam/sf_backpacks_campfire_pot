package com.skyframework.backpackscampfirepot;

import com.skyframework.backpackscampfirepot.client.CampfirePotUpgradeTab;
import com.skyframework.backpackscampfirepot.upgrade.CampfirePotUpgradeItem;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.server.ServerStartingEvent;
import net.neoforged.neoforge.registries.RegisterEvent;
import net.p3pp3rf1y.sophisticatedcore.client.gui.UpgradeGuiManager;
import net.p3pp3rf1y.sophisticatedcore.common.gui.UpgradeContainerRegistry;

@Mod(CampfirePotMod.MOD_ID)
public class CampfirePotNeoForge {
	public CampfirePotNeoForge(IEventBus modBus) {
		CampfirePotMod.Config.load(FMLPaths.CONFIGDIR.get());
		NeoForge.EVENT_BUS.addListener((ServerStartingEvent event) -> CampfirePotMod.Config.load(FMLPaths.CONFIGDIR.get()));
		modBus.addListener((RegisterEvent event) -> event.register(Registries.ITEM, helper -> {
			CampfirePotMod.UPGRADE_ITEM = new CampfirePotUpgradeItem();
			helper.register(CampfirePotMod.UPGRADE_ID, CampfirePotMod.UPGRADE_ITEM);
		}));
		modBus.addListener((FMLCommonSetupEvent event) ->
				event.enqueueWork(() -> UpgradeContainerRegistry.register(CampfirePotMod.UPGRADE_ID, CampfirePotMod.CONTAINER_TYPE)));
		modBus.addListener(CampfirePotNeoForge::onBuildCreativeTabs);
		if (FMLEnvironment.dist == Dist.CLIENT) {
			// Mismo evento en el que Sophisticated registra sus pestañas.
			modBus.addListener((RegisterMenuScreensEvent event) ->
					UpgradeGuiManager.registerTab(CampfirePotMod.CONTAINER_TYPE, CampfirePotUpgradeTab::new));
		}
	}

	private static void onBuildCreativeTabs(BuildCreativeModeTabContentsEvent event) {
		if (!event.getTabKey().equals(CampfirePotMod.BASE_TAB)) {
			return;
		}
		Item anchorItem = BuiltInRegistries.ITEM.get(CampfirePotMod.CREATIVE_ANCHOR);
		ItemStack anchor = event.getParentEntries().stream().filter(stack -> stack.is(anchorItem)).findFirst().orElse(null);
		ItemStack ours = new ItemStack(CampfirePotMod.UPGRADE_ITEM);
		if (anchor != null) {
			event.insertAfter(anchor, ours, CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS);
		} else {
			event.accept(ours);
		}
	}
}
