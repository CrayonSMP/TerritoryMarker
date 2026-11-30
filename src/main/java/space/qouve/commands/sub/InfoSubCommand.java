package space.qouve.commands.sub;

import io.papermc.paper.command.brigadier.CommandSourceStack;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.Nullable;
import space.qouve.behavior.Behaviors;
import space.qouve.commands.SubCommand;
import space.qouve.core.Claim;
import space.qouve.services.ClaimService;

import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

public class InfoSubCommand implements SubCommand {
    @Override
    public String name() { return "info"; }

    @Override
    public @Nullable String permission() { return "territorymarker.command.info"; }

    @Override
    public void execute(CommandSourceStack source, String[] args) {
        if (!(source.getExecutor() instanceof Player player)) {
            source.getSender().sendRichMessage("<red>Only players can use this command.");
            return;
        }

        List<Claim> claims = ClaimService.findAt(player.getLocation());
        if (claims.isEmpty()) {
            player.sendRichMessage("<red>You are not standing in a claim.");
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

        player.sendRichMessage("<gold>Claim #" + claim.getId());
        line(player, "Owner", playerName(claim.getOwner()));
        line(player, "World", claim.getWorld());
        line(player, "Center", claim.getX() + ", " + claim.getY() + ", " + claim.getZ());
        line(player, "Radius", claim.getA() + " (" + size + "x" + size + "x" + size + ")");
        line(player, "Behaviors", behaviors.isEmpty() ? "-" : behaviors);
        line(player, "Members", members.isEmpty() ? "-" : members);
    }

    private void line(Player player, String key, String value) {
        player.sendRichMessage("<gray>" + key + ": <white>" + value);
    }

    private String playerName(UUID uuid) {
        String name = Bukkit.getOfflinePlayer(uuid).getName();
        return name != null ? name : uuid.toString();
    }
}