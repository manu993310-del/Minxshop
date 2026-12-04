package com.minxsmp.shop;

import net.milkbowl.vault.economy.Economy;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.block.CreatureSpawner;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.RegisteredServiceProvider;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.*;

public class MinxShop extends JavaPlugin implements Listener, CommandExecutor {

    private static Economy econ = null;
    private final Map<Material, Double> sellPrices = new HashMap<>();
    private final Map<String, List<ItemStack>> categories = new LinkedHashMap<>();
    private final Map<Integer, String> mainMenuSlotToCategory = new HashMap<>();
    private final Map<Integer, ItemStack> mainMenuIcons = new HashMap<>();
    private final Map<UUID, String> currentCategory = new HashMap<>();
    private final Map<UUID, Integer> currentPage = new HashMap<>();
    private NamespacedKey spawnerKey;

    private static final int[] ITEM_SLOTS = {
            10, 11, 12, 13, 14, 15, 16,
            19, 20, 21, 22, 23, 24, 25,
            28, 29, 30, 31, 32, 33, 34,
            37, 38, 39, 40, 41, 42, 43
    };

    @Override
    public void onEnable() {
        if (!setupEconomy()) {
            getLogger().severe("Vault not found! Disabling MinxShop.");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }
        spawnerKey = new NamespacedKey(this, "spawner_entity");
        saveDefaultConfig();
        loadShopConfig();

        getCommand("shop").setExecutor(this);
        getCommand("sell").setExecutor(this);
        getCommand("sellall").setExecutor(this);
        getCommand("shopreload").setExecutor(this);
        getServer().getPluginManager().registerEvents(this, this);
    }

    private boolean setupEconomy() {
        if (getServer().getPluginManager().getPlugin("Vault") == null) return false;
        RegisteredServiceProvider<Economy> rsp = getServer().getServicesManager().getRegistration(Economy.class);
        if (rsp == null) return false;
        econ = rsp.getProvider();
        return econ != null;
    }

    public void loadShopConfig() {
        reloadConfig();
        sellPrices.clear();
        categories.clear();
        mainMenuSlotToCategory.clear();
        mainMenuIcons.clear();

        // Load extra sell prices
        ConfigurationSection extraSell = getConfig().getConfigurationSection("extra-sell-prices");
        if (extraSell != null) {
            for (String matName : extraSell.getKeys(false)) {
                Material mat = Material.matchMaterial(matName);
                if (mat != null) {
                    sellPrices.put(mat, extraSell.getDouble(matName));
                }
            }
        }

        // Load categories and items
        ConfigurationSection catSec = getConfig().getConfigurationSection("categories");
        if (catSec == null) return;

        for (String catKey : catSec.getKeys(false)) {
            ConfigurationSection sec = catSec.getConfigurationSection(catKey);
            if (sec == null) continue;

            int slot = sec.getInt("slot", 10);
            Material iconMat = Material.matchMaterial(sec.getString("icon", "CHEST"));
            if (iconMat == null) iconMat = Material.CHEST;
            String displayName = sec.getString("display-name", "&6" + catKey);
            List<String> lore = sec.getStringList("lore");

            mainMenuSlotToCategory.put(slot, catKey);
            mainMenuIcons.put(slot, createItem(iconMat, displayName, lore));

            List<ItemStack> itemList = new ArrayList<>();
            List> itemsData = sec.getMapList("items");

            for (Map<?, ?> map : itemsData) {
                String matStr = String.valueOf(map.get("material"));
                Material mat = Material.matchMaterial(matStr);
                if (mat == null) {
                    getLogger().warning("Invalid material in config.yml: " + matStr);
                    continue;
                }

                String itemName = map.containsKey("name") ? String.valueOf(map.get("name")) : "&f" + mat.name();
                double buyPrice = map.containsKey("buy") ? Double.parseDouble(String.valueOf(map.get("buy"))) : 0;
                double sellPrice = map.containsKey("sell") ? Double.parseDouble(String.valueOf(map.get("sell"))) : 0;

                if (sellPrice > 0) {
                    sellPrices.put(mat, sellPrice);
                }

                ItemStack shopItem = createShopItem(mat, itemName, (long) buyPrice, sellPrice);
                ItemMeta meta = shopItem.getItemMeta();

                // Apply Enchantments if present
                if (map.containsKey("enchants") && map.get("enchants") instanceof List<?> enchList) {
                    for (Object obj : enchList) {
                        String[] parts = String.valueOf(obj).split(":");
                        if (parts.length == 2) {
                            Enchantment ench = Registry.ENCHANTMENT.get(NamespacedKey.minecraft(parts[0].toLowerCase()));
                            if (ench != null) {
                                meta.addEnchant(ench, Integer.parseInt(parts[1]), true);
                            }
                        }
                    }
                }

                // Store Spawner EntityType if present
                if (map.containsKey("spawner-type")) {
                    meta.getPersistentDataContainer().set(spawnerKey, PersistentDataType.STRING, String.valueOf(map.get("spawner-type")).toUpperCase());
                }

                shopItem.setItemMeta(meta);
                itemList.add(shopItem);
            }
            categories.put(catKey, itemList);
        }
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (command.getName().equalsIgnoreCase("shopreload")) {
            if (!sender.hasPermission("minxshop.admin")) {
                sender.sendMessage(ChatColor.RED + "✘ You don't have permission!");
                return true;
            }
            loadShopConfig();
            sender.sendMessage(ChatColor.GREEN + "✔ MinxShop config.yml reloaded successfully!");
            return true;
        }

        if (!(sender instanceof Player player)) return true;

        if (command.getName().equalsIgnoreCase("shop")) {
            openMainShop(player);
        } else if (command.getName().equalsIgnoreCase("sell")) {
            openSellGUI(player);
        } else if (command.getName().equalsIgnoreCase("sellall")) {
            sellAllInventory(player);
        }
        return true;
    }

