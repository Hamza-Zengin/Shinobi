package com.hamzazengin.shinobi.block;

import com.hamzazengin.shinobi.ShinobiMod;
import com.hamzazengin.shinobi.block.weapons.MakibishiBlock;
import com.hamzazengin.shinobi.block.weapons.PaperBombBlock;
import com.hamzazengin.shinobi.block.weapons.WireTrapBlock;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Central NeoForge registry for all 15 Shinobi blocks and 14 corresponding {@link BlockItem}s.
 */
public class NarutoBlocks {

    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(ShinobiMod.MOD_ID);
    public static final DeferredRegister.Items BLOCK_ITEMS = DeferredRegister.createItems(ShinobiMod.MOD_ID);

    private static final VoxelShape BONSAI_SHAPE = Block.box(2.0D, 0.0D, 2.0D, 14.0D, 8.0D, 14.0D);

    private static final VoxelShape STONE_LANTERN_SHAPE = Shapes.or(
            Block.box(3.0D, 0.0D, 3.0D, 13.0D, 2.0D, 13.0D),
            Block.box(6.0D, 2.0D, 6.0D, 10.0D, 7.0D, 10.0D),
            Block.box(4.0D, 7.0D, 4.0D, 12.0D, 12.0D, 12.0D),
            Block.box(2.0D, 12.0D, 2.0D, 14.0D, 14.0D, 14.0D),
            Block.box(5.0D, 14.0D, 5.0D, 11.0D, 16.0D, 11.0D)
    );

    public static final DeferredBlock<Block> PAPER_BOMB = BLOCKS.registerBlock(
            "paper_bomb",
            PaperBombBlock::new,
            props -> props
                    .mapColor(MapColor.COLOR_RED)
                    .noCollision()
                    .instabreak()
                    .sound(SoundType.WOOL)
                    .pushReaction(PushReaction.POPPED)
    );
    public static final DeferredItem<BlockItem> ITEM_PAPER_BOMB =
            BLOCK_ITEMS.registerSimpleBlockItem("paper_bomb", PAPER_BOMB);

    public static final DeferredBlock<Block> BONSAI_TREE = BLOCKS.registerBlock(
            "bonsai_tree",
            props -> new RotatableDecorativeBlock(props, BONSAI_SHAPE),
            props -> props
                    .mapColor(MapColor.PLANT)
                    .strength(0.8F)
                    .noOcclusion()
                    .sound(SoundType.WOOD)
    );
    public static final DeferredItem<BlockItem> ITEM_BONSAI_TREE =
            BLOCK_ITEMS.registerSimpleBlockItem("bonsai_tree", BONSAI_TREE);

    public static final DeferredBlock<Block> TRAINING_DUMMY = BLOCKS.registerBlock(
            "training_dummy",
            TrainingDummyBlock::new,
            props -> props
                    .mapColor(MapColor.WOOD)
                    .strength(2.0F, 4.0F)
                    .noOcclusion()
                    .sound(SoundType.WOOD)
    );
    public static final DeferredItem<BlockItem> ITEM_TRAINING_DUMMY =
            BLOCK_ITEMS.registerSimpleBlockItem("training_dummy", TRAINING_DUMMY);

    public static final DeferredBlock<Block> AMATERASU_FIRE = BLOCKS.registerBlock(
            "amaterasu_fire",
            AmaterasuFireBlock::new,
            props -> props
                    .mapColor(MapColor.COLOR_BLACK)
                    .noCollision()
                    .instabreak()
                    .noLootTable()
                    .lightLevel(state -> 7)
                    .sound(SoundType.WOOL)
                    .pushReaction(PushReaction.POPPED)
    );

    public static final DeferredBlock<Block> CHAKRA_METAL_ORE = BLOCKS.registerBlock(
            "chakra_metal_ore",
            props -> new ChakraGlowingOreBlock(UniformInt.of(1, 3), props),
            props -> props
                    .mapColor(MapColor.STONE)
                    .requiresCorrectToolForDrops()
                    .strength(3.0F, 3.0F)
                    .lightLevel(state -> 9)
                    .sound(SoundType.STONE)
    );
    public static final DeferredItem<BlockItem> ITEM_CHAKRA_METAL_ORE =
            BLOCK_ITEMS.registerSimpleBlockItem("chakra_metal_ore", CHAKRA_METAL_ORE);

    public static final DeferredBlock<Block> DEEPSLATE_CHAKRA_METAL_ORE = BLOCKS.registerBlock(
            "deepslate_chakra_metal_ore",
            props -> new ChakraGlowingOreBlock(UniformInt.of(1, 3), props),
            props -> props
                    .mapColor(MapColor.DEEPSLATE)
                    .requiresCorrectToolForDrops()
                    .strength(4.5F, 3.0F)
                    .lightLevel(state -> 9)
                    .sound(SoundType.DEEPSLATE)
    );
    public static final DeferredItem<BlockItem> ITEM_DEEPSLATE_CHAKRA_METAL_ORE =
            BLOCK_ITEMS.registerSimpleBlockItem("deepslate_chakra_metal_ore", DEEPSLATE_CHAKRA_METAL_ORE);

