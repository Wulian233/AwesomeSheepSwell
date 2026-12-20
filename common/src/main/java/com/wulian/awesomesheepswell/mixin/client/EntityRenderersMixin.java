package com.wulian.awesomesheepswell.mixin.client;

//? if >=1.21.11 && <26.4 {
import com.wulian.awesomesheepswell.entities.rendering.SheepRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
//? if >=26.3 {
import net.minecraft.world.entity.EntityTypes;
//?}
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityRenderers.class)
abstract class EntityRenderersMixin {
    @Shadow
    private static <T extends Entity> void register(EntityType<? extends T> type, EntityRendererProvider<T> provider) {
        throw new AssertionError();
    }

    @Inject(method = "<clinit>", at = @At("TAIL"))
    private static void registerSheepRenderer(CallbackInfo ci) {
        register(/*? if >=26.3 {*/ EntityTypes.SHEEP /*?} else {*/ /*EntityType.SHEEP *//*?}*/, SheepRenderer::new);
    }
}
//?}
