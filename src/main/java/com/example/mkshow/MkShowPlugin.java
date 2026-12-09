package com.example.mkshow;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class MkShowPlugin extends JavaPlugin implements CommandExecutor {

    // 默认冷却：5 秒（毫秒）
    private static final long COOLDOWN_MILLIS = 5_000L;

    // 存储每个玩家的上次使用时间
    private final Map<UUID, Long> cooldownMap = new HashMap<>();

    @Override
    public void onEnable() {
        var command = getCommand("mkshow");
        if (command != null) {
            command.setExecutor(this);
        }
        getLogger().info("MkShow 已启用，冷却时间 5 秒。");
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage(Component.text("只有玩家可以使用这个命令。").color(NamedTextColor.RED));
            return true;
        }

        // 1. 检查冷却
        long now = System.currentTimeMillis();
        long lastUse = cooldownMap.getOrDefault(player.getUniqueId(), 0L);
        long elapsed = now - lastUse;

        if (elapsed < COOLDOWN_MILLIS) {
            long remainingMillis = COOLDOWN_MILLIS - elapsed;
            long remainingSeconds = (remainingMillis + 999) / 1000; // 向上取整
            player.sendMessage(
                    Component.text("请等待 " + remainingSeconds + " 秒后再使用 /mkshow。")
                            .color(NamedTextColor.RED)
            );
            return true;
        }

        // 2. 获取手持物品
        ItemStack item = player.getInventory().getItemInMainHand();
        if (item.getType().isAir()) {
            player.sendMessage(Component.text("你手中没有物品可以展示。").color(NamedTextColor.YELLOW));
            return true;
        }

        // 3. 记录使用时间
        cooldownMap.put(player.getUniqueId(), now);

        // 4. 构建并发送物品展示组件
        //    item.displayName() 返回物品的显示名称（Component）
        //    item.asHoverEvent() 生成 SHOW_ITEM 悬浮事件，悬停可查看完整 tooltip
        Component itemName = item.displayName()
                .hoverEvent(item.asHoverEvent());

        Component message = Component.text()
                .append(Component.text("[" + player.getName() + "] ", NamedTextColor.GRAY))
                .append(Component.text("展示了物品: ", NamedTextColor.WHITE))
                .append(itemName)
                .append(Component.text(" x" + item.getAmount(), NamedTextColor.WHITE))
                .build();

        // 发送给当前玩家（如需广播给全服，把 player.sendMessage 换成 Bukkit.broadcast(message)）
        player.sendMessage(message);
        return true;
    }
}