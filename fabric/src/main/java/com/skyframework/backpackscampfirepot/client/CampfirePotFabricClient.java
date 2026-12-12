package com.skyframework.backpackscampfirepot.client;

import com.skyframework.backpackscampfirepot.CampfirePotMod;

import net.fabricmc.api.ClientModInitializer;
import net.p3pp3rf1y.sophisticatedcore.client.gui.UpgradeGuiManager;

public class CampfirePotFabricClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		UpgradeGuiManager.registerTab(CampfirePotMod.CONTAINER_TYPE, CampfirePotUpgradeTab::new);
	}
}
