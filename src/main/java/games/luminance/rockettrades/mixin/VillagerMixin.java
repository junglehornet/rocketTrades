//? if >=26.1 {
package games.luminance.rockettrades.mixin;

import games.luminance.rockettrades.RocketTrade;
import games.luminance.rockettrades.RocketTrades;
import games.luminance.rockettrades.compat.VersionCompat;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(Villager.class)
public abstract class VillagerMixin {
    @Inject(method = "updateTrades", at = @At("RETURN"))
    private void rockettrades$injectCustomTrades(ServerLevel level, CallbackInfo ci) {
        Villager self = (Villager) (Object) this;
        String professionId = VersionCompat.getVillagerProfessionId(self);
        int villagerLevel = self.getVillagerData().level();

        List<RocketTrade> matching = RocketTrades.getTradesFor(professionId, villagerLevel);
        if (matching.isEmpty()) {
            return;
        }

        MerchantOffers offers = self.getOffers();
        for (RocketTrade trade : matching) {
            trade.createOffer(level.registryAccess(), self.getRandom()).ifPresent(offer -> {
                if (!rockettrades$hasDuplicateOffer(offers, offer)) {
                    offers.add(offer);
                }
            });
        }
    }

    private static boolean rockettrades$hasDuplicateOffer(MerchantOffers offers, MerchantOffer candidate) {
        for (MerchantOffer existing : offers) {
            if (ItemStack.isSameItemSameComponents(existing.getBaseCostA(), candidate.getBaseCostA())
                    && existing.getBaseCostA().getCount() == candidate.getBaseCostA().getCount()
                    && ItemStack.isSameItemSameComponents(existing.getResult(), candidate.getResult())
                    && existing.getResult().getCount() == candidate.getResult().getCount()) {
                return true;
            }
        }
        return false;
    }
}
//?}
