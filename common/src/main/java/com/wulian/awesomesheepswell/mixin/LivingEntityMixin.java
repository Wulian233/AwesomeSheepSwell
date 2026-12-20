package com.wulian.awesomesheepswell.mixin;

import com.wulian.awesomesheepswell.AwesomeSheepSwell;
import com.wulian.awesomesheepswell.IThickness;
import net.minecraft.world.entity.LivingEntity;
//? if >=1.21.11 {
import net.minecraft.world.entity.animal.sheep.Sheep;
//?} else {
/*import net.minecraft.world.entity.animal.Sheep;
*///?}
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
//? if <1.20 {
/*import org.spongepowered.asm.mixin.injection.Group;
*///?}

import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Consumer;

@Mixin(LivingEntity.class)
public class LivingEntityMixin {
    //? if >=1.20 {
    @ModifyArg(method =
            //? if >=1.21.11 {
            "dropFromLootTable(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/damagesource/DamageSource;ZLnet/minecraft/resources/ResourceKey;Ljava/util/function/Consumer;)V",
            //?} else {
            /*"dropFromLootTable",
            *///?}
            at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/storage/loot/LootTable;getRandomItems(Lnet/minecraft/world/level/storage/loot/LootParams;JLjava/util/function/Consumer;)V"),
            index = 2)
    //?} else {
    /*@Group(name = "ass$deathLoot", min = 1, max = 1)
    @ModifyArg(method = "dropFromLootTable", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/storage/loot/LootTable;getRandomItems(Lnet/minecraft/world/level/storage/loot/LootContext;Ljava/util/function/Consumer;)V"),
            index = 1, require = 0)
    *///?}
    private Consumer<ItemStack> addDeathWool(Consumer<ItemStack> drop) {
        LivingEntity entity = (LivingEntity) (Object) this;
        if (!(entity instanceof Sheep sheep) || sheep.isBaby() || sheep.isSheared()) return drop;
        int thickness = ((IThickness) sheep).getThickness();
        return AwesomeSheepSwell.withExtraWool(drop, Math.max(1, thickness) + ThreadLocalRandom.current().nextInt(3));
    }

    //? if <1.20 {
    /*// Forge 1.18 collects the loot table result before spawning it.
    @Group(name = "ass$deathLoot", min = 1, max = 1)
    @ModifyArg(method = "dropFromLootTable", at = @At(value = "INVOKE",
            target = "Ljava/util/List;forEach(Ljava/util/function/Consumer;)V", remap = false),
            index = 0, require = 0)
    private Consumer<ItemStack> addForgeDeathWool(Consumer<ItemStack> drop) {
        return addDeathWool(drop);
    }
    *///?}

    //? if >=1.21.11 {
    @ModifyArg(method = "dropFromLootTable(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/resources/ResourceKey;Ljava/util/function/Function;Ljava/util/function/BiConsumer;)Z",
            at = @At(value = "INVOKE", target = "Ljava/util/List;forEach(Ljava/util/function/Consumer;)V", remap = false), index = 0)
    private Consumer<ItemStack> addShearingWool(Consumer<ItemStack> drop) {
        LivingEntity entity = (LivingEntity) (Object) this;
        if (!(entity instanceof Sheep)) return drop;
        return AwesomeSheepSwell.withExtraWool(drop, AwesomeSheepSwell.getExtraShearingWool(((IThickness) entity).getThickness()));
    }
    //?}
}
