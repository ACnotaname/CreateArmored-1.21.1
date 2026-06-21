package net.acnotaname.armored.index;

import com.simibubi.create.AllItems;
import com.simibubi.create.foundation.data.BlockStateGen;
import com.simibubi.create.foundation.data.CreateRegistrate;
import com.tterrag.registrate.builders.BlockBuilder;
import com.tterrag.registrate.providers.RegistrateRecipeProvider;
import com.tterrag.registrate.providers.loot.RegistrateBlockLootTables;
import com.tterrag.registrate.util.entry.BlockEntry;
import com.tterrag.registrate.util.nullness.NonNullUnaryOperator;
import dev.propulsionteam.propulsionsimulated.registries.PropulsionItems;
import dev.simulated_team.simulated.registrate.SimulatedRegistrate;
import net.acnotaname.armored.CreateArmored;
import net.acnotaname.armored.content.FiberOpticsBlock;
import net.acnotaname.armored.content.energies.laser.LaserBlock;
import net.acnotaname.armored.content.energies.laser.LaserTubeBlock;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import rbasamoyai.createbigcannons.CBCTags;
import rbasamoyai.createbigcannons.CreateBigCannons;
import rbasamoyai.createbigcannons.cannons.big_cannons.BigCannonBlockItem;
import rbasamoyai.createbigcannons.cannons.big_cannons.BigCannonTubeBlock;
import rbasamoyai.createbigcannons.cannons.big_cannons.BuiltUpCannonCTBehavior;
import rbasamoyai.createbigcannons.datagen.assets.CBCBuilderTransformers;
import rbasamoyai.createbigcannons.index.CBCBigCannonMaterials;
import rbasamoyai.createbigcannons.index.CBCSpriteShifts;
import rbasamoyai.createbigcannons.utils.CBCUtils;

public class ArmoredBlocks
{
    private static final SimulatedRegistrate REGISTRATE = CreateArmored.getRegistrate();

    public static final BlockEntry<FiberOpticsBlock> FIBER_OPTICS = REGISTRATE.block("fiber_optics", FiberOpticsBlock::new).defaultLang().initialProperties(() -> Blocks.GLASS).properties(BlockBehaviour.Properties::requiresCorrectToolForDrops)
            .blockstate((c, p) -> BlockStateGen.axisBlock(c, p, (b) -> p.models().getExistingFile(ResourceLocation.fromNamespaceAndPath(CreateArmored.MODID, "block/fiber_optics"))))
            .tag(BlockTags.MINEABLE_WITH_PICKAXE).loot(RegistrateBlockLootTables::dropWhenSilkTouch).simpleItem().recipe((c, p) -> ShapedRecipeBuilder.shaped(RecipeCategory.MISC, c.get())
                    .pattern("|||")
                    .pattern("|0|")
                    .pattern("|||")
                    .define('|', ArmoredItems.FIBERGLASS).define('0', Items.REDSTONE)
                    .unlockedBy("has_ingredient", RegistrateRecipeProvider.has(ArmoredItems.FIBERGLASS)).save(p)).register();

    public static final BlockEntry<Block> DIFFUSER = REGISTRATE.block("diffuser", Block::new).defaultLang().initialProperties(() -> Blocks.AMETHYST_BLOCK).tag(BlockTags.MINEABLE_WITH_PICKAXE).defaultLoot().simpleItem()
            .recipe((c, p) -> ShapedRecipeBuilder.shaped(RecipeCategory.MISC, c.get())
                    .pattern("|_0")
                    .pattern("_00")
                    .pattern("000")
                    .define('|', AllItems.STURDY_SHEET).define('_', PropulsionItems.PLATINUM_SHEET.get()).define('0', ArmoredItems.AFOCAL_PRISM)
                    .unlockedBy("has_ingredient", RegistrateRecipeProvider.has(ArmoredItems.AFOCAL_PRISM)).save(p)).register();

    public static final BlockEntry<LaserBlock> LASER = REGISTRATE.block("laser", LaserBlock::new).transform(CBCBuilderTransformers.projectile("projectile/he_shell")).register();

