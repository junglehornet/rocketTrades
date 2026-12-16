package games.luminance.rockettrades;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.ArgumentType;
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

//? if >=26.4 {
import net.minecraft.commands.arguments.FloatArgument;
import net.minecraft.commands.arguments.IntegerArgument;
import net.minecraft.commands.arguments.StringArgument;
import net.minecraft.commands.suggestions.ServerOnlyCustomSuggestion;
//?} else {
/*import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
*///?}

import java.util.List;

public final class RocketTradesCommands {
    private RocketTradesCommands() {}

    //? if >=26.4 {
    private static final SuggestionProvider<CommandSourceStack> NAME_SUGGESTIONS =
            ((ServerOnlyCustomSuggestion) (server, context, builder) -> {
                String remaining = builder.getRemaining().toLowerCase();
                for (String name : RocketTrades.getNameList()) {
                    if (name.toLowerCase().startsWith(remaining)) {
                        builder.suggest(name);
                    }
                }
                return builder.buildFuture();
            }).toBrigadier();

    private static final SuggestionProvider<CommandSourceStack> NAME_SUGGESTIONS_QUOTED =
            ((ServerOnlyCustomSuggestion) (server, context, builder) -> {
                String remaining = builder.getRemaining().toLowerCase();
                for (String name : RocketTrades.getNameList()) {
                    if (name.toLowerCase().startsWith(remaining)) {
                        builder.suggest(StringArgumentType.escapeIfRequired(name));
                    }
                }
                return builder.buildFuture();
            }).toBrigadier();

    private static final SuggestionProvider<CommandSourceStack> PROFESSION_SUGGESTIONS =
            ((ServerOnlyCustomSuggestion) (server, context, builder) -> {
                String remaining = builder.getRemaining().toLowerCase();
                List<String> professions = VersionCompat.getProfessionIds(server.registryAccess());
                for (String professionId : professions) {
                    if (professionId.toLowerCase().contains(remaining)) {
                        builder.suggest(StringArgumentType.escapeIfRequired(professionId));
                    }
                }
                return builder.buildFuture();
            }).toBrigadier();
    //?} else {
    /*private static final SuggestionProvider<CommandSourceStack> NAME_SUGGESTIONS = (context, builder) -> {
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
    *///?}

    private static ArgumentType<String> stringArg() {
        //? if >=26.4 {
        return StringArgument.string();
        //?} else {
        /*return StringArgumentType.string();
        *///?}
    }

    private static ArgumentType<String> greedyStringArg() {
        //? if >=26.4 {
        return StringArgument.greedyString();
        //?} else {
        /*return StringArgumentType.greedyString();
        *///?}
    }

    private static ArgumentType<Integer> intArg(int min) {
        //? if >=26.4 {
        return IntegerArgument.integer(min);
        //?} else {
        /*return IntegerArgumentType.integer(min);
        *///?}
    }

    private static ArgumentType<Integer> intArg(int min, int max) {
        //? if >=26.4 {
        return IntegerArgument.integer(min, max);
        //?} else {
        /*return IntegerArgumentType.integer(min, max);
        *///?}
    }

    private static ArgumentType<Float> floatArg(float min) {
        //? if >=26.4 {
        return FloatArgument.floatArg(min);
        //?} else {
        /*return FloatArgumentType.floatArg(min);
        *///?}
    }

    private static String getStringArg(CommandContext<CommandSourceStack> ctx, String name) {
        //? if >=26.4 {
        return StringArgument.getString(ctx, name);
        //?} else {
        /*return StringArgumentType.getString(ctx, name);
        *///?}
    }

    private static int getIntArg(CommandContext<CommandSourceStack> ctx, String name) {
        //? if >=26.4 {
        return IntegerArgument.getInteger(ctx, name);
        //?} else {
        /*return IntegerArgumentType.getInteger(ctx, name);
        *///?}
    }

    private static float getFloatArg(CommandContext<CommandSourceStack> ctx, String name) {
        //? if >=26.4 {
        return FloatArgument.getFloat(ctx, name);
        //?} else {
        /*return FloatArgumentType.getFloat(ctx, name);
        *///?}
    }

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("addTrade")
                .requires(VersionCompat.commandRequirement())
                .then(Commands.argument("name", stringArg())
                        .suggests(NAME_SUGGESTIONS_QUOTED)
                        .then(Commands.argument("villagerLevel", intArg(1, 5))
                                .then(Commands.argument("villagerProfession", stringArg())
                                        .suggests(PROFESSION_SUGGESTIONS)
                                        .executes(context -> executeAddTrade(context, 8, 8, 0.02f))
                                        .then(Commands.argument("maxTrades", intArg(1))
                                                .then(Commands.argument("xp", intArg(0))
                                                        .then(Commands.argument("priceMultiplier", floatArg(0.0f))
                                                                .executes(context -> executeAddTrade(
                                                                        context,
                                                                        getIntArg(context, "maxTrades"),
                                                                        getIntArg(context, "xp"),
                                                                        getFloatArg(context, "priceMultiplier")
                                                                )))))))));

        dispatcher.register(Commands.literal("removeTrade")
                .requires(VersionCompat.commandRequirement())
                .then(Commands.argument("name", greedyStringArg())
                        .suggests(NAME_SUGGESTIONS)
                        .executes(context -> {
                            String name = getStringArg(context, "name");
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
                .requires(VersionCompat.commandRequirement())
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
                .requires(VersionCompat.commandRequirement())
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
        String name = getStringArg(context, "name");
        int villagerLevel = getIntArg(context, "villagerLevel");
        String rawProfession = getStringArg(context, "villagerProfession");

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
