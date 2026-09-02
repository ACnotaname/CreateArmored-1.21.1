package net.acnotaname.armored.compat.jei.animations;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.simibubi.create.compat.jei.category.animations.AnimatedKinetics;
import net.acnotaname.armored.index.ArmoredBlocks;
import net.minecraft.client.gui.GuiGraphics;

public class AnimatedIonizer extends AnimatedKinetics
{
    @Override
    public void draw(GuiGraphics guiGraphics, int xOffset, int yOffset)
    {
        PoseStack stack = guiGraphics.pose();
        stack.pushPose();
        stack.translate(xOffset, yOffset, 100);
        stack.mulPose(Axis.XP.rotationDegrees(-15.5f));
        stack.mulPose(Axis.YP.rotationDegrees(22.5f));
        int scale = 30;

        blockElement(ArmoredBlocks.COPPER_IONIZER.getDefaultState()).scale(scale).render(guiGraphics);

        stack.popPose();
    }
}
