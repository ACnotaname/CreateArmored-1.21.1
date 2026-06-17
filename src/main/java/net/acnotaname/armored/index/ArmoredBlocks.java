package net.acnotaname.armored.index;

import com.simibubi.create.AllItems;
import com.simibubi.create.foundation.data.BlockStateGen;
import com.tterrag.registrate.providers.RegistrateRecipeProvider;
import com.tterrag.registrate.providers.loot.RegistrateBlockLootTables;
import com.tterrag.registrate.util.entry.BlockEntry;
import dev.propulsionteam.propulsionsimulated.registries.PropulsionItems;
import dev.simulated_team.simulated.registrate.SimulatedRegistrate;
import net.acnotaname.armored.CreateArmored;
import net.acnotaname.armored.content.FiberOpticsBlock;
import net.acnotaname.armored.content.energies.LaserBlock;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import rbasamoyai.createbigcannons.datagen.assets.CBCBuilderTransformers;
import rbasamoyai.createbigcannons.index.CBCBlockEntities;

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

    public static void register()
    {
        //
    }
}