    public void openMainShop(Player player) {
        String title = ChatColor.translateAlternateColorCodes('&', getConfig().getString("gui.main-title", "&8» &6&lMINX SHOP"));
        Inventory inv = Bukkit.createInventory(null, 36, title);

        ItemStack glass = createItem(Material.WHITE_STAINED_GLASS_PANE, " ", null);
        for (int i = 0; i < 36; i++) inv.setItem(i, glass);

        for (Map.Entry<Integer, ItemStack> entry : mainMenuIcons.entrySet()) {
            if (entry.getKey() >= 0 && entry.getKey() < 36) {
                inv.setItem(entry.getKey(), entry.getValue());
            }
        }

        inv.setItem(35, createItem(Material.BARRIER, "&c&lClose Menu", List.of("&7Click to exit shop")));
        player.openInventory(inv);
    }

    public void openCategory(Player player, String category, int page) {
        List<ItemStack> items = categories.getOrDefault(category, List.of());
        int itemsPerPage = ITEM_SLOTS.length;
        int maxPages = Math.max(1, (int) Math.ceil((double) items.size() / itemsPerPage));
        page = Math.max(0, Math.min(page, maxPages - 1));

        currentCategory.put(player.getUniqueId(), category);
        currentPage.put(player.getUniqueId(), page);

        Inventory inv = Bukkit.createInventory(null, 54, ChatColor.DARK_GRAY + "Shop » " + ChatColor.BOLD + category + " (" + (page + 1) + "/" + maxPages + ")");
        ItemStack glass = createItem(Material.WHITE_STAINED_GLASS_PANE, " ", null);
        for (int i = 0; i < 54; i++) inv.setItem(i, glass);

        int start = page * itemsPerPage;
        for (int i = 0; i < itemsPerPage && (start + i) < items.size(); i++) {
            inv.setItem(ITEM_SLOTS[i], items.get(start + i));
        }

        if (page > 0) {
            inv.setItem(48, createItem(Material.ARROW, "&e« Previous Page", List.of("&7Go to page " + page)));
        }
        inv.setItem(49, createItem(Material.NETHER_STAR, "&6Page " + (page + 1) + " of " + maxPages, List.of("&7Category: &f" + category)));
        if (page < maxPages - 1) {
            inv.setItem(50, createItem(Material.ARROW, "&aNext Page »", List.of("&7Go to page " + (page + 2))));
        }

        inv.setItem(53, createItem(Material.BARRIER, "&c« Back to Shop", List.of("&7Return to main categories")));
        player.openInventory(inv);
    }

