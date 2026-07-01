package redefenix.mochilas;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public class MenuListener implements Listener {

    private static final String MAIN_MENU_TITLE = "§8Mochilas e Crafts";
    private static final String RECIPE_TITLE_PREFIX = "§8Receita: ";
    private static final int[] RECIPE_SLOTS = {10, 11, 12, 19, 20, 21, 28, 29, 30};

    private final Main plugin;
    private final NamespacedKey claimKey;
    private final NamespacedKey menuTierKey;
    private final Map<BackpackTier, ItemStack[]> recipePreviews = new EnumMap<>(BackpackTier.class);

    public MenuListener(Main pl) {
        this.plugin = pl;
        this.claimKey = new NamespacedKey(plugin, "claimed_bp");
        this.menuTierKey = new NamespacedKey(plugin, "menu_tier");
    }

    public void openMainMenu(Player p) {
        Inventory inv = Bukkit.createInventory(null, 45, MAIN_MENU_TITLE);

        ItemStack glass = new ItemStack(Material.BLACK_STAINED_GLASS_PANE);
        ItemMeta gMeta = glass.getItemMeta();
        gMeta.setDisplayName("§r");
        glass.setItemMeta(gMeta);

        for (int i = 0; i < 45; i++) inv.setItem(i, glass);

        boolean claimed = p.getPersistentDataContainer().has(claimKey, PersistentDataType.BYTE);
        ItemStack claim = new ItemStack(claimed ? Material.MINECART : Material.CHEST_MINECART);
        ItemMeta cMeta = claim.getItemMeta();
        cMeta.setDisplayName(claimed ? "§cMochila já resgatada!" : "§aResgatar Mochila Inicial");
        if (!claimed) {
            cMeta.setLore(List.of("§7Clique para pegar a sua", "§eMochila de Couro§7 de graça!", "", "§c(Apenas 1x por jogador)"));
        }
        claim.setItemMeta(cMeta);
        inv.setItem(20, claim);

        inv.setItem(14, createCraftIcon(BackpackTier.COURO, Material.CRAFTING_TABLE));
        inv.setItem(15, createCraftIcon(BackpackTier.COBRE, Material.CRAFTING_TABLE));
        inv.setItem(16, createCraftIcon(BackpackTier.FERRO, Material.CRAFTING_TABLE));
        inv.setItem(23, createCraftIcon(BackpackTier.OURO, Material.CRAFTING_TABLE));
        inv.setItem(24, createCraftIcon(BackpackTier.DIAMANTE, Material.CRAFTING_TABLE));
        inv.setItem(25, createCraftIcon(BackpackTier.NETHERITA, Material.SMITHING_TABLE));

        p.openInventory(inv);
    }

    private ItemStack createCraftIcon(BackpackTier tier, Material table) {
        ItemStack item = new ItemStack(table);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName("§aVer Receita: " + tier.getDisplayName());
        meta.setLore(List.of("§7Clique para ver como", "§7fazer esta mochila!"));
        meta.getPersistentDataContainer().set(menuTierKey, PersistentDataType.STRING, tier.name());
        item.setItemMeta(meta);
        return item;
    }

    @EventHandler
    public void onClick(InventoryClickEvent e) {
        String title = e.getView().getTitle();
        if (!title.equals(MAIN_MENU_TITLE) && !title.startsWith(RECIPE_TITLE_PREFIX)) return;

        e.setCancelled(true);

        ItemStack clicked = e.getCurrentItem();
        if (clicked == null || !clicked.hasItemMeta()) return;

        Player p = (Player) e.getWhoClicked();
        ItemMeta meta = clicked.getItemMeta();
        String name = meta.getDisplayName();

        if (name.equals("§aResgatar Mochila Inicial")) {
            if (!p.getPersistentDataContainer().has(claimKey, PersistentDataType.BYTE)) {
                p.getPersistentDataContainer().set(claimKey, PersistentDataType.BYTE, (byte) 1);
                p.getInventory().addItem(plugin.getBackpackManager().createBackpack(BackpackTier.COURO));
                p.sendMessage("§aVocê resgatou sua Mochila de Couro!");
                p.playSound(p.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 1f, 1f);
                p.closeInventory();
            }
        } else if (name.startsWith("§aVer Receita: ")) {
            String tierName = meta.getPersistentDataContainer().get(menuTierKey, PersistentDataType.STRING);
            if (tierName != null) {
                openRecipe(p, BackpackTier.valueOf(tierName));
            }
        } else if (name.equals("§cVoltar")) {
            openMainMenu(p);
        }
    }

    private void openRecipe(Player p, BackpackTier tier) {
        Inventory inv = Bukkit.createInventory(null, 54, RECIPE_TITLE_PREFIX + tier.getDisplayName());

        ItemStack[] grid = recipePreviews.computeIfAbsent(tier, this::createRecipePreview);
        for (int i = 0; i < RECIPE_SLOTS.length; i++) inv.setItem(RECIPE_SLOTS[i], grid[i]);

        inv.setItem(23, createIcon(Material.GREEN_STAINED_GLASS_PANE, "§a►"));
        inv.setItem(24, plugin.getBackpackManager().createBackpack(tier));
        inv.setItem(49, createIcon(Material.ARROW, "§cVoltar"));

        p.openInventory(inv);
    }

    private ItemStack[] createRecipePreview(BackpackTier tier) {
        return switch (tier) {
            case COURO -> new ItemStack[]{
                    item(Material.LEATHER), item(Material.IRON_INGOT), item(Material.LEATHER),
                    item(Material.LEATHER), item(Material.CHEST), item(Material.LEATHER),
                    item(Material.LEATHER), item(Material.LEATHER), item(Material.LEATHER)
            };
            case COBRE -> surround(Material.COPPER_INGOT, BackpackTier.COURO);
            case FERRO -> surround(Material.IRON_INGOT, BackpackTier.COBRE);
            case OURO -> surround(Material.GOLD_INGOT, BackpackTier.FERRO);
            case DIAMANTE -> new ItemStack[]{
                    item(Material.DIAMOND_BLOCK), item(Material.DIAMOND), item(Material.DIAMOND_BLOCK),
                    item(Material.DIAMOND), plugin.getBackpackManager().createBackpack(BackpackTier.OURO), item(Material.DIAMOND),
                    item(Material.DIAMOND), item(Material.DIAMOND), item(Material.DIAMOND)
            };
            case NETHERITA -> new ItemStack[]{
                    item(Material.AIR), item(Material.AIR), item(Material.AIR),
                    item(Material.NETHERITE_UPGRADE_SMITHING_TEMPLATE),
                    plugin.getBackpackManager().createBackpack(BackpackTier.DIAMANTE),
                    item(Material.NETHERITE_INGOT),
                    item(Material.AIR), item(Material.AIR), item(Material.AIR)
            };
        };
    }

    private ItemStack[] surround(Material material, BackpackTier centerTier) {
        return new ItemStack[]{
                item(material), item(material), item(material),
                item(material), plugin.getBackpackManager().createBackpack(centerTier), item(material),
                item(material), item(material), item(material)
        };
    }

    private ItemStack item(Material material) {
        return new ItemStack(material);
    }

    private ItemStack createIcon(Material mat, String name) {
        ItemStack i = new ItemStack(mat);
        ItemMeta m = i.getItemMeta();
        m.setDisplayName(name);
        i.setItemMeta(m);
        return i;
    }
}
