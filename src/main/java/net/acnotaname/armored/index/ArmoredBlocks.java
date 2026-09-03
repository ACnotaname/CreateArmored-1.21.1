package net.acnotaname.armored.index;

import com.simibubi.create.AllBlocks;
import com.simibubi.create.AllItems;
import com.simibubi.create.foundation.data.BlockStateGen;
import com.simibubi.create.foundation.data.CreateRegistrate;
import com.tterrag.registrate.builders.BlockBuilder;
import com.tterrag.registrate.providers.RegistrateRecipeProvider;
import com.tterrag.registrate.providers.loot.RegistrateBlockLootTables;
import com.tterrag.registrate.util.entry.BlockEntry;
import com.tterrag.registrate.util.nullness.NonNullUnaryOperator;
import dev.propulsionteam.propulsionsimulated.registries.PropulsionBlocks;
import dev.propulsionteam.propulsionsimulated.registries.PropulsionItems;
import dev.simulated_team.simulated.index.SimBlocks;
import dev.simulated_team.simulated.registrate.SimulatedRegistrate;
import net.acnotaname.armored.CreateArmored;
import net.acnotaname.armored.content.FiberOpticsBlock;
import net.acnotaname.armored.content.energies.laser.cannon.*;
import net.acnotaname.armored.content.energies.laser.munitions.LaserBlock;
import net.acnotaname.armored.content.energies.laser.munitions.LaserLensBlock;
import net.acnotaname.armored.content.energies.laser.munitions.LightWaveBlock;
import net.acnotaname.armored.content.energies.plasma.ionizer.IonizerBlock;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.client.model.generators.BlockModelBuilder;
import rbasamoyai.createbigcannons.CBCTags;
import rbasamoyai.createbigcannons.CreateBigCannons;
import rbasamoyai.createbigcannons.cannons.big_cannons.breeches.sliding_breech.SlidingBreechBlockGen;
import rbasamoyai.createbigcannons.config.CBCCfgStress;
import rbasamoyai.createbigcannons.datagen.assets.CBCBuilderTransformers;
import rbasamoyai.createbigcannons.index.CBCBigCannonMaterials;

import java.util.Objects;

public class ArmoredBlocks
{
    private static final SimulatedRegistrate REGISTRATE = CreateArmored.getRegistrate();

    public static final BlockEntry<LaserBlock> LASER_PROJECTILE = REGISTRATE.block("laser_projectile", LaserBlock::new).transform(CBCBuilderTransformers.projectile("projectile/laser")).register();
    public static final BlockEntry<LightWaveBlock> LIGHT_WAVE_PROJECTILE = REGISTRATE.block("light_wave_projectile", LightWaveBlock::new).transform(lightWave("light_wave")).register();

    public static final BlockEntry<FiberOpticsBlock> FIBER_OPTICS = REGISTRATE.block("fiber_optics", FiberOpticsBlock::new).defaultLang().initialProperties(() -> Blocks.GLASS).properties(BlockBehaviour.Properties::requiresCorrectToolForDrops)
            .blockstate((c, p) -> BlockStateGen.axisBlock(c, p, (b) -> p.models().getExistingFile(CreateArmored.resource("block/fiber_optics"))))
            .tag(BlockTags.MINEABLE_WITH_PICKAXE).loot(RegistrateBlockLootTables::dropWhenSilkTouch).simpleItem().recipe((c, p) -> ShapedRecipeBuilder.shaped(RecipeCategory.MISC, c.get())
                    .pattern("|||")
                    .pattern("|0|")
                    .pattern("|||")
                    .define('|', ArmoredItems.FIBERGLASS).define('0', Items.REDSTONE)
                    .unlockedBy("has_ingredient", RegistrateRecipeProvider.has(ArmoredItems.FIBERGLASS)).save(p)).register();

