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

public class AddBehaviorSubCommand implements SubCommand {
    @Override
    public String name() { return "addBehavior"; }

    @Override
    public String usage() { return "<claimId> <behavior>"; }

    @Override
    public @Nullable String permission() { return "territorymarker.command.addBehavior"; }

    @Override
    public void execute(CommandSourceStack source, String[] args) {
        CommandSender sender = source.getSender();
        if (args.length != 2) {
            sender.sendRichMessage("<red>Usage: /tm addBehavior \\<claimId> \\<behavior>");
            return;
        }

        Claim claim = ClaimService.findById(args[0]).orElse(null);
        if (claim == null) {
            sender.sendRichMessage("<red>Unknown claim id.");
            return;
        }

        Behaviors behavior = Behaviors.byName(args[1].toUpperCase(Locale.ROOT));
        if (behavior == null) {
            sender.sendRichMessage("<red>Unknown behavior.");
            return;
        }
        if (claim.getBehaviors().contains(behavior.get())) {
            sender.sendRichMessage("<red>This claim already has that behavior.");
            return;
        }

        claim.addBehavior(behavior);
        claim.sync();
        behavior.get().onBehaviorEnable(claim);

        sender.sendRichMessage("<green>Behavior " + behavior.name() + " added to claim #" + claim.getId() + ".");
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