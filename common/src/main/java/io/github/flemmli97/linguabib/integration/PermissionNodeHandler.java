package io.github.flemmli97.linguabib.integration;

import dev.ftb.mods.ftbranks.api.FTBRanksAPI;
import io.github.flemmli97.linguabib.LinguaBib;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.PermissionLevel;
import net.minecraft.server.permissions.Permissions;

/**
 * For now neo impl is not possible as
 * {@link net.minecraft.server.network.ServerGamePacketListenerImpl#parseCommand(String)} does not provide player anymore
 */
public class PermissionNodeHandler {

    public static final Identifier COMMAND_RELOAD = Identifier.fromNamespaceAndPath(LinguaBib.MODID, "command.reload");
    public static final Identifier COMMAND_LANGUAGE = Identifier.fromNamespaceAndPath(LinguaBib.MODID, "lingua_bib.command.language");
    public static final Identifier COMMAND_TRANSLATE = Identifier.fromNamespaceAndPath(LinguaBib.MODID, "command.translate");

    @Deprecated
    public static boolean perm(CommandSourceStack src, String perm) {
        return perm(src, perm, false);
    }

    @Deprecated
    public static boolean perm(CommandSourceStack src, String perm, boolean adminCmd) {
        if (LinguaBib.permissionAPI) {
            if (adminCmd)
                return me.lucko.fabric.api.permissions.v0.Permissions.check(src, perm, PermissionLevel.GAMEMASTERS);
            return me.lucko.fabric.api.permissions.v0.Permissions.check(src, perm, true);
        }
        if (!LinguaBib.ftbRanks || !(src.getEntity() instanceof ServerPlayer player))
            return !adminCmd || src.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER);
        return FTBRanksAPI.getPermissionValue(player, perm).asBoolean().orElse(!adminCmd || player.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER));
    }
}