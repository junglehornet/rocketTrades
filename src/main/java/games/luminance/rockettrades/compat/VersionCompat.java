package games.luminance.rockettrades.compat;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.JsonOps;
import games.luminance.rockettrades.RocketTrades;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.trading.MerchantOffer;

//? if >=1.21.11 {
import net.minecraft.resources.Identifier;
import net.minecraft.server.permissions.PermissionCheck;
import net.minecraft.server.permissions.Permissions;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.npc.villager.VillagerProfession;
//?} else {
/*import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.npc.VillagerProfession;
*///?}

//? if >=1.20.5 {
import net.minecraft.world.item.trading.ItemCost;
//?}

//? if >=1.21.5 {
import net.minecraft.core.component.DataComponentExactPredicate;
//?} elif >=1.20.5 {
/*import net.minecraft.core.component.DataComponentPredicate;
*///?}

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;

public final class VersionCompat {
    private VersionCompat() {}

    //? if >=1.21.11 {
    public static Identifier parseId(String id) {
        return Identifier.tryParse(id);
    }

    public static Identifier parseId(String namespace, String path) {
        return Identifier.fromNamespaceAndPath(namespace, path);
    }
    //?} elif >=1.21 {
    /*public static ResourceLocation parseId(String id) {
        return ResourceLocation.tryParse(id);
    }

    public static ResourceLocation parseId(String namespace, String path) {
        return ResourceLocation.fromNamespaceAndPath(namespace, path);
    }
    *///?} else {
    /*public static ResourceLocation parseId(String id) {
        return ResourceLocation.tryParse(id);
    }

    public static ResourceLocation parseId(String namespace, String path) {
        return new ResourceLocation(namespace, path);
    }
    *///?}

    public static String normalizeId(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        String trimmed = raw.trim().toLowerCase();
        if (!trimmed.contains(":")) {
            trimmed = "minecraft:" + trimmed;
        }
        var parsed = parseId(trimmed);
        return parsed != null ? parsed.toString() : null;
    }

    public static JsonElement encodeItemStack(ItemStack stack, RegistryAccess registryAccess) {
        //? if >=1.20.5 {
        var ops = registryAccess.createSerializationContext(JsonOps.INSTANCE);
        return ItemStack.CODEC.encodeStart(ops, stack)
                .getOrThrow(err -> new IllegalStateException("Failed to encode ItemStack: " + err));
        //?} else {
        /*return ItemStack.CODEC.encodeStart(JsonOps.INSTANCE, stack)
                .getOrThrow(false, err -> RocketTrades.LOGGER.error("Failed to encode ItemStack: {}", err));
        *///?}
    }

    public static Optional<ItemStack> decodeItemStack(JsonElement element, RegistryAccess registryAccess) {
        if (element == null || element.isJsonNull()) {
            return Optional.empty();
        }

        //? if >=1.20.5 {
        var ops = registryAccess.createSerializationContext(JsonOps.INSTANCE);
        DataResult<ItemStack> result = ItemStack.CODEC.parse(ops, element);
        return result.resultOrPartial(err -> RocketTrades.LOGGER.warn("Failed to decode ItemStack {}: {}", element, err));
        //?} else {
        /*JsonElement normalized = normalizeLegacyItemJson(element);
        DataResult<ItemStack> result = ItemStack.CODEC.parse(JsonOps.INSTANCE, normalized);
        return result.resultOrPartial(err -> RocketTrades.LOGGER.warn("Failed to decode ItemStack {}: {}", element, err));
        *///?}
    }

    //? if <1.20.5 {
    /*private static JsonElement normalizeLegacyItemJson(JsonElement element) {
        if (!element.isJsonObject()) {
            return element;
        }
        JsonObject obj = element.getAsJsonObject().deepCopy();
        if (obj.has("count") && !obj.has("Count")) {
            obj.addProperty("Count", obj.get("count").getAsInt());
            obj.remove("count");
        } else if (!obj.has("Count")) {
            obj.addProperty("Count", 1);
        }
        return obj;
    }
    *///?}

    public static Optional<ItemStack> resolveTagItem(String rawTagId, int count, RegistryAccess registryAccess, RandomSource random) {
        String stripped = rawTagId.startsWith("#") ? rawTagId.substring(1) : rawTagId;
        String normalized = normalizeId(stripped);
        if (normalized == null) {
            RocketTrades.LOGGER.warn("Invalid item tag ID: {}", rawTagId);
            return Optional.empty();
        }

        var id = parseId(normalized);
        if (id == null) {
            return Optional.empty();
        }

        TagKey<Item> tagKey = TagKey.create(Registries.ITEM, id);
        Registry<Item> itemRegistry = getRegistry(registryAccess, Registries.ITEM);

        //? if >=1.21.2 {
        Optional<HolderSet.Named<Item>> tagEntries = itemRegistry.get(tagKey);
        //?} else {
        /*Optional<HolderSet.Named<Item>> tagEntries = itemRegistry.getTag(tagKey);
        *///?}

        if (tagEntries.isEmpty() || tagEntries.get().size() == 0) {
            RocketTrades.LOGGER.warn("Item tag #{} is empty or does not exist", normalized);
            return Optional.empty();
        }

        HolderSet.Named<Item> holders = tagEntries.get();
        Holder<Item> chosen = holders.get(random.nextInt(holders.size()));
        int safeCount = Math.max(1, count);
        return Optional.of(new ItemStack(chosen.value(), safeCount));
    }

