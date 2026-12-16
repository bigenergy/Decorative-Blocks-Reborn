package lilypuree.decorative_blocks;

import lilypuree.decorative_blocks.platform.NeoForgePlatformHelper;
import lilypuree.decorative_blocks.registration.*;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;

@Mod(Constants.MOD_ID)
public class DecorativeBlocks {

    public DecorativeBlocks(IEventBus modBus) {
        // Queue CommonAPI's registrations (game rule) before the deferred registers are attached below.
        CommonAPI.bootstrap();
        DBTags.init();
        Registration.init();
        DBBlocks.init();
        DBItems.init();
        NeoForgePlatformHelper.registries.values().forEach(reg -> reg.register(modBus));
        modBus.addListener((FMLCommonSetupEvent e) -> {
            DecorativeBlocksCommon.init();
        });
    }
}
