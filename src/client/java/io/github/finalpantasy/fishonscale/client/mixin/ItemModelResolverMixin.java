package io.github.finalpantasy.fishonscale.client.mixin;

import io.github.finalpantasy.fishonscale.client.FishScaleRenderStateAccess;
import io.github.finalpantasy.fishonscale.client.MinecraftFishScaleAdapter;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemModelResolver.class)
public abstract class ItemModelResolverMixin {
    @Inject(method = "updateForTopItem", at = @At("TAIL"))
    private void fishon$attachScale(
            ItemStackRenderState renderState,
            ItemStack stack,
            ItemDisplayContext displayContext,
            Level level,
            ItemOwner owner,
            int seed,
            CallbackInfo callbackInfo) {
        ((FishScaleRenderStateAccess) renderState)
                .fishon$setScale(MinecraftFishScaleAdapter.scale(stack, displayContext));
    }
}
