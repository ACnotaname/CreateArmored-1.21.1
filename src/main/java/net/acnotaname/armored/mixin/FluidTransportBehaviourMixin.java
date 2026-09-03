package net.acnotaname.armored.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import com.simibubi.create.content.fluids.FluidTransportBehaviour;
import net.acnotaname.armored.index.ArmoredTags;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(FluidTransportBehaviour.class)
public class FluidTransportBehaviourMixin
{
    @Inject(method = "canPullFluidFrom", at = @At(value = "HEAD"), cancellable = true)
    private void denyTransportFluidTag(FluidStack fluid, BlockState state, Direction direction, CallbackInfoReturnable<Boolean> callbackInfoReturnable)
    {
        callbackInfoReturnable.setReturnValue(!fluid.is(ArmoredTags.Fluids.DENY_TRANSPORT));
    }
}
