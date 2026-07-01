package redefenix.mochilas;

import org.bukkit.plugin.java.JavaPlugin;

public class Main extends JavaPlugin {

    private BackpackManager backpackManager;
    private MenuListener menuListener;

    @Override
    public void onEnable() {
        this.backpackManager = new BackpackManager(this);
        this.menuListener = new MenuListener(this);

        getServer().getPluginManager().registerEvents(new BackpackListener(this), this);
        getServer().getPluginManager().registerEvents(menuListener, this);

        var command = getCommand("mochila");
        if (command == null) {
            getLogger().severe("Comando /mochila nao encontrado no plugin.yml.");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        command.setExecutor(new MochilaCommand(menuListener));

        getLogger().info("RFMochilas ativado.");
    }

    public BackpackManager getBackpackManager() {
        return backpackManager;
    }
}
