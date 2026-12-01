package space.qouve.commands;

import io.papermc.paper.command.brigadier.CommandSourceStack;
import net.kyori.adventure.audience.Audience;
import org.jetbrains.annotations.Nullable;
import space.qouve.config.Messages;

import java.util.Collection;
import java.util.List;

public interface SubCommand {
    String name();

    default String usage() { return ""; }

    default @Nullable String permission() { return null; }

    default void sendUsage(Audience audience) {
        Messages.send(audience, "usage", Messages.text("command", name()), Messages.text("usage", usage()));
    }

    void execute(CommandSourceStack source, String[] args);

    default Collection<String> suggest(CommandSourceStack source, String[] args) {
        return List.of();
    }
}