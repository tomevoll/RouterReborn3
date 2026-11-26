package com.tomevoll.routerreborn;

import java.util.Set;
import java.util.function.Function;
import java.util.function.Supplier;

import com.tomevoll.routerreborn.blocks.BlockAirLightHor;
import com.tomevoll.routerreborn.blocks.BlockBarrel;
import com.tomevoll.routerreborn.blocks.BlockChest;
import com.tomevoll.routerreborn.blocks.BlockController;
import com.tomevoll.routerreborn.blocks.BlockEnergyConduit;
import com.tomevoll.routerreborn.blocks.BlockFluidLight;
import com.tomevoll.routerreborn.blocks.BlockFurnace;
import com.tomevoll.routerreborn.blocks.BlockGenerator;
import com.tomevoll.routerreborn.blocks.BlockHarvester;
import com.tomevoll.routerreborn.blocks.BlockItemConduit;
import com.tomevoll.routerreborn.blocks.BlockLamp;
import com.tomevoll.routerreborn.blocks.BlockLight;
import com.tomevoll.routerreborn.blocks.BlockPulverizer;
import com.tomevoll.routerreborn.blocks.BlockQuarry;
import com.tomevoll.routerreborn.blocks.BlockRouter;
import com.tomevoll.routerreborn.blocks.BlockRouterConduit;
import com.tomevoll.routerreborn.blocks.BlockTreeFarm;
import com.tomevoll.routerreborn.blocks.BlockWallLamp;
import com.tomevoll.routerreborn.gui.craftgrid.beta.ContainerGridBase;
import com.tomevoll.routerreborn.gui.framework.ModularMenu;
import com.tomevoll.routerreborn.items.BarrelBlockItem;
import com.tomevoll.routerreborn.items.ItemCammo;
import com.tomevoll.routerreborn.items.ItemChestUpgradeAdvancedEject;
import com.tomevoll.routerreborn.items.ItemChestUpgradeEject;
import com.tomevoll.routerreborn.items.ItemChestUpgradeExtract;
import com.tomevoll.routerreborn.items.ItemChestUpgradeExtractAdvanced;
import com.tomevoll.routerreborn.items.ItemChestUpgradeItemFilter;
import com.tomevoll.routerreborn.items.ItemChestUpgradeItemFilterAdv;
import com.tomevoll.routerreborn.items.ItemChestUpgradeVoid;
import com.tomevoll.routerreborn.items.ItemCraftOnStick;
import com.tomevoll.routerreborn.items.ItemUpgrade;
import com.tomevoll.routerreborn.items.ItemWrench;
import com.tomevoll.routerreborn.items.tool.SuperPickaxe;
import com.tomevoll.routerreborn.tileentity.TileEnergyConduit;
import com.tomevoll.routerreborn.tileentity.TileEntityBarrel;
import com.tomevoll.routerreborn.tileentity.TileEntityController;
import com.tomevoll.routerreborn.tileentity.TileEntityLightHor;
import com.tomevoll.routerreborn.tileentity.TileEntityRouter;
import com.tomevoll.routerreborn.tileentity.TileEntityWallLamp;
import com.tomevoll.routerreborn.tileentity.TileFurnace;
import com.tomevoll.routerreborn.tileentity.TileGenerator;
import com.tomevoll.routerreborn.tileentity.TileHarvester;
import com.tomevoll.routerreborn.tileentity.TileItemConduit;
import com.tomevoll.routerreborn.tileentity.TilePulverizer;
import com.tomevoll.routerreborn.tileentity.TileQuarry;
import com.tomevoll.routerreborn.tileentity.TileRouterConduit;
import com.tomevoll.routerreborn.tileentity.TileSpecialChest;
import com.tomevoll.routerreborn.tileentity.TileTreeFarm;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.material.PushReaction;
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.eventbus.api.bus.BusGroup;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/**
 * All registrations. Every block/item gets its registry id via {@code setId}, which 26.x requires. Fields keep the old
 * names; use {@code .get()} to reach the object.
 * <p>
 * Note: the old "EnableQuarry/Harvester/..." config switches can't skip registration anymore (configs load after
 * registries). Everything is always registered; disabled features are hidden from the creative tab instead.
 */