    public static final DeferredBlock<Block> CHAKRA_METAL_BLOCK = BLOCKS.registerBlock(
            "chakra_metal_block",
            ChakraMetalBlock::new,
            props -> props
                    .mapColor(MapColor.DIAMOND)
                    .requiresCorrectToolForDrops()
                    .strength(5.0F, 6.0F)
                    .lightLevel(state -> 14)
                    .sound(SoundType.METAL)
    );
    public static final DeferredItem<BlockItem> ITEM_CHAKRA_METAL_BLOCK =
            BLOCK_ITEMS.registerSimpleBlockItem("chakra_metal_block", CHAKRA_METAL_BLOCK);

    public static final DeferredBlock<Block> MAKIBISHI = BLOCKS.registerBlock(
            "makibishi",
            MakibishiBlock::new,
            props -> props
                    .mapColor(MapColor.METAL)
                    .noCollision()
                    .strength(0.5F)
                    .noOcclusion()
                    .sound(SoundType.METAL)
                    .pushReaction(PushReaction.POPPED)
    );
    public static final DeferredItem<BlockItem> ITEM_MAKIBISHI =
            BLOCK_ITEMS.registerSimpleBlockItem("makibishi", MAKIBISHI);

    public static final DeferredBlock<Block> WIRE_TRAP = BLOCKS.registerBlock(
            "wire_trap",
            WireTrapBlock::new,
            props -> props
                    .mapColor(MapColor.METAL)
                    .noCollision()
                    .instabreak()
                    .noOcclusion()
                    .sound(SoundType.METAL)
                    .pushReaction(PushReaction.POPPED)
    );
    public static final DeferredItem<BlockItem> ITEM_WIRE_TRAP =
            BLOCK_ITEMS.registerSimpleBlockItem("wire_trap", WIRE_TRAP);

    public static final DeferredBlock<Block> WEAPON_RACK = BLOCKS.registerBlock(
            "weapon_rack",
            WeaponRackBlock::new,
            props -> props
                    .mapColor(MapColor.WOOD)
                    .strength(2.0F, 3.0F)
                    .noOcclusion()
                    .sound(SoundType.WOOD)
    );
    public static final DeferredItem<BlockItem> ITEM_WEAPON_RACK =
            BLOCK_ITEMS.registerSimpleBlockItem("weapon_rack", WEAPON_RACK);

    public static final DeferredBlock<Block> MISSION_BOARD = BLOCKS.registerBlock(
            "mission_board",
            MissionBoardBlock::new,
            props -> props
                    .mapColor(MapColor.WOOD)
                    .strength(2.5F, 4.0F)
                    .noOcclusion()
                    .sound(SoundType.WOOD)
    );
    public static final DeferredItem<BlockItem> ITEM_MISSION_BOARD =
            BLOCK_ITEMS.registerSimpleBlockItem("mission_board", MISSION_BOARD);

    public static final DeferredBlock<Block> TATAMI = BLOCKS.registerBlock(
            "tatami",
            Block::new,
            props -> props
                    .mapColor(MapColor.COLOR_YELLOW)
                    .strength(0.8F)
                    .sound(SoundType.GRASS)
    );
    public static final DeferredItem<BlockItem> ITEM_TATAMI =
            BLOCK_ITEMS.registerSimpleBlockItem("tatami", TATAMI);

    public static final DeferredBlock<Block> TATAMI_SLAB = BLOCKS.registerBlock(
            "tatami_slab",
            SlabBlock::new,
            props -> props
                    .mapColor(MapColor.COLOR_YELLOW)
                    .strength(0.8F)
                    .sound(SoundType.GRASS)
    );
    public static final DeferredItem<BlockItem> ITEM_TATAMI_SLAB =
            BLOCK_ITEMS.registerSimpleBlockItem("tatami_slab", TATAMI_SLAB);

    public static final DeferredBlock<Block> SHOJI_PANEL = BLOCKS.registerBlock(
            "shoji_panel",
            IronBarsBlock::new,
            props -> props
                    .mapColor(MapColor.QUARTZ)
                    .strength(0.6F)
                    .noOcclusion()
                    .sound(SoundType.WOOD)
    );
    public static final DeferredItem<BlockItem> ITEM_SHOJI_PANEL =
            BLOCK_ITEMS.registerSimpleBlockItem("shoji_panel", SHOJI_PANEL);

    public static final DeferredBlock<Block> STONE_LANTERN = BLOCKS.registerBlock(
            "stone_lantern",
            props -> new RotatableDecorativeBlock(props, STONE_LANTERN_SHAPE),
            props -> props
                    .mapColor(MapColor.STONE)
                    .requiresCorrectToolForDrops()
                    .strength(1.5F, 6.0F)
                    .noOcclusion()
                    .lightLevel(state -> 13)
                    .sound(SoundType.STONE)
    );
    public static final DeferredItem<BlockItem> ITEM_STONE_LANTERN =
            BLOCK_ITEMS.registerSimpleBlockItem("stone_lantern", STONE_LANTERN);

    public static void register(IEventBus eventBus) {
        BLOCKS.register(eventBus);
        BLOCK_ITEMS.register(eventBus);
    }
}
