package dev.crackedarmor.mixin;

import dev.crackedarmor.CrackStages;
import net.minecraft.client.model.Model;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayers;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.entity.equipment.EquipmentModel;
import net.minecraft.client.render.entity.equipment.EquipmentRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.item.equipment.EquipmentAsset;
import net.minecraft.registry.RegistryKey;
import net.minecraft.util.Identifier;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EquipmentRenderer.class)
public abstract class EquipmentRendererMixin {

    /** Draw after the base layers and trims (which use initialOrder, initialOrder+1, ...). */
    private static final int CRACK_ORDER_OFFSET = 20;

    // The full overload; the shorter render(...) overload calls into this one.
    @Inject(
        method = "render(Lnet/minecraft/client/render/entity/equipment/EquipmentModel$LayerType;"
               + "Lnet/minecraft/registry/RegistryKey;"
               + "Lnet/minecraft/client/model/Model;"
               + "Ljava/lang/Object;"
               + "Lnet/minecraft/item/ItemStack;"
               + "Lnet/minecraft/client/util/math/MatrixStack;"
               + "Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;"
               + "ILnet/minecraft/util/Identifier;II)V",
        at = @At("TAIL")
    )
    private <S> void crackedarmor$renderCracks(
            EquipmentModel.LayerType layerType,
            RegistryKey<EquipmentAsset> assetKey,
            Model<? super S> model,
            S state,
            ItemStack stack,
            MatrixStack matrices,
            OrderedRenderCommandQueue queue,
            int light,
            @Nullable Identifier textureId,
            int outlineColor,
            int initialOrder,
            CallbackInfo ci) {

        int stage = CrackStages.stageOf(stack);
        if (stage == 0) return;

        Identifier texture = CrackStages.textureFor(layerType, stage);
        if (texture == null) return;

        // Decal layer = same geometry as the armor, depth-tested EQUAL, so no z-fighting.
        queue.getBatchingQueue(initialOrder + CRACK_ORDER_OFFSET).submitModel(
            model, state, matrices,
            RenderLayers.armorDecalCutoutNoCull(texture),
            light, OverlayTexture.DEFAULT_UV,
            -1,          // tint: white (no tint)
            null,        // sprite
            outlineColor,
            null         // crumbling overlay
        );
    }
}
