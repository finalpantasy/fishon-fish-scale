package io.github.finalpantasy.fishonscale.client;

import java.util.List;
import io.github.finalpantasy.fishonscale.FishScaleContext;
import io.github.finalpantasy.fishonscale.FishScaleDecision;
import io.github.finalpantasy.fishonscale.FishScaleEngine;
import io.github.finalpantasy.fishonscale.FishScaleRequest;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomModelData;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.ItemLore;

public final class MinecraftFishScaleAdapter {
    private MinecraftFishScaleAdapter() {}

    public static float scale(ItemStack stack, ItemDisplayContext context) {
        CustomModelData customModelData = stack.get(DataComponents.CUSTOM_MODEL_DATA);
        Float firstModelNumber = customModelData == null ? null : customModelData.getFloat(0);
        if (firstModelNumber == null) return 1.0F;

        Identifier carrier = BuiltInRegistries.ITEM.getKey(stack.getItem());
        if (!FishScaleEngine.isFishCandidate(carrier.toString(), firstModelNumber)) return 1.0F;

        Identifier itemModel = stack.get(DataComponents.ITEM_MODEL);
        ItemLore lore = stack.get(DataComponents.LORE);
        CustomData customData = stack.get(DataComponents.CUSTOM_DATA);
        CompoundTag fishTag = customData == null ? new CompoundTag() : customData.copyTag();
        List<String> loreLines = lore == null
                ? List.of()
                : lore.lines().stream().map(component -> component.getString()).toList();

        FishScaleRequest request = new FishScaleRequest(
                carrier.toString(),
                firstModelNumber,
                itemModel == null ? "" : itemModel.toString(),
                stack.getHoverName().getString(),
                loreLines,
                fishTag.getStringOr("fish", ""),
                fishTag.getFloat("length").map(Float::doubleValue).orElse(null),
                fishTag.getFloat("weight").map(Float::doubleValue).orElse(null));
        FishScaleDecision decision = FishScaleEngine.resolve(request, mapContext(context));
        return (float) decision.scale();
    }

    static FishScaleContext mapContext(ItemDisplayContext context) {
        return switch (context) {
            case GUI -> FishScaleContext.GUI;
            case FIRST_PERSON_LEFT_HAND, FIRST_PERSON_RIGHT_HAND -> FishScaleContext.FIRST_PERSON;
            case THIRD_PERSON_LEFT_HAND, THIRD_PERSON_RIGHT_HAND -> FishScaleContext.THIRD_PERSON;
            case GROUND -> FishScaleContext.GROUND;
            case FIXED -> FishScaleContext.FIXED;
            case ON_SHELF -> FishScaleContext.ON_SHELF;
            default -> FishScaleContext.OTHER;
        };
    }
}
