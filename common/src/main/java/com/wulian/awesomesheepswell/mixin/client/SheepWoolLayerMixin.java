package com.wulian.awesomesheepswell.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;
//? if >=1.21.11 {
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.SheepWoolLayer;
import net.minecraft.client.renderer.entity.state.SheepRenderState;
//?} else {
/*import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.layers.SheepFurLayer;
import net.minecraft.world.entity.animal.Sheep;
*///?}
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(/*? if >=1.21.11 {*/ SheepWoolLayer.class /*?} else {*/ /*SheepFurLayer.class *//*?}*/)
public class SheepWoolLayerMixin {
    //? if >=1.21.11 {
    @Inject(method = "submit(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;ILnet/minecraft/client/renderer/entity/state/SheepRenderState;FF)V", at = @At("HEAD"), cancellable = true)
    private void ass$hideInvisibleWool(PoseStack matrices, SubmitNodeCollector collector, int light, SheepRenderState state, float yaw, float pitch, CallbackInfo ci) {
        if (state.isInvisible) ci.cancel();
    }
    //?} else {
    /*@Inject(method = "render(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;ILnet/minecraft/world/entity/animal/Sheep;FFFFFF)V", at = @At("HEAD"), cancellable = true)
    private void ass$hideInvisibleWool(PoseStack matrices, MultiBufferSource buffers, int light, Sheep sheep, float limbSwing, float limbSwingAmount, float partialTick, float age, float yaw, float pitch, CallbackInfo ci) {
        if (sheep.isInvisible()) ci.cancel();
    }
    *///?}
}