    public static MerchantOffer createMerchantOffer(ItemStack input, ItemStack output, int maxUses, int xp, float priceMultiplier) {
        //? if >=26.1 {
        ItemCost cost;
        if (input.getComponentsPatch().isEmpty()) {
            cost = new ItemCost(input.getItem(), input.getCount());
        } else {
            cost = new ItemCost(input.typeHolder(), input.getCount(), DataComponentExactPredicate.allOf(input.getComponents()));
        }
        return new MerchantOffer(cost, output.copy(), maxUses, xp, priceMultiplier);
        //?} elif >=1.21.5 {
        /*ItemCost cost;
        if (input.getComponentsPatch().isEmpty()) {
            cost = new ItemCost(input.getItem(), input.getCount());
        } else {
            cost = new ItemCost(input.getItemHolder(), input.getCount(), DataComponentExactPredicate.allOf(input.getComponents()));
        }
        return new MerchantOffer(cost, output.copy(), maxUses, xp, priceMultiplier);
        *///?} elif >=1.20.5 {
        /*ItemCost cost;
        if (input.getComponentsPatch().isEmpty()) {
            cost = new ItemCost(input.getItem(), input.getCount());
        } else {
            cost = new ItemCost(input.getItemHolder(), input.getCount(), DataComponentPredicate.allOf(input.getComponents()));
        }
        return new MerchantOffer(cost, output.copy(), maxUses, xp, priceMultiplier);
        *///?} else {
        /*return new MerchantOffer(input.copy(), output.copy(), maxUses, xp, priceMultiplier);
        *///?}
    }

    public static <T> Registry<T> getRegistry(RegistryAccess registryAccess, ResourceKey<? extends Registry<T>> key) {
        //? if >=1.21.2 {
        return registryAccess.lookupOrThrow(key);
        //?} else {
        /*return registryAccess.registryOrThrow(key);
        *///?}
    }

    public static List<String> getProfessionIds(RegistryAccess registryAccess) {
        Registry<VillagerProfession> registry = getRegistry(registryAccess, Registries.VILLAGER_PROFESSION);
        List<String> result = new ArrayList<>();
        for (var id : registry.keySet()) {
            String str = id.toString();
            if (str.equals("minecraft:none") || str.equals("minecraft:nitwit")) {
                continue;
            }
            result.add(str);
        }
        Collections.sort(result);
        return result;
    }

    public static boolean hasProfession(RegistryAccess registryAccess, String rawProfessionId) {
        String normalized = normalizeId(rawProfessionId);
        if (normalized == null) {
            return false;
        }
        if (normalized.equals("minecraft:none") || normalized.equals("minecraft:nitwit")) {
            return false;
        }
        var id = parseId(normalized);
        if (id == null) {
            return false;
        }
        Registry<VillagerProfession> registry = getRegistry(registryAccess, Registries.VILLAGER_PROFESSION);
        return registry.containsKey(id);
    }

    public static Predicate<CommandSourceStack> commandRequirement() {
        //? if >=1.21.11 {
        return Commands.hasPermission(new PermissionCheck.Require(Permissions.COMMANDS_GAMEMASTER));
        //?} else {
        /*return source -> source.hasPermission(2) || source.getServer().isSingleplayer();
        *///?}
    }

    public static JsonObject createDefaultRocketTradeJson() {
        JsonObject price = new JsonObject();
        price.addProperty("id", "minecraft:emerald");
        //? if >=1.20.5 {
        price.addProperty("count", 1);
        //?} else {
        /*price.addProperty("Count", 1);
        *///?}

        JsonObject sold = new JsonObject();
        sold.addProperty("id", "minecraft:firework_rocket");
        //? if >=1.20.5 {
        sold.addProperty("count", 3);
        JsonObject components = new JsonObject();
        JsonObject fireworks = new JsonObject();
        fireworks.addProperty("flight_duration", 1);
        components.add("minecraft:fireworks", fireworks);
        sold.add("components", components);
        //?} else {
        /*sold.addProperty("Count", 3);
        JsonObject tag = new JsonObject();
        JsonObject fireworks = new JsonObject();
        fireworks.addProperty("Flight", 1);
        tag.add("Fireworks", fireworks);
        sold.add("tag", tag);
        *///?}

        JsonObject trade = new JsonObject();
        trade.addProperty("name", "Rocket Trade");
        trade.addProperty("profession", "minecraft:cartographer");
        trade.addProperty("villagerLevel", 1);
        trade.add("priceItem", price);
        trade.add("soldItem", sold);
        trade.addProperty("maxTrades", 7);
        trade.addProperty("xp", 8);
        trade.addProperty("priceMultiplier", 0.02f);
        return trade;
    }

    //? if >=26.1 {
    public static String getVillagerProfessionId(Villager villager) {
        return villager.getVillagerData().profession().unwrapKey()
                .map(key -> key.identifier().toString())
                .orElse("minecraft:none");
    }
    //?}
}
