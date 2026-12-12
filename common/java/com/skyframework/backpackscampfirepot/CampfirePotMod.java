package com.skyframework.backpackscampfirepot;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.skyframework.backpackscampfirepot.upgrade.CampfirePotUpgradeContainer;
import com.skyframework.backpackscampfirepot.upgrade.CampfirePotUpgradeWrapper;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.p3pp3rf1y.sophisticatedcore.common.gui.UpgradeContainerType;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/** Común a Fabric y NeoForge. Lo único que cambia entre las versiones Backpacks/Storage está aquí arriba. */
public final class CampfirePotMod {

	public static final String MOD_ID = "sf_backpacks_campfire_pot";
	/** Mod base (solo se depende de él y de Sophisticated Core). */
	public static final String BASE_MOD = "sophisticatedbackpacks";
	public static final ResourceKey<CreativeModeTab> BASE_TAB = ResourceKey.create(Registries.CREATIVE_MODE_TAB, ResourceLocation.fromNamespaceAndPath(BASE_MOD, "main"));
	/** La mejora va en la pestaña creativa justo después de esta. */
	public static final ResourceLocation CREATIVE_ANCHOR = ResourceLocation.fromNamespaceAndPath(BASE_MOD, "smithing_upgrade");

	/** Tipos de almacén de Sophisticated donde se puede poner (Backpacks = "backpack"). */
	public static boolean allowedIn(String storageType) {
		return "backpack".equals(storageType);
	}

	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
	public static final ResourceLocation UPGRADE_ID = ResourceLocation.fromNamespaceAndPath(MOD_ID, "campfire_pot_upgrade");
	public static Item UPGRADE_ITEM;
	public static final UpgradeContainerType<CampfirePotUpgradeWrapper, CampfirePotUpgradeContainer> CONTAINER_TYPE =
			new UpgradeContainerType<>(CampfirePotUpgradeContainer::new);

	private CampfirePotMod() {
	}

	/** config/MOD_ID.json — claves "//..." son comentarios. */
	public static final class Config {
		private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();
		private static Config instance = new Config();

		public double speedMultiplier = 1.0;

		public static Config get() {
			return instance;
		}

		public static void load(Path configDir) {
			Path file = configDir.resolve(MOD_ID + ".json");
			if (!Files.exists(file)) {
				JsonObject root = new JsonObject();
				root.addProperty("//speedMultiplier", "Velocidad de cocción respecto a la olla de Cobblemon (1.0 = 5 s por tanda, 2.0 = el doble de rápido).");
				root.addProperty("speedMultiplier", 1.0);
				try {
					Files.createDirectories(configDir);
					Files.writeString(file, GSON.toJson(root), StandardCharsets.UTF_8);
				} catch (IOException e) {
					LOGGER.error("No se pudo crear {}", file, e);
				}
			}
			try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
				Config loaded = GSON.fromJson(reader, Config.class);
				instance = loaded != null ? loaded : new Config();
			} catch (IOException | RuntimeException e) {
				LOGGER.error("No se pudo leer {}, valores por defecto", file, e);
				instance = new Config();
			}
			if (!(instance.speedMultiplier > 0)) {
				instance.speedMultiplier = 1.0;
			}
		}
	}
}