    public static final BlockEntry<LaserLensBlock> CONCENTRATOR = REGISTRATE.block("concentrator", p ->  new LaserLensBlock(p, LASER_PROJECTILE.get())).defaultLang().initialProperties(() -> Blocks.AMETHYST_BLOCK)
            .tag(BlockTags.MINEABLE_WITH_PICKAXE).defaultLoot().simpleItem().recipe((c, p) -> ShapedRecipeBuilder.shaped(RecipeCategory.MISC, c.get())
                    .pattern("0_|")
                    .pattern("00_")
                    .pattern("000")
                    .define('|', AllItems.STURDY_SHEET).define('_', PropulsionItems.PLATINUM_SHEET.get()).define('0', ArmoredItems.FOCAL_PRISM)
                    .unlockedBy("has_ingredient", RegistrateRecipeProvider.has(ArmoredItems.FOCAL_PRISM)).save(p)).register();
    public static final BlockEntry<LaserLensBlock> DIFFUSER = REGISTRATE.block("diffuser", p ->  new LaserLensBlock(p, LIGHT_WAVE_PROJECTILE.get())).defaultLang().initialProperties(() -> Blocks.AMETHYST_BLOCK)
            .tag(BlockTags.MINEABLE_WITH_PICKAXE).defaultLoot().simpleItem().recipe((c, p) -> ShapedRecipeBuilder.shaped(RecipeCategory.MISC, c.get())
                    .pattern("|_0")
                    .pattern("_00")
                    .pattern("000")
                    .define('|', AllItems.STURDY_SHEET).define('_', PropulsionItems.PLATINUM_SHEET.get()).define('0', ArmoredItems.AFOCAL_PRISM)
                    .unlockedBy("has_ingredient", RegistrateRecipeProvider.has(ArmoredItems.AFOCAL_PRISM)).save(p)).register();