    public static final BlockEntry<LaserTubeBlock> LOG_LASER_CHAMBER = REGISTRATE.block("log_laser_chamber", (p) -> LaserTubeBlock.medium(p, CBCBigCannonMaterials.LOG))
            .transform(logCannonBlock(true)).transform(cannonChamber("log")).item(BigCannonBlockItem::new).build().register();
    public static final BlockEntry<LaserTubeBlock> WROUGHT_IRON_LASER_CHAMBEBR = REGISTRATE.block("wrought_iron_laser_chamber", (p) -> LaserTubeBlock.medium(p, CBCBigCannonMaterials.WROUGHT_IRON))
            .transform(cannonBlock(true)).transform(cannonChamber("wrought_iron")).item(BigCannonBlockItem::new).build().register();
    public static final BlockEntry<LaserTubeBlock> CAST_IRON_LASER_BARREL = REGISTRATE.block("cast_iron_laser_barrel", (p) -> LaserTubeBlock.verySmall(p, CBCBigCannonMaterials.CAST_IRON))
            .transform(cannonBlock(true)).transform(cannonBarrel("cast_iron")).loot(CBCBuilderTransformers.castIronScrapLoot(10)).item(BigCannonBlockItem::new).build().register();
    public static final BlockEntry<LaserTubeBlock> CAST_IRON_LASER_CHAMBEBR = REGISTRATE.block("cast_iron_laser_chamber", (p) -> LaserTubeBlock.medium(p, CBCBigCannonMaterials.CAST_IRON))
            .transform(cannonBlock(true)).transform(cannonChamber("cast_iron")).loot(CBCBuilderTransformers.castIronScrapLoot(10)).item(BigCannonBlockItem::new).build().register();
    public static final BlockEntry<LaserTubeBlock> BRONZE_LASER_BARREL = REGISTRATE.block("bronze_laser_barrel", (p) -> LaserTubeBlock.verySmall(p, CBCBigCannonMaterials.BRONZE))
            .transform(cannonBlock(true)).transform(cannonBarrel("bronze")).loot(CBCBuilderTransformers.bronzeScrapLoot(10)).item(BigCannonBlockItem::new).build().register();
    public static final BlockEntry<LaserTubeBlock> BRONZE_LASER_CHAMBEBR = REGISTRATE.block("bronze_laser_chamber", (p) -> LaserTubeBlock.medium(p, CBCBigCannonMaterials.BRONZE))
            .transform(cannonBlock(true)).transform(cannonChamber("bronze")).loot(CBCBuilderTransformers.bronzeScrapLoot(10)).item(BigCannonBlockItem::new).build().register();
    public static final BlockEntry<LaserTubeBlock> STEEL_LASER_BARREL = REGISTRATE.block("steel_laser_barrel", (p) -> LaserTubeBlock.verySmall(p, CBCBigCannonMaterials.STEEL))
            .transform(strongCannonBlock(true)).transform(cannonBarrel("steel")).loot(CBCBuilderTransformers.steelScrapLoot(10))
            .onRegister(CreateRegistrate.connectedTextures(() -> new BuiltUpCannonCTBehavior(CBCSpriteShifts.STEEL_CANNON_BARREL))).item(BigCannonBlockItem::new).build().register();
    public static final BlockEntry<LaserTubeBlock> BUILT_UP_STEEL_LASER_BARREL = REGISTRATE.block("built_up_steel_laser_barrel", (p) -> LaserTubeBlock.small(p, CBCBigCannonMaterials.STEEL))
            .transform(strongCannonBlock(true)).transform(builtUpCannonBarrel("steel")).loot(CBCBuilderTransformers.steelScrapLoot(10))
            .onRegister(CreateRegistrate.connectedTextures(() -> new BuiltUpCannonCTBehavior(CBCSpriteShifts.BUILT_UP_STEEL_CANNON_BARREL))).item(BigCannonBlockItem::new).build().register();
    public static final BlockEntry<LaserTubeBlock> STEEL_LASER_CHAMBEBR = REGISTRATE.block("steel_laser_chamber", (p) -> LaserTubeBlock.medium(p, CBCBigCannonMaterials.STEEL))
            .transform(strongCannonBlock(true)).transform(cannonChamber("steel")).loot(CBCBuilderTransformers.steelScrapLoot(10))
            .onRegister(CreateRegistrate.connectedTextures(() -> new BuiltUpCannonCTBehavior(CBCSpriteShifts.STEEL_CANNON_CHAMBER))).item(BigCannonBlockItem::new).build().register();
    public static final BlockEntry<LaserTubeBlock> BUILT_UP_STEEL_LASER_CHAMBEBR = REGISTRATE.block("built_up_steel_laser_chamber", (p) -> LaserTubeBlock.large(p, CBCBigCannonMaterials.STEEL))
            .transform(strongCannonBlock(true)).transform(builtUpCannonChamber("steel")).loot(CBCBuilderTransformers.steelScrapLoot(10))
            .onRegister(CreateRegistrate.connectedTextures(() -> new BuiltUpCannonCTBehavior(CBCSpriteShifts.BUILT_UP_STEEL_CANNON_CHAMBER))).item(BigCannonBlockItem::new).build().register();
    public static final BlockEntry<LaserTubeBlock> THICK_STEEL_LASER_CHAMBEBR = REGISTRATE.block("thick_steel_laser_chamber", (p) -> LaserTubeBlock.veryLarge(p, CBCBigCannonMaterials.STEEL))
            .transform(strongCannonBlock(true)).transform(thickCannonChamber("steel")).loot(CBCBuilderTransformers.steelScrapLoot(10))
            .onRegister(CreateRegistrate.connectedTextures(() -> new BuiltUpCannonCTBehavior(CBCSpriteShifts.THICK_STEEL_CANNON_CHAMBER))).item(BigCannonBlockItem::new).build().register();
    public static final BlockEntry<LaserTubeBlock> NETHERSTEEL_LASER_BARREL = REGISTRATE.block("nethersteel_laser_barrel", (p) -> LaserTubeBlock.verySmall(p, CBCBigCannonMaterials.NETHERSTEEL))
            .transform(strongCannonBlock(true)).transform(cannonBarrel("nethersteel")).loot(CBCBuilderTransformers.nethersteelScrapLoot(10))
            .onRegister(CreateRegistrate.connectedTextures(() -> new BuiltUpCannonCTBehavior(CBCSpriteShifts.NETHERSTEEL_CANNON_BARREL))).item(BigCannonBlockItem::new).build().register();
    public static final BlockEntry<LaserTubeBlock> BUILT_UP_NETHERSTEEL_LASER_BARREL = REGISTRATE.block("built_up_nethersteel_laser_barrel", (p) -> LaserTubeBlock.small(p, CBCBigCannonMaterials.NETHERSTEEL))
            .transform(strongCannonBlock(true)).transform(builtUpCannonBarrel("nethersteel")).loot(CBCBuilderTransformers.nethersteelScrapLoot(10))
            .onRegister(CreateRegistrate.connectedTextures(() -> new BuiltUpCannonCTBehavior(CBCSpriteShifts.BUILT_UP_NETHERSTEEL_CANNON_BARREL))).item(BigCannonBlockItem::new).build().register();
    public static final BlockEntry<LaserTubeBlock> NETHERSTEEL_LASER_CHAMBEBR = REGISTRATE.block("nethersteel_laser_chamber", (p) -> LaserTubeBlock.medium(p, CBCBigCannonMaterials.NETHERSTEEL))
            .transform(strongCannonBlock(true)).transform(cannonChamber("nethersteel")).loot(CBCBuilderTransformers.nethersteelScrapLoot(10))
            .onRegister(CreateRegistrate.connectedTextures(() -> new BuiltUpCannonCTBehavior(CBCSpriteShifts.NETHERSTEEL_CANNON_CHAMBER))).item(BigCannonBlockItem::new).build().register();
    public static final BlockEntry<LaserTubeBlock> BUILT_UP_NETHERSTEEL_LASER_CHAMBEBR = REGISTRATE.block("built_up_nethersteel_laser_chamber", (p) -> LaserTubeBlock.large(p, CBCBigCannonMaterials.NETHERSTEEL))
            .transform(strongCannonBlock(true)).transform(builtUpCannonChamber("nethersteel")).loot(CBCBuilderTransformers.nethersteelScrapLoot(10))
            .onRegister(CreateRegistrate.connectedTextures(() -> new BuiltUpCannonCTBehavior(CBCSpriteShifts.BUILT_UP_NETHERSTEEL_CANNON_CHAMBER))).item(BigCannonBlockItem::new).build().register();
    public static final BlockEntry<LaserTubeBlock> THICK_NETHERSTEEL_LASER_CHAMBEBR = REGISTRATE.block("thick_nethersteel_laser_chamber", (p) -> LaserTubeBlock.veryLarge(p, CBCBigCannonMaterials.NETHERSTEEL))
            .transform(strongCannonBlock(true)).transform(thickCannonChamber("nethersteel")).loot(CBCBuilderTransformers.nethersteelScrapLoot(10))
            .onRegister(CreateRegistrate.connectedTextures(() -> new BuiltUpCannonCTBehavior(CBCSpriteShifts.THICK_NETHERSTEEL_CANNON_CHAMBER))).item(BigCannonBlockItem::new).build().register();


