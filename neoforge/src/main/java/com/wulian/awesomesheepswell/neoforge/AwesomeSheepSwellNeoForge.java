package com.wulian.awesomesheepswell.neoforge;

import com.wulian.awesomesheepswell.AwesomeSheepSwell;
import com.wulian.awesomesheepswell.Config;
import net.minecraft.network.codec.ByteBufCodecs;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.function.Supplier;

import static me.shedaniel.autoconfig.AutoConfigClient.getConfigScreen;

//? if >=26.1 {
//?}
//? if >=26.3 {
//?}
//? if >=1.20.6 {
//?} else {
/*import net.neoforged.neoforge.client.ConfigScreenHandler;
 */
//?}
//? if >=1.21.11 {
//?} else {
/*import static me.shedaniel.autoconfig.AutoConfig.getConfigScreen;
*///?}

@Mod(AwesomeSheepSwell.MOD_ID)
public class AwesomeSheepSwellNeoForge {
    //? if >=26.3 {
    private static final DeferredRegister<AttachmentType<?>> ATTACHMENTS =
            DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, AwesomeSheepSwell.MOD_ID);
    private static final Supplier<AttachmentType<Integer>> THICKNESS =
            ATTACHMENTS.register("thickness", () -> AttachmentType.builder(() -> 0).sync(ByteBufCodecs.VAR_INT).build());
    //?}

    public AwesomeSheepSwellNeoForge(/*? if >=26.1 {*/ IEventBus modBus /*?}*/) {
        //? if >=26.3 {
        ATTACHMENTS.register(modBus);
        AwesomeSheepSwell.useThicknessAttachment(
                sheep -> sheep.getExistingData(THICKNESS).orElse(0),
                (sheep, thickness) -> {
                    if (sheep.getExistingData(THICKNESS).orElse(0) != thickness) {
                        sheep.setData(THICKNESS, thickness);
                    }
                }
        );
        //?}
        AwesomeSheepSwell.init();
        if (/*? if >=1.21.11 {*/ FMLEnvironment.getDist() /*?} else {*/ /*FMLEnvironment.dist *//*?}*/.isClient()) {
            ModContainer container = ModList.get().getModContainerById(AwesomeSheepSwell.MOD_ID).orElseThrow();
            //? if >=1.20.6 {
            container.registerExtensionPoint(IConfigScreenFactory.class,
                    (java.util.function.Supplier<IConfigScreenFactory>) () -> (client, screen) -> getConfigScreen(Config.class, screen).get());
            //?} else {
            /*container.registerExtensionPoint(ConfigScreenHandler.ConfigScreenFactory.class,
                    () -> new ConfigScreenHandler.ConfigScreenFactory((client, screen) -> getConfigScreen(Config.class, screen).get()));
            *///?}
        }
    }
}
