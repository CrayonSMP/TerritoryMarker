package space.qouve.commands.sub;

import io.papermc.paper.command.brigadier.CommandSourceStack;
import org.bukkit.command.CommandSender;
import space.qouve.TerritoryMarker;
import space.qouve.commands.SubCommand;
import space.qouve.services.GriefTimeScheduler;

import java.util.Collection;
import java.util.List;

public class GriefSubCommand implements SubCommand {
    private static final List<String> OPTIONS = List.of("on", "off", "reset");

    @Override
    public String name() { return "grief"; }

    @Override
    public String usage() { return "<on|off|reset>"; }

    @Override
    public String permission() { return "territorymarker.command.grief"; }

    @Override
    public void execute(CommandSourceStack source, String[] args) {
        CommandSender sender = source.getSender();

        if (args.length != 1) {
            sender.sendRichMessage("<red>Usage: /tm grief \\<on|off|reset>");
            return;
        }

        // Ggf. an euren Getter anpassen
        GriefTimeScheduler scheduler = TerritoryMarker.getInstance().getGriefTimeScheduler();

        switch (args[0].toLowerCase()) {
            case "on" -> {
                scheduler.overrideActive();
                sender.sendRichMessage("<green>Grief time is now <red>forced ON<green>.");
            }
            case "off" -> {
                scheduler.overrideInactive();
                sender.sendRichMessage("<green>Grief time is now <yellow>forced OFF<green>.");
            }
            case "reset" -> {
                scheduler.reset();
                sender.sendRichMessage("<green>Override removed. Grief time follows the schedule again.");
            }
            default -> sender.sendRichMessage("<red>Usage: /tm grief \\<on|off|reset>");
        }
    }

    @Override
    public Collection<String> suggest(CommandSourceStack source, String[] args) {
        if (args.length > 1) return List.of();
        String prefix = args.length == 0 ? "" : args[0].toLowerCase();
        return OPTIONS.stream().filter(o -> o.startsWith(prefix)).toList();
    }
}