package randomdrops.droprandomizer;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.loot.v3.LootTableEvents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Random;

public class DropRandomizer implements ModInitializer {
	public static final String MOD_ID = "drop-randomizer";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	// Change this number to get a different (but still fixed) set of drops.
	private static final long SEED = 123456789L;

	@Override
	public void onInitialize() {
		LootTableEvents.REPLACE.register((key, original, source, registries) -> {
			String id = key.identifier().toString();
			String path = key.identifier().getPath();
			if (!path.startsWith("blocks/") && !path.startsWith("entities/")) {
				return null; // null means "leave this table alone"
			}

			List<Item> items = BuiltInRegistries.ITEM.stream()
					.filter(i -> i != Items.AIR)
					.toList();

			// Same table name + same seed always gives the same item.
			Random random = new Random(SEED ^ id.hashCode());
			Item drop = items.get(random.nextInt(items.size()));

			return LootTable.lootTable()
					.withPool(LootPool.lootPool()
							.setRolls(ConstantValue.exactly(1))
							.add(LootItem.lootTableItem(drop)))
					.build();
		});
		LOGGER.info("Drop randomizer loaded");
	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
}
