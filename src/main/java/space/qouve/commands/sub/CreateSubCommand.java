package space.qouve.commands.sub;

import io.papermc.paper.command.brigadier.CommandSourceStack;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import space.qouve.TerritoryMarker;
import space.qouve.behavior.Behaviors;
import space.qouve.commands.SubCommand;
import space.qouve.core.Claim;

import java.util.Collection;
import java.util.List;

public class CreateSubCommand implements SubCommand {
    @Override
    public String name() { return "create"; }

    @Override
    public String usage() { return "<owner>"; }

    @Override
    public String permission() { return "territorymarker.command.create"; }

    @Override
    public void execute(CommandSourceStack source, String[] args) {
        if (!(source.getExecutor() instanceof Player player)) {
            source.getSender().sendRichMessage("<red>Only players can use this command.");
            return;
        }
        if (args.length != 1) {
            player.sendRichMessage("<red>Usage: /tm create \\<owner>");
            return;
        }
        Player owner = Bukkit.getPlayerExact(args[0]);
        if (owner == null) {
            player.sendRichMessage("<red>That player is not online.");
            return;
        }

        Location loc = player.getLocation();
        Claim claim = new Claim(owner.getUniqueId(), loc.getWorld().getName(),
                loc.getBlockX(), loc.getBlockY(), loc.getBlockZ(), 17);
        claim.addBehavior(Behaviors.BLOCK_MANAGEMENT);
        TerritoryMarker.claims.add(claim);

        player.sendRichMessage("<green>Claim created for " + owner.getName() + ".");
    }

    @Override
    public Collection<String> suggest(CommandSourceStack source, String[] args) {
        if (args.length != 1) return List.of();
        return Bukkit.getOnlinePlayers().stream().map(Player::getName).toList();
    }
}