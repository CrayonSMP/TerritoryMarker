package space.qouve.commands.sub;

import io.papermc.paper.command.brigadier.CommandSourceStack;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import space.qouve.TerritoryMarker;
import space.qouve.behavior.Behaviors;
import space.qouve.commands.SubCommand;
import space.qouve.config.Messages;
import space.qouve.core.Claim;
import space.qouve.services.ClaimService;

import java.util.Collection;
import java.util.List;

public class CreateSubCommand implements SubCommand {
    private final ClaimService claimService;

    public CreateSubCommand(ClaimService claimService) {
        this.claimService = claimService;
    }

    @Override
    public String name() { return "create"; }

    @Override
    public String usage() { return "<owner>"; }

    @Override
    public String permission() { return "territorymarker.command.create"; }

    @Override
    public void execute(CommandSourceStack source, String[] args) {
        if (!(source.getExecutor() instanceof Player player)) {
            Messages.send(source.getSender(), "only-players");
            return;
        }
        if (args.length != 1) {
            sendUsage(player);
            return;
        }
        Player owner = Bukkit.getPlayerExact(args[0]);
        if (owner == null) {
            Messages.send(player, "player-offline");
            return;
        }

        Location loc = player.getLocation();

        claimService.createClaim(owner, loc, claim -> Messages.send(player, "claim-created",
                Messages.text("id", claim.getId()),
                Messages.text("owner", owner.getName())));
    }

    @Override
    public Collection<String> suggest(CommandSourceStack source, String[] args) {
        if (args.length != 1) return List.of();
        return Bukkit.getOnlinePlayers().stream().map(Player::getName).toList();
    }
}