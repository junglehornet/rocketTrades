package games.luminance.rockettrades;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import games.luminance.rockettrades.compat.VersionCompat;
import net.minecraft.core.RegistryAccess;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.trading.MerchantOffer;

import java.util.Optional;

public class RocketTrade {
    private final String name;
    private final String professionId;
    private final int villagerLevel;
    private final JsonElement priceItemJson;
    private final JsonElement soldItemJson;
    private final int maxTrades;
    private final int xp;
    private final float priceMultiplier;

    public RocketTrade(
            String name,
            String professionId,
            int villagerLevel,
            JsonElement priceItemJson,
            JsonElement soldItemJson,
            int maxTrades,
            int xp,
            float priceMultiplier
    ) {
        this.name = name;
        this.professionId = VersionCompat.normalizeId(professionId);
        this.villagerLevel = Math.max(1, Math.min(5, villagerLevel));
        this.priceItemJson = priceItemJson.deepCopy();
        this.soldItemJson = soldItemJson.deepCopy();
        this.maxTrades = Math.max(1, maxTrades);
        this.xp = Math.max(0, xp);
        this.priceMultiplier = Math.max(0.0f, priceMultiplier);
    }

    public static RocketTrade fromStacks(
            String name,
            String professionId,
            int villagerLevel,
            ItemStack inputItem,
            ItemStack outputItem,
            int maxTrades,
            int xp,
            float priceMultiplier,
            RegistryAccess registryAccess
    ) {
        JsonElement priceJson = VersionCompat.encodeItemStack(inputItem.copy(), registryAccess);
        JsonElement soldJson = VersionCompat.encodeItemStack(outputItem.copy(), registryAccess);
        return new RocketTrade(name, professionId, villagerLevel, priceJson, soldJson, maxTrades, xp, priceMultiplier);
    }

    public String getName() {
        return this.name;
    }

    public String getProfessionId() {
        return this.professionId;
    }

    public int getVillagerLevel() {
        return this.villagerLevel;
    }

    public boolean matches(String professionId, int level) {
        return this.villagerLevel == level && this.professionId != null && this.professionId.equals(professionId);
    }

    public Optional<MerchantOffer> createOffer(RegistryAccess registryAccess, RandomSource random) {
        Optional<ItemStack> inputOpt = VersionCompat.decodeItemStack(this.priceItemJson, registryAccess);
        if (inputOpt.isEmpty() || inputOpt.get().isEmpty()) {
            RocketTrades.LOGGER.warn("Skipping trade '{}': could not resolve priceItem {}", this.name, this.priceItemJson);
            return Optional.empty();
        }

        Optional<ItemStack> outputOpt = resolveSoldItem(registryAccess, random);
        if (outputOpt.isEmpty() || outputOpt.get().isEmpty()) {
            RocketTrades.LOGGER.warn("Skipping trade '{}': could not resolve soldItem {}", this.name, this.soldItemJson);
            return Optional.empty();
        }

        return Optional.of(VersionCompat.createMerchantOffer(
                inputOpt.get(),
                outputOpt.get(),
                this.maxTrades,
                this.xp,
                this.priceMultiplier
        ));
    }

