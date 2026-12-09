package io.github.flemmli97.linguabib.data;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import io.github.flemmli97.linguabib.api.LanguageAPI;
import io.github.flemmli97.linguabib.integration.PermissionNodeHandler;
import net.minecraft.commands.CommandPermissionLevels;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.StringArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.PermissionProviderCheck;

import java.util.function.Predicate;

public class LinguaCommands {

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher, Requirements<CommandSourceStack> requirements) {
        dispatcher.register(Commands.literal("lingua_bib")
                .then(Commands.literal("reload").requires(requirements.check(PermissionNodeHandler.COMMAND_RELOAD, true))
                        .executes(LinguaCommands::reloadConfig))
                .then(Commands.literal("lang").requires(requirements.check(PermissionNodeHandler.COMMAND_LANGUAGE))
                        .executes(LinguaCommands::language))
                .then(Commands.literal("translate").requires(requirements.check(PermissionNodeHandler.COMMAND_TRANSLATE, true))
                        .then(Commands.argument("translation", StringArgument.string())
                                .executes(LinguaCommands::translate))));
    }

    private static int reloadConfig(CommandContext<CommandSourceStack> context) {
        Config.handleConfigFile(null);
        context.getSource().sendSuccess(() -> Component.translatable("lingua_bib.reload"), true);
        return Command.SINGLE_SUCCESS;
    }

    private static int language(CommandContext<CommandSourceStack> context) {
        String language = context.getSource().getEntity() instanceof ServerPlayer player ? LanguageAPI.getPlayerLanguage(player) : LanguageAPI.defaultServerLanguage();
        context.getSource().sendSuccess(() -> Component.translatable("lingua_bib.language", language), true);
        return Command.SINGLE_SUCCESS;
    }

    private static int translate(CommandContext<CommandSourceStack> context) {
        String key = StringArgumentType.getString(context, "translation");
        context.getSource().sendSuccess(() -> Component.translatable("lingua_bib.translate", Component.translatable(key)), true);
        return Command.SINGLE_SUCCESS;
    }

    /**
     * See {@link PermissionNodeHandler}
     * <p>
     * For now only {@link Requirements#VANILLA} is used because of that
     */
    public interface Requirements<T> {

        Requirements<CommandSourceStack> VANILLA = (_, admin) -> admin
                ? Commands.hasPermission(CommandPermissionLevels.LEVEL_GAMEMASTERS) : PermissionProviderCheck.ALWAYS_PASS.cast();

        default Predicate<T> check(Identifier node) {
            return this.check(node, false);
        }

        Predicate<T> check(Identifier node, boolean admin);
    }
}
