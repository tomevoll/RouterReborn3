package com.tomevoll.routerreborn.util;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Predicate;

import com.tomevoll.routerreborn.RouterReborn;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;

import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * Pulverizer recipes, from the 1.9 PulverizerRecipeMan, updated for 26.x.
 * <ol>
 * <li>Fixed recipes (stone, flowers, vanilla gem ores...) are checked first.</li>
 * <li>Then metals are resolved dynamically through the common {@code c:} item tags (the 26.x replacement for the ore
 * dictionary), so other mods' tin, silver, lead, osmium... work automatically: ore or raw material = 2 dust,
 * ingot or gem = 1 dust, gem ore without a dust = 2 gems. Dusts come from {@code c:dusts/<metal>}; the mod ships
 * iron, gold and copper dust itself.</li>
 * </ol>
 * Lookups are cached per item and the cache is cleared when tags reload.
 */
public final class PulverizerRecipes {

	public record Recipe(Predicate<ItemStack> input, ItemStack result, float experience) {
		public boolean matches(ItemStack stack) {
			return !stack.isEmpty() && this.input.test(stack);
		}
	}

	private static final List<Recipe> RECIPES = new ArrayList<>();

	static {
		// stone & building blocks
		add(Items.STONE, Items.GRAVEL, 1, 0.1f);
		add(Items.COBBLESTONE, Items.SAND, 1, 0.1f);
		add(Items.GRAVEL, Items.FLINT, 1, 0.1f);
		add(Items.GLASS, Items.SAND, 1, 0.1f);
		add(Items.STONE_BRICKS, Items.CRACKED_STONE_BRICKS, 1, 0f);
		add(Items.SANDSTONE, Items.SAND, 2, 0f);
		add(Items.NETHERRACK, Items.GRAVEL, 1, 0.1f);
		add(Items.GLOWSTONE, Items.GLOWSTONE_DUST, 4, 0.1f);

		// ores (double output)
		add(Items.COAL_ORE, Items.COAL, 3, 0.2f);
		add(Items.DEEPSLATE_COAL_ORE, Items.COAL, 3, 0.2f);
		add(Items.DIAMOND_ORE, Items.DIAMOND, 2, 1f);
		add(Items.DEEPSLATE_DIAMOND_ORE, Items.DIAMOND, 2, 1f);
		add(Items.EMERALD_ORE, Items.EMERALD, 2, 1f);
		add(Items.DEEPSLATE_EMERALD_ORE, Items.EMERALD, 2, 1f);
		add(Items.LAPIS_ORE, Items.LAPIS_LAZULI, 12, 0.2f);
		add(Items.DEEPSLATE_LAPIS_ORE, Items.LAPIS_LAZULI, 12, 0.2f);
		add(Items.REDSTONE_ORE, Items.REDSTONE, 6, 0.3f);
		add(Items.DEEPSLATE_REDSTONE_ORE, Items.REDSTONE, 6, 0.3f);
		add(Items.NETHER_QUARTZ_ORE, Items.QUARTZ, 2, 0.2f);

		// quartz blocks back to quartz
		add(Items.QUARTZ_BLOCK, Items.QUARTZ, 4, 0.1f);
		add(Items.CHISELED_QUARTZ_BLOCK, Items.QUARTZ, 4, 0.1f);
		add(Items.QUARTZ_PILLAR, Items.QUARTZ, 4, 0.1f);
		add(Items.QUARTZ_STAIRS, Items.QUARTZ, 6, 0.1f);

		// flowers to dye (4x, tall flowers 8x)
		add(Items.DANDELION, Items.DYE.yellow(), 4, 0.1f);
		add(Items.POPPY, Items.DYE.red(), 4, 0.1f);
		add(Items.BLUE_ORCHID, Items.DYE.lightBlue(), 4, 0.1f);
		add(Items.ALLIUM, Items.DYE.magenta(), 4, 0.1f);
		add(Items.AZURE_BLUET, Items.DYE.lightGray(), 4, 0.1f);
		add(Items.RED_TULIP, Items.DYE.red(), 4, 0.1f);
		add(Items.ORANGE_TULIP, Items.DYE.orange(), 4, 0.1f);
		add(Items.WHITE_TULIP, Items.DYE.lightGray(), 4, 0.1f);
		add(Items.PINK_TULIP, Items.DYE.pink(), 4, 0.1f);
		add(Items.OXEYE_DAISY, Items.DYE.lightGray(), 4, 0.1f);
		add(Items.CORNFLOWER, Items.DYE.blue(), 4, 0.1f);
		add(Items.LILY_OF_THE_VALLEY, Items.DYE.white(), 4, 0.1f);
		add(Items.WITHER_ROSE, Items.DYE.black(), 4, 0.1f);
		add(Items.SUNFLOWER, Items.DYE.yellow(), 8, 0.1f);
		add(Items.LILAC, Items.DYE.magenta(), 8, 0.1f);
		add(Items.ROSE_BUSH, Items.DYE.red(), 8, 0.1f);
		add(Items.PEONY, Items.DYE.pink(), 8, 0.1f);

		// misc
		RECIPES.add(new Recipe(s -> s.is(ItemTags.WOOL), new ItemStack(Items.STRING, 4), 0.1f));
		add(Items.SUGAR_CANE, Items.SUGAR, 2, 0.1f);
		add(Items.BONE, Items.BONE_MEAL, 6, 0.1f);
		add(Items.BLAZE_ROD, Items.BLAZE_POWDER, 4, 0.2f);
	}

