package com.wulian.awesomesheepswell.fabric;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import com.wulian.awesomesheepswell.Config;

//? if >=1.21.11 {
import static me.shedaniel.autoconfig.AutoConfigClient.getConfigScreen;
//?} else {
/*import static me.shedaniel.autoconfig.AutoConfig.getConfigScreen;
*///?}

public class ModMenuIntegration implements ModMenuApi {
    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return parent -> getConfigScreen(Config.class, parent).get();
    }
}
