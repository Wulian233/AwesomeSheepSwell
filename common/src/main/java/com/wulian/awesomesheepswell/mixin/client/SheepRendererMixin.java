package com.wulian.awesomesheepswell.mixin.client;

//? if >=26.4 {
/*import com.wulian.awesomesheepswell.IThickness;
import net.minecraft.client.renderer.entity.SheepRenderer;
import net.minecraft.client.renderer.entity.state.SheepRenderState;
import net.minecraft.world.entity.animal.sheep.Sheep;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SheepRenderer.class)
abstract class SheepRendererMixin {
    @Inject(method = "extractRenderState(Lnet/minecraft/world/entity/animal/sheep/Sheep;Lnet/minecraft/client/renderer/entity/state/SheepRenderState;F)V", at = @At("TAIL"))
    private void ass$copyThickness(Sheep sheep, SheepRenderState state, float tickDelta, CallbackInfo ci) {
        ((IThickness) state).setThickness(((IThickness) sheep).getThickness());
    }
}
*///?}
