package games.luminance.rockettrades;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import games.luminance.rockettrades.compat.VersionCompat;
import games.luminance.rockettrades.platform.PlatformHelper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;

public final class RocketTrades {
    public static final String MOD_ID = "rockettrades";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final List<RocketTrade> TRADES = new CopyOnWriteArrayList<>();

    private static PlatformHelper platform;
    private static Path tradesFilePath;

    private RocketTrades() {}

    public static void init(PlatformHelper platformHelper) {
        platform = platformHelper;
        Path configDir = platform.getConfigDir().resolve(MOD_ID);
        tradesFilePath = configDir.resolve("trades.json");

        ensureTradeFileExists(configDir);
        reloadTrades();
        LOGGER.info("RocketTrades initialized on {} ({} trades loaded)", platform.getLoaderName(), TRADES.size());
    }

    public static PlatformHelper getPlatform() {
        return platform;
    }

    private static void ensureTradeFileExists(Path configDir) {
        try {
            Files.createDirectories(configDir);
            if (!Files.exists(tradesFilePath)) {
                JsonArray defaults = new JsonArray();
                defaults.add(VersionCompat.createDefaultRocketTradeJson());
                Files.writeString(tradesFilePath, GSON.toJson(defaults), StandardCharsets.UTF_8);
                LOGGER.info("Created default trades.json at {}", tradesFilePath);
            }
        } catch (IOException e) {
            LOGGER.error("Failed to create default trades.json at {}", tradesFilePath, e);
        }
    }

    public static synchronized int reloadTrades() {
        if (tradesFilePath == null) {
            return 0;
        }
        ensureTradeFileExists(tradesFilePath.getParent());

        TRADES.clear();
        try {
            String content = Files.readString(tradesFilePath, StandardCharsets.UTF_8).trim();
            if (content.isEmpty()) {
                return 0;
            }
            JsonElement parsed = JsonParser.parseString(content);
            if (!parsed.isJsonArray()) {
                LOGGER.error("trades.json must be a JSON array!");
                return 0;
            }
            for (JsonElement element : parsed.getAsJsonArray()) {
                RocketTrade.fromJson(element).ifPresent(TRADES::add);
            }
        } catch (Exception e) {
            LOGGER.error("Failed to load trades from {}", tradesFilePath, e);
        }
        return TRADES.size();
    }

    public static synchronized void save() {
        if (tradesFilePath == null) {
            return;
        }
        try {
            Files.createDirectories(tradesFilePath.getParent());
            JsonArray array = new JsonArray();
            for (RocketTrade trade : TRADES) {
                array.add(trade.toJson());
            }
            Files.writeString(tradesFilePath, GSON.toJson(array), StandardCharsets.UTF_8);
        } catch (IOException e) {
            LOGGER.error("Failed to save trades to {}", tradesFilePath, e);
        }
    }

    public static synchronized void addTrade(RocketTrade trade) {
        TRADES.removeIf(existing -> Objects.equals(existing.getName(), trade.getName()));
        TRADES.add(trade);
        save();
        LOGGER.info("Saved trade '{}' for {} (level {})", trade.getName(), trade.getProfessionId(), trade.getVillagerLevel());
    }

    public static synchronized boolean removeTrade(String name) {
        boolean removed = TRADES.removeIf(existing -> Objects.equals(existing.getName(), name));
        if (removed) {
            save();
            LOGGER.info("Removed trade '{}'", name);
        }
        return removed;
    }

    public static boolean exists(String name) {
        for (RocketTrade trade : TRADES) {
            if (Objects.equals(trade.getName(), name)) {
                return true;
            }
        }
        return false;
    }

    public static List<String> getNameList() {
        List<String> names = new ArrayList<>(TRADES.size());
        for (RocketTrade trade : TRADES) {
            names.add(trade.getName());
        }
        return names;
    }

    public static List<RocketTrade> getAllTrades() {
        return Collections.unmodifiableList(TRADES);
    }

    public static List<RocketTrade> getTradesFor(String professionId, int level) {
        List<RocketTrade> matching = new ArrayList<>();
        for (RocketTrade trade : TRADES) {
            if (trade.matches(professionId, level)) {
                matching.add(trade);
            }
        }
        return matching;
    }
}