    private static <T extends Block, P> NonNullUnaryOperator<BlockBuilder<T, P>> logCannonBlock(boolean canPassThrough)
    {
        NonNullUnaryOperator<BlockBuilder<T, P>> transform = (b) -> b.properties((p) -> p.mapColor(MapColor.CRIMSON_STEM)).properties((p) -> p.strength(2.0F))
                .properties((p) -> p.sound(SoundType.WOOD)).tag(BlockTags.MINEABLE_WITH_AXE).tag(CBCTags.CBCBlockTags.DRILL_CAN_PASS_THROUGH);
        return canPassThrough ? transform.andThen((b) -> b.tag(CBCTags.CBCBlockTags.DRILL_CAN_PASS_THROUGH)) : transform;
    }
    private static <T extends Block, P> NonNullUnaryOperator<BlockBuilder<T, P>> cannonBlock(boolean canPassThrough)
    {
        NonNullUnaryOperator<BlockBuilder<T, P>> transform = (b) -> b.properties((p) -> p.strength(5.0F, 6.0F)).properties((p) -> p.sound(SoundType.NETHERITE_BLOCK))
                .properties((p) -> p.requiresCorrectToolForDrops()).tag(BlockTags.MINEABLE_WITH_PICKAXE).tag(BlockTags.NEEDS_IRON_TOOL);
        return canPassThrough ? transform.andThen((b) -> b.tag(CBCTags.CBCBlockTags.DRILL_CAN_PASS_THROUGH)) : transform;
    }
    private static <T extends Block, P> NonNullUnaryOperator<BlockBuilder<T, P>> strongCannonBlock(boolean canPassThrough)
    {
        NonNullUnaryOperator<BlockBuilder<T, P>> transform = (b) -> b.properties((p) -> p.strength(50.0F, 1200.0F)).properties((p) -> p.sound(SoundType.NETHERITE_BLOCK))
                .properties((p) -> p.requiresCorrectToolForDrops()).tag(BlockTags.MINEABLE_WITH_PICKAXE).tag(BlockTags.NEEDS_DIAMOND_TOOL);
        return canPassThrough ? transform.andThen((b) -> b.tag(CBCTags.CBCBlockTags.DRILL_CAN_PASS_THROUGH)) : transform;
    }

