package randomdrops.droprandomizer;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.loot.v3.LootTableEvents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Random;

public class DropRandomizer implements ModInitializer {
	public static final String MOD_ID = "drop-randomizer";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	private static List<Item> allItems;

	private static List<Item> items() {
		if (allItems == null) {
			allItems = BuiltInRegistries.ITEM.stream()
					.filter(i -> i != Items.AIR)
					.toList();
		}
		return allItems;
	}

	@Override
	public void onInitialize() {
		LootTableEvents.MODIFY_DROPS.register((entry, context, drops) -> {
			var key = entry.unwrapKey();
			if (key.isEmpty()) {
				return;
			}
			String id = key.get().identifier().toString();
			String path = key.get().identifier().getPath();
			if (!path.startsWith("blocks/") && !path.startsWith("entities/")) {
				return;
			}

			long worldSeed = context.getLevel().getSeed();
			List<Item> items = items();

			for (int i = 0; i < drops.size(); i++) {
				ItemStack old = drops.get(i);
				if (old.isEmpty()) {
					continue;
				}
				String original = BuiltInRegistries.ITEM.getKey(old.getItem()).toString();
				// Same world + same table + same original item = same new item.
				Random random = new Random(worldSeed * 31L + (id + "|" + original).hashCode());
				Item drop = items.get(random.nextInt(items.size()));
				drops.set(i, new ItemStack(drop, old.getCount()));
			}
		});
		LOGGER.info("Drop randomizer loaded");
	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
}
