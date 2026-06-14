package net.acnotaname.armored.datagen;

import net.acnotaname.armored.block.ArmoredBlocks;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.loot.BlockLootSubProvider;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.level.block.Block;

import java.util.Set;

public class ArmoredBlockLootTableProvider extends BlockLootSubProvider
{
    protected ArmoredBlockLootTableProvider(HolderLookup.Provider registries)
    {
        super(Set.of(), FeatureFlags.REGISTRY.allFlags(), registries);
    }

    @Override
    protected void generate()
    {
        //dropSelf();
        //add();
    }

    @Override
    protected Iterable<Block> getKnownBlocks()
    {
        return ArmoredBlocks.BLOCKS.getEntries().stream().map(Holder::value)::iterator;
    }
}
