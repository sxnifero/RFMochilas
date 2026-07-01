package redefenix.mochilas;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.inventory.*;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.CraftingInventory;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.logging.Level;

public class BackpackListener implements Listener {

    private final Main plugin;
    private final BackpackManager backpackManager;
    private final Map<UUID, String> openBackpacks = new HashMap<>();

    public BackpackListener(Main plugin) {
        this.plugin = plugin;
        this.backpackManager = plugin.getBackpackManager();
    }

    @EventHandler
    public void onPlace(BlockPlaceEvent e) {
        if (backpackManager.getTier(e.getItemInHand()) != null) {
            e.setCancelled(true);
        }
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent e) {
        if (e.getAction() != Action.RIGHT_CLICK_AIR && e.getAction() != Action.RIGHT_CLICK_BLOCK) return;

        ItemStack item = e.getItem();
        BackpackTier tier = backpackManager.getTier(item);
        if (tier == null) return;

        e.setCancelled(true);
        Player p = e.getPlayer();
        String bpUuid = item.getItemMeta().getPersistentDataContainer().get(backpackManager.getUuidKey(), PersistentDataType.STRING);

        Inventory inv = Bukkit.createInventory(null, tier.getSize(), tier.getDisplayName());

        String base64 = item.getItemMeta().getPersistentDataContainer().get(backpackManager.getItemsKey(), PersistentDataType.STRING);
        if (base64 != null) {
            try {
                ItemStack[] contents = Base64Util.itemStackArrayFromBase64(base64);
                inv.setContents(contents);
            } catch (Exception ex) {
                p.sendMessage("§cErro ao carregar a mochila.");
                plugin.getLogger().log(Level.WARNING, "Nao foi possivel carregar a mochila " + bpUuid + ".", ex);
                return;
            }
        }

        openBackpacks.put(p.getUniqueId(), bpUuid);
        p.openInventory(inv);
        p.playSound(p.getLocation(), Sound.ITEM_ARMOR_EQUIP_LEATHER, 1.0f, 1.0f);
    }

    @EventHandler
    public void onClick(InventoryClickEvent e) {
        if (!(e.getWhoClicked() instanceof Player p)) return;
        if (!openBackpacks.containsKey(p.getUniqueId())) return;

        String currentBpUuid = openBackpacks.get(p.getUniqueId());

        ItemStack clicked = e.getCurrentItem();
        if (isSpecificBackpack(clicked, currentBpUuid)) {
            e.setCancelled(true);
            return;
        }

        if (e.getClick() == ClickType.NUMBER_KEY) {
            ItemStack hotbarItem = p.getInventory().getItem(e.getHotbarButton());
            if (isSpecificBackpack(hotbarItem, currentBpUuid)) {
                e.setCancelled(true);
                return;
            }

            if (e.getRawSlot() < e.getView().getTopInventory().getSize() && isBlacklisted(hotbarItem)) {
                e.setCancelled(true);
                return;
            }
        }

        if (e.getRawSlot() < e.getView().getTopInventory().getSize()) {
            if (isBlacklisted(e.getCursor())) {
                e.setCancelled(true);
            }
        } else if (e.isShiftClick() && isBlacklisted(clicked)) {
            e.setCancelled(true);
        }
    }

    private boolean isSpecificBackpack(ItemStack item, String uuid) {
        if (item == null || !item.hasItemMeta()) return false;
        String itemUuid = item.getItemMeta().getPersistentDataContainer().get(backpackManager.getUuidKey(), PersistentDataType.STRING);
        return uuid.equals(itemUuid);
    }

    private boolean isBlacklisted(ItemStack item) {
        if (item == null) return false;
        if (item.getType().name().endsWith("SHULKER_BOX")) return true;
        return backpackManager.getTier(item) != null;
    }

    @EventHandler
    public void onClose(InventoryCloseEvent e) {
        Player p = (Player) e.getPlayer();
        if (!openBackpacks.containsKey(p.getUniqueId())) return;

        String bpUuid = openBackpacks.remove(p.getUniqueId());
        Inventory topInv = e.getView().getTopInventory();

        try {
            String base64 = Base64Util.itemStackArrayToBase64(topInv.getContents());

            for (ItemStack item : p.getInventory().getContents()) {
                if (isSpecificBackpack(item, bpUuid)) {
                    ItemMeta meta = item.getItemMeta();
                    meta.getPersistentDataContainer().set(backpackManager.getItemsKey(), PersistentDataType.STRING, base64);
                    item.setItemMeta(meta);
                    break;
                }
            }
        } catch (Exception ex) {
            plugin.getLogger().log(Level.WARNING, "Nao foi possivel salvar a mochila " + bpUuid + ".", ex);
        }
        p.playSound(p.getLocation(), Sound.ITEM_ARMOR_EQUIP_LEATHER, 1.0f, 0.8f);
    }

