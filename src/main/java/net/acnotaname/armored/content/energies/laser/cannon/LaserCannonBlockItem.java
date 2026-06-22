package net.acnotaname.armored.content.energies.laser.cannon;

import com.simibubi.create.content.equipment.goggles.GogglesItem;
import com.simibubi.create.foundation.item.TooltipHelper;
import com.simibubi.create.foundation.utility.CreateLang;
import net.createmod.catnip.lang.FontHelper;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;
import rbasamoyai.createbigcannons.base.CBCTooltip;
import rbasamoyai.createbigcannons.cannons.big_cannons.breeches.BigCannonBreechStrengthHandler;
import rbasamoyai.createbigcannons.cannons.big_cannons.cannon_end.BigCannonEnd;
import rbasamoyai.createbigcannons.cannons.big_cannons.material.BigCannonMaterial;
import rbasamoyai.createbigcannons.cannons.big_cannons.material.BigCannonMaterialProperties;
import rbasamoyai.createbigcannons.index.CBCBigCannonMaterials;

import java.util.List;

public class LaserCannonBlockItem <T extends Block & LaserCannonBlock> extends BlockItem
{
    private final T cannonBlock;

    public LaserCannonBlockItem(T block, Item.Properties properties)
    {
        super(block, properties);
        this.cannonBlock = block;
    }

    public void appendHoverText(ItemStack stack, Item.TooltipContext ctx, List<Component> tooltip, TooltipFlag flag)
    {
        super.appendHoverText(stack, ctx, tooltip, flag);
        appendCannonBlockText(stack, ctx, tooltip, flag, this.cannonBlock);
    }

    public InteractionResult place(BlockPlaceContext context)
    {
        InteractionResult result = super.place(context);
        Player player = context.getPlayer();
        BigCannonMaterial material = this.cannonBlock.getCannonMaterial();
        if(player != null && (material.properties().connectsInSurvival() || player.isCreative()))
        {
            LaserCannonBlock.onPlace(context.getLevel(), context.getClickedPos());
        }

        return result;
    }

