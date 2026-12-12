package com.skyframework.backpackscampfirepot.client;

import com.skyframework.backpackscampfirepot.CampfirePotMod;
import com.skyframework.backpackscampfirepot.upgrade.CampfirePotUpgradeContainer;
import com.skyframework.backpackscampfirepot.upgrade.PotLogic;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.Slot;
import net.p3pp3rf1y.sophisticatedcore.client.gui.StorageScreenBase;
import net.p3pp3rf1y.sophisticatedcore.client.gui.UpgradeSettingsTab;
import net.p3pp3rf1y.sophisticatedcore.client.gui.controls.WidgetBase;
import net.p3pp3rf1y.sophisticatedcore.client.gui.utils.Dimension;
import net.p3pp3rf1y.sophisticatedcore.client.gui.utils.Position;

import java.util.List;

/**
 * Pestaña "Olla": rejilla 3x3, resultado a la derecha con la barra de progreso encima y los 3 sazones en fila debajo.
 * Compacta a propósito (82 de ancho): las pestañas de Sophisticated se abren a la derecha de la GUI y con ventanas
 * pequeñas una pestaña más ancha se sale de la pantalla (visto en la prueba de cliente).
 */
public class CampfirePotUpgradeTab extends UpgradeSettingsTab<CampfirePotUpgradeContainer> {

	private static final int W = 76;
	private static final int H = 77;
	// Marcos 18x18 en el orden de las ranuras: resultado, rejilla 1-9, sazones 10-12.
	private static final int[][] FRAMES = {
			{58, 19},
			{1, 1}, {19, 1}, {37, 1}, {1, 19}, {19, 19}, {37, 19}, {1, 37}, {19, 37}, {37, 37},
			{1, 59}, {19, 59}, {37, 59}};

	private final PotControl control;

	public CampfirePotUpgradeTab(CampfirePotUpgradeContainer container, Position position, StorageScreenBase<?> screen) {
		super(container, position, screen,
				Component.translatable("gui." + CampfirePotMod.MOD_ID + ".tab"),
				Component.translatable("gui." + CampfirePotMod.MOD_ID + ".tab.tooltip"));
		openTabDimension = new Dimension(W + 6, 24 + H + 4);
		control = addHideableChild(new PotControl(new Position(x + 3, y + 24), container));
	}

	@Override
	protected void moveSlotsToTab() {
		List<Slot> slots = getContainer().getPotSlots();
		for (int i = 0; i < slots.size() && i < FRAMES.length; i++) {
			Slot slot = slots.get(i);
			slot.x = control.left() - screen.getLeftX() + FRAMES[i][0] + 1;
			slot.y = control.top() - screen.getTopY() + FRAMES[i][1] + 1;
		}
	}

	private static final class PotControl extends WidgetBase {
		private final CampfirePotUpgradeContainer container;

		private PotControl(Position position, CampfirePotUpgradeContainer container) {
			super(position, new Dimension(W, H));
			this.container = container;
		}

		int left() {
			return x;
		}

		int top() {
			return y;
		}

		@Override
		protected void renderBg(GuiGraphics graphics, Minecraft minecraft, int mouseX, int mouseY) {
			for (int i = 0; i < FRAMES.length; i++) {
				int fx = x + FRAMES[i][0];
				int fy = y + FRAMES[i][1];
				graphics.fill(fx, fy, fx + 18, fy + 18, 0xFF373737);
				graphics.fill(fx + 1, fy + 1, fx + 18, fy + 18, 0xFFFFFFFF);
				// Sazones con fondo anaranjado, como en la olla de Cobblemon.
				graphics.fill(fx + 1, fy + 1, fx + 17, fy + 17, i >= PotLogic.SEASONING_START ? 0xFFB08A5A : 0xFF8B8B8B);
			}
			// Progreso: barra encima del resultado.
			graphics.fill(x + 58, y + 13, x + 76, y + 17, 0xFF373737);
			int fill = Math.round(18 * Math.min(1F, container.getPotLogic().getProgress() / (float) PotLogic.TOTAL));
			graphics.fill(x + 58, y + 13, x + 58 + fill, y + 17, 0xFFE86A3B);
		}

		@Override
		protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTicks) {
		}

		@Override
		public void updateNarration(NarrationElementOutput output) {
		}
	}
}
