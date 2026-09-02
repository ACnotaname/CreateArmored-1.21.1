package net.acnotaname.armored.util.behaviour;

import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.ValueBoxTransform;
import com.simibubi.create.foundation.blockEntity.behaviour.ValueSettingsBoard;
import com.simibubi.create.foundation.blockEntity.behaviour.ValueSettingsFormatter;
import com.simibubi.create.foundation.blockEntity.behaviour.filtering.FilteringBehaviour;
import com.simibubi.create.foundation.utility.CreateLang;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.BlockHitResult;

public class FlowFilteringBehaviour extends FilteringBehaviour
{
    private int maxFlowRate;

    public FlowFilteringBehaviour(SmartBlockEntity be, ValueBoxTransform slot, int maxFlowRate)
    {
        super(be, slot);
        forFluids().showCount();
        this.maxFlowRate = maxFlowRate;
        count = maxFlowRate;
    }

    @Override
    public int getMaxStackSize()
    {
        return maxFlowRate;
    }

    public void setMaxFlowRate(int maxFlowRate)
    {
        this.maxFlowRate = maxFlowRate;
    }

    @Override
    public boolean setFilter(ItemStack stack)
    {
        return false;
    }

    @Override
    public ValueSettingsBoard createBoard(Player player, BlockHitResult hitResult)
    {
        int maxAmount = getMaxStackSize();
        return new ValueSettingsBoard(Component.translatable("logistics.armored.filter.flow_rate"), maxAmount, 10, CreateLang.translatedOptions("logistics.filter", "up_to", "exactly"), new ValueSettingsFormatter(this::formatValue));
    }

    public MutableComponent formatValue(ValueSettings value)
    {
        if(value.row() == 0 && value.value() == getMaxStackSize())
        {
            return CreateLang.translateDirect("logistics.filter.any_amount_short");
        }
        return Component.literal(((value.row() == 0) ? "\u2264" : "=") + Math.max(1, value.value()) + "mB/t");
    }
}