    public void openBuyMenu(Player player, ItemStack targetItem, double unitPrice) {
        Inventory inv = Bukkit.createInventory(null, 27, ChatColor.DARK_GRAY + "Buy Amount");
        ItemStack glass = createItem(Material.WHITE_STAINED_GLASS_PANE, " ", null);
        for (int i = 0; i < 27; i++) inv.setItem(i, glass);

        int[] amounts = {1, 8, 16, 32, 64};
        int[] slots = {11, 12, 13, 14, 15};

        for (int i = 0; i < amounts.length; i++) {
            int amt = amounts[i];
            if (amt > targetItem.getMaxStackSize()) continue;
            ItemStack display = targetItem.clone();
            display.setAmount(amt);
            ItemMeta meta = display.getItemMeta();
            meta.setLore(List.of(
                    ChatColor.GRAY + "Amount: " + ChatColor.YELLOW + amt,
                    ChatColor.GRAY + "Total Price: " + ChatColor.GREEN + "$" + (long) (unitPrice * amt),
                    ChatColor.YELLOW + "Click to Buy!"
            ));
            display.setItemMeta(meta);
            inv.setItem(slots[i], display);
        }

        inv.setItem(26, createItem(Material.BARRIER, "&c« Back", List.of("&7Cancel purchase")));
        player.openInventory(inv);
    }

    public void openSellGUI(Player player) {
        String title = ChatColor.translateAlternateColorCodes('&', getConfig().getString("gui.sell-title", "&2&lSELL ITEMS (Close to Sell)"));
        Inventory inv = Bukkit.createInventory(null, 36, title);
        player.openInventory(inv);
    }

    private void sellAllInventory(Player player) {
        double totalEarned = 0;
        int totalItems = 0;
        ItemStack[] contents = player.getInventory().getStorageContents();
        for (int i = 0; i < contents.length; i++) {
            ItemStack item = contents[i];
            if (item == null || item.getType() == Material.AIR) continue;
            if (sellPrices.containsKey(item.getType())) {
                totalEarned += sellPrices.get(item.getType()) * item.getAmount();
                totalItems += item.getAmount();
                contents[i] = null;
            }
        }
        player.getInventory().setStorageContents(contents);

        if (totalEarned > 0) {
            econ.depositPlayer(player, totalEarned);
            player.sendMessage(ChatColor.GREEN + "✔ Sold " + ChatColor.YELLOW + totalItems + " items " + ChatColor.GREEN + "for " + ChatColor.GOLD + "$" + (long) totalEarned + ChatColor.GREEN + "!");
        } else {
            player.sendMessage(ChatColor.RED + "✘ आपकी इन्वेंटरी में बेचने लायक कोई सामान नहीं है!");
        }
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent e) {
        if (!(e.getWhoClicked() instanceof Player player)) return;
        String title = e.getView().getTitle();
        String mainTitle = ChatColor.translateAlternateColorCodes('&', getConfig().getString("gui.main-title", "&8» &6&lMINX SHOP"));

        if (title.equals(mainTitle)) {
            e.setCancelled(true);
            ItemStack clicked = e.getCurrentItem();
            if (clicked == null || clicked.getType() == Material.WHITE_STAINED_GLASS_PANE) return;

            if (clicked.getType() == Material.BARRIER) {
                player.closeInventory();
                return;
            }
            String catKey = mainMenuSlotToCategory.get(e.getRawSlot());
            if (catKey != null) {
                openCategory(player, catKey, 0);
            }
        }
        else if (title.startsWith(ChatColor.DARK_GRAY + "Shop » ")) {
            e.setCancelled(true);
            ItemStack clicked = e.getCurrentItem();
            if (clicked == null || clicked.getType() == Material.WHITE_STAINED_GLASS_PANE || clicked.getType() == Material.NETHER_STAR) return;

            String cat = currentCategory.getOrDefault(player.getUniqueId(), "Wood");
            int page = currentPage.getOrDefault(player.getUniqueId(), 0);

            if (clicked.getType() == Material.BARRIER) {
                openMainShop(player);
                return;
            }
            if (clicked.getType() == Material.ARROW) {
                String name = ChatColor.stripColor(clicked.getItemMeta().getDisplayName());
                if (name.contains("Next")) openCategory(player, cat, page + 1);
                else openCategory(player, cat, page - 1);
                return;
            }

            double price = extractBuyPrice(clicked);
            if (price > 0) {
                if (e.isRightClick() && clicked.getMaxStackSize() > 1) {
                    openBuyMenu(player, clicked, price);
                } else {
                    processPurchase(player, clicked, 1, price);
                }
            }
        }
        else if (title.equals(ChatColor.DARK_GRAY + "Buy Amount")) {
            e.setCancelled(true);
            ItemStack clicked = e.getCurrentItem();
            if (clicked == null || clicked.getType() == Material.WHITE_STAINED_GLASS_PANE) return;

            if (clicked.getType() == Material.BARRIER) {
                String cat = currentCategory.getOrDefault(player.getUniqueId(), "Wood");
                int page = currentPage.getOrDefault(player.getUniqueId(), 0);
                openCategory(player, cat, page);
                return;
            }
            double totalPrice = extractTotalPrice(clicked);
            if (totalPrice > 0) {
                processPurchase(player, clicked, clicked.getAmount(), totalPrice);
            }
        }
    }

