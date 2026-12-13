//? if forge {
/*package games.luminance.rockettrades.forge;

import games.luminance.rockettrades.RocketTrade;
import games.luminance.rockettrades.RocketTrades;
import games.luminance.rockettrades.RocketTradesCommands;
import games.luminance.rockettrades.platform.ForgePlatform;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.village.VillagerTradesEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.List;

@Mod(RocketTrades.MOD_ID)
public class RocketTradesForge {
    public RocketTradesForge() {
        RocketTrades.init(new ForgePlatform());

        MinecraftForge.EVENT_BUS.addListener(this::onRegisterCommands);
        MinecraftForge.EVENT_BUS.addListener(this::onVillagerTrades);
    }

    private void onRegisterCommands(RegisterCommandsEvent event) {
        RocketTradesCommands.register(event.getDispatcher());
    }

    private void onVillagerTrades(VillagerTradesEvent event) {
        ResourceLocation key = BuiltInRegistries.VILLAGER_PROFESSION.getKey(event.getType());
        if (key == null) {
            return;
        }
        String professionId = key.toString();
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
                listings.add((entity, random) -> trade.createOffer(entity.level().registryAccess(), random).orElse(null));
            }
        }
    }
}
*///?}
