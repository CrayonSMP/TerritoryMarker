package space.qouve.commands.sub;

import io.papermc.paper.command.brigadier.CommandSourceStack;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.HoverEvent;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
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

public class BehaviorSubCommand implements SubCommand {
    private final ClaimService claimService;
    private static final String PERM_BASE = "territorymarker.command.behavior";
    private static final List<String> ACTIONS = List.of("add", "remove", "list");
    private static final MiniMessage MINI = MiniMessage.miniMessage();

    public BehaviorSubCommand(ClaimService claimService) {
        this.claimService = claimService;
    }

    @Override
    public String name() { return "behavior"; }

    @Override
    public String usage() { return "<add|remove|list> ..."; }

    @Override
    public @Nullable String permission() { return PERM_BASE; }

    @Override
    public void execute(CommandSourceStack source, String[] args) {
        CommandSender sender = source.getSender();
        if (args.length == 0) {
            sendUsage(sender);
            return;
        }

        String action = args[0].toLowerCase(Locale.ROOT);
        if (!ACTIONS.contains(action)) {
            sendUsage(sender);
            return;
        }
        if (!sender.hasPermission(PERM_BASE + "." + action)) {
            Messages.send(sender, "no-permission");
            return;
        }

        String[] rest = Arrays.copyOfRange(args, 1, args.length);
        switch (action) {
            case "add" -> add(sender, rest);
            case "remove" -> remove(sender, rest);
            case "list" -> list(sender, rest);
        }
    }

    private void add(CommandSender sender, String[] args) {
        if (args.length != 2) {
            sendActionUsage(sender, "add", "<claimId> <behavior>");
            return;
        }

        Claim claim = findClaim(sender, args[0]);
        if (claim == null) return;

        Behaviors behavior = findBehavior(sender, args[1]);
        if (behavior == null) return;

        if (claim.getBehaviors().contains(behavior.get())) {
            Messages.send(sender, "behavior-already");
            return;
        }

        claim.addBehavior(behavior);
        claim.sync();
        behavior.get().onBehaviorEnable(claim);

        Messages.send(sender, "behavior-added",
                Messages.text("behavior", behavior.name()),
                Messages.text("id", claim.getId()));
    }

    private void remove(CommandSender sender, String[] args) {
        if (args.length != 2) {
            sendActionUsage(sender, "remove", "<claimId> <behavior>");
            return;
        }

        Claim claim = findClaim(sender, args[0]);
        if (claim == null) return;

        Behaviors behavior = findBehavior(sender, args[1]);
        if (behavior == null) return;

        if (!claim.getBehaviors().contains(behavior.get())) {
            Messages.send(sender, "behavior-missing");
            return;
        }

        behavior.get().onBehaviorDisable(claim);
        claim.removeBehavior(behavior);
        claim.sync();

        Messages.send(sender, "behavior-removed",
                Messages.text("behavior", behavior.name()),
                Messages.text("id", claim.getId()));
    }

    private void list(CommandSender sender, String[] args) {
        if (args.length > 1) {
            sendActionUsage(sender, "list", "[claimId]");
            return;
        }

        Claim claim = null;
        if (args.length == 1) {
            claim = findClaim(sender, args[0]);
            if (claim == null) return;
        }

        if (claim == null) {
            Messages.send(sender, "behavior-list-header");
        } else {
            Messages.send(sender, "behavior-list-header-claim", Messages.text("id", claim.getId()));
        }

        for (Behaviors behavior : Behaviors.values()) {
            Component state = Component.empty();
            if (claim != null) {
                boolean active = claim.getBehaviors().contains(behavior.get());
                state = Messages.get(active ? "behavior-state-on" : "behavior-state-off");
            }

            Component hover = Component.text(behavior.name() + " ", NamedTextColor.GOLD)
                    .appendNewline()
                    .append(MINI.deserialize(behavior.getDisplayName()))
                    .append(MINI.deserialize(behavior.getDescription()));

            Component name = Component.text(behavior.name())
                    .hoverEvent(HoverEvent.showText(hover));

            Messages.send(sender, "behavior-list-entry",
                    Placeholder.component("behavior", name),
                    Placeholder.component("state", state));
        }
    }

    private @Nullable Claim findClaim(CommandSender sender, String id) {
        Claim claim = claimService.findById(id).orElse(null);
        if (claim == null) {
            Messages.send(sender, "unknown-claim", Messages.text("id", id));
        }
        return claim;
    }

    private @Nullable Behaviors findBehavior(CommandSender sender, String input) {
        Behaviors behavior = Behaviors.byName(input.toUpperCase(Locale.ROOT));
        if (behavior == null) {
            Messages.send(sender, "unknown-behavior");
        }
        return behavior;
    }

    private void sendActionUsage(CommandSender sender, String action, String usage) {
        Messages.send(sender, "usage",
                Messages.text("command", name() + " " + action),
                Messages.text("usage", usage));
    }

    @Override
    public Collection<String> suggest(CommandSourceStack source, String[] args) {
        CommandSender sender = source.getSender();

        if (args.length <= 1) {
            return ACTIONS.stream()
                    .filter(a -> sender.hasPermission(PERM_BASE + "." + a))
                    .toList();
        }

        String action = args[0].toLowerCase(Locale.ROOT);
        if (!ACTIONS.contains(action) || !sender.hasPermission(PERM_BASE + "." + action)) {
            return List.of();
        }

        if (args.length == 2) return claimService.ids();
        if (args.length != 3 || action.equals("list")) return List.of();

        boolean wantActive = action.equals("remove");
        return claimService.findById(args[1])
                .map(claim -> Arrays.stream(Behaviors.values())
                        .filter(b -> claim.getBehaviors().contains(b.get()) == wantActive)
                        .map(b -> b.name().toLowerCase(Locale.ROOT))
                        .toList())
                .orElse(List.of());
    }
}