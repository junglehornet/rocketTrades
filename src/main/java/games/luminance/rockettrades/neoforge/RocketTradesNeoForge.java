//? if neoforge {
/*package games.luminance.rockettrades.neoforge;

import games.luminance.rockettrades.RocketTrades;
import games.luminance.rockettrades.RocketTradesCommands;
import games.luminance.rockettrades.platform.NeoForgePlatform;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

//? if <26.1 {
import games.luminance.rockettrades.RocketTrade;
import net.neoforged.neoforge.event.village.VillagerTradesEvent;
import java.util.List;
//?}

//? if <1.21.5 {
import net.minecraft.core.registries.BuiltInRegistries;
//?}

@Mod(RocketTrades.MOD_ID)
public class RocketTradesNeoForge {
    public RocketTradesNeoForge() {
        RocketTrades.init(new NeoForgePlatform());

        NeoForge.EVENT_BUS.addListener(this::onRegisterCommands);
        //? if <26.1 {
        NeoForge.EVENT_BUS.addListener(this::onVillagerTrades);
        //?}
    }

    private void onRegisterCommands(RegisterCommandsEvent event) {
        RocketTradesCommands.register(event.getDispatcher());
    }

    //? if <26.1 {
    private void onVillagerTrades(VillagerTradesEvent event) {
        //? if >=1.21.11 {
        String professionId = event.getType().identifier().toString();
        //?} elif >=1.21.5 {
        String professionId = event.getType().location().toString();
        //?} else {
        var key = BuiltInRegistries.VILLAGER_PROFESSION.getKey(event.getType());
        if (key == null) {
            return;
        }
        String professionId = key.toString();
        //?}

        for (int level = 1; level <= 5; level++) {
            List<RocketTrade> matching = RocketTrades.getTradesFor(professionId, level);
            if (matching.isEmpty()) {
                continue;
            }
            var listings = event.getTrades().get(level);
            if (listings == null) {
                continue;
            }
            for (RocketTrade trade : matching) {
                //? if >=1.21.11 {
                listings.add((serverLevel, entity, random) -> trade.createOffer(serverLevel.registryAccess(), random).orElse(null));
                //?} else {
                listings.add((entity, random) -> trade.createOffer(entity.level().registryAccess(), random).orElse(null));
                //?}
            }
        }
    }
    //?}
}
*///?}
