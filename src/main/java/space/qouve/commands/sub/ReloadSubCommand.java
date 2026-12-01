package space.qouve.commands.sub;

import io.papermc.paper.command.brigadier.CommandSourceStack;
import space.qouve.TerritoryMarker;
import space.qouve.commands.SubCommand;
import space.qouve.config.Messages;

public class ReloadSubCommand implements SubCommand {
    @Override
    public String name() { return "reload"; }

    @Override
    public String permission() { return "territorymarker.command.reload"; }

    @Override
    public void execute(CommandSourceStack source, String[] args) {
        TerritoryMarker.getInstance().reloadSettings();
        Messages.send(source.getSender(), "config-reloaded");
    }
}
