package com.wulian.awesomesheepswell.mixin.client;

//? if >=26.4 {
/*import com.wulian.awesomesheepswell.IThickness;
import net.minecraft.client.renderer.entity.state.SheepRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(SheepRenderState.class)
abstract class SheepRenderStateMixin implements IThickness {
    @Unique
    private int ass$thickness;

    @Override
    public int getThickness() {
        return ass$thickness;
    }

    @Override
    public void setThickness(int thickness) {
        ass$thickness = thickness;
    }
}
*///?}
