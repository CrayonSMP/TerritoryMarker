package space.qouve.commands.sub;

import io.papermc.paper.command.brigadier.CommandSourceStack;
import org.bukkit.command.CommandSender;
import space.qouve.TerritoryMarker;
import space.qouve.commands.SubCommand;
import space.qouve.config.Messages;
import space.qouve.services.GriefTimeScheduler;

import java.util.Collection;
import java.util.List;

public class GriefSubCommand implements SubCommand {
    private static final List<String> OPTIONS = List.of("on", "off", "reset", "status");

    @Override
    public String name() { return "grief"; }

    @Override
    public String usage() { return "<on|off|reset|status>"; }

    @Override
    public String permission() { return "territorymarker.command.grief"; }

    @Override
    public void execute(CommandSourceStack source, String[] args) {
        CommandSender sender = source.getSender();

        if (args.length != 1) {
            sendUsage(sender);
            return;
        }

        GriefTimeScheduler scheduler = TerritoryMarker.getInstance().getGriefTimeScheduler();

        switch (args[0].toLowerCase()) {
            case "on" -> {
                scheduler.overrideActive();
                Messages.send(sender, "grief-forced-on");
            }
            case "off" -> {
                scheduler.overrideInactive();
                Messages.send(sender, "grief-forced-off");
            }
            case "reset" -> {
                scheduler.reset();
                Messages.send(sender, "grief-reset");
            }
            case "status" -> Messages.send(sender, "grief-status",
                    Messages.markup("state", Messages.raw(scheduler.isActive() ? "state-active" : "state-inactive")),
                    Messages.markup("override", Messages.raw(scheduler.isOverrided() ? "override-on" : "override-off")));
            default -> sendUsage(sender);
        }
    }

    @Override
    public Collection<String> suggest(CommandSourceStack source, String[] args) {
        if (args.length > 1) return List.of();
        String prefix = args.length == 0 ? "" : args[0].toLowerCase();
        return OPTIONS.stream().filter(o -> o.startsWith(prefix)).toList();
    }
}