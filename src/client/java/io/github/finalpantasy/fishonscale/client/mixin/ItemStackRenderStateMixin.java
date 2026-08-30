package io.github.finalpantasy.fishonscale.client.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.finalpantasy.fishonscale.client.FishScaleRenderStateAccess;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemStackRenderState.class)
public abstract class ItemStackRenderStateMixin implements FishScaleRenderStateAccess {
    @Unique
    private float fishon$scale = 1.0F;

    @Unique
    private boolean fishon$posePushed;

    @Override
    public void fishon$setScale(float scale) {
        fishon$scale = Float.isFinite(scale) && scale > 0.0F ? scale : 1.0F;
    }

    @Override
    public float fishon$getScale() {
        return fishon$scale;
    }

    @Inject(method = "clear", at = @At("HEAD"))
    private void fishon$resetScale(CallbackInfo callbackInfo) {
        fishon$scale = 1.0F;
        fishon$posePushed = false;
    }

    @Inject(method = "submit", at = @At("HEAD"))
    private void fishon$pushScaledPose(
            PoseStack poseStack,
            SubmitNodeCollector submitNodeCollector,
            int packedLight,
            int packedOverlay,
            int outlineColor,
            CallbackInfo callbackInfo) {
        fishon$posePushed = Math.abs(fishon$scale - 1.0F) > 0.0001F;
        if (fishon$posePushed) {
            poseStack.pushPose();
            poseStack.scale(fishon$scale, fishon$scale, fishon$scale);
        }
    }

    @Inject(method = "submit", at = @At("RETURN"))
    private void fishon$popScaledPose(
            PoseStack poseStack,
            SubmitNodeCollector submitNodeCollector,
            int packedLight,
            int packedOverlay,
            int outlineColor,
            CallbackInfo callbackInfo) {
        if (fishon$posePushed) {
            poseStack.popPose();
            fishon$posePushed = false;
        }
    }
}