	private PulverizerRecipes() {
	}

	private static void add(Item input, Item output, int count, float xp) {
		RECIPES.add(new Recipe(s -> s.is(input), new ItemStack(output, count), xp));
	}

	private static final Map<Item, Optional<Recipe>> CACHE = new ConcurrentHashMap<>();

	/** Called when tags are (re)loaded. */
	public static void clearCache() {
		CACHE.clear();
	}

	public static Recipe find(ItemStack stack) {
		if (stack.isEmpty())
			return null;
		for (final Recipe r : RECIPES)
			if (r.matches(stack))
				return r;
		return CACHE.computeIfAbsent(stack.getItem(), i -> Optional.ofNullable(fromTags(stack))).orElse(null);
	}

	/** Metal/gem recipes from the c: tags of the input item. */
	private static Recipe fromTags(ItemStack stack) {
		final List<TagKey<Item>> tags = stack.typeHolder().tags().filter(t -> t.location().getNamespace().equals("c")).toList();
		// ores and raw materials first (double output), then ingots/gems (single dust)
		for (final TagKey<Item> t : tags) {
			final String path = t.location().getPath();
			final String metal = suffix(path, "ores/");
			if (metal != null) {
				final Item dust = first("dusts/" + metal);
				if (dust != null)
					return single(stack, dust, 2, 0.3f);
				final Item gem = first("gems/" + metal);
				if (gem != null)
					return single(stack, gem, 2, 0.5f);
				final Item raw = first("raw_materials/" + metal);
				if (raw != null)
					return single(stack, raw, 2, 0.3f);
			}
			final String rawMetal = suffix(path, "raw_materials/");
			if (rawMetal != null) {
				final Item dust = first("dusts/" + rawMetal);
				if (dust != null)
					return single(stack, dust, 2, 0.3f);
			}
		}
		for (final TagKey<Item> t : tags) {
			final String path = t.location().getPath();
			String metal = suffix(path, "ingots/");
			if (metal == null)
				metal = suffix(path, "gems/");
			if (metal != null) {
				final Item dust = first("dusts/" + metal);
				if (dust != null && dust != stack.getItem())
					return single(stack, dust, 1, 0.1f);
			}
		}
		return null;
	}

	private static Recipe single(ItemStack input, Item out, int count, float xp) {
		final Item in = input.getItem();
		return new Recipe(s -> s.is(in), new ItemStack(out, count), xp);
	}

	private static String suffix(String path, String prefix) {
		return path.startsWith(prefix) && path.length() > prefix.length() && path.indexOf('/', prefix.length()) < 0 ? path.substring(prefix.length()) : null;
	}

	/** First item in c:&lt;path&gt;, preferring this mod's and vanilla items over other mods'. */
	private static Item first(String path) {
		final TagKey<Item> key = TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("c", path));
		Item best = null;
		int bestRank = Integer.MAX_VALUE;
		for (final Holder<Item> h : BuiltInRegistries.ITEM.getTagOrEmpty(key)) {
			final String ns = BuiltInRegistries.ITEM.getKey(h.value()).getNamespace();
			final int rank = ns.equals(RouterReborn.MODID) ? 0 : ns.equals("minecraft") ? 1 : 2;
			if (rank < bestRank) {
				best = h.value();
				bestRank = rank;
			}
		}
		return best;
	}

	public static boolean hasRecipe(ItemStack stack) {
		return find(stack) != null;
	}
}