    public static final BlockEntry<LaserTubeBlock> LOG_LASER_CHAMBER = REGISTRATE.block("log_laser_chamber", (p) -> LaserTubeBlock.medium(p, CBCBigCannonMaterials.LOG))
            .transform(logCannonBlock(true)).transform(CBCBuilderTransformers.cannonChamber("log_laser", true)).item(LaserCannonBlockItem::new).build().register();
    public static final BlockEntry<LaserEndBlock> LOG_LASER_END = REGISTRATE.block("log_laser_end", (p) -> new LaserEndBlock(p, CBCBigCannonMaterials.LOG))
            .transform(logCannonBlock(false)).transform(CBCBuilderTransformers.cannonEnd("cannon_end/log_laser")).item(LaserCannonBlockItem::new).build().register();
    public static final BlockEntry<LaserTubeBlock> WROUGHT_IRON_LASER_CHAMBEBR = REGISTRATE.block("wrought_iron_laser_chamber", (p) -> LaserTubeBlock.medium(p, CBCBigCannonMaterials.WROUGHT_IRON))
            .transform(cannonBlock(true)).transform(CBCBuilderTransformers.cannonChamber("wrought_iron_laser", true)).item(LaserCannonBlockItem::new).build().register();
    public static final BlockEntry<LaserEndBlock> WROUGHT_IRON_LASER_END = REGISTRATE.block("wrought_iron_laser_end", (p) -> new LaserEndBlock(p, CBCBigCannonMaterials.WROUGHT_IRON))
            .transform(cannonBlock(false)).transform(CBCBuilderTransformers.cannonEnd("cannon_end/wrought_iron_laser")).item(LaserCannonBlockItem::new).build().register();
    public static final BlockEntry<LaserTubeBlock> CAST_IRON_LASER_BARREL = REGISTRATE.block("cast_iron_laser_barrel", (p) -> LaserTubeBlock.verySmall(p, CBCBigCannonMaterials.CAST_IRON))
            .transform(cannonBlock(true)).transform(CBCBuilderTransformers.cannonBarrel("cast_iron_laser", true)).loot(CBCBuilderTransformers.castIronScrapLoot(10)).item(LaserCannonBlockItem::new).build().register();
    public static final BlockEntry<LaserTubeBlock> CAST_IRON_LASER_CHAMBEBR = REGISTRATE.block("cast_iron_laser_chamber", (p) -> LaserTubeBlock.medium(p, CBCBigCannonMaterials.CAST_IRON))
            .transform(cannonBlock(true)).transform(CBCBuilderTransformers.cannonChamber("cast_iron_laser", true)).loot(CBCBuilderTransformers.castIronScrapLoot(10)).item(LaserCannonBlockItem::new).build().register();
    public static final BlockEntry<LaserEndBlock> CAST_IRON_LASER_END = REGISTRATE.block("cast_iron_laser_end", (p) -> new LaserEndBlock(p, CBCBigCannonMaterials.CAST_IRON))
            .transform(cannonBlock(false)).transform(CBCBuilderTransformers.cannonEnd("cannon_end/cast_iron_laser")).loot(CBCBuilderTransformers.castIronScrapLoot(10)).item(LaserCannonBlockItem::new).build().register();
    public static final BlockEntry<LaserSlidingBreechBlock> CAST_IRON_LASER_SLIDING_BREECH = REGISTRATE.block("cast_iron_laser_sliding_breech", (p) -> new LaserSlidingBreechBlock(p, CBCBigCannonMaterials.CAST_IRON))
            .transform(cannonBlock(false)).transform(slidingBreech("sliding_breech/cast_iron_laser")).transform(CBCCfgStress.setImpact(16.0F)).loot(CBCBuilderTransformers.castIronScrapLoot(10)).register();
    public static final BlockEntry<LaserTubeBlock> BRONZE_LASER_BARREL = REGISTRATE.block("bronze_laser_barrel", (p) -> LaserTubeBlock.verySmall(p, CBCBigCannonMaterials.BRONZE))
            .transform(cannonBlock(true)).transform(CBCBuilderTransformers.cannonBarrel("bronze_laser", true)).loot(CBCBuilderTransformers.bronzeScrapLoot(10)).item(LaserCannonBlockItem::new).build().register();
    public static final BlockEntry<LaserTubeBlock> BRONZE_LASER_CHAMBEBR = REGISTRATE.block("bronze_laser_chamber", (p) -> LaserTubeBlock.medium(p, CBCBigCannonMaterials.BRONZE))
            .transform(cannonBlock(true)).transform(CBCBuilderTransformers.cannonChamber("bronze_laser", true)).loot(CBCBuilderTransformers.bronzeScrapLoot(10)).item(LaserCannonBlockItem::new).build().register();
    public static final BlockEntry<LaserEndBlock> BRONZE_LASER_END = REGISTRATE.block("bronze_laser_end", (p) -> new LaserEndBlock(p, CBCBigCannonMaterials.BRONZE))
            .transform(cannonBlock(false)).transform(CBCBuilderTransformers.cannonEnd("cannon_end/bronze_laser")).loot(CBCBuilderTransformers.bronzeScrapLoot(10)).item(LaserCannonBlockItem::new).build().register();
    public static final BlockEntry<LaserSlidingBreechBlock> BRONZE_LASER_SLIDING_BREECH = REGISTRATE.block("bronze_laser_sliding_breech", (p) -> new LaserSlidingBreechBlock(p, CBCBigCannonMaterials.BRONZE))
            .transform(cannonBlock(false)).transform(slidingBreech("sliding_breech/bronze_laser")).transform(CBCCfgStress.setImpact(12.0F)).loot(CBCBuilderTransformers.bronzeScrapLoot(10)).register();
    public static final BlockEntry<LaserTubeBlock> STEEL_LASER_BARREL = REGISTRATE.block("steel_laser_barrel", (p) -> LaserTubeBlock.verySmall(p, CBCBigCannonMaterials.STEEL))
            .transform(strongCannonBlock(true)).transform(CBCBuilderTransformers.cannonBarrel("steel_laser", true)).loot(CBCBuilderTransformers.steelScrapLoot(10))
            .onRegister(CreateRegistrate.connectedTextures(() -> new LaserBuiltUpCannonCTBehavior(ArmoredSpriteShift.STEEL_LASER_BARREL))).item(LaserCannonBlockItem::new).build().register();
    public static final BlockEntry<LaserTubeBlock> BUILT_UP_STEEL_LASER_BARREL = REGISTRATE.block("built_up_steel_laser_barrel", (p) -> LaserTubeBlock.small(p, CBCBigCannonMaterials.STEEL))
            .transform(strongCannonBlock(true)).transform(CBCBuilderTransformers.builtUpCannonBarrel("steel_laser", true)).loot(CBCBuilderTransformers.steelScrapLoot(10))
            .onRegister(CreateRegistrate.connectedTextures(() -> new LaserBuiltUpCannonCTBehavior(ArmoredSpriteShift.BUILT_UP_STEEL_LASER_BARREL))).item(LaserCannonBlockItem::new).build().register();
    public static final BlockEntry<LaserTubeBlock> STEEL_LASER_CHAMBEBR = REGISTRATE.block("steel_laser_chamber", (p) -> LaserTubeBlock.medium(p, CBCBigCannonMaterials.STEEL))
            .transform(strongCannonBlock(true)).transform(CBCBuilderTransformers.cannonChamber("steel_laser", true)).loot(CBCBuilderTransformers.steelScrapLoot(10))
            .onRegister(CreateRegistrate.connectedTextures(() -> new LaserBuiltUpCannonCTBehavior(ArmoredSpriteShift.STEEL_LASER_CHAMBER))).item(LaserCannonBlockItem::new).build().register();
    public static final BlockEntry<LaserTubeBlock> BUILT_UP_STEEL_LASER_CHAMBEBR = REGISTRATE.block("built_up_steel_laser_chamber", (p) -> LaserTubeBlock.large(p, CBCBigCannonMaterials.STEEL))
            .transform(strongCannonBlock(true)).transform(CBCBuilderTransformers.builtUpCannonChamber("steel_laser", true)).loot(CBCBuilderTransformers.steelScrapLoot(10))
            .onRegister(CreateRegistrate.connectedTextures(() -> new LaserBuiltUpCannonCTBehavior(ArmoredSpriteShift.BUILT_UP_STEEL_LASER_CHAMBER))).item(LaserCannonBlockItem::new).build().register();
    public static final BlockEntry<LaserTubeBlock> THICK_STEEL_LASER_CHAMBEBR = REGISTRATE.block("thick_steel_laser_chamber", (p) -> LaserTubeBlock.veryLarge(p, CBCBigCannonMaterials.STEEL))
            .transform(strongCannonBlock(true)).transform(CBCBuilderTransformers.thickCannonChamber("steel_laser", true)).loot(CBCBuilderTransformers.steelScrapLoot(10))
            .onRegister(CreateRegistrate.connectedTextures(() -> new LaserBuiltUpCannonCTBehavior(ArmoredSpriteShift.THICK_STEEL_LASER_CHAMBER))).item(LaserCannonBlockItem::new).build().register();
    public static final BlockEntry<LaserSlidingBreechBlock> STEEL_LASER_SLIDING_BREECH = REGISTRATE.block("steel_laser_sliding_breech", (p) -> new LaserSlidingBreechBlock(p, CBCBigCannonMaterials.STEEL))
            .transform(strongCannonBlock(false)).transform(slidingBreech("sliding_breech/steel_laser")).transform(CBCCfgStress.setImpact(32.0F)).loot(CBCBuilderTransformers.steelScrapLoot(10))
            .onRegister(CreateRegistrate.connectedTextures(() -> new LaserSlidingBreechCTBehavior(ArmoredSpriteShift.STEEL_LASER_SLIDING_BREECH_SIDE, ArmoredSpriteShift.STEEL_LASER_SLIDING_BREECH_SIDE_HOLE))).register();
    public static final BlockEntry<LaserScrewBreechBlock> STEEL_LASER_SCREW_BREECH = REGISTRATE.block("steel_laser_screw_breech", (p) -> new LaserScrewBreechBlock(p, CBCBigCannonMaterials.STEEL))
            .transform(strongCannonBlock(false)).transform(screwBreech("screw_breech/steel_laser")).transform(CBCCfgStress.setImpact(16.0F)).loot(CBCBuilderTransformers.steelScrapLoot(10)).register();
    public static final BlockEntry<LaserTubeBlock> NETHERSTEEL_LASER_BARREL = REGISTRATE.block("nethersteel_laser_barrel", (p) -> LaserTubeBlock.verySmall(p, CBCBigCannonMaterials.NETHERSTEEL))
            .transform(strongCannonBlock(true)).transform(CBCBuilderTransformers.cannonBarrel("nethersteel_laser", true)).loot(CBCBuilderTransformers.nethersteelScrapLoot(10))
            .onRegister(CreateRegistrate.connectedTextures(() -> new LaserBuiltUpCannonCTBehavior(ArmoredSpriteShift.NETHERSTEEL_LASER_BARREL))).item(LaserCannonBlockItem::new).build().register();
    public static final BlockEntry<LaserTubeBlock> BUILT_UP_NETHERSTEEL_LASER_BARREL = REGISTRATE.block("built_up_nethersteel_laser_barrel", (p) -> LaserTubeBlock.small(p, CBCBigCannonMaterials.NETHERSTEEL))
            .transform(strongCannonBlock(true)).transform(CBCBuilderTransformers.builtUpCannonBarrel("nethersteel_laser", true)).loot(CBCBuilderTransformers.nethersteelScrapLoot(10))
            .onRegister(CreateRegistrate.connectedTextures(() -> new LaserBuiltUpCannonCTBehavior(ArmoredSpriteShift.BUILT_UP_NETHERSTEEL_LASER_BARREL))).item(LaserCannonBlockItem::new).build().register();
    public static final BlockEntry<LaserTubeBlock> NETHERSTEEL_LASER_CHAMBER = REGISTRATE.block("nethersteel_laser_chamber", (p) -> LaserTubeBlock.medium(p, CBCBigCannonMaterials.NETHERSTEEL))
            .transform(strongCannonBlock(true)).transform(CBCBuilderTransformers.cannonChamber("nethersteel_laser", true)).loot(CBCBuilderTransformers.nethersteelScrapLoot(10))
            .onRegister(CreateRegistrate.connectedTextures(() -> new LaserBuiltUpCannonCTBehavior(ArmoredSpriteShift.NETHERSTEEL_LASER_CHAMBER))).item(LaserCannonBlockItem::new).build().register();
    public static final BlockEntry<LaserTubeBlock> BUILT_UP_NETHERSTEEL_LASER_CHAMBER = REGISTRATE.block("built_up_nethersteel_laser_chamber", (p) -> LaserTubeBlock.large(p, CBCBigCannonMaterials.NETHERSTEEL))
            .transform(strongCannonBlock(true)).transform(CBCBuilderTransformers.builtUpCannonChamber("nethersteel_laser", true)).loot(CBCBuilderTransformers.nethersteelScrapLoot(10))
            .onRegister(CreateRegistrate.connectedTextures(() -> new LaserBuiltUpCannonCTBehavior(ArmoredSpriteShift.BUILT_UP_NETHERSTEEL_LASER_CHAMBER))).item(LaserCannonBlockItem::new).build().register();
    public static final BlockEntry<LaserTubeBlock> THICK_NETHERSTEEL_LASER_CHAMBER = REGISTRATE.block("thick_nethersteel_laser_chamber", (p) -> LaserTubeBlock.veryLarge(p, CBCBigCannonMaterials.NETHERSTEEL))
            .transform(strongCannonBlock(true)).transform(CBCBuilderTransformers.thickCannonChamber("nethersteel_laser", true)).loot(CBCBuilderTransformers.nethersteelScrapLoot(10))
            .onRegister(CreateRegistrate.connectedTextures(() -> new LaserBuiltUpCannonCTBehavior(ArmoredSpriteShift.THICK_NETHERSTEEL_LASER_CHAMBER))).item(LaserCannonBlockItem::new).build().register();
    public static final BlockEntry<LaserScrewBreechBlock> NETHERSTEEL_LASER_SCREW_BREECH = REGISTRATE.block("nethersteel_laser_screw_breech", (p) -> new LaserScrewBreechBlock(p, CBCBigCannonMaterials.NETHERSTEEL))
            .transform(strongCannonBlock(false)).transform(screwBreech("screw_breech/nethersteel_laser")).transform(CBCCfgStress.setImpact(40.0F)).loot(CBCBuilderTransformers.nethersteelScrapLoot(10)).register();

