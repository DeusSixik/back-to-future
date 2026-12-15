package com.futureold.command;

import java.util.Arrays;
import java.util.List;

import net.minecraft.command.CommandBase;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.WrongUsageException;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ChatComponentTranslation;

import com.futureold.spectator.Spectators;

/** {@code /spectator [player] [on|off]}: spectator mode on or off, the game type kept (not 26.3's). */
public class SpectatorCommand extends CommandBase {

    @Override
    public String getCommandName() {
        return "spectator";
    }

    @Override
    @SuppressWarnings("rawtypes")
    public List getCommandAliases() {
        return Arrays.asList("spec", "gm3");
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 2;
    }

    @Override
    public String getCommandUsage(ICommandSender sender) {
        return "futureold.commands.spectator.usage";
    }

    @Override
    public void processCommand(ICommandSender sender, String[] args) {
        if (args.length > 2) {
            throw new WrongUsageException(getCommandUsage(sender));
        }
        EntityPlayerMP target = args.length >= 1 ? getPlayer(sender, args[0]) : getCommandSenderAsPlayer(sender);
        boolean enable = !Spectators.is(target);
        if (args.length == 2) {
            enable = args[1].equalsIgnoreCase("on");
            if (!enable && !args[1].equalsIgnoreCase("off")) {
                throw new WrongUsageException(getCommandUsage(sender));
            }
        }
        Spectators.set(target, enable);
        String state = "futureold.commands.spectator." + (enable ? "enabled" : "disabled");
        target.addChatMessage(new ChatComponentTranslation(state));
        if (target != sender) {
            sender.addChatMessage(new ChatComponentTranslation(state + ".other", target.getCommandSenderName()));
        }
    }

    @Override
    @SuppressWarnings("rawtypes")
    public List addTabCompletionOptions(ICommandSender sender, String[] args) {
        if (args.length == 1) {
            return getListOfStringsMatchingLastWord(
                args,
                MinecraftServer.getServer()
                    .getAllUsernames());
        }
        return args.length == 2 ? getListOfStringsMatchingLastWord(args, "on", "off") : null;
    }

    @Override
    public boolean isUsernameIndex(String[] args, int index) {
        return index == 0;
    }
}