    @EventHandler
    public void onCraft(PrepareItemCraftEvent e) {
        CraftingInventory inv = e.getInventory();
        ItemStack[] matrix = inv.getMatrix();

        ItemStack centerInput = matrix[4];
        BackpackTier inputTier = backpackManager.getTier(centerInput);

        if (inputTier == null || inputTier == BackpackTier.NETHERITA) {
            for (ItemStack ing : matrix) {
                if (backpackManager.getTier(ing) != null) {
                    BackpackTier resultTier = backpackManager.getTier(inv.getResult());
                    if (resultTier == null) {
                        inv.setResult(null);
                        return;
                    }
                }
            }
            return;
        }

        BackpackTier nextTier = BackpackTier.getNext(inputTier);
        if (nextTier == null || nextTier == BackpackTier.NETHERITA) return;

        if (!matchesUpgradeRecipe(nextTier, matrix)) {
            inv.setResult(null);
            return;
        }

        ItemStack result = backpackManager.createBackpack(nextTier);
        transferPDC(centerInput, result);
        e.getInventory().setResult(result);
    }

    private boolean matchesUpgradeRecipe(BackpackTier nextTier, ItemStack[] matrix) {
        return switch (nextTier) {
            case COBRE -> verifySurroundsBroadly(matrix, Material.COPPER_INGOT);
            case FERRO -> verifySurroundsBroadly(matrix, Material.IRON_INGOT);
            case OURO -> verifySurroundsBroadly(matrix, Material.GOLD_INGOT);
            case DIAMANTE -> verifySurroundsT5(matrix);
            default -> false;
        };
    }

    private boolean verifySurroundsBroadly(ItemStack[] matrix, Material expectedMaterial) {
        int[] surroundingSlots = {0, 1, 2, 3, 5, 6, 7, 8};
        for (int slot : surroundingSlots) {
            ItemStack item = matrix[slot];
            if (item == null || item.getType() != expectedMaterial) {
                return false;
            }
        }
        return true;
    }

    private boolean verifySurroundsT5(ItemStack[] matrix) {
        int[] diamonds = {1, 3, 5, 6, 7, 8};
        int[] diamondBlocks = {0, 2};

        for (int slotD : diamonds) {
            if (matrix[slotD] == null || matrix[slotD].getType() != Material.DIAMOND) {
                return false;
            }
        }
        for (int slotB : diamondBlocks) {
            if (matrix[slotB] == null || matrix[slotB].getType() != Material.DIAMOND_BLOCK) {
                return false;
            }
        }
        return true;
    }

    @EventHandler
    public void onSmith(PrepareSmithingEvent e) {
        ItemStack base = e.getInventory().getInputEquipment();
        BackpackTier tier = backpackManager.getTier(base);

        ItemStack template = e.getInventory().getInputTemplate();
        ItemStack ingot = e.getInventory().getInputMineral();

        if (tier == BackpackTier.DIAMANTE &&
                template != null && template.getType() == Material.NETHERITE_UPGRADE_SMITHING_TEMPLATE &&
                ingot != null && ingot.getType() == Material.NETHERITE_INGOT) {

            ItemStack result = backpackManager.createBackpack(BackpackTier.NETHERITA);
            transferPDC(base, result);
            e.setResult(result);
        } else if (tier != null) {
            e.setResult(null);
        }
    }

    private void transferPDC(ItemStack from, ItemStack to) {
        ItemMeta fromMeta = from.getItemMeta();
        ItemMeta toMeta = to.getItemMeta();

        String uuid = fromMeta.getPersistentDataContainer().get(backpackManager.getUuidKey(), PersistentDataType.STRING);
        if (uuid != null) {
            toMeta.getPersistentDataContainer().set(backpackManager.getUuidKey(), PersistentDataType.STRING, uuid);
        }

        String items = fromMeta.getPersistentDataContainer().get(backpackManager.getItemsKey(), PersistentDataType.STRING);
        if (items != null) {
            toMeta.getPersistentDataContainer().set(backpackManager.getItemsKey(), PersistentDataType.STRING, items);
        }
        to.setItemMeta(toMeta);
    }
}
