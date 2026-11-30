package space.qouve.commands.sub;

import io.papermc.paper.command.brigadier.CommandSourceStack;
import org.bukkit.command.CommandSender;
import org.jetbrains.annotations.Nullable;
import space.qouve.behavior.Behaviors;
import space.qouve.commands.SubCommand;
import space.qouve.core.Claim;
import space.qouve.services.ClaimService;

import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Locale;

public class ChangeRadiusSubCommand implements SubCommand {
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
            sender.sendRichMessage("<red>Usage: /tm changeRadius \\<claimId> \\<size>");
            return;
        }

        Claim claim = ClaimService.findById(args[0]).orElse(null);
        if (claim == null) {
            sender.sendRichMessage("<red>Unknown claim id.");
            return;
        }

        if (Integer.parseInt(args[1]) == 0) {
            sender.sendRichMessage("<red>Invalid radius specified.");
            return;
        }

        claim.setA(Integer.parseInt(args[1]));
        claim.sync();
        claim.getBehaviors().forEach(
                behavior -> {
                    behavior.onClaimChange(claim);
                }
        );

        sender.sendRichMessage("<green>Radius changed to: " + claim.getA() + " in claim #" + claim.getId() + ".");
    }

    @Override
    public Collection<String> suggest(CommandSourceStack source, String[] args) {
        if (args.length == 1) return ClaimService.ids();
        if (args.length != 2) return List.of();

        return ClaimService.findById(args[0])
                .map(claim -> Arrays.stream(Behaviors.values())
                        .filter(b -> !claim.getBehaviors().contains(b.get()))
                        .map(b -> b.name().toLowerCase(Locale.ROOT))
                        .toList())
                .orElse(List.of());
    }
}