    public static <T extends Block & LaserCannonBlock> void appendCannonBlockText(ItemStack stack, Item.TooltipContext ctx, List<Component> tooltip, TooltipFlag flag, T block)
    {
        boolean desc = Screen.hasShiftDown();
        addHoldShift(desc, tooltip);
        if(desc)
        {
            FontHelper.Palette palette = CBCTooltip.getPalette();
            BigCannonMaterialProperties material = block.getCannonMaterial().properties();
            Minecraft mc = Minecraft.getInstance();
            boolean hasGoggles = GogglesItem.isWearingGoggles(mc.player);
            String rootKey = "block.createbigcannons.cannon.tooltip";
            tooltip.add(Component.literal(I18n.get(rootKey + ".materialProperties")).withStyle(ChatFormatting.GRAY));

            String key = rootKey + ".strength";
            tooltip.add(Component.literal(" " + I18n.get(key)).withStyle(ChatFormatting.GRAY));
            float rawStrength = (float) material.maxSafePropellantStress();
            if(hasGoggles)
            {
                String strength = rawStrength > 1000.0F ? I18n.get(rootKey + ".strength.unlimited") : String.format("%.2f", rawStrength);
                tooltip.addAll(TooltipHelper.cutStringTextComponent(I18n.get(rootKey + ".strength.goggles", strength), palette.primary(), palette.highlight(), 2));
            }
            else
            {
                float nethersteelStrength = (float) CBCBigCannonMaterials.NETHERSTEEL.properties().maxSafePropellantStress();
                int strength = Mth.ceil(Math.min(rawStrength / nethersteelStrength * 5.0F, 5.0F));
                tooltip.add(getNoGogglesMeter(strength, false, true));
            }

            key = rootKey + ".cannonJamming";
            tooltip.add(Component.literal(" " + I18n.get(key)).withStyle(ChatFormatting.GRAY));
            double minVelPerBarrel = material.minimumVelocityPerBarrel();
            if(hasGoggles)
            {
                tooltip.addAll(TooltipHelper.cutStringTextComponent(I18n.get(rootKey + ".cannonJamming.goggles", String.format("%.2f", minVelPerBarrel * (double)20.0F)), palette.primary(), palette.highlight(), 2));
            }
            else
            {
                tooltip.add(getNoGogglesMeter(minVelPerBarrel < (double)1.0F ? 0 : Mth.ceil(minVelPerBarrel * (double)5.0F / (double)6.0F), false, true));
            }

            key = rootKey + ".weightImpact";
            tooltip.add(Component.literal(" " + I18n.get(key)).withStyle(ChatFormatting.GRAY));
            float weightImpact = material.weight();
            if(hasGoggles)
            {
                tooltip.addAll(TooltipHelper.cutStringTextComponent(I18n.get(rootKey + ".weightImpact.goggles", String.format("%.2f", weightImpact)), palette.primary(), palette.highlight(), 2));
            }
            else
            {
                tooltip.add(getNoGogglesMeter((double)weightImpact < (double)1.0F ? 0 : (int)(weightImpact * 0.5F), true, true));
            }

            if(block.getDefaultOpeningType() == BigCannonEnd.CLOSED)
            {
                key = rootKey + ".breechStrength";
                tooltip.add(Component.literal(" " + I18n.get(key)).withStyle(ChatFormatting.GRAY));
                float breechStrength = (float) BigCannonBreechStrengthHandler.getStrength(block, material.maxSafePropellantStress());
                if (hasGoggles)
                {
                    tooltip.addAll(TooltipHelper.cutStringTextComponent(I18n.get(rootKey + ".breechStrength.desc", breechStrength), palette.primary(), palette.highlight(), 2));
                }
                else
                {
                    float nethersteelStrength = (float)CBCBigCannonMaterials.NETHERSTEEL.properties().maxSafePropellantStress();
                    int strength = Mth.ceil(Math.min(breechStrength / nethersteelStrength * 5.0F, 5.0F));
                    tooltip.add(getNoGogglesMeter(strength, false, true));
                }
            }

            key = I18n.get(rootKey + ".onFailure");
            tooltip.add(Component.literal(" " + key).withStyle(ChatFormatting.GRAY));
            String failKey = material.failureMode() == BigCannonMaterialProperties.FailureMode.RUPTURE ? ".onFailure.rupture" : ".onFailure.fragment";
            tooltip.addAll(TooltipHelper.cutStringTextComponent(I18n.get(rootKey + failKey), palette.primary(), palette.highlight(), 2));
        }
    }

    public static void addHoldShift(boolean desc, List<Component> tooltip)
    {
        String[] holdDesc = CreateLang.translateDirect("tooltip.holdForDescription", "$").getString().split("\\$");
        if(holdDesc.length >= 2)
        {
            Component keyShift = CreateLang.translateDirect("tooltip.keyShift");
            MutableComponent tabBuilder = Component.literal("");
            tabBuilder.append(Component.literal(holdDesc[0]).withStyle(ChatFormatting.DARK_GRAY));
            tabBuilder.append(keyShift.plainCopy().withStyle(desc ? ChatFormatting.WHITE : ChatFormatting.GRAY));
            tabBuilder.append(Component.literal(holdDesc[1]).withStyle(ChatFormatting.DARK_GRAY));
            tooltip.add(tabBuilder);
        }
    }

    public static Component getNoGogglesMeter(int outOfFive, boolean invertColor, boolean canBeInvalid)
    {
        int value = invertColor ? 5 - outOfFive : outOfFive;
        ChatFormatting color = switch(value)
        {
            case 0, 1 -> ChatFormatting.RED;
            case 2, 3 -> ChatFormatting.GOLD;
            case 4, 5 -> ChatFormatting.YELLOW;
            default -> canBeInvalid ? ChatFormatting.DARK_GRAY : (value < 0 ? ChatFormatting.RED : ChatFormatting.YELLOW);
        };
        return Component.literal(" " + TooltipHelper.makeProgressBar(5, outOfFive)).withStyle(color);
    }
}
