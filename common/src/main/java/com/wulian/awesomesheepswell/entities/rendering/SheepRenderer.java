package com.wulian.awesomesheepswell.entities.rendering;

//? if >=1.21.11 && <26.4 {
import com.wulian.awesomesheepswell.IThickness;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.SheepRenderState;
import net.minecraft.world.entity.animal.sheep.Sheep;

public class SheepRenderer extends net.minecraft.client.renderer.entity.SheepRenderer {
    public SheepRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public SheepRenderState createRenderState() {
        return new WoolRenderState();
    }

    @Override
    public void extractRenderState(Sheep sheep, SheepRenderState state, float tickDelta) {
        super.extractRenderState(sheep, state, tickDelta);
        if (state instanceof WoolRenderState woolState) {
            woolState.setThickness(((IThickness) sheep).getThickness());
        }
    }

    private static class WoolRenderState extends SheepRenderState implements IThickness {
        private int thickness;

        @Override
        public int getThickness() {
            return thickness;
        }

        @Override
        public void setThickness(int thickness) {
            this.thickness = thickness;
        }
    }
}
//?}
