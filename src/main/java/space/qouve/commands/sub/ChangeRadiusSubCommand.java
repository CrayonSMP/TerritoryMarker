package space.qouve.commands.sub;

import io.papermc.paper.command.brigadier.CommandSourceStack;
import org.bukkit.command.CommandSender;
import org.jetbrains.annotations.Nullable;
import space.qouve.behavior.Behaviors;
import space.qouve.commands.SubCommand;
import space.qouve.config.Messages;
import space.qouve.config.Settings;
import space.qouve.core.Claim;
import space.qouve.services.ClaimService;

import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Locale;

public class ChangeRadiusSubCommand implements SubCommand {
    private final ClaimService claimService;

    public ChangeRadiusSubCommand(ClaimService claimService) {
        this.claimService = claimService;
    }

    @Override
    public String name() { return "changeRadius"; }

    @Override
    public String usage() { return "<claimId> <size>"; }

    @Override
    public @Nullable String permission() { return "territorymarker.command.changeRadius"; }

    @Override
    public void execute(CommandSourceStack source, String[] args) {
        CommandSender sender = source.getSender();
        if (args.length != 2) {
            sendUsage(sender);
            return;
        }

        Claim claim = claimService.findById(args[0]).orElse(null);
        if (claim == null) {
            Messages.send(sender, "unknown-claim", Messages.text("id", args[0]));
            return;
        }

        int radius;
        try {
            radius = Integer.parseInt(args[1]);
        } catch (NumberFormatException e) {
            Messages.send(sender, "invalid-number", Messages.text("value", args[1]));
            return;
        }

        if (radius < Settings.minRadius() || radius > Settings.maxRadius()) {
            Messages.send(sender, "radius-invalid",
                    Messages.text("min", Settings.minRadius()),
                    Messages.text("max", Settings.maxRadius()));
            return;
        }

        claim.setA(radius);
        claim.sync();
        claim.getBehaviors().forEach(
                behavior -> {
                    behavior.onClaimChange(claim);
                }
        );

        Messages.send(sender, "radius-changed",
                Messages.text("id", claim.getId()),
                Messages.text("radius", claim.getA()));
    }

    @Override
    public Collection<String> suggest(CommandSourceStack source, String[] args) {
        if (args.length == 1) return claimService.ids();
        if (args.length != 2) return List.of();

        return claimService.findById(args[0])
                .map(claim -> Arrays.stream(Behaviors.values())
                        .filter(b -> !claim.getBehaviors().contains(b.get()))
                        .map(b -> b.name().toLowerCase(Locale.ROOT))
                        .toList())
                .orElse(List.of());
    }
}