public final class ModBlocks {
	public static final DeferredRegister<Block>					BLOCKS			= DeferredRegister.create(ForgeRegistries.BLOCKS, RouterReborn.MODID);
	public static final DeferredRegister<Item>					ITEMS			= DeferredRegister.create(ForgeRegistries.ITEMS, RouterReborn.MODID);
	public static final DeferredRegister<BlockEntityType<?>>	BLOCK_ENTITIES	= DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, RouterReborn.MODID);
	public static final DeferredRegister<MenuType<?>>			MENUS			= DeferredRegister.create(ForgeRegistries.MENU_TYPES, RouterReborn.MODID);
	public static final DeferredRegister<CreativeModeTab>		TABS			= DeferredRegister.create(Registries.CREATIVE_MODE_TAB, RouterReborn.MODID);

	private ModBlocks() {
	}

	// ---- property helpers -------------------------------------------------------------------------------------

	private static BlockBehaviour.Properties metal(float strength) {
		return BlockBehaviour.Properties.of().sound(SoundType.METAL).strength(strength);
	}

	private static BlockBehaviour.Properties machine() {
		return metal(2.0f).noOcclusion();
	}

	private static BlockBehaviour.Properties conduit() {
		return metal(1.0f).dynamicShape().noOcclusion();
	}

	private static BlockBehaviour.Properties lightAir() {
		return BlockBehaviour.Properties.of().air().replaceable().noCollision().noLootTable().lightLevel(s -> 15);
	}

	private static <B extends Block> RegistryObject<B> block(String name, Function<BlockBehaviour.Properties, B> factory, Supplier<BlockBehaviour.Properties> props) {
		return BLOCKS.register(name, () -> factory.apply(props.get().setId(BLOCKS.key(name))));
	}

	private static <I extends Item> RegistryObject<I> item(String name, Function<Item.Properties, I> factory) {
		return ITEMS.register(name, () -> factory.apply(new Item.Properties().setId(ITEMS.key(name))));
	}

	private static RegistryObject<BlockItem> blockItem(String name, Supplier<? extends Block> block) {
		return ITEMS.register(name, () -> new BlockItem(block.get(), new Item.Properties().setId(ITEMS.key(name)).useBlockDescriptionPrefix()));
	}

	@SafeVarargs
	private static <T extends net.minecraft.world.level.block.entity.BlockEntity> RegistryObject<BlockEntityType<T>> blockEntity(String name, BlockEntityType.BlockEntitySupplier<T> factory,
			Supplier<? extends Block>... blocks) {
		return BLOCK_ENTITIES.register(name, () -> {
			final Block[] arr = new Block[blocks.length];
			for (int i = 0; i < blocks.length; i++)
				arr[i] = blocks[i].get();
			return new BlockEntityType<>(factory, Set.of(arr));
		});
	}

	// ---- blocks -----------------------------------------------------------------------------------------------

	public static final RegistryObject<BlockFurnace>			FURNACE_BLOCK			= block("furnace", BlockFurnace::new, ModBlocks::machine);
	public static final RegistryObject<BlockGenerator>			GENERATOR_BLOCK			= block("generator", BlockGenerator::new, ModBlocks::machine);
	public static final RegistryObject<BlockPulverizer>			PULVERIZER_BLOCK		= block("pulverizer", BlockPulverizer::new, ModBlocks::machine);
	public static final RegistryObject<BlockLamp>				LAMP_BLOCK				= block("lamp", BlockLamp::new, () -> metal(2.0f));
	public static final RegistryObject<BlockLight>				LIGHT_BLOCK				= block("airlight", BlockLight::new, ModBlocks::lightAir);
	public static final RegistryObject<BlockAirLightHor>		BLOCK_LIGHT_HOR			= block("airlighthor", BlockAirLightHor::new, ModBlocks::lightAir);
	public static final RegistryObject<BlockChest>				SPECIALCHEST_BLOCK		= block("specialchest", BlockChest::new, () -> metal(2.0f));
	public static final RegistryObject<BlockItemConduit>		ITEM_CONDUIT_BLOCK		= block("itemconduit", BlockItemConduit::new, ModBlocks::conduit);
	public static final RegistryObject<BlockEnergyConduit>		ENERGY_CONDUIT_BLOCK	= block("energyconduit", BlockEnergyConduit::new, ModBlocks::conduit);
	public static final RegistryObject<BlockRouterConduit>		ROUTER_CONDUIT_BLOCK	= block("routerconduit", BlockRouterConduit::new, ModBlocks::conduit);
	public static final RegistryObject<BlockRouter>				BLOCK_ROUTER			= block("router", BlockRouter::new,
			() -> metal(1.0f).noOcclusion().isViewBlocking((s, l, p, b) -> false).isRedstoneConductor((s, l, p) -> false).isSuffocating((s, l, p) -> false));
	public static final RegistryObject<BlockQuarry>				BLOCK_QUARRY			= block("quarry", BlockQuarry::new, ModBlocks::machine);
	public static final RegistryObject<BlockHarvester>			BLOCK_HARVESTER			= block("harvester", BlockHarvester::new, ModBlocks::machine);
	public static final RegistryObject<BlockTreeFarm>			BLOCK_TREE_FARM			= block("treefarm", BlockTreeFarm::new, ModBlocks::machine);
	public static final RegistryObject<BlockBarrel>				BLOCK_BARREL_T1			= block("barrel_t1", p -> new BlockBarrel(1, p), () -> metal(2.0f).noOcclusion());
	public static final RegistryObject<BlockBarrel>				BLOCK_BARREL_T2			= block("barrel_t2", p -> new BlockBarrel(2, p), () -> metal(2.0f).noOcclusion());
	public static final RegistryObject<BlockBarrel>				BLOCK_BARREL_T3			= block("barrel_t3", p -> new BlockBarrel(3, p), () -> metal(2.0f).noOcclusion());
	public static final RegistryObject<BlockController>			BLOCK_CONTROLLER		= block("controller", BlockController::new, ModBlocks::machine);
	public static final RegistryObject<BlockWallLamp>			BLOCK_WALL_LAMP			= block("wall_lamp", BlockWallLamp::new, () -> machine().lightLevel(s -> 15));
	public static final RegistryObject<BlockFluidLight>			BLOCK_WATER				= block("light_water", p -> new BlockFluidLight(Fluids.WATER, p),
			() -> BlockBehaviour.Properties.of().replaceable().noCollision().strength(100.0f).noLootTable().liquid().pushReaction(PushReaction.POPPED).lightLevel(s -> 15));

	// ---- block items ------------------------------------------------------------------------------------------

	public static final RegistryObject<BlockItem>	ITEM_FURNACE		= blockItem("furnace", FURNACE_BLOCK);
	public static final RegistryObject<BlockItem>	ITEM_GENERATOR		= blockItem("generator", GENERATOR_BLOCK);
	public static final RegistryObject<BlockItem>	ITEM_PULVERIZER		= blockItem("pulverizer", PULVERIZER_BLOCK);
	public static final RegistryObject<BlockItem>	ITEM_LAMP			= blockItem("lamp", LAMP_BLOCK);
	public static final RegistryObject<BlockItem>	ITEM_ITEMCONDUIT	= blockItem("itemconduit", ITEM_CONDUIT_BLOCK);
	public static final RegistryObject<BlockItem>	ITEM_ENERGYCONDUIT	= blockItem("energyconduit", ENERGY_CONDUIT_BLOCK);
	public static final RegistryObject<BlockItem>	ITEM_ROUTERCONDUIT	= blockItem("routerconduit", ROUTER_CONDUIT_BLOCK);
	public static final RegistryObject<BlockItem>	ITEM_QUARRY			= blockItem("quarry", BLOCK_QUARRY);
	public static final RegistryObject<BlockItem>	ITEM_SPECIALCHEST	= blockItem("specialchest", SPECIALCHEST_BLOCK);
	public static final RegistryObject<BlockItem>	ITEM_ROUTER			= blockItem("router", BLOCK_ROUTER);
	public static final RegistryObject<BlockItem>	ITEM_CONTROLLER		= blockItem("controller", BLOCK_CONTROLLER);
	public static final RegistryObject<BlockItem>	ITEM_TREE_FARM		= blockItem("treefarm", BLOCK_TREE_FARM);
	public static final RegistryObject<BlockItem>	ITEM_HARVESTER		= blockItem("harvester", BLOCK_HARVESTER);
	public static final RegistryObject<BlockItem>	ITEM_WALL_LAMP		= blockItem("wall_lamp", BLOCK_WALL_LAMP);
	public static final RegistryObject<BarrelBlockItem>	ITEM_BARREL_T1	= item("barrel_t1", p -> new BarrelBlockItem(BLOCK_BARREL_T1.get(), p.useBlockDescriptionPrefix()));
	public static final RegistryObject<BarrelBlockItem>	ITEM_BARREL_T2	= item("barrel_t2", p -> new BarrelBlockItem(BLOCK_BARREL_T2.get(), p.useBlockDescriptionPrefix()));
	public static final RegistryObject<BarrelBlockItem>	ITEM_BARREL_T3	= item("barrel_t3", p -> new BarrelBlockItem(BLOCK_BARREL_T3.get(), p.useBlockDescriptionPrefix()));

	// ---- items ------------------------------------------------------------------------------------------------

	public static final RegistryObject<ItemChestUpgradeItemFilter>		ITEM_FILTER_CHEST		= item("itemfilterchest", ItemChestUpgradeItemFilter::new);
	public static final RegistryObject<ItemChestUpgradeItemFilterAdv>	ITEM_FILTERADV_CHEST	= item("itemfilteradvchest", ItemChestUpgradeItemFilterAdv::new);
	public static final RegistryObject<ItemChestUpgradeEject>			ITEM_EJECT_CHEST		= item("itemejectchest", ItemChestUpgradeEject::new);
	public static final RegistryObject<ItemChestUpgradeAdvancedEject>	ITEM_EJECTADV_CHEST		= item("itemejectadvchest", ItemChestUpgradeAdvancedEject::new);
	public static final RegistryObject<ItemChestUpgradeExtract>			ITEM_EXTRACKT_CHEST		= item("itemextractchest", ItemChestUpgradeExtract::new);
	public static final RegistryObject<ItemChestUpgradeExtractAdvanced>	ITEM_EXTRACKTADV_CHEST	= item("itemextractadvchest", ItemChestUpgradeExtractAdvanced::new);
	public static final RegistryObject<ItemChestUpgradeVoid>			ITEM_VOID_CHEST			= item("itemvoidchest", ItemChestUpgradeVoid::new);
	public static final RegistryObject<ItemWrench>						ITEM_WRENCH				= item("itemwrench", ItemWrench::new);
	public static final RegistryObject<ItemUpgrade>						ITEM_MACHINEFILTER		= item("machinefilter", p -> new ItemUpgrade("Machine Filter", p));
	public static final RegistryObject<ItemUpgrade>						ITEM_ITEMFILTER			= item("itemfilter", p -> new ItemUpgrade("Item Filter", p));
	public static final RegistryObject<ItemUpgrade>						ITEM_SPEED				= item("speed", p -> new ItemUpgrade("Speed Upgrade", p));
	public static final RegistryObject<ItemUpgrade>						ITEM_BANDWIDTH			= item("bandwidth", p -> new ItemUpgrade("Bandwidth Upgrade", p));
	public static final RegistryObject<ItemUpgrade>						ITEM_THOROUGH			= item("thorough", p -> new ItemUpgrade("Thorough Upgrade", p));
	public static final RegistryObject<ItemUpgrade>						ITEM_EJECT				= item("eject", p -> new ItemUpgrade("Eject Upgrade", p));
	public static final RegistryObject<ItemCammo>						ITEM_CAMMO				= item("cammo", ItemCammo::new);
	public static final RegistryObject<ItemCraftOnStick>				ITEM_CRAFTONSTICK		= item("craftonstick", ItemCraftOnStick::new);
	public static final RegistryObject<Item>							ITEM_COPPERCOIL			= item("coppercoil", Item::new);
	/** Crafting component only (like the copper coil). */
	public static final RegistryObject<Item>							ITEM_BATTERY			= item("battery", Item::new);
	public static final RegistryObject<Item>							IRON_DUST				= item("iron_dust", Item::new);
	public static final RegistryObject<Item>							GOLD_DUST				= item("gold_dust", Item::new);
	public static final RegistryObject<Item>							COPPER_DUST				= item("copper_dust", Item::new);
	public static final RegistryObject<SuperPickaxe>					ITEM_PICKAXE			= item("pickaxe", SuperPickaxe::new);

	// ---- block entities ---------------------------------------------------------------------------------------

	public static final RegistryObject<BlockEntityType<TileFurnace>>			FURNACE_TILE			= blockEntity("furnace", TileFurnace::new, FURNACE_BLOCK);
	public static final RegistryObject<BlockEntityType<TileGenerator>>			GENERATOR_TILE			= blockEntity("generator", TileGenerator::new, GENERATOR_BLOCK);
	public static final RegistryObject<BlockEntityType<TilePulverizer>>		PULVERIZER_TILE			= blockEntity("pulverizer", TilePulverizer::new, PULVERIZER_BLOCK);
	public static final RegistryObject<BlockEntityType<TileSpecialChest>>		CHEST_TILE				= blockEntity("specialchest", TileSpecialChest::new, SPECIALCHEST_BLOCK);
	public static final RegistryObject<BlockEntityType<TileItemConduit>>		ITEM_CONDUIT_TILE		= blockEntity("itemconduit", TileItemConduit::new, ITEM_CONDUIT_BLOCK);
	public static final RegistryObject<BlockEntityType<TileEnergyConduit>>		ENERGY_CONDUIT_TILE		= blockEntity("energyconduit", TileEnergyConduit::new, ENERGY_CONDUIT_BLOCK);
	public static final RegistryObject<BlockEntityType<TileRouterConduit>>		ROUTER_CONDUIT_TILE		= blockEntity("routerconduit", TileRouterConduit::new, ROUTER_CONDUIT_BLOCK);
	public static final RegistryObject<BlockEntityType<TileQuarry>>				QUARRY_TILE				= blockEntity("quarry", TileQuarry::new, BLOCK_QUARRY);
	public static final RegistryObject<BlockEntityType<TileHarvester>>			TILE_HARVESTER			= blockEntity("harvester", TileHarvester::new, BLOCK_HARVESTER);
	public static final RegistryObject<BlockEntityType<TileEntityRouter>>		TILE_ROUTER				= blockEntity("router", TileEntityRouter::new, BLOCK_ROUTER);
	public static final RegistryObject<BlockEntityType<TileEntityBarrel>>		TILE_BARREL				= blockEntity("barrel", TileEntityBarrel::new, BLOCK_BARREL_T1, BLOCK_BARREL_T2,
			BLOCK_BARREL_T3);
	public static final RegistryObject<BlockEntityType<TileEntityController>>	TILE_CONTROLLER			= blockEntity("controller", TileEntityController::new, BLOCK_CONTROLLER);
	public static final RegistryObject<BlockEntityType<TileTreeFarm>>			TILE_TREE_FARM			= blockEntity("treefarm", TileTreeFarm::new, BLOCK_TREE_FARM);
	public static final RegistryObject<BlockEntityType<TileEntityWallLamp>>		TILE_WALL_LAMP			= blockEntity("wall_lamp", TileEntityWallLamp::new, BLOCK_WALL_LAMP);
	public static final RegistryObject<BlockEntityType<TileEntityLightHor>>		TILE_LIGHT_HOR			= blockEntity("airlighthor", TileEntityLightHor::new, BLOCK_LIGHT_HOR);

	// ---- menus ------------------------------------------------------------------------------------------------

	/** Every block and item GUI built with the module framework. */
	public static final RegistryObject<MenuType<ModularMenu>>		MODULAR_MENU		= MENUS.register("modular", () -> IForgeMenuType.create(ModularMenu::fromNetwork));
	/** Storage terminal with crafting grid (controller). */
	public static final RegistryObject<MenuType<ContainerGridBase>>	CONTAINER_SCROLLING	= MENUS.register("scrolling_container", () -> IForgeMenuType.create(ContainerGridBase::fromNetwork));

	// ---- creative tab -----------------------------------------------------------------------------------------

	public static final RegistryObject<CreativeModeTab> TAB = TABS.register("routerreborn", () -> CreativeModeTab.builder()
			.title(Component.translatable("itemGroup.routerreborn"))
			.icon(() -> ITEM_ROUTER.get().getDefaultInstance())
			.displayItems((params, out) -> {
				for (final RegistryObject<Item> ro : ITEMS.getEntries()) {
					final Item it = ro.get();
					if (!Config.isItemEnabled(it))
						continue;
					out.accept(it);
				}
			}).build());

	public static void register(BusGroup modBus) {
		BLOCKS.register(modBus);
		ITEMS.register(modBus);
		BLOCK_ENTITIES.register(modBus);
		MENUS.register(modBus);
		TABS.register(modBus);
	}
}
