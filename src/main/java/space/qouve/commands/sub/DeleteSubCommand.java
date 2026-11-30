package space.qouve.commands.sub;

import io.papermc.paper.command.brigadier.CommandSourceStack;
import org.bukkit.command.CommandSender;
import space.qouve.TerritoryMarker;
import space.qouve.commands.SubCommand;
import space.qouve.core.Claim;

import java.util.Collection;
import java.util.List;

public class DeleteSubCommand implements SubCommand {
    @Override
    public String name() { return "delete"; }

    @Override
    public String usage() { return "<id>"; }

    @Override
    public String permission() { return "territorymarker.command.delete"; }

    @Override
    public void execute(CommandSourceStack source, String[] args) {
        CommandSender sender = source.getSender();

        if (args.length != 1) {
            sender.sendRichMessage("<red>Usage: /tm delete \\<id>");
            return;
        }

        int id;
        try {
            id = Integer.parseInt(args[0]);
        } catch (NumberFormatException e) {
            sender.sendRichMessage("<red>The id must be a number.");
            return;
        }

        Claim claim = TerritoryMarker.claims.get(id);
        if (claim == null) {
            sender.sendRichMessage("<red>There is no claim with id " + id + ".");
            return;
        }

        claim.getBehaviors().forEach(behavior -> behavior.onBehaviorDisable(claim));
        TerritoryMarker.claims.remove(claim);

        sender.sendRichMessage("<green>Claim #" + id + " deleted.");
    }

    @Override
    public Collection<String> suggest(CommandSourceStack source, String[] args) {
        if (args.length > 1) return List.of();
        String prefix = args.length == 0 ? "" : args[0];
        return TerritoryMarker.claims.stream()
                .map(claim -> String.valueOf(claim.getId()))
                .filter(id -> id.startsWith(prefix))
                .toList();
    }
}