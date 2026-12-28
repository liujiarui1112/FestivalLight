package com.xauatcraft.festivallight;

import io.papermc.paper.command.brigadier.BasicCommand;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.command.CommandSender;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.world.WorldLoadEvent;
import org.bukkit.event.world.WorldUnloadEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.IOException;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.logging.Level;

import static net.kyori.adventure.text.format.NamedTextColor.*;

public final class FestivalLight extends JavaPlugin implements Listener, BasicCommand {
    private static final String PERMISSION = "festivallight.admin";
    private static final List<String> EXAMPLES = List.of("0", "1", "2", "3", "4", "4.5", "5", "6", "7", "8", "8.84");
    private static final String USAGE = "用法 /festivallight 4.5　查看 /festivallight　恢复默认 /festivallight reset";
    private LightClock clock;
    private Settings settings;
    private Brightness current = Brightness.DEFAULT;

    @Override public void onEnable() {
        settings = new Settings(getDataFolder().toPath().resolve("brightness.txt"));
        try {
            current = settings.load();
        } catch (IOException | IllegalArgumentException ex) {
            getLogger().warning("无法读取 brightness.txt，暂用默认值 5。原文件保留，可用 /festivallight 重新设置。 " + ex);
        }
        String id = getName() + "/" + LightBootstrap.ID;
        registerCommand("festivallight", "查看或调整全服暗部平均亮度", this);
        try {
            var pack = getServer().getDatapackManager().getPack(id);
            if (pack == null || !pack.isEnabled()) throw new IllegalStateException("数据包未启用 " + id);
            List<World> worlds = Bukkit.getWorlds();
            LightClock candidate = new LightClock(worlds.getFirst());
            candidate.apply(worlds, current);
            clock = candidate;
            getServer().getPluginManager().registerEvents(this, this);
            getLogger().info(id + " enabled | " + current.color() + " | minecraft:universal | all players | target="
                    + current.text() + " | worlds=" + worlds.size());
            if (current.saturated()) getLogger().warning("目标超过原版暗部显示上限，已使用最大环境光。");
        } catch (ReflectiveOperationException | RuntimeException ex) {
            getLogger().log(Level.SEVERE, "环境光未就绪。请检查 Paper 26.2 版本和内置数据包。", ex);
        }
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void loaded(WorldLoadEvent event) {
        try {
            clock.apply(List.of(event.getWorld()), current);
        } catch (ReflectiveOperationException | RuntimeException ex) {
            getLogger().log(Level.SEVERE, "无法同步新世界的环境光 " + event.getWorld().getName(), ex);
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void unloading(WorldUnloadEvent event) {
        detach(event.getWorld(), false);
    }

    @Override public void onDisable() {
        if (clock != null && Bukkit.isStopping())
            for (World world : Bukkit.getWorlds()) detach(world, true);
    }

    private void detach(World world, boolean stopping) {
        try {
            clock.beforeSave(world, stopping);
        } catch (ReflectiveOperationException | RuntimeException ex) {
            getLogger().log(Level.WARNING, "未能清理插件的独立时钟 " + world.getName(), ex);
        }
    }

    @Override public String permission() { return PERMISSION; }

    @Override public boolean canUse(CommandSender sender) {
        return sender.hasPermission(PERMISSION);
    }

    @Override public Collection<String> suggest(CommandSourceStack source, String[] args) {
        if (!canUse(source.getSender())) return List.of();
        if (args.length == 0) return List.of("5", "set", "reset");
        if (args.length > 2 || (args.length == 2 && !args[0].equalsIgnoreCase("set"))) return List.of();
        String part = args[args.length - 1].toLowerCase(Locale.ROOT);
        var choices = new java.util.ArrayList<>(EXAMPLES);
        if (args.length == 1) choices.addAll(List.of("reset", "get", "set"));
        return choices.stream().filter(s -> s.startsWith(part)).toList();
    }

    @Override public void execute(CommandSourceStack source, String[] args) {
        CommandSender sender = source.getSender();
        if (!canUse(sender)) {
            say(sender, "你没有调整环境光的权限。", RED);
            return;
        }
        if (clock == null) {
            say(sender, "环境光未就绪，请检查启动日志。", RED);
            return;
        }
        if (args.length == 0 || (args.length == 1 && args[0].equalsIgnoreCase("get"))) {
            describe(sender, "当前", current);
            try {
                if (!clock.synced(Bukkit.getWorlds(), current))
                    say(sender, "有世界未同步，请重新输入 /festivallight " + current.text(), YELLOW);
            } catch (ReflectiveOperationException | RuntimeException ex) {
                say(sender, "当前仅显示保存的目标，无法核对世界状态。", RED);
                getLogger().log(Level.SEVERE, "查询环境光失败", ex);
            }
            say(sender, USAGE, GRAY);
            return;
        }

        Brightness next;
        try {
            if (args.length == 1 && args[0].equalsIgnoreCase("reset")) next = Brightness.DEFAULT;
            else if (args.length == 1) next = Brightness.parse(args[0]);
            else if (args.length == 2 && args[0].equalsIgnoreCase("set")) next = Brightness.parse(args[1]);
            else throw new IllegalArgumentException();
        } catch (IllegalArgumentException ex) {
            say(sender, "请输入非负整数或小数。原设置未变。", RED);
            say(sender, USAGE, GRAY);
            return;
        }
        var worlds = Bukkit.getWorlds();
        try {
            clock.apply(worlds, next);
            settings.save(next);
        } catch (IOException | ReflectiveOperationException | RuntimeException error) {
            boolean restored = false;
            try {
                clock.apply(worlds, current);
                restored = true;
            } catch (ReflectiveOperationException | RuntimeException rollback) {
                error.addSuppressed(rollback);
            }
            getLogger().log(Level.SEVERE, "修改全服环境光失败", error);
            say(sender, restored ? "设置失败，已恢复先前亮度，请检查服务器日志。" : "同步失败，请检查服务器日志。", RED);
            return;
        }
        current = next;
        getLogger().info("brightness=" + next.text() + " | " + next.color() + " | worlds=" + worlds.size());
        describe(sender, "已保存并应用", next);
    }

    private static void describe(CommandSender sender, String label, Brightness brightness) {
        say(sender, label + "全服暗部平均亮度目标 " + brightness.text() + "　环境光 " + brightness.color(), GREEN);
        if (brightness.saturated())
            say(sender, "原版全暗处约在伽马 8.84 达到上限，当前使用最大环境光。", YELLOW);
    }

    private static void say(CommandSender sender, String text, NamedTextColor color) {
        sender.sendMessage(Component.text(text, color));
    }
}
