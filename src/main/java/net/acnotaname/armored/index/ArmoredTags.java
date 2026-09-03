package net.acnotaname.armored.index;

import net.acnotaname.armored.CreateArmored;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.material.Fluid;

public class ArmoredTags
{
    public static class Blocks
    {
        private static TagKey<Block> createTag(String name)
        {
            return BlockTags.create(CreateArmored.resource(name));
        }
    }

    public static class Items
    {
        private static TagKey<Item> createTag(String name)
        {
            return ItemTags.create(CreateArmored.resource(name));
        }
    }

    public static class Fluids
    {
        public static final TagKey<Fluid> DENY_TRANSPORT = createTag("deny_transport");
        public static final TagKey<Fluid> PLASMA = createTag("plasma");

        private static TagKey<Fluid> createTag(String name)
        {
            return FluidTags.create(CreateArmored.resource(name));
        }
    }
}
