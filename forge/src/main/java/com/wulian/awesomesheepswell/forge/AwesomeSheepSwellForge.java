package com.wulian.awesomesheepswell.forge;

import com.wulian.awesomesheepswell.AwesomeSheepSwell;
import com.wulian.awesomesheepswell.Config;
import me.shedaniel.autoconfig.AutoConfig;
//? if >=1.20 {
import net.minecraftforge.client.ConfigScreenHandler;
//?} else {
/*import net.minecraftforge.client.ConfigGuiHandler;
*///?}
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.fml.common.Mod;

@Mod(AwesomeSheepSwell.MOD_ID)
public class AwesomeSheepSwellForge {
    public AwesomeSheepSwellForge() {
        AwesomeSheepSwell.init();
        if (FMLEnvironment.dist.isClient()) {
            //? if >=1.20 {
            ModLoadingContext.get().registerExtensionPoint(ConfigScreenHandler.ConfigScreenFactory.class,
                    () -> new ConfigScreenHandler.ConfigScreenFactory((client, screen) -> AutoConfig.getConfigScreen(Config.class, screen).get()));
            //?} else {
            /*ModLoadingContext.get().registerExtensionPoint(ConfigGuiHandler.ConfigGuiFactory.class,
                    () -> new ConfigGuiHandler.ConfigGuiFactory(screen -> AutoConfig.getConfigScreen(Config.class, screen).get()));
            *///?}
        }
    }
}
