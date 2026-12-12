package com.skyframework.backpackscampfirepot.upgrade;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.p3pp3rf1y.sophisticatedcore.common.gui.UpgradeContainerBase;
import net.p3pp3rf1y.sophisticatedcore.common.gui.UpgradeContainerType;

import java.util.ArrayList;
import java.util.List;

/** 13 ranuras vanilla (resultado, rejilla 3x3, 3 sazones) sobre el inventario guardado en la mejora. */
public class CampfirePotUpgradeContainer extends UpgradeContainerBase<CampfirePotUpgradeWrapper, CampfirePotUpgradeContainer> {

	private final List<Slot> potSlots = new ArrayList<>();

	public CampfirePotUpgradeContainer(Player player, int upgradeContainerId, CampfirePotUpgradeWrapper upgradeWrapper,
			UpgradeContainerType<CampfirePotUpgradeWrapper, CampfirePotUpgradeContainer> type) {
		super(player, upgradeContainerId, upgradeWrapper, type);
		Container inventory = upgradeWrapper.getPotLogic().getInventory();
		add(new Slot(inventory, PotLogic.RESULT, -100, -100) {
			@Override
			public boolean mayPlace(ItemStack stack) {
				return false;
			}
		});
		for (int i = PotLogic.GRID_START; i < PotLogic.SEASONING_START; i++) {
			add(new Slot(inventory, i, -100, -100));
		}
		for (int i = PotLogic.SEASONING_START; i < PotLogic.SIZE; i++) {
			add(new Slot(inventory, i, -100, -100) {
				@Override
				public boolean mayPlace(ItemStack stack) {
					// Igual que SeasoningSlot de Cobblemon: solo el tag de sazón de la receta que hay en la rejilla.
					return upgradeWrapper.getPotLogic().currentRecipe(player.level())
							.map(recipe -> stack.is(recipe.getSeasoningTag())).orElse(false);
				}
			});
		}
	}

	private void add(Slot slot) {
		slots.add(slot);
		potSlots.add(slot);
	}

	public List<Slot> getPotSlots() {
		return potSlots;
	}

	public PotLogic getPotLogic() {
		return upgradeWrapper.getPotLogic();
	}

	@Override
	public void handlePacket(CompoundTag data) {
	}
}
