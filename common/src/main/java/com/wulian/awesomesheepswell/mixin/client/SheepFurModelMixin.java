package com.wulian.awesomesheepswell.mixin.client;

import com.wulian.awesomesheepswell.AwesomeSheepSwell;
import com.wulian.awesomesheepswell.IThickness;
import net.minecraft.client.model.QuadrupedModel;
import net.minecraft.client.model.animal.sheep.SheepFurModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.state.SheepRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

//? if <1.20 {
/*import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
*/
//?}
//? if >=1.21.11 {
//?} else {
/*import net.minecraft.client.model.SheepFurModel;
import net.minecraft.world.entity.animal.Sheep;
*/
//?}

@Mixin(SheepFurModel.class)
public abstract class SheepFurModelMixin extends QuadrupedModel</*? if >=1.21.11 {*/ SheepRenderState /*?} else {*/ /*Sheep *//*?}*/> {
    protected SheepFurModelMixin(ModelPart root) {
        //? if >=1.21.11 {
        super(root);
        //?} else {
        /*super(root, false, 8, 4, 2, 2, 24);
        *///?}
    }

    //? if >=1.21.11 {
    @Inject(method = "setupAnim(Lnet/minecraft/client/renderer/entity/state/SheepRenderState;)V", at = @At("TAIL"))
    private void ass$scaleWoolFromState(SheepRenderState state, CallbackInfo ci) {
        if (!state.isBaby && state instanceof IThickness woolState) {
            ass$applyWoolScale(woolState.getThickness());
        }
    }
    //?} else {
    /*@Inject(method = "setupAnim(Lnet/minecraft/world/entity/animal/Sheep;FFFFF)V", at = @At("TAIL"))
    private void ass$scaleWoolFromSheep(Sheep sheep, float limbSwing, float limbSwingAmount, float age, float yaw, float pitch, CallbackInfo ci) {
        ass$applyWoolScale(sheep.isBaby() ? 0 : ((IThickness) sheep).getThickness());
    }
    *///?}

    //? if >=1.20 {
    @Unique
    private void ass$applyWoolScale(int thickness) {
        float scale = 1 + (float) thickness / AwesomeSheepSwell.getMaxThickness();
        head.xScale = scale;
        head.yScale = scale;

        body.xScale = scale;
        // The body is baked with a quarter-turn around X, so local Z is vertical.
        body.zScale = scale;
        //? if >=1.21.11 {
        body.y += (1 - scale) * 8;
        //?} else {
        /*body.y = body.getInitialPose().y + (1 - scale) * 8;
        *///?}

        ass$scaleLeg(leftFrontLeg, scale);
        ass$scaleLeg(rightFrontLeg, scale);
        ass$scaleLeg(leftHindLeg, scale);
        ass$scaleLeg(rightHindLeg, scale);
    }

    @Unique
    private static void ass$scaleLeg(ModelPart leg, float scale) {
        leg.xScale = scale;
        leg.zScale = scale;
    }
    //?} else {
    /*@Unique
    private float ass$woolScale = 1;

    @Unique
    private void ass$applyWoolScale(int thickness) {
        ass$woolScale = 1 + (float) thickness / AwesomeSheepSwell.getMaxThickness();
    }

    @Override
    public void renderToBuffer(PoseStack pose, VertexConsumer vertices, int light, int overlay,
                               float red, float green, float blue, float alpha) {
        float scale = ass$woolScale;
        if (young || scale == 1) {
            super.renderToBuffer(pose, vertices, light, overlay, red, green, blue, alpha);
            return;
        }
        ass$renderScaled(head, scale, scale, 1, 0, pose, vertices, light, overlay, red, green, blue, alpha);
        ass$renderScaled(body, scale, scale, 1, 0.5F, pose, vertices, light, overlay, red, green, blue, alpha);
        for (ModelPart leg : new ModelPart[]{leftFrontLeg, rightFrontLeg, leftHindLeg, rightHindLeg}) {
            ass$renderScaled(leg, scale, 1, scale, 0, pose, vertices, light, overlay, red, green, blue, alpha);
        }
    }

    @Unique
    private static void ass$renderScaled(ModelPart part, float xScale, float yScale, float zScale, float yOffset,
                                         PoseStack pose, VertexConsumer vertices, int light, int overlay,
                                         float red, float green, float blue, float alpha) {
        pose.pushPose();
        float x = part.x / 16F;
        float y = part.y / 16F + yOffset;
        float z = part.z / 16F;
        pose.translate(x, y, z);
        pose.scale(xScale, yScale, zScale);
        pose.translate(-x, -y, -z);
        part.render(pose, vertices, light, overlay, red, green, blue, alpha);
        pose.popPose();
    }
    *///?}
}
