package com.wulian.awesomesheepswell.mixin;

import com.wulian.awesomesheepswell.AwesomeSheepSwell;
import com.wulian.awesomesheepswell.IThickness;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.animal.sheep.Sheep;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Optional;

//? if >=1.21.11 {
//?} else {
/*import net.minecraft.world.entity.animal.Sheep;
import net.minecraft.nbt.CompoundTag;
*/
//?}
//? if <1.21.11 {
/*import org.spongepowered.asm.mixin.injection.ModifyVariable;
 */
//?}
//? if <=1.20.1 {
/*import net.minecraft.world.item.ItemStack;
import net.minecraft.tags.ItemTags;

import java.util.ArrayList;
import java.util.List;
*/
//?}

@Mixin(Sheep.class)
public abstract class SheepMixin implements IThickness {
    @Unique
    private static final Optional<EntityDataAccessor<Integer>> THICKNESS =
            /*? if >=26.3 {*/ hasNeoForgeAttachments() ? Optional.empty() : /*?}*/
            Optional.of(SynchedEntityData.defineId(Sheep.class, EntityDataSerializers.INT));

    //? if >=26.3 {
    @Unique
    private static boolean hasNeoForgeAttachments() {
        // Sheep can initialize before the mod entry point has registered its attachment.
        try {
            Class.forName("net.neoforged.neoforge.attachment.IAttachmentHolder", false, Sheep.class.getClassLoader());
            return true;
        } catch (ClassNotFoundException ignored) {
            return false;
        }
    }
    //?}

    @Unique
    private Sheep getSheep() {
        return (Sheep) (Object) this;
    }

    @Inject(method = "defineSynchedData", at = @At("TAIL"))
    private void injectDataTracker(
            //? if >=1.20.6 {
            SynchedEntityData.Builder builder,
            //?}
            CallbackInfo ci) {
        //? if >=26.3 {
        if (THICKNESS.isEmpty()) return;
        //?}
        //? if >=1.20.6 {
        builder.define(THICKNESS.orElseThrow(), 0);
        //?} else {
        /*getSheep().getEntityData().define(THICKNESS.orElseThrow(), 0);
         *///?}
    }

    //? if <1.21.11 {
    /*@ModifyVariable(method = "shear", at = @At(value = "STORE", ordinal = 0), ordinal = 0)
    private int increaseShearingCount(int count) {
        return count + AwesomeSheepSwell.getExtraShearingWool(getThickness());
    }
    *///?}

    @Inject(method = "shear", at = @At("TAIL"))
    private void resetThicknessAfterShearing(CallbackInfo ci) {
        if (!AwesomeSheepSwell.getSheepLevel(getSheep()).isClientSide()) setThickness(0);
    }

    //? if <=1.20.1 {
    /*// Forge returns the drops to the caller without invoking Sheep.shear.
    @Inject(method = "onSheared", at = @At("RETURN"), cancellable = true, remap = false, require = 0)
    private void addForgeShearingDrops(CallbackInfoReturnable<List<ItemStack>> cir) {
        List<ItemStack> drops = cir.getReturnValue();
        if (drops.isEmpty()) return;
        int extra = AwesomeSheepSwell.getExtraShearingWool(getThickness());
        setThickness(0);
        if (extra == 0) return;
        for (ItemStack wool : drops) {
            if (!wool.is(ItemTags.WOOL)) continue;
            List<ItemStack> result = new ArrayList<>(drops);
            AwesomeSheepSwell.addWoolDrops(result::add, wool, extra);
            cir.setReturnValue(result);
            break;
        }
    }
    *///?}

    @Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
    private void injectWriteCustomDataToNbt(
            //? if >=1.21.11 {
            ValueOutput nbt,
            //?} else {
            /*CompoundTag nbt,
             *///?}
            CallbackInfo ci) {
        nbt.putInt("thickness", getThickness());
    }

    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
    private void injectReadCustomDataFromNbt(
            //? if >=1.21.11 {
            ValueInput nbt,
            //?} else {
            /*CompoundTag nbt,
             *///?}
            CallbackInfo ci) {
        //? if >=1.21.11 {
        setThickness(nbt.getIntOr("thickness", 0));
        //?} else {
        /*setThickness(nbt.getInt("thickness"));
         *///?}
    }

    @Inject(method = "ate", at = @At("HEAD"))
    private void injectOnEatingGrass(CallbackInfo ci) {
        if (!getSheep().isSheared()) setThickness(getThickness() + 1);
    }

    @Inject(method = "finalizeSpawn", at = @At("TAIL"))
    private void injectInitialize(CallbackInfoReturnable<SpawnGroupData> cir) {
        setThickness(AwesomeSheepSwell.getRandomThickness());
    }

    @Unique
    public int getThickness() {
        int thickness =
                /*? if >=26.3 {*/ THICKNESS.isEmpty() ? AwesomeSheepSwell.getAttachmentThickness(getSheep()) : /*?}*/
                getSheep().getEntityData().get(THICKNESS.orElseThrow());
        return Math.min(thickness, AwesomeSheepSwell.getMaxThickness());
    }

    @Unique
    public void setThickness(int thickness) {
        int clamped = Math.min(AwesomeSheepSwell.getMaxThickness(), thickness);
        //? if >=26.3 {
        if (THICKNESS.isEmpty()) {
            AwesomeSheepSwell.setAttachmentThickness(getSheep(), clamped);
            return;
        }
        //?}
        getSheep().getEntityData().set(THICKNESS.orElseThrow(), clamped);
    }
}