    public static final BlockEntry<IonizerBlock> COPPER_IONIZER = REGISTRATE.block("copper_ionizer", (p) -> new IonizerBlock(p, 1)).defaultLang().initialProperties(() -> Blocks.COPPER_BLOCK)
            .blockstate((c, p) -> p.horizontalBlock(c.get(), p.models().getExistingFile(CreateArmored.resource("block/copper_ionizer"))))
            .tag(BlockTags.MINEABLE_WITH_PICKAXE).defaultLoot().simpleItem().recipe((c, p) -> ShapedRecipeBuilder.shaped(RecipeCategory.MISC, c.get())
                    .pattern("_|/")
                    .pattern("=O=")
                    .pattern("_|/")
                    .define('_', AllItems.GOLDEN_SHEET).define('|', AllBlocks.FLUID_PIPE).define('/', AllItems.BRASS_SHEET).define('=', SimBlocks.REDSTONE_MAGNET).define('O', AllBlocks.FLUID_TANK)
                    .unlockedBy("hasIngredient", RegistrateRecipeProvider.has(SimBlocks.REDSTONE_MAGNET.get())).save(p)).register();
    public static final BlockEntry<IonizerBlock> PLATINUM_IONIZER = REGISTRATE.block("platinum_ionizer", (p) -> new IonizerBlock(p, 2)).defaultLang().initialProperties(PropulsionBlocks.PLATINUM_BLOCK::get)
            .blockstate((c, p) -> p.horizontalBlock(c.get(), p.models().getExistingFile(CreateArmored.resource("block/platinum_ionizer"))))
            .tag(BlockTags.MINEABLE_WITH_PICKAXE).defaultLoot().simpleItem().recipe((c, p) -> ShapedRecipeBuilder.shaped(RecipeCategory.MISC, c.get())
                    .pattern("_|/")
                    .pattern("=O=")
                    .pattern("_|/")
                    .define('_', PropulsionItems.PLATINUM_SHEET.get()).define('|', AllBlocks.FLUID_PIPE).define('/', AllItems.BRASS_SHEET).define('=', SimBlocks.REDSTONE_MAGNET).define('O', PropulsionBlocks.PLATINUM_FLUID_TANK)
                    .unlockedBy("hasIngredient", RegistrateRecipeProvider.has(SimBlocks.REDSTONE_MAGNET.get())).save(p)).register();

