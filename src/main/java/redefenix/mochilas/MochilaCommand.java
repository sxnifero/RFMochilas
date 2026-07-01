package redefenix.mochilas;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class MochilaCommand implements CommandExecutor {
    private final MenuListener menu;

    public MochilaCommand(MenuListener menu) {
        this.menu = menu;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (sender instanceof Player p) {
            menu.openMainMenu(p);
        } else {
            sender.sendMessage("Este comando so pode ser usado por jogadores.");
        }

        return true;
    }
}
