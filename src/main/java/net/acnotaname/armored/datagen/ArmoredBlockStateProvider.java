package net.acnotaname.armored.datagen;

import net.acnotaname.armored.CreateArmored;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.client.model.generators.BlockStateProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.registries.DeferredBlock;

public class ArmoredBlockStateProvider extends BlockStateProvider
{
    public ArmoredBlockStateProvider(PackOutput output, ExistingFileHelper exFileHelper)
    {
        super(output, CreateArmored.MODID, exFileHelper);
    }

    @Override
    protected void registerStatesAndModels()
    {
        //blockWithItem();
    }

    private void blockWithItem(DeferredBlock<?> deferredBlock)
    {
        simpleBlockWithItem(deferredBlock.get(), cubeAll(deferredBlock.get()));
    }
}
