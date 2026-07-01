package redefenix.mochilas;

import com.destroystokyo.paper.profile.PlayerProfile;
import com.destroystokyo.paper.profile.ProfileProperty;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.RecipeChoice;
import org.bukkit.inventory.ShapedRecipe;
import org.bukkit.inventory.SmithingTransformRecipe;
import org.bukkit.inventory.meta.SkullMeta;
import org.bukkit.persistence.PersistentDataType;

import java.util.Base64;
import java.util.List;
import java.nio.charset.StandardCharsets;
import java.util.UUID;

public class BackpackManager {

    private final Main plugin;
    private final NamespacedKey tierKey;
    private final NamespacedKey uuidKey;
    private final NamespacedKey itemsKey;

    public BackpackManager(Main plugin) {
        this.plugin = plugin;
        this.tierKey = new NamespacedKey(plugin, "bp_tier");
        this.uuidKey = new NamespacedKey(plugin, "bp_uuid");
        this.itemsKey = new NamespacedKey(plugin, "bp_items");
        registerRecipes();
    }

    public ItemStack createBackpack(BackpackTier tier) {
        ItemStack item = new ItemStack(Material.PLAYER_HEAD);
        SkullMeta meta = (SkullMeta) item.getItemMeta();

        meta.setDisplayName(tier.getDisplayName());
        meta.setLore(List.of("§7Espaços: §f" + tier.getSize(), "§8Botão Direito para abrir."));

        PlayerProfile profile = Bukkit.createProfile(UUID.randomUUID());
        String url = "http://textures.minecraft.net/texture/" + tier.getTexture();
        String textureData = "{\"textures\":{\"SKIN\":{\"url\":\"" + url + "\"}}}";
        String base64 = Base64.getEncoder().encodeToString(textureData.getBytes(StandardCharsets.UTF_8));
        profile.setProperty(new ProfileProperty("textures", base64));
        meta.setPlayerProfile(profile);

        meta.getPersistentDataContainer().set(tierKey, PersistentDataType.STRING, tier.name());
        meta.getPersistentDataContainer().set(uuidKey, PersistentDataType.STRING, UUID.randomUUID().toString());

        item.setItemMeta(meta);
        return item;
    }

    public BackpackTier getTier(ItemStack item) {
        if (item == null || !item.hasItemMeta()) return null;
        String tierStr = item.getItemMeta().getPersistentDataContainer().get(tierKey, PersistentDataType.STRING);
        return tierStr != null ? BackpackTier.valueOf(tierStr) : null;
    }

    public NamespacedKey getUuidKey() {
        return uuidKey;
    }

    public NamespacedKey getItemsKey() {
        return itemsKey;
    }

    private void registerRecipes() {
        ShapedRecipe t1 = new ShapedRecipe(new NamespacedKey(plugin, "bp_t1"), createBackpack(BackpackTier.COURO));
        t1.shape("LIL", "LCL", "LLL");
        t1.setIngredient('L', Material.LEATHER);
        t1.setIngredient('I', Material.IRON_INGOT);
        t1.setIngredient('C', Material.CHEST);
        Bukkit.addRecipe(t1);

        // Paper nao compara os dados persistentes do item na receita; a validacao fina fica no listener.
        RecipeChoice head = new RecipeChoice.MaterialChoice(Material.PLAYER_HEAD);

        ShapedRecipe t2 = new ShapedRecipe(new NamespacedKey(plugin, "bp_t2"), createBackpack(BackpackTier.COBRE));
        t2.shape("CCC", "CHC", "CCC");
        t2.setIngredient('C', Material.COPPER_INGOT);
        t2.setIngredient('H', head);
        Bukkit.addRecipe(t2);

        ShapedRecipe t3 = new ShapedRecipe(new NamespacedKey(plugin, "bp_t3"), createBackpack(BackpackTier.FERRO));
        t3.shape("III", "IHI", "III");
        t3.setIngredient('I', Material.IRON_INGOT);
        t3.setIngredient('H', head);
        Bukkit.addRecipe(t3);

        ShapedRecipe t4 = new ShapedRecipe(new NamespacedKey(plugin, "bp_t4"), createBackpack(BackpackTier.OURO));
        t4.shape("GGG", "GHG", "GGG");
        t4.setIngredient('G', Material.GOLD_INGOT);
        t4.setIngredient('H', head);
        Bukkit.addRecipe(t4);

        ShapedRecipe t5 = new ShapedRecipe(new NamespacedKey(plugin, "bp_t5"), createBackpack(BackpackTier.DIAMANTE));
        t5.shape("BDB", "DHD", "DDD");
        t5.setIngredient('B', Material.DIAMOND_BLOCK);
        t5.setIngredient('D', Material.DIAMOND);
        t5.setIngredient('H', head);
        Bukkit.addRecipe(t5);

        SmithingTransformRecipe t6 = new SmithingTransformRecipe(
                new NamespacedKey(plugin, "bp_t6"),
                createBackpack(BackpackTier.NETHERITA),
                new RecipeChoice.MaterialChoice(Material.NETHERITE_UPGRADE_SMITHING_TEMPLATE),
                head,
                new RecipeChoice.MaterialChoice(Material.NETHERITE_INGOT)
        );
        Bukkit.addRecipe(t6);
    }
}
