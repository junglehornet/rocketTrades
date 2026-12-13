//? if fabric {
package games.luminance.rockettrades.fabric;

import games.luminance.rockettrades.RocketTrade;
import games.luminance.rockettrades.RocketTrades;
import games.luminance.rockettrades.RocketTradesCommands;
import games.luminance.rockettrades.compat.VersionCompat;
import games.luminance.rockettrades.platform.FabricPlatform;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;

//? if <26.1 {
/*import net.fabricmc.fabric.api.object.builder.v1.trade.TradeOfferHelper;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import java.util.List;
*///?}

//? if <26.1 && >=1.21.11 {
/*import net.minecraft.world.entity.npc.villager.VillagerProfession;
*///?} elif <1.21.11 {
/*import net.minecraft.world.entity.npc.VillagerProfession;
*///?}

//? if <1.21.5 {
/*import net.fabricmc.fabric.api.event.registry.RegistryEntryAddedCallback;
import net.minecraft.core.registries.BuiltInRegistries;
*///?}

public class RocketTradesFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        RocketTrades.init(new FabricPlatform());

        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
                RocketTradesCommands.register(dispatcher)
        );

        //? if <26.1 && >=1.21.5 {
        /*registerKeyedTrades();
        *///?} elif <1.21.5 {
        /*registerLegacyTrades();
        *///?}
    }

    //? if <26.1 && >=1.21.5 {
    /*private static void registerKeyedTrades() {
        for (RocketTrade trade : RocketTrades.getAllTrades()) {
            var id = VersionCompat.parseId(trade.getProfessionId());
            if (id == null) {
                continue;
            }
            ResourceKey<VillagerProfession> key = ResourceKey.create(Registries.VILLAGER_PROFESSION, id);
            TradeOfferHelper.registerVillagerOffers(key, trade.getVillagerLevel(), factories -> {
                //? if >=1.21.11 {
                factories.add((level, entity, random) -> trade.createOffer(level.registryAccess(), random).orElse(null));
                //?} else {
                factories.add((entity, random) -> trade.createOffer(entity.level().registryAccess(), random).orElse(null));
                //?}
            });
        }
    }
    *///?}

    //? if <1.21.5 {
    /*private static void registerLegacyTrades() {
        for (var entry : BuiltInRegistries.VILLAGER_PROFESSION.entrySet()) {
            registerForProfession(entry.getKey().location().toString(), entry.getValue());
        }
        RegistryEntryAddedCallback.event(BuiltInRegistries.VILLAGER_PROFESSION).register((rawId, id, profession) ->
                registerForProfession(id.toString(), profession)
        );
    }

    private static void registerForProfession(String professionId, VillagerProfession profession) {
        for (int level = 1; level <= 5; level++) {
            List<RocketTrade> matching = RocketTrades.getTradesFor(professionId, level);
            if (matching.isEmpty()) {
                continue;
            }
            final int tradeLevel = level;
            TradeOfferHelper.registerVillagerOffers(profession, tradeLevel, factories -> {
                for (RocketTrade trade : matching) {
                    factories.add((entity, random) -> trade.createOffer(entity.level().registryAccess(), random).orElse(null));
                }
            });
        }
    }
    *///?}
}
//?}
