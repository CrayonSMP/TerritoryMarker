package space.qouve.commands;

import io.papermc.paper.command.brigadier.BasicCommand;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import space.qouve.config.Messages;

import java.util.*;

public class TerritoryMarkerCommand implements BasicCommand {
    private final Map<String, SubCommand> subCommands = new LinkedHashMap<>();

    public TerritoryMarkerCommand register(SubCommand sub) {
        String name = sub.name().toLowerCase(Locale.ROOT);
        if (subCommands.putIfAbsent(name, sub) != null) {
            throw new IllegalStateException("Duplicate subcommand: " + name);
        }
        return this;
    }

    @Override
    public void execute(CommandSourceStack source, String[] args) {
        if (args.length == 0) {
            sendHelp(source);
            return;
        }

        SubCommand sub = subCommands.get(args[0].toLowerCase(Locale.ROOT));
        if (sub == null || !allowed(source, sub)) {
            sendHelp(source);
            return;
        }

        sub.execute(source, Arrays.copyOfRange(args, 1, args.length));
    }

    @Override
    public Collection<String> suggest(CommandSourceStack source, String[] args) {
        if (args.length <= 1) {
            List<String> names = subCommands.entrySet().stream()
                    .filter(e -> allowed(source, e.getValue()))
                    .map(Map.Entry::getKey)
                    .toList();
            return filter(names, args.length == 0 ? "" : args[0]);
        }

        SubCommand sub = subCommands.get(args[0].toLowerCase(Locale.ROOT));
        if (sub == null || !allowed(source, sub)) return List.of();

        String[] rest = Arrays.copyOfRange(args, 1, args.length);
        return filter(sub.suggest(source, rest), rest[rest.length - 1]);
    }

    private boolean allowed(CommandSourceStack source, SubCommand sub) {
        return sub.permission() == null || source.getSender().hasPermission(sub.permission());
    }

    private List<String> filter(Collection<String> options, String input) {
        String prefix = input.toLowerCase(Locale.ROOT);
        return options.stream()
                .filter(o -> o.toLowerCase(Locale.ROOT).startsWith(prefix))
                .toList();
    }

    private void sendHelp(CommandSourceStack source) {
        subCommands.values().stream()
                .filter(sub -> allowed(source, sub))
                .forEach(sub -> Messages.send(source.getSender(), "help-line",
                        Messages.text("name", sub.name()),
                        Messages.text("usage", sub.usage())));
    }
}