    public static <T extends Block, P> NonNullUnaryOperator<BlockBuilder<T, P>> lightWave(String pathAndMaterial)
    {
        ResourceLocation baseLoc = CreateArmored.resource("block/" + pathAndMaterial + "_projectile_block");
        return (b) -> b.properties(BlockBehaviour.Properties::noOcclusion).blockstate((c, p) ->
        {
            BlockModelBuilder builder = p.models().withExistingParent(c.getName(), baseLoc).texture("0", baseLoc).texture("particle", baseLoc);
            p.directionalBlock(c.get(), builder);
        });
    }

    public static <T extends Block, P> NonNullUnaryOperator<BlockBuilder<T, P>> logCannonBlock(boolean canPassThrough)
    {
        NonNullUnaryOperator<BlockBuilder<T, P>> transform = (b) -> b.properties((p) -> p.mapColor(MapColor.CRIMSON_STEM)).properties((p) -> p.strength(2.0F))
                .properties((p) -> p.sound(SoundType.WOOD)).tag(BlockTags.MINEABLE_WITH_AXE).tag(CBCTags.CBCBlockTags.DRILL_CAN_PASS_THROUGH);
        return canPassThrough ? transform.andThen((b) -> b.tag(CBCTags.CBCBlockTags.DRILL_CAN_PASS_THROUGH)) : transform;
    }
    public static <T extends Block, P> NonNullUnaryOperator<BlockBuilder<T, P>> cannonBlock(boolean canPassThrough)
    {
        NonNullUnaryOperator<BlockBuilder<T, P>> transform = (b) -> b.properties((p) -> p.strength(5.0F, 6.0F)).properties((p) -> p.sound(SoundType.NETHERITE_BLOCK))
                .properties(BlockBehaviour.Properties::requiresCorrectToolForDrops).tag(BlockTags.MINEABLE_WITH_PICKAXE).tag(BlockTags.NEEDS_IRON_TOOL);
        return canPassThrough ? transform.andThen((b) -> b.tag(CBCTags.CBCBlockTags.DRILL_CAN_PASS_THROUGH)) : transform;
    }
    public static <T extends Block, P> NonNullUnaryOperator<BlockBuilder<T, P>> strongCannonBlock(boolean canPassThrough)
    {
        NonNullUnaryOperator<BlockBuilder<T, P>> transform = (b) -> b.properties((p) -> p.strength(50.0F, 1200.0F)).properties((p) -> p.sound(SoundType.NETHERITE_BLOCK))
                .properties(BlockBehaviour.Properties::requiresCorrectToolForDrops).tag(BlockTags.MINEABLE_WITH_PICKAXE).tag(BlockTags.NEEDS_DIAMOND_TOOL);
        return canPassThrough ? transform.andThen((b) -> b.tag(CBCTags.CBCBlockTags.DRILL_CAN_PASS_THROUGH)) : transform;
    }

