package space.qouve.commands.sub;

import io.papermc.paper.command.brigadier.CommandSourceStack;
import org.bukkit.Color;
import org.bukkit.command.CommandSender;
import space.qouve.TerritoryMarker;
import space.qouve.commands.SubCommand;
import space.qouve.config.Messages;
import space.qouve.config.Settings;
import space.qouve.core.Claim;

import java.util.Collection;
import java.util.List;

public class ChangeColorSubCommand implements SubCommand {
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
            sendUsage(sender);
            return;
        }

        int id;
        try {
            id = Integer.parseInt(args[0]);
        } catch (NumberFormatException e) {
            Messages.send(sender, "invalid-number", Messages.text("value", args[0]));
            return;
        }

        String hex = args[1].startsWith("#") ? args[1].substring(1) : args[1];
        if (!hex.matches("[0-9a-fA-F]{6}")) {
            Messages.send(sender, "color-invalid");
            return;
        }

        Claim claim = TerritoryMarker.claims.stream()
                .filter(c -> c.getId() == id)
                .findFirst()
                .orElse(null);
        if (claim == null) {
            Messages.send(sender, "unknown-claim", Messages.text("id", id));
            return;
        }

        claim.setColor(Color.fromRGB(Integer.parseInt(hex, 16)));
        claim.sync();
        claim.getBehaviors().forEach(behavior -> behavior.onClaimChange(claim));

        Messages.send(sender, "color-changed",
                Messages.text("id", id),
                Messages.markup("tint", "<#" + hex + ">"),
                Messages.text("hex", "#" + hex.toUpperCase()));
    }

    @Override
    public Collection<String> suggest(CommandSourceStack source, String[] args) {
        if (args.length > 2) return List.of();

        if (args.length == 2) {
            String prefix = args[1].toUpperCase();
            return Settings.colorSuggestions().stream()
                    .filter(color -> color.toUpperCase().startsWith(prefix))
                    .toList();
        }

        String prefix = args.length == 0 ? "" : args[0];
        return TerritoryMarker.claims.stream()
                .map(claim -> String.valueOf(claim.getId()))
                .filter(claimId -> claimId.startsWith(prefix))
                .toList();
    }
}