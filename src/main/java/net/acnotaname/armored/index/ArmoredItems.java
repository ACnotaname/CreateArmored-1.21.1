package net.acnotaname.armored.index;

import com.simibubi.create.content.processing.sequenced.SequencedAssemblyItem;
import com.tterrag.registrate.providers.RegistrateRecipeProvider;
import com.tterrag.registrate.util.entry.ItemEntry;
import dev.propulsionteam.propulsionsimulated.registries.PropulsionItems;
import dev.simulated_team.simulated.registrate.SimulatedRegistrate;
import dev.simulated_team.simulated.registrate.simulated_tab.CreativeTabItemTransforms;
import net.acnotaname.armored.CreateArmored;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Blocks;

public class ArmoredItems
{
    private static final SimulatedRegistrate REGISTRATE = CreateArmored.getRegistrate();

    public static final ItemEntry<SequencedAssemblyItem> UNPROCESSED_FIBERGLASS = REGISTRATE.item("unprocessed_fiberglass", SequencedAssemblyItem::new).defaultLang()
            .transform(CreativeTabItemTransforms.VisibilityType.INVISIBLE.applyItem()).register();
    public static final ItemEntry<Item> FIBERGLASS = REGISTRATE.item("fiberglass", Item::new).defaultLang().register();
    public static final ItemEntry<Item> MIRROR = REGISTRATE.item("mirror", Item::new).defaultLang().recipe((c, p) -> ShapedRecipeBuilder.shaped(RecipeCategory.MISC, c.get())
            .pattern("-")
            .pattern("_")
            .define('-', Blocks.GLASS_PANE).define('_', PropulsionItems.PLATINUM_SHEET.get())
            .unlockedBy("has_ingredient", RegistrateRecipeProvider.has(PropulsionItems.PLATINUM_SHEET.get())).save(p)).register();

    public static final ItemEntry<Item> POLISHED_AMETHYST = REGISTRATE.item("polished_amethyst", Item::new).defaultLang().register();
    public static final ItemEntry<Item> FOCAL_PRISM = REGISTRATE.item("focal_prism", Item::new).defaultLang().recipe((c, p) -> ShapedRecipeBuilder.shaped(RecipeCategory.MISC, c.get())
            .pattern("0")
            .pattern("_")
            .define('0', POLISHED_AMETHYST).define('_', PropulsionItems.PLATINUM_SHEET.get())
            .unlockedBy("has_ingredient", RegistrateRecipeProvider.has(POLISHED_AMETHYST)).save(p)).register();

    public static final ItemEntry<Item> CORALINE_AMETHYST = REGISTRATE.item("coraline_amethyst", Item::new).defaultLang().register();
    public static final ItemEntry<Item> POLISHED_CORALINE_AMETHYST = REGISTRATE.item("polished_coraline_amethyst", Item::new).defaultLang().register();
    public static final ItemEntry<Item> AFOCAL_PRISM = REGISTRATE.item("afocal_prism", Item::new).defaultLang().recipe((c, p) -> ShapedRecipeBuilder.shaped(RecipeCategory.MISC, c.get())
            .pattern("0")
            .pattern("_")
            .define('0', POLISHED_CORALINE_AMETHYST).define('_', PropulsionItems.PLATINUM_SHEET.get())
            .unlockedBy("has_ingredient", RegistrateRecipeProvider.has(POLISHED_CORALINE_AMETHYST)).save(p)).register();

    public static void register()
    {
        //
    }
}
