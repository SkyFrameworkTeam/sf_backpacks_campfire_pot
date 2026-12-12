package com.skyframework.backpackscampfirepot.upgrade;

import com.cobblemon.mod.common.CobblemonRecipeTypes;
import com.cobblemon.mod.common.item.crafting.CookingPotRecipeBase;
import com.cobblemon.mod.common.item.crafting.SeasoningProcessor;
import com.skyframework.backpackscampfirepot.CampfirePotMod;

import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

/**
 * Olla de campamento de Cobblemon 1.7.3 guardada DENTRO del ítem de mejora (componentes vanilla, igual en
 * Fabric y NeoForge). Mismas ranuras y reglas que CampfireBlockEntity: 0 resultado, 1-9 rejilla 3x3,
 * 10-12 sazones; recetas cobblemon:cooking_pot (con forma) y cobblemon:cooking_pot_shapeless; sazones
 * filtrados por el tag de la receta y aplicados con applySeasoning; 200 de progreso a +2 por tick
 * (5 s por tanda); al terminar se gasta 1 de cada ingrediente y los sazones que la receta consume.
 * La diferencia: no hay tapa ni fuego (cocina sola mientras haya receta válida y sitio en el resultado).
 */
public class PotLogic {

	public static final int RESULT = 0;
	public static final int GRID_START = 1;
	public static final int SEASONING_START = 10;
	public static final int SIZE = 13;
	public static final int TOTAL = 200;
	/** El wrapper llama a tick() cada STEP ticks (cooldown de Sophisticated). */
	public static final int STEP = 10;

	private static final String KEY = "sf_campfire_pot";

	private final ItemStack upgrade;
	private final Consumer<ItemStack> saveHandler;
	private final Inventory inventory = new Inventory();

