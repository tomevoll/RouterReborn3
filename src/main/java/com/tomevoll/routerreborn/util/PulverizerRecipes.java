package com.tomevoll.routerreborn.util;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * Pulverizer recipes, from the 1.9 PulverizerRecipeMan, updated for 26.x items. Ores give double output (raw ores
 * instead of the old dust items, which no longer exist). Deepslate ore variants are included.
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
		add(Items.IRON_ORE, Items.RAW_IRON, 2, 0.3f);
		add(Items.DEEPSLATE_IRON_ORE, Items.RAW_IRON, 2, 0.3f);
		add(Items.GOLD_ORE, Items.RAW_GOLD, 2, 0.5f);
		add(Items.DEEPSLATE_GOLD_ORE, Items.RAW_GOLD, 2, 0.5f);
		add(Items.NETHER_GOLD_ORE, Items.GOLD_NUGGET, 12, 0.3f);
		add(Items.COPPER_ORE, Items.RAW_COPPER, 6, 0.3f);
		add(Items.DEEPSLATE_COPPER_ORE, Items.RAW_COPPER, 6, 0.3f);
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

	public static Recipe find(ItemStack stack) {
		for (final Recipe r : RECIPES)
			if (r.matches(stack))
				return r;
		return null;
	}

	public static boolean hasRecipe(ItemStack stack) {
		return find(stack) != null;
	}
}