    public static <T extends Block, P> NonNullUnaryOperator<BlockBuilder<T, P>> cannonBarrel(String material)
    {
        return CBCBuilderTransformers.cannonPart(CreateBigCannons.resource("block/laser_barrel"), "laser_barrel/" + material + "_laser_barrel_side", "laser_barrel/" + material + "_laser_barrel_end");
    }

    public static <T extends Block, P> NonNullUnaryOperator<BlockBuilder<T, P>> builtUpCannonBarrel(String material)
    {
        return CBCBuilderTransformers.cannonPart(CreateBigCannons.resource("block/built_up_laser_barrel"), "laser_barrel/built_up_" + material + "_laser_barrel_side", "laser_barrel/" + "built_up_" + material + "_laser_barrel_end");
    }

    public static <T extends Block, P> NonNullUnaryOperator<BlockBuilder<T, P>> cannonChamber(String material)
    {
        return CBCBuilderTransformers.cannonPart(CBCUtils.location("block/cube_column"), "laser_chamber/" + material + "_laser_chamber_side", "laser_chamber/" + material + "_laser_chamber_end");
    }

    public static <T extends Block, P> NonNullUnaryOperator<BlockBuilder<T, P>> builtUpCannonChamber(String material)
    {
        return CBCBuilderTransformers.cannonPart(CreateBigCannons.resource("block/built_up_laser_chamber"), "laser_chamber/built_up_" + material + "_laser_chamber_side", "laser_chamber/" + "built_up_" + material + "_laser_chamber_end");
    }

    public static <T extends Block, P> NonNullUnaryOperator<BlockBuilder<T, P>> thickCannonChamber(String material)
    {
        return CBCBuilderTransformers.cannonPart(CreateBigCannons.resource("block/thick_laser_chamber"), "laser_chamber/thick_" + material + "_laser_chamber_side", "laser_chamber/" + "thick_" + material + "_laser_chamber_end");
    }

    public static void register()
    {
        //
    }
}
