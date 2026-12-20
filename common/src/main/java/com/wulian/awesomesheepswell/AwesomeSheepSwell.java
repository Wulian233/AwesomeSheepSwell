package com.wulian.awesomesheepswell;

import me.shedaniel.autoconfig.AutoConfig;
import me.shedaniel.autoconfig.serializer.JanksonConfigSerializer;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.animal.sheep.Sheep;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import java.util.Random;
import java.util.function.Consumer;
import java.util.function.ObjIntConsumer;
import java.util.function.ToIntFunction;

//? if >=1.21.11 {
//?} else {
/*import net.minecraft.world.entity.animal.Sheep;
 */
//?}
//? if >=26.3 {
//?}

public class AwesomeSheepSwell {
    public static final String MOD_ID = "awesomesheepswell";
    public static Config config;

    //? if >=26.3 {
    private static ToIntFunction<Sheep> attachmentThickness;
    private static ObjIntConsumer<Sheep> setAttachmentThickness;

    public static void useThicknessAttachment(ToIntFunction<Sheep> read, ObjIntConsumer<Sheep> write) {
        attachmentThickness = read;
        setAttachmentThickness = write;
    }

    public static int getAttachmentThickness(Sheep sheep) {
        return attachmentThickness.applyAsInt(sheep);
    }

    public static void setAttachmentThickness(Sheep sheep, int thickness) {
        setAttachmentThickness.accept(sheep, thickness);
    }
    //?}

    public static void init() {
        getConfig();
    }

    public static Config getConfig() {
        if (config == null) {
            AutoConfig.register(Config.class, JanksonConfigSerializer::new);
            config = AutoConfig.getConfigHolder(Config.class).getConfig();
        }
        return config;
    }

    public static int getMaxThickness() {
        return getConfig().maxThickness;
    }

    public static int getRandomThickness() {
        Random random = new Random();
        int[] weights = {8, 7, 6, 5, 4, 3, 2, 1};
        int totalWeight = 0;
        for (int weight : weights) totalWeight += weight;
        int rnd = random.nextInt(totalWeight);
        for (int i = 0; i < weights.length; i++) {
            rnd -= weights[i];
            if (rnd < 0) return i + 1;
        }
        return 1;
    }

    public static int getExtraShearingWool(int thickness) {
        // Vanilla already rolls one guaranteed wool plus zero to two more.
        return Math.max(0, thickness - 1);
    }

    public static void addWoolDrops(Consumer<ItemStack> drop, ItemStack wool, int count) {
        for (int i = 0; i < count; i++) {
            ItemStack extra = wool.copy();
            extra.setCount(1);
            drop.accept(extra);
        }
    }

    public static Consumer<ItemStack> withExtraWool(Consumer<ItemStack> drop, int count) {
        if (count == 0) return drop;
        return new Consumer<>() {
            private boolean addedWool;

            @Override
            public void accept(ItemStack stack) {
                if (!addedWool && stack.is(ItemTags.WOOL)) {
                    addedWool = true;
                    addWoolDrops(drop, stack, count);
                }
                drop.accept(stack);
            }
        };
    }

    public static Level getSheepLevel(Sheep sheep) {
        //? if >=1.20 {
        return sheep.level();
        //?} else {
        /*return sheep.level;
        *///?}
    }
}
