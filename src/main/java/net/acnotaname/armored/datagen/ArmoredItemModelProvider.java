package net.acnotaname.armored.datagen;

import net.acnotaname.armored.CreateArmored;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.client.model.generators.ItemModelProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

public class ArmoredItemModelProvider extends ItemModelProvider
{
    public ArmoredItemModelProvider(PackOutput output, ExistingFileHelper existingFileHelper)
    {
        super(output, CreateArmored.MODID, existingFileHelper);
    }

    @Override
    protected void registerModels()
    {
        //basicItem();
    }
}
