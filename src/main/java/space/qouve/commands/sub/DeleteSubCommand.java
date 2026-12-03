package space.qouve.commands.sub;

import io.papermc.paper.command.brigadier.CommandSourceStack;
import org.bukkit.command.CommandSender;
import space.qouve.TerritoryMarker;
import space.qouve.commands.SubCommand;
import space.qouve.config.Messages;
import space.qouve.services.ClaimService;
import space.qouve.core.Claim;

import java.util.Collection;
import java.util.List;

public class DeleteSubCommand implements SubCommand {
    private final ClaimService claimService;

    public DeleteSubCommand(ClaimService claimService) {
        this.claimService = claimService;
    }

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
            sendUsage(sender);
            return;
        }

        try {
            Integer.parseInt(args[0]);
        } catch (NumberFormatException e) {
            Messages.send(sender, "invalid-number", Messages.text("value", args[0]));
            return;
        }

        Claim claim = claimService.findById(args[0]).orElse(null);
        if (claim == null) {
            Messages.send(sender, "unknown-claim", Messages.text("id", args[0]));
            return;
        }

        claim.getBehaviors().forEach(behavior -> behavior.onBehaviorDisable(claim));
        TerritoryMarker.claims.remove(claim);

        Messages.send(sender, "claim-deleted", Messages.text("id", claim.getId()));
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