package randomdrops.droprandomizer;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.loot.v3.LootTableEvents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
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

	private static Random randomFor(long worldSeed, String key) {
		// Same world + same key = same random numbers.
		return new Random(worldSeed * 31L + key.hashCode());
	}

	/** Turns a drop into a random item, fixed per world. Used by the armor stand mixin too. */
	public static ItemStack randomize(Level level, String tableKey, ItemStack old) {
		if (old.isEmpty()) {
			return old;
		}
		long worldSeed = level instanceof ServerLevel serverLevel ? serverLevel.getSeed() : 0L;
		String original = BuiltInRegistries.ITEM.getKey(old.getItem()).toString();
		List<Item> items = items();
		Random random = randomFor(worldSeed, tableKey + "|" + original);
		return new ItemStack(items.get(random.nextInt(items.size())), old.getCount());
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

			// Blocks that drop nothing (like grass) give one random item instead.
			if (drops.isEmpty() && path.startsWith("blocks/")) {
				Random empty = randomFor(worldSeed, id + "|empty");
				drops.add(new ItemStack(items.get(empty.nextInt(items.size()))));
				return;
			}

			for (int i = 0; i < drops.size(); i++) {
				drops.set(i, randomize(context.getLevel(), id, drops.get(i)));
			}
		});
		LOGGER.info("Drop randomizer loaded");
	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
}
