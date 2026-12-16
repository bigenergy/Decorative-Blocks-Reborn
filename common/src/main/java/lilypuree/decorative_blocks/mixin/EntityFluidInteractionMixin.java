package lilypuree.decorative_blocks.mixin;

import lilypuree.decorative_blocks.fluid.ThatchFluid;
import net.minecraft.world.entity.EntityFluidInteraction;
import net.minecraft.world.level.material.FluidState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Since 26.4 every fluid moves entities around (vanilla falls back to lava movement, NeoForge to water movement).
 * Thatch is loose hay that you walk through, so entities ignore it like they did before 26.4.
 */
@Mixin(EntityFluidInteraction.class)
public class EntityFluidInteractionMixin {

    // NeoForge moves the loop into an update(Entity, Predicate) overload
    @Redirect(method = {"update(Lnet/minecraft/world/entity/Entity;Z)Z", "update(Lnet/minecraft/world/entity/Entity;Ljava/util/function/Predicate;)Z"},
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/material/FluidState;isEmpty()Z"))
    private boolean decorative_blocks$ignoreThatch(FluidState fluidState) {
        return fluidState.isEmpty() || fluidState.getType() instanceof ThatchFluid;
    }
}
