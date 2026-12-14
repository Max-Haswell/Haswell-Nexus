package ru.haswell.nexus.command;

import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.WrongUsageException;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import ru.haswell.nexus.world.NexusOreReplacementHandler;

/** Operator command for a queued conversion of already-loaded chunks in one dimension. */
public final class ReplaceLoadedOresCommand extends CommandBase {
    private final NexusOreReplacementHandler replacementHandler;

    public ReplaceLoadedOresCommand(NexusOreReplacementHandler replacementHandler) {
        this.replacementHandler = replacementHandler;
    }

    @Override
    public String getCommandName() {
        return "haswellnexus";
    }

    @Override
    public String getCommandUsage(ICommandSender sender) {
        return "commands.haswellnexus.usage";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 2;
    }

    @Override
    public void processCommand(ICommandSender sender, String[] args) throws CommandException {
        if (args.length != 1 || !"replace-loaded".equalsIgnoreCase(args[0])) {
            throw new WrongUsageException(getCommandUsage(sender));
        }

        World world = sender.getEntityWorld();
        if (!(world instanceof WorldServer)) {
            throw new CommandException("commands.haswellnexus.serverOnly");
        }

        replacementHandler.queueLoadedChunks((WorldServer) world, sender);
    }
}
