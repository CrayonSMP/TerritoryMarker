package space.qouve.commands.sub;

import io.papermc.paper.command.brigadier.CommandSourceStack;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.Nullable;
import space.qouve.behavior.Behaviors;
import space.qouve.commands.SubCommand;
import space.qouve.config.Messages;
import space.qouve.core.Claim;
import space.qouve.services.ClaimService;

import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

public class InfoSubCommand implements SubCommand {
    private final ClaimService claimService;

    public InfoSubCommand(ClaimService claimService) {
        this.claimService = claimService;
    }

    @Override
    public String name() { return "info"; }

    @Override
    public @Nullable String permission() { return "territorymarker.command.info"; }

    @Override
    public void execute(CommandSourceStack source, String[] args) {
        if (!(source.getExecutor() instanceof Player player)) {
            Messages.send(source.getSender(), "only-players");
            return;
        }

        List<Claim> claims = claimService.findAt(player.getLocation());
        if (claims.isEmpty()) {
            Messages.send(player, "not-in-claim");
            return;
        }

        claims.forEach(claim -> sendInfo(player, claim));
    }

    private void sendInfo(Player player, Claim claim) {
        String behaviors = Arrays.stream(Behaviors.values())
                .filter(b -> claim.getBehaviors().contains(b.get()))
                .map(Enum::name)
                .collect(Collectors.joining(", "));

        String members = claim.getMembers().stream()
                .map(member -> playerName(member.getUser()))
                .collect(Collectors.joining(", "));

        int size = claim.getA() * 2 + 1;

        String none = Messages.raw("info-none");

        Messages.send(player, "info-header", Messages.text("id", claim.getId()));
        Messages.send(player, "info-owner", Messages.text("value", playerName(claim.getOwner())));
        Messages.send(player, "info-world", Messages.text("value", claim.getWorld()));
        Messages.send(player, "info-center",
                Messages.text("value", claim.getX() + ", " + claim.getY() + ", " + claim.getZ()));
        Messages.send(player, "info-radius",
                Messages.text("radius", claim.getA()),
                Messages.text("size", size));
        Messages.send(player, "info-behaviors", Messages.text("value", behaviors.isEmpty() ? none : behaviors));
        Messages.send(player, "info-members", Messages.text("value", members.isEmpty() ? none : members));
    }

    private String playerName(UUID uuid) {
        String name = Bukkit.getOfflinePlayer(uuid).getName();
        return name != null ? name : uuid.toString();
    }
}