package space.qouve.commands.sub;

import io.papermc.paper.command.brigadier.CommandSourceStack;
import org.bukkit.Color;
import org.bukkit.command.CommandSender;
import space.qouve.TerritoryMarker;
import space.qouve.commands.SubCommand;
import space.qouve.core.Claim;

import java.util.Collection;
import java.util.List;

public class ChangeColorSubCommand implements SubCommand {
    private static final List<String> COLOR_SUGGESTIONS =
            List.of("#00E5FF", "#FF3366", "#39FF14", "#FFD700", "#B366FF");

    @Override
    public String name() { return "changeColor"; }

    @Override
    public String usage() { return "<id> <hexColor>"; }

    @Override
    public String permission() { return "territorymarker.command.changecolor"; }

    @Override
    public void execute(CommandSourceStack source, String[] args) {
        CommandSender sender = source.getSender();

        if (args.length != 2) {
            sender.sendRichMessage("<red>Usage: /tm changeColor \\<id> \\<hexColor>");
            return;
        }

        int id;
        try {
            id = Integer.parseInt(args[0]);
        } catch (NumberFormatException e) {
            sender.sendRichMessage("<red>The id must be a number.");
            return;
        }

        String hex = args[1].startsWith("#") ? args[1].substring(1) : args[1];
        if (!hex.matches("[0-9a-fA-F]{6}")) {
            sender.sendRichMessage("<red>Invalid color. Use the format #RRGGBB.");
            return;
        }

        Claim claim = TerritoryMarker.claims.stream()
                .filter(c -> c.getId() == id)
                .findFirst()
                .orElse(null);
        if (claim == null) {
            sender.sendRichMessage("<red>There is no claim with id " + id + ".");
            return;
        }

        claim.setColor(Color.fromRGB(Integer.parseInt(hex, 16)));
        claim.sync();
        claim.getBehaviors().forEach(behavior -> behavior.onClaimChange(claim));

        sender.sendRichMessage("<green>Color of claim #" + id + " changed to <#" + hex + ">#"
                + hex.toUpperCase() + "<green>.");
    }

    @Override
    public Collection<String> suggest(CommandSourceStack source, String[] args) {
        if (args.length > 2) return List.of();

        if (args.length == 2) {
            String prefix = args[1].toUpperCase();
            return COLOR_SUGGESTIONS.stream()
                    .filter(color -> color.startsWith(prefix))
                    .toList();
        }

        String prefix = args.length == 0 ? "" : args[0];
        return TerritoryMarker.claims.stream()
                .map(claim -> String.valueOf(claim.getId()))
                .filter(claimId -> claimId.startsWith(prefix))
                .toList();
    }
}