    private Optional<ItemStack> resolveSoldItem(RegistryAccess registryAccess, RandomSource random) {
        // Support direct tag string: "soldItem": "#minecraft:music_discs"
        if (this.soldItemJson.isJsonPrimitive() && this.soldItemJson.getAsJsonPrimitive().isString()) {
            String value = this.soldItemJson.getAsString().trim();
            if (value.startsWith("#")) {
                return VersionCompat.resolveTagItem(value, 1, registryAccess, random);
            }
            // Also allow plain item ID shorthand like "minecraft:diamond"
            JsonObject obj = new JsonObject();
            obj.addProperty("id", value);
            obj.addProperty("count", 1);
            return VersionCompat.decodeItemStack(obj, registryAccess);
        }

        // Support tag object: { "tag": "#minecraft:music_discs", "count": 1 }
        // or { "id": "#minecraft:music_discs", "count": 1 }
        if (this.soldItemJson.isJsonObject()) {
            JsonObject obj = this.soldItemJson.getAsJsonObject();
            int count = 1;
            if (obj.has("count") && obj.get("count").isJsonPrimitive()) {
                count = obj.get("count").getAsInt();
            } else if (obj.has("Count") && obj.get("Count").isJsonPrimitive()) {
                count = obj.get("Count").getAsInt();
            }

            if (obj.has("tag") && obj.get("tag").isJsonPrimitive() && obj.get("tag").getAsJsonPrimitive().isString()) {
                return VersionCompat.resolveTagItem(obj.get("tag").getAsString().trim(), count, registryAccess, random);
            }

            if (obj.has("id") && obj.get("id").isJsonPrimitive() && obj.get("id").getAsJsonPrimitive().isString()) {
                String idStr = obj.get("id").getAsString().trim();
                if (idStr.startsWith("#")) {
                    return VersionCompat.resolveTagItem(idStr, count, registryAccess, random);
                }
            }
        }

        return VersionCompat.decodeItemStack(this.soldItemJson, registryAccess);
    }

    public JsonObject toJson() {
        JsonObject json = new JsonObject();
        json.addProperty("name", this.name);
        json.addProperty("profession", this.professionId);
        json.addProperty("villagerLevel", this.villagerLevel);
        json.add("priceItem", this.priceItemJson.deepCopy());
        json.add("soldItem", this.soldItemJson.deepCopy());
        json.addProperty("maxTrades", this.maxTrades);
        json.addProperty("xp", this.xp);
        json.addProperty("priceMultiplier", this.priceMultiplier);
        return json;
    }

    public static Optional<RocketTrade> fromJson(JsonElement element) {
        if (element == null || !element.isJsonObject()) {
            return Optional.empty();
        }
        JsonObject json = element.getAsJsonObject();
        try {
            if (!json.has("name") || !json.has("profession") || !json.has("priceItem") || !json.has("soldItem")) {
                RocketTrades.LOGGER.warn("Skipping malformed trade entry (missing required fields): {}", json);
                return Optional.empty();
            }

            String name = json.get("name").getAsString();
            String professionId = parseProfessionId(json.get("profession"));
            if (professionId == null) {
                RocketTrades.LOGGER.warn("Skipping trade '{}': invalid profession {}", name, json.get("profession"));
                return Optional.empty();
            }

            int villagerLevel = json.has("villagerLevel") ? json.get("villagerLevel").getAsInt() : 1;
            int maxTrades = json.has("maxTrades") ? json.get("maxTrades").getAsInt() : 8;
            int xp = json.has("xp") ? json.get("xp").getAsInt() : 8;
            float priceMultiplier = json.has("priceMultiplier") ? json.get("priceMultiplier").getAsFloat() : 0.02f;

            return Optional.of(new RocketTrade(
                    name,
                    professionId,
                    villagerLevel,
                    json.get("priceItem"),
                    json.get("soldItem"),
                    maxTrades,
                    xp,
                    priceMultiplier
            ));
        } catch (Exception e) {
            RocketTrades.LOGGER.warn("Failed to parse trade entry {}: {}", json, e.getMessage());
            return Optional.empty();
        }
    }

    private static String parseProfessionId(JsonElement professionElement) {
        if (professionElement == null || professionElement.isJsonNull()) {
            return null;
        }
        // New clean format: "minecraft:cartographer" or "mymod:beekeeper"
        if (professionElement.isJsonPrimitive() && professionElement.getAsJsonPrimitive().isString()) {
            return VersionCompat.normalizeId(professionElement.getAsString());
        }
        // Legacy v2.0.1 format: { "registry": {...}, "location": { "namespace": "...", "path": "..." } }
        if (professionElement.isJsonObject()) {
            JsonObject obj = professionElement.getAsJsonObject();
            JsonObject loc = obj.has("location") && obj.get("location").isJsonObject()
                    ? obj.getAsJsonObject("location")
                    : obj;
            if (loc.has("namespace") && loc.has("path")) {
                return VersionCompat.normalizeId(loc.get("namespace").getAsString() + ":" + loc.get("path").getAsString());
            }
        }
        return null;
    }
}