	public PotLogic(ItemStack upgrade, Consumer<ItemStack> saveHandler) {
		this.upgrade = upgrade;
		this.saveHandler = saveHandler;
		NonNullList<ItemStack> stored = NonNullList.withSize(SIZE, ItemStack.EMPTY);
		upgrade.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY).copyInto(stored);
		inventory.loading = true;
		for (int i = 0; i < SIZE; i++) {
			inventory.setItem(i, stored.get(i));
		}
		inventory.loading = false;
	}

	public SimpleContainer getInventory() {
		return inventory;
	}

	public int getProgress() {
		CustomData data = upgrade.get(DataComponents.CUSTOM_DATA);
		return data == null ? 0 : data.copyTag().getCompound(KEY).getInt("progress");
	}

	private void setProgress(int progress) {
		CustomData.update(DataComponents.CUSTOM_DATA, upgrade, tag -> {
			CompoundTag state = new CompoundTag();
			state.putInt("progress", progress);
			tag.put(KEY, state);
		});
		saveHandler.accept(upgrade);
	}

	/** @return true si está cocinando (el wrapper vuelve a llamar en STEP ticks). */
	public boolean tick(Level level, BlockPos pos) {
		CraftingInput input = CraftingInput.of(3, 3, grid());
		Optional<CookingPotRecipeBase> found = findRecipe(level, input);
		int progress = getProgress();
		if (found.isEmpty()) {
			if (progress != 0) {
				setProgress(0);
			}
			return false;
		}
		CookingPotRecipeBase recipe = found.get();
		ItemStack cooked = recipe.assemble(input, level.registryAccess());
		List<ItemStack> seasonings = new ArrayList<>();
		for (int i = SEASONING_START; i < SIZE; i++) {
			ItemStack stack = inventory.getItem(i);
			if (!stack.isEmpty() && stack.is(recipe.getSeasoningTag())) {
				seasonings.add(stack);
			}
		}
		recipe.applySeasoning(cooked, seasonings);
		ItemStack result = inventory.getItem(RESULT);
		if (cooked.isEmpty() || (!result.isEmpty() && (!ItemStack.isSameItemSameComponents(result, cooked)
				|| result.getCount() + cooked.getCount() > result.getMaxStackSize()))) {
			if (progress != 0) {
				setProgress(0);
			}
			return false;
		}
		progress += (int) Math.max(1, Math.round(2 * STEP * CampfirePotMod.Config.get().speedMultiplier));
		if (progress < TOTAL) {
			setProgress(progress);
			return true;
		}
		if (result.isEmpty()) {
			inventory.setItem(RESULT, cooked);
		} else {
			result.grow(cooked.getCount());
		}
		consumeIngredients(recipe, level, pos);
		inventory.setChanged();
		setProgress(0);
		return true;
	}

	/** Receta que forman ahora mismo los ingredientes de la rejilla (también en el cliente: las recetas se sincronizan). */
	public Optional<CookingPotRecipeBase> currentRecipe(Level level) {
		return findRecipe(level, CraftingInput.of(3, 3, grid()));
	}

	private List<ItemStack> grid() {
		List<ItemStack> grid = new ArrayList<>(9);
		for (int i = GRID_START; i < SEASONING_START; i++) {
			grid.add(inventory.getItem(i));
		}
		return grid;
	}

	private static Optional<CookingPotRecipeBase> findRecipe(Level level, CraftingInput input) {
		Optional<CookingPotRecipeBase> shaped = level.getRecipeManager()
				.getRecipeFor(CobblemonRecipeTypes.INSTANCE.getCOOKING_POT_COOKING(), input, level).map(holder -> holder.value());
		if (shaped.isPresent()) {
			return shaped;
		}
		return level.getRecipeManager()
				.getRecipeFor(CobblemonRecipeTypes.INSTANCE.getCOOKING_POT_SHAPELESS(), input, level).map(holder -> holder.value());
	}

	/** Igual que CampfireBlockEntity#consumeCraftingIngredients; los restos (cuencos, cubos...) vuelven a su hueco o caen al suelo. */
	private void consumeIngredients(CookingPotRecipeBase recipe, Level level, BlockPos pos) {
		List<ItemStack> remainders = new ArrayList<>();
		for (int i = GRID_START; i < SEASONING_START; i++) {
			consumeOne(i, remainders);
		}
		for (int i = SEASONING_START; i < SIZE; i++) {
			ItemStack stack = inventory.getItem(i);
			if (stack.isEmpty() || !stack.is(recipe.getSeasoningTag())) {
				continue;
			}
			for (SeasoningProcessor processor : recipe.getSeasoningProcessors()) {
				if (processor.consumesItem(stack)) {
					consumeOne(i, remainders);
					break;
				}
			}
		}
		for (ItemStack remainder : remainders) {
			boolean placed = false;
			for (int i = GRID_START; i < SEASONING_START && !placed; i++) {
				if (inventory.getItem(i).isEmpty()) {
					inventory.setItem(i, remainder);
					placed = true;
				}
			}
			if (!placed) {
				Vec3 at = Vec3.atCenterOf(pos);
				level.addFreshEntity(new ItemEntity(level, at.x, at.y + 0.5, at.z, remainder));
			}
		}
	}

	private void consumeOne(int slot, List<ItemStack> remainders) {
		ItemStack stack = inventory.getItem(slot);
		if (stack.isEmpty()) {
			return;
		}
		if (stack.getItem().hasCraftingRemainingItem()) {
			remainders.add(new ItemStack(stack.getItem().getCraftingRemainingItem()));
		}
		stack.shrink(1);
		if (stack.isEmpty()) {
			inventory.setItem(slot, ItemStack.EMPTY);
		}
	}

	/** Contenedor vanilla que guarda en el ítem de mejora en cada cambio. */
	private final class Inventory extends SimpleContainer {
		private boolean loading;

		private Inventory() {
			super(SIZE);
		}

		@Override
		public void setChanged() {
			super.setChanged();
			if (loading) {
				return;
			}
			NonNullList<ItemStack> copy = NonNullList.withSize(SIZE, ItemStack.EMPTY);
			for (int i = 0; i < SIZE; i++) {
				copy.set(i, getItem(i).copy());
			}
			upgrade.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(copy));
			saveHandler.accept(upgrade);
		}
	}
}
