package com.futureold.command;

import java.util.List;

import net.minecraft.command.CommandGameMode;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.WrongUsageException;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ChatComponentTranslation;

import com.futureold.spectator.Spectators;

/** /gamemode with 26.3's spectator (and 1.8's 3 and sp): registered under vanilla's name, it takes its place. */
public class GameModeCommand extends CommandGameMode {

    private static boolean isSpectator(String mode) {
        return mode.equalsIgnoreCase("spectator") || mode.equalsIgnoreCase("sp") || mode.equals("3");
    }

    @Override
    public String getCommandUsage(ICommandSender sender) {
        return "futureold.commands.gamemode.usage";
    }

    @Override
    public void processCommand(ICommandSender sender, String[] args) {
        if (args.length == 0 || args.length > 2) {
            throw new WrongUsageException(getCommandUsage(sender));
        }
        if (isSpectator(args[0])) {
            EntityPlayerMP target = target(sender, args);
            Spectators.set(target, true);
            target.addChatMessage(
                new ChatComponentTranslation(
                    "futureold.gameMode.changed",
                    new ChatComponentTranslation("gameMode.spectator")));
            // the other operators are told, and the sender if it is not its own mode
            if (target == sender) {
                func_152374_a(
                    sender,
                    this,
                    1,
                    "commands.gamemode.success.self",
                    new ChatComponentTranslation("gameMode.spectator"));
            } else {
                func_152373_a(
                    sender,
                    this,
                    "commands.gamemode.success.other",
                    target.getCommandSenderName(),
                    new ChatComponentTranslation("gameMode.spectator"));
            }
            return;
        }
        // vanilla's: the game type first (a wrong one throws, the spectator stays), then spectating ends with it
        super.processCommand(sender, args);
        EntityPlayerMP target = target(sender, args);
        if (Spectators.is(target)) {
            Spectators.set(target, false);
        }
    }

    private static EntityPlayerMP target(ICommandSender sender, String[] args) {
        return args.length >= 2 ? getPlayer(sender, args[1]) : getCommandSenderAsPlayer(sender);
    }

    @Override
    @SuppressWarnings("rawtypes")
    public List addTabCompletionOptions(ICommandSender sender, String[] args) {
        if (args.length == 1) {
            return getListOfStringsMatchingLastWord(args, "survival", "creative", "adventure", "spectator");
        }
        return args.length == 2 ? getListOfStringsMatchingLastWord(
            args,
            MinecraftServer.getServer()
                .getAllUsernames())
            : null;
    }
}