    @EventHandler
    public void onSellClose(InventoryCloseEvent e) {
        String sellTitle = ChatColor.translateAlternateColorCodes('&', getConfig().getString("gui.sell-title", "&2&lSELL ITEMS (Close to Sell)"));
        if (!e.getView().getTitle().equals(sellTitle)) return;

        Player player = (Player) e.getPlayer();
        double totalEarned = 0;

        for (ItemStack item : e.getInventory().getContents()) {
            if (item == null || item.getType() == Material.AIR) continue;
            if (sellPrices.containsKey(item.getType())) {
                totalEarned += sellPrices.get(item.getType()) * item.getAmount();
            } else {
                player.getInventory().addItem(item);
            }
        }

        if (totalEarned > 0) {
            econ.depositPlayer(player, totalEarned);
            player.sendMessage(ChatColor.GREEN + "✔ Sold items for " + ChatColor.GOLD + "$" + (long) totalEarned + ChatColor.GREEN + "!");
        }
    }

    @EventHandler
    public void onSpawnerPlace(BlockPlaceEvent e) {
        ItemStack item = e.getItemInHand();
        if (item.getType() == Material.SPAWNER && item.hasItemMeta()) {
            String entityName = item.getItemMeta().getPersistentDataContainer().get(spawnerKey, PersistentDataType.STRING);
            if (entityName != null && e.getBlockPlaced().getState() instanceof CreatureSpawner spawner) {
                try {
                    spawner.setSpawnedType(EntityType.valueOf(entityName));
                    spawner.update();
                } catch (IllegalArgumentException ignored) {}
            }
        }
    }

    private void processPurchase(Player player, ItemStack displayItem, int amount, double totalCost) {
        if (econ.getBalance(player) < totalCost) {
            player.sendMessage(ChatColor.RED + "✘ आपके पास पर्याप्त पैसे नहीं हैं! (Need: $" + (long) totalCost + ")");
            return;
        }
        econ.withdrawPlayer(player, totalCost);
        ItemStack giveItem = displayItem.clone();
        giveItem.setAmount(amount);
        ItemMeta meta = giveItem.getItemMeta();
        meta.setLore(null);
        giveItem.setItemMeta(meta);

        player.getInventory().addItem(giveItem);
        player.sendMessage(ChatColor.GREEN + "✔ खरीदा गया: " + ChatColor.YELLOW + amount + "x " + ChatColor.stripColor(meta.getDisplayName()) + ChatColor.GRAY + " ($" + (long) totalCost + ")");
    }

    private double extractBuyPrice(ItemStack item) {
        if (!item.hasItemMeta() || !item.getItemMeta().hasLore()) return -1;
        for (String line : item.getItemMeta().getLore()) {
            String stripped = ChatColor.stripColor(line);
            if (stripped.startsWith("Buy Price:")) {
                String num = stripped.replaceAll("[^0-9]", "");
                if (!num.isEmpty()) return Double.parseDouble(num);
            }
        }
        return -1;
    }

    private double extractTotalPrice(ItemStack item) {
        if (!item.hasItemMeta() || !item.getItemMeta().hasLore()) return -1;
        for (String line : item.getItemMeta().getLore()) {
            String stripped = ChatColor.stripColor(line);
            if (stripped.startsWith("Total Price:")) {
                String num = stripped.replaceAll("[^0-9]", "");
                if (!num.isEmpty()) return Double.parseDouble(num);
            }
        }
        return -1;
    }

    private ItemStack createItem(Material mat, String name, List<String> lore) {
        ItemStack item = new ItemStack(mat);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(ChatColor.translateAlternateColorCodes('&', name));
        if (lore != null) {
            List<String> colored = new ArrayList<>();
            for (String l : lore) colored.add(ChatColor.translateAlternateColorCodes('&', l));
            meta.setLore(colored);
        }
        item.setItemMeta(meta);
        return item;
    }

    private ItemStack createShopItem(Material mat, String name, long buyPrice, double sellPrice) {
        List<String> lore = new ArrayList<>();
        lore.add("&7Buy Price: &a$" + buyPrice);
        if (sellPrice > 0) {
            lore.add("&7Sell Price: &c$" + sellPrice);
        }
        lore.add("");
        lore.add("&eLeft-Click: &7Buy 1");
        lore.add("&eRight-Click: &7Buy 8 / 16 / 32 / 64");
        return createItem(mat, name, lore);
    }
}
