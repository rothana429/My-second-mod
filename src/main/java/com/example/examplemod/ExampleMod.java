package com.example.examplemod;

import com.mojang.logging.LogUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.network.NetworkHooks;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import org.slf4j.Logger;

import java.util.function.Supplier;

@Mod(ExampleMod.MODID)
public class ExampleMod {
    public static final String MODID = "guncraft";
    private static final Logger LOGGER = LogUtils.getLogger();

    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, MODID);
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, MODID);
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, MODID);
    public static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(ForgeRegistries.MENU_TYPES, MODID);
    public static final DeferredRegister<CreativeModeTab> CREATIVE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MODID);

    public static final RegistryObject<Block> GUN_CRAFTER = BLOCKS.register("gun_crafter",
            () -> new GunCrafterBlock(BlockBehaviour.Properties.copy(Blocks.IRON_BLOCK).strength(4.0f)));
    public static final RegistryObject<Block> GUN_TABLE = BLOCKS.register("gun_table",
            () -> new GunCrafterBlock.GunTableBlock(BlockBehaviour.Properties.copy(Blocks.COPPER_BLOCK).strength(3.0f)));
    public static final RegistryObject<Block> BULLET_CRAFTER = BLOCKS.register("bullet_crafter",
            () -> new GunCrafterBlock.BulletCrafterBlock(BlockBehaviour.Properties.copy(Blocks.IRON_BLOCK).strength(4.0f)));
    public static final RegistryObject<Block> SOLAR_CHARGER = BLOCKS.register("solar_charger",
            () -> new GunCrafterBlock.SolarChargerBlock(BlockBehaviour.Properties.copy(Blocks.IRON_BLOCK).strength(3.0f)));
    public static final RegistryObject<Block> ENERGY_ORE = BLOCKS.register("energy_ore",
            () -> new Block(BlockBehaviour.Properties.copy(Blocks.IRON_ORE).strength(3.0f)));
    public static final RegistryObject<Block> GUNPOWDER_ORE = BLOCKS.register("gunpowder_ore",
            () -> new Block(BlockBehaviour.Properties.copy(Blocks.COAL_ORE).strength(3.0f)));

    public static final RegistryObject<Item> GUN_CRAFTER_ITEM = blockItem("gun_crafter", GUN_CRAFTER);
    public static final RegistryObject<Item> GUN_TABLE_ITEM = blockItem("gun_table", GUN_TABLE);
    public static final RegistryObject<Item> BULLET_CRAFTER_ITEM = blockItem("bullet_crafter", BULLET_CRAFTER);
    public static final RegistryObject<Item> SOLAR_CHARGER_ITEM = blockItem("solar_charger", SOLAR_CHARGER);
    public static final RegistryObject<Item> ENERGY_ORE_ITEM = blockItem("energy_ore", ENERGY_ORE);
    public static final RegistryObject<Item> GUNPOWDER_ORE_ITEM = blockItem("gunpowder_ore", GUNPOWDER_ORE);

    public static final RegistryObject<Item> ENERGY_DUST = ITEMS.register("energy_dust",
            () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> BATTERY = ITEMS.register("battery",
            () -> new BatteryItem(new Item.Properties().stacksTo(16)));
    public static final RegistryObject<Item> GUNPOWDER = ITEMS.register("gunpowder",
            () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> BULLET = ITEMS.register("bullet",
            () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> CASING = ITEMS.register("casing",
            () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> BULLET_BLUEPRINT = ITEMS.register("bullet_blueprint",
            () -> new BulletBlueprintItem(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Item> ARMOR_PIERCING_ROUND = ITEMS.register("armor_piercing_round",
            () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> COPPER_ARMOR_PIERCING_ROUND = ITEMS.register("copper_armor_piercing_round",
            () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> GOLD_ARMOR_PIERCING_ROUND = ITEMS.register("gold_armor_piercing_round",
            () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> DIAMOND_ARMOR_PIERCING_ROUND = ITEMS.register("diamond_armor_piercing_round",
            () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> NETHERITE_ARMOR_PIERCING_ROUND = ITEMS.register("netherite_armor_piercing_round",
            () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> SHOTGUN_ROUND = ITEMS.register("shotgun_round",
            () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> MAGAZINE_BOX_SMALL = ITEMS.register("magazine_box_small",
            () -> new MagazineBoxItem(new Item.Properties().stacksTo(1), 35));
    public static final RegistryObject<Item> MAGAZINE_BOX_LARGE = ITEMS.register("magazine_box_large",
            () -> new MagazineBoxItem(new Item.Properties().stacksTo(1), 65));
    public static final RegistryObject<Item> MAGAZINE_STANDARD = ITEMS.register("magazine_standard",
            () -> new MagazineItem(new Item.Properties().stacksTo(1), 30));
    public static final RegistryObject<Item> MAGAZINE_DRUM = ITEMS.register("magazine_drum",
            () -> new MagazineItem(new Item.Properties().stacksTo(1), 60));
    public static final RegistryObject<Item> MAGAZINE_BOX = ITEMS.register("magazine_box",
            () -> new MagazineItem(new Item.Properties().stacksTo(1), 100));
    public static final RegistryObject<Item> PISTOL = ITEMS.register("pistol",
            () -> new GunItem(new Item.Properties().stacksTo(1).durability(250), 5.0f, 1, 8, 1.2f));
    public static final RegistryObject<Item> RIFLE = ITEMS.register("rifle",
            () -> new GunItem(new Item.Properties().stacksTo(1).durability(500), 7.5f, 1, 4, 1.1f));
    public static final RegistryObject<Item> SHOTGUN = ITEMS.register("shotgun",
            () -> new GunItem(new Item.Properties().stacksTo(1).durability(300), 4.0f, 8, 18, 1.8f));

    static {
        for (VoxelPixelType type : VoxelPixelType.values()) {
            ITEMS.register(type.getName() + "_pixel",
                    () -> new VoxelPixelItem(new Item.Properties(), type));
        }
    }

    public static final RegistryObject<BlockEntityType<GunCrafterBlockEntity>> GUN_CRAFTER_BE =
            BLOCK_ENTITIES.register("gun_crafter", () -> BlockEntityType.Builder
                    .of(GunCrafterBlockEntity::new, GUN_CRAFTER.get()).build(null));
    public static final RegistryObject<BlockEntityType<BulletCrafterBlockEntity>> BULLET_CRAFTER_BE =
            BLOCK_ENTITIES.register("bullet_crafter", () -> BlockEntityType.Builder
                    .of(BulletCrafterBlockEntity::new, BULLET_CRAFTER.get()).build(null));
    public static final RegistryObject<MenuType<GunCrafterMenu>> GUN_CRAFTER_MENU =
            MENUS.register("gun_crafter", () -> net.minecraftforge.common.extensions.IForgeMenuType.create(
                    (windowId, inventory, buffer) -> {
                        BlockPos pos = buffer.readBlockPos();
                        BlockEntity blockEntity = inventory.player.level.getBlockEntity(pos);
                        return blockEntity instanceof GunCrafterBlockEntity crafter
                                ? new GunCrafterMenu(windowId, inventory, crafter)
                                : new GunCrafterMenu(windowId, inventory, null);
                    }));
    public static final RegistryObject<MenuType<BulletCrafterMenu>> BULLET_CRAFTER_MENU =
            MENUS.register("bullet_crafter", () -> net.minecraftforge.common.extensions.IForgeMenuType.create(
                    (windowId, inventory, buffer) -> {
                        BlockPos pos = buffer.readBlockPos();
                        BlockEntity blockEntity = inventory.player.level.getBlockEntity(pos);
                        return blockEntity instanceof BulletCrafterBlockEntity crafter
                                ? new BulletCrafterMenu(windowId, inventory, crafter)
                                : new BulletCrafterMenu(windowId, inventory, null);
                    }));

    public static final RegistryObject<CreativeModeTab> GUNCRAFT_TAB =
            CREATIVE_TABS.register("guncraft", () -> CreativeModeTab.builder()
                    .title(Component.literal("Gun Craft"))
                    .withTabsBefore(CreativeModeTabs.COMBAT)
                    .icon(() -> PISTOL.get().getDefaultInstance())
                    .displayItems((parameters, output) -> {
                        output.accept(GUN_CRAFTER_ITEM.get());
                        output.accept(GUN_TABLE_ITEM.get());
                        output.accept(BULLET_CRAFTER_ITEM.get());
                        output.accept(SOLAR_CHARGER_ITEM.get());
                        output.accept(ENERGY_ORE_ITEM.get());
                        output.accept(GUNPOWDER_ORE_ITEM.get());
                        output.accept(ENERGY_DUST.get());
                        output.accept(BATTERY.get());
                        output.accept(GUNPOWDER.get());
                        output.accept(BULLET.get());
                        output.accept(CASING.get());
                        output.accept(BULLET_BLUEPRINT.get());
                        output.accept(ARMOR_PIERCING_ROUND.get());
                        output.accept(COPPER_ARMOR_PIERCING_ROUND.get());
                        output.accept(GOLD_ARMOR_PIERCING_ROUND.get());
                        output.accept(DIAMOND_ARMOR_PIERCING_ROUND.get());
                        output.accept(NETHERITE_ARMOR_PIERCING_ROUND.get());
                        output.accept(SHOTGUN_ROUND.get());
                        output.accept(MAGAZINE_STANDARD.get());
                        output.accept(MAGAZINE_DRUM.get());
                        output.accept(MAGAZINE_BOX.get());
                        output.accept(MAGAZINE_BOX_SMALL.get());
                        output.accept(MAGAZINE_BOX_LARGE.get());
                        output.accept(PISTOL.get());
                        output.accept(RIFLE.get());
                        output.accept(SHOTGUN.get());
                        for (VoxelPixelType type : VoxelPixelType.values()) {
                            Item item = ForgeRegistries.ITEMS.getValue(
                                    new net.minecraft.resources.ResourceLocation(MODID,
                                            type.getName() + "_pixel"));
                            if (item != null) {
                                output.accept(item);
                            }
                        }
                    }).build());

    public ExampleMod() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        BLOCKS.register(bus);
        ITEMS.register(bus);
        BLOCK_ENTITIES.register(bus);
        MENUS.register(bus);
        CREATIVE_TABS.register(bus);
        GunCraftPacketHandler.init();
        bus.addListener(this::addCreativeItems);
        MinecraftForge.EVENT_BUS.register(this);
    }

    private static RegistryObject<Item> blockItem(String id, Supplier<? extends Block> block) {
        return ITEMS.register(id, () -> new BlockItem(block.get(), new Item.Properties()));
    }

    private void addCreativeItems(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.COMBAT) {
            event.accept(PISTOL.get());
            event.accept(RIFLE.get());
            event.accept(SHOTGUN.get());
        }
    }

    public static final class GunCrafterBlock extends net.minecraft.world.level.block.BaseEntityBlock {
        public GunCrafterBlock(Properties properties) {
            super(properties);
        }

        public static final class GunTableBlock extends Block {
            public GunTableBlock(Properties properties) {
                super(properties);
            }

            @Override
            public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                         InteractionHand hand, BlockHitResult hit) {
                if (!level.isClientSide) {
                    int width = 1;
                    int depth = 1;
                    while (width < 4 && level.getBlockState(pos.east(width)).is(this)) {
                        width++;
                    }
                    while (depth < 3 && level.getBlockState(pos.north(depth)).is(this)) {
                        depth++;
                    }
                    player.sendSystemMessage(Component.literal("Gun Table footprint: "
                            + width + " x " + depth + " (maximum 3 x 4)."));
                }
                return InteractionResult.CONSUME;
            }
        }

        public static final class BulletCrafterBlock extends net.minecraft.world.level.block.BaseEntityBlock {
            public BulletCrafterBlock(Properties properties) {
                super(properties);
            }

            @Override
            public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
                return new BulletCrafterBlockEntity(pos, state);
            }

            @Override
            public net.minecraft.world.level.block.RenderShape getRenderShape(BlockState state) {
                return net.minecraft.world.level.block.RenderShape.MODEL;
            }

            @Override
            public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                         InteractionHand hand, BlockHitResult hit) {
                if (level.isClientSide) {
                    return InteractionResult.SUCCESS;
                }
                if (player instanceof ServerPlayer serverPlayer) {
                    BlockEntity blockEntity = level.getBlockEntity(pos);
                    if (blockEntity instanceof BulletCrafterBlockEntity crafter) {
                        NetworkHooks.openScreen(serverPlayer, crafter, pos);
                        return InteractionResult.CONSUME;
                    }
                }
                ItemStack held = player.getItemInHand(hand);
                if (held.is(BULLET_BLUEPRINT.get())) {
                    int length = BulletBlueprintItem.getLength(held);
                    BulletBlueprintItem.setLength(held, length >= 20 ? 5 : length + 5);
                    if (player.isShiftKeyDown()) {
                        BulletBlueprintItem.Tip tip = BulletBlueprintItem.getTip(held);
                        BulletBlueprintItem.setTip(held, tip == BulletBlueprintItem.Tip.SHOTGUN
                                ? BulletBlueprintItem.Tip.STANDARD
                                : BulletBlueprintItem.Tip.values()[tip.ordinal() + 1]);
                    }
                    player.sendSystemMessage(Component.literal("Bullet blueprint: "
                            + BulletBlueprintItem.getLength(held) + " px, "
                            + BulletBlueprintItem.getTip(held).name().toLowerCase()));
                    return InteractionResult.CONSUME;
                }
                player.sendSystemMessage(Component.literal("Hold a bullet blueprint, or sneak + right-click to cycle its tip."));
                return InteractionResult.CONSUME;
            }
        }

        public static final class SolarChargerBlock extends Block {
            public SolarChargerBlock(Properties properties) {
                super(properties);
            }

            @Override
            public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                         InteractionHand hand, BlockHitResult hit) {
                if (level.isClientSide) {
                    return InteractionResult.SUCCESS;
                }
                ItemStack stack = player.getItemInHand(hand);
                if (stack.getItem() instanceof BatteryItem) {
                    boolean canCharge = level.canSeeSky(pos.above()) && level.isDay()
                            && !level.isRaining() && !level.isThundering();
                    if (canCharge) {
                        BatteryItem.setCharge(stack, BatteryItem.getCharge(stack) + 250);
                        player.sendSystemMessage(Component.literal("Battery charge: "
                                + BatteryItem.getCharge(stack) + " / " + BatteryItem.CAPACITY));
                    } else {
                        player.sendSystemMessage(Component.literal("Solar charging needs daylight and a clear sky."));
                    }
                } else {
                    player.sendSystemMessage(Component.literal("Hold a battery to charge it."));
                }
                return InteractionResult.CONSUME;
            }
        }

        @Override
        public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
            return new GunCrafterBlockEntity(pos, state);
        }

        @Override
        public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                     InteractionHand hand, BlockHitResult hit) {
            if (level.isClientSide) {
                return InteractionResult.SUCCESS;
            }
            if (!level.getBlockState(pos.north()).is(GUN_TABLE.get())) {
                player.sendSystemMessage(Component.literal("Place a Gun Table directly to the north."));
                return InteractionResult.CONSUME;
            }
            if (player instanceof ServerPlayer serverPlayer) {
                BlockEntity blockEntity = level.getBlockEntity(pos);
                if (blockEntity instanceof GunCrafterBlockEntity crafter) {
                    if (player.getItemInHand(hand).getItem() instanceof VoxelPixelItem voxelItem) {
                        BlockPos local = new BlockPos(
                                (int) Math.floor((hit.getLocation().x - pos.getX()) * 24),
                                (int) Math.floor((hit.getLocation().y - pos.getY()) * 24),
                                (int) Math.floor((hit.getLocation().z - pos.getZ()) * 24));
                        if (crafter.placePixel(local, voxelItem.getPixelType())) {
                            player.getItemInHand(hand).shrink(1);
                            level.playSound(null, pos, net.minecraft.sounds.SoundEvents.STONE_PLACE,
                                    net.minecraft.sounds.SoundSource.BLOCKS, 0.7f, 1.1f);
                        }
                        return InteractionResult.CONSUME;
                    }
                    NetworkHooks.openScreen(serverPlayer, crafter, pos);
                }
            }
            return InteractionResult.CONSUME;
        }

        @Override
        public net.minecraft.world.level.block.RenderShape getRenderShape(BlockState state) {
            return net.minecraft.world.level.block.RenderShape.MODEL;
        }

        @Override
        public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state,
                                                                       BlockEntityType<T> type) {
            return createTickerHelper(type, GUN_CRAFTER_BE.get(),
                    (tickerLevel, pos, tickerState, blockEntity) -> blockEntity.serverTick());
        }
    }

    @Mod.EventBusSubscriber(modid = MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static class ClientEvents {
        @javax.annotation.Nullable
        @net.minecraftforge.eventbus.api.SubscribeEvent
        public static void onClientSetup(FMLClientSetupEvent event) {
            net.minecraft.client.gui.screens.MenuScreens.register(GUN_CRAFTER_MENU.get(), GunCrafterScreen::new);
            net.minecraft.client.gui.screens.MenuScreens.register(BULLET_CRAFTER_MENU.get(), BulletCrafterScreen::new);
            net.minecraft.client.renderer.blockentity.BlockEntityRenderers.register(
                    GUN_CRAFTER_BE.get(), GunCrafterRenderer::new);
        }
    }
}
