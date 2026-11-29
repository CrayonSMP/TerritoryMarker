package space.qouve.commands;

import io.papermc.paper.command.brigadier.CommandSourceStack;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;
import java.util.List;

public interface SubCommand {
    String name();

    default String usage() { return ""; }

    default @Nullable String permission() { return null; }

    void execute(CommandSourceStack source, String[] args);

    default Collection<String> suggest(CommandSourceStack source, String[] args) {
        return List.of();
    }
}