    public static <T extends Block & LaserCannonBlock, P> NonNullUnaryOperator<BlockBuilder<T, P>> slidingBreech(String pathAndMaterial)
    {
        ResourceLocation itemBaseLoc = CreateBigCannons.resource("block/sliding_breech_item");
        ResourceLocation holeLoc = CreateBigCannons.resource("block/" + pathAndMaterial + "_sliding_breech_hole");
        ResourceLocation sideLoc = CreateBigCannons.resource("block/" + pathAndMaterial + "_sliding_breech_side");
        ResourceLocation sideHoleLoc = CreateBigCannons.resource("block/" + pathAndMaterial + "_sliding_breech_side_hole");
        ResourceLocation insideLoc = CreateBigCannons.resource("block/" + pathAndMaterial + "_sliding_breech_inside");
        ResourceLocation breechblockTopLoc = CreateBigCannons.resource("block/" + pathAndMaterial + "_sliding_breech_breechblock_top");
        ResourceLocation breechblockEndLoc = CreateBigCannons.resource("block/" + pathAndMaterial + "_sliding_breech_breechblock_end");
        ResourceLocation breechblockSideLoc = CreateBigCannons.resource("block/" + pathAndMaterial + "_sliding_breech_breechblock_side");
        ResourceLocation breechblockBottomLoc = CreateBigCannons.resource("block/" + pathAndMaterial + "_sliding_breech_breechblock_bottom");
        return (b) ->
        {
            SlidingBreechBlockGen gen = Objects.requireNonNull(SlidingBreechBlockGen.create(pathAndMaterial));
            BlockBuilder<T, P> builder = b.properties(BlockBehaviour.Properties::noOcclusion).blockstate(gen::generate);
            builder = builder.item((t, p) -> new LaserCannonBlockItem(t, p)).model((c, p) -> p.getBuilder(c.getName()).parent(p.getExistingFile(itemBaseLoc))
                    .texture("hole", holeLoc).texture("side", sideLoc).texture("side_hole", sideHoleLoc).texture("inside", insideLoc).texture("breechblock_top", breechblockTopLoc).texture("breechblock_end", breechblockEndLoc)
                    .texture("breechblock_side", breechblockSideLoc).texture("breechblock_bottom", breechblockBottomLoc)).build();
            return builder;
        };
    }
    public static <T extends Block & LaserCannonBlock, P> NonNullUnaryOperator<BlockBuilder<T, P>> screwBreech(String pathAndMaterial)
    {
        ResourceLocation baseLoc = CreateBigCannons.resource("block/screw_breech");
        ResourceLocation itemBaseLoc = CreateBigCannons.resource("block/screw_breech_item");
        ResourceLocation topLoc = CreateBigCannons.resource("block/" + pathAndMaterial + "_screw_breech_top");
        ResourceLocation bottomLoc = CreateBigCannons.resource("block/" + pathAndMaterial + "_screw_breech_bottom");
        ResourceLocation sideLoc = CreateBigCannons.resource("block/" + pathAndMaterial + "_screw_breech_side");
        ResourceLocation lockLoc = CreateBigCannons.resource("block/" + pathAndMaterial + "_screw_lock");
        return (b) ->
        {
            BlockBuilder<T, P> builder = b.properties(BlockBehaviour.Properties::noOcclusion);
            builder = builder.blockstate((c, p) -> p.directionalBlock(c.get(), p.models().withExistingParent(c.getName(), baseLoc)
                    .texture("side", sideLoc).texture("top", topLoc).texture("bottom", bottomLoc).texture("particle", topLoc)));
            builder = builder.item((t, p) -> new LaserCannonBlockItem(t, p)).model((c, p) -> p.getBuilder(c.getName()).parent(p.getExistingFile(itemBaseLoc))
                    .texture("side", sideLoc).texture("top", topLoc).texture("bottom", bottomLoc).texture("lock", lockLoc)).build();
            return builder;
        };
    }

    public static void register()
    {
        //
    }
}
