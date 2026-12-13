package games.luminance.rockettrades;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import games.luminance.rockettrades.compat.VersionCompat;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

import java.util.List;

public final class RocketTradesCommands {
    private RocketTradesCommands() {}

    private static final SuggestionProvider<CommandSourceStack> NAME_SUGGESTIONS = (context, builder) -> {
        String remaining = builder.getRemaining().toLowerCase();
        for (String name : RocketTrades.getNameList()) {
            if (name.toLowerCase().startsWith(remaining)) {
                builder.suggest(name);
            }
        }
        return builder.buildFuture();
    };

    private static final SuggestionProvider<CommandSourceStack> NAME_SUGGESTIONS_QUOTED = (context, builder) -> {
        String remaining = builder.getRemaining().toLowerCase();
        for (String name : RocketTrades.getNameList()) {
            if (name.toLowerCase().startsWith(remaining)) {
                builder.suggest(StringArgumentType.escapeIfRequired(name));
            }
        }
        return builder.buildFuture();
    };

    private static final SuggestionProvider<CommandSourceStack> PROFESSION_SUGGESTIONS = (context, builder) -> {
        String remaining = builder.getRemaining().toLowerCase();
        List<String> professions = VersionCompat.getProfessionIds(context.getSource().getServer().registryAccess());
        for (String professionId : professions) {
            if (professionId.toLowerCase().contains(remaining)) {
                builder.suggest(StringArgumentType.escapeIfRequired(professionId));
            }
        }
        return builder.buildFuture();
    };

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("addTrade")
                .requires(source -> VersionCompat.hasCommandPermission(source) && source.isPlayer())
                .then(Commands.argument("name", StringArgumentType.string())
                        .suggests(NAME_SUGGESTIONS_QUOTED)
                        .then(Commands.argument("villagerLevel", IntegerArgumentType.integer(1, 5))
                                .then(Commands.argument("villagerProfession", StringArgumentType.string())
                                        .suggests(PROFESSION_SUGGESTIONS)
                                        .executes(context -> executeAddTrade(context, 8, 8, 0.02f))
                                        .then(Commands.argument("maxTrades", IntegerArgumentType.integer(1))
                                                .then(Commands.argument("xp", IntegerArgumentType.integer(0))
                                                        .then(Commands.argument("priceMultiplier", FloatArgumentType.floatArg(0.0f))
                                                                .executes(context -> executeAddTrade(
                                                                        context,
                                                                        IntegerArgumentType.getInteger(context, "maxTrades"),
                                                                        IntegerArgumentType.getInteger(context, "xp"),
                                                                        FloatArgumentType.getFloat(context, "priceMultiplier")
                                                                )))))))));

        dispatcher.register(Commands.literal("removeTrade")
                .requires(VersionCompat::hasCommandPermission)
                .then(Commands.argument("name", StringArgumentType.greedyString())
                        .suggests(NAME_SUGGESTIONS)
                        .executes(context -> {
                            String name = StringArgumentType.getString(context, "name");
                            if (RocketTrades.removeTrade(name)) {
                                context.getSource().sendSystemMessage(
                                        Component.literal("Trade \"" + name + "\" successfully deleted.").withStyle(ChatFormatting.GREEN)
                                );
                                sendApplyNote(context);
                                return 1;
                            } else {
                                context.getSource().sendSystemMessage(
                                        Component.literal("Error: Unknown trade: " + name).withStyle(ChatFormatting.RED)
                                );
                                return 0;
                            }
                        })));

        dispatcher.register(Commands.literal("listTrades")
                .requires(VersionCompat::hasCommandPermission)
                .executes(context -> {
                    List<String> names = RocketTrades.getNameList();
                    if (names.isEmpty()) {
                        context.getSource().sendSystemMessage(Component.literal("There are no trades."));
                    } else {
                        context.getSource().sendSystemMessage(Component.literal(String.join("\n", names)));
                    }
                    return 1;
                }));

        dispatcher.register(Commands.literal("reloadTrades")
                .requires(VersionCompat::hasCommandPermission)
                .executes(context -> {
                    int count = RocketTrades.reloadTrades();
                    context.getSource().sendSystemMessage(
                            Component.literal("Reloaded " + count + " trade(s) from trades.json.").withStyle(ChatFormatting.GREEN)
                    );
                    sendApplyNote(context);
                    return 1;
                }));
    }

    private static int executeAddTrade(CommandContext<CommandSourceStack> context, int maxTrades, int xp, float priceMultiplier) {
        String name = StringArgumentType.getString(context, "name");
        int villagerLevel = IntegerArgumentType.getInteger(context, "villagerLevel");
        String rawProfession = StringArgumentType.getString(context, "villagerProfession");

        if (!VersionCompat.hasProfession(context.getSource().getServer().registryAccess(), rawProfession)) {
            context.getSource().sendSystemMessage(
                    Component.literal("Error: Invalid villager profession \"" + rawProfession + "\".").withStyle(ChatFormatting.RED)
            );
            return 0;
        }

        ServerPlayer player = context.getSource().getPlayer();
        if (player == null) {
            context.getSource().sendSystemMessage(
                    Component.literal("Error: This command must be run by a player.").withStyle(ChatFormatting.RED)
            );
            return 0;
        }

        ItemStack inputItem = player.getOffhandItem();
        ItemStack outputItem = player.getMainHandItem();

        if (inputItem.isEmpty()) {
            player.sendSystemMessage(
                    Component.literal("Error: Hold the price (input) item in your offhand.").withStyle(ChatFormatting.RED)
            );
            return 0;
        }
        if (outputItem.isEmpty()) {
            player.sendSystemMessage(
                    Component.literal("Error: Hold the sold (output) item in your main hand.").withStyle(ChatFormatting.RED)
            );
            return 0;
        }

        String professionId = VersionCompat.normalizeId(rawProfession);
        RocketTrade trade = RocketTrade.fromStacks(
                name,
                professionId,
                villagerLevel,
                inputItem,
                outputItem,
                maxTrades,
                xp,
                priceMultiplier,
                context.getSource().getServer().registryAccess()
        );
        RocketTrades.addTrade(trade);

        context.getSource().sendSystemMessage(
                Component.literal("Trade \"" + name + "\" saved for " + professionId + " (level " + villagerLevel + ").").withStyle(ChatFormatting.GREEN)
        );
        sendApplyNote(context);
        return 1;
    }

    private static void sendApplyNote(CommandContext<CommandSourceStack> context) {
        //? if >=26.1 {
        context.getSource().sendSystemMessage(
                Component.literal("NOTE: Changes apply immediately to newly generated or leveling villagers.").withStyle(ChatFormatting.YELLOW)
        );
        //?} else {
        /*context.getSource().sendSystemMessage(
                Component.literal("NOTE: Existing worlds may require a restart for villager trade tables to refresh.").withStyle(ChatFormatting.YELLOW)
        );
        *///?}
    }
}
