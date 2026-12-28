package com.xauatcraft.festivallight;

import org.bukkit.World;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Collection;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Set;

/**
 * 26.2 bridge. Paper has no API to set a named world clock. Use the game's own setters:
 * these notify connected clients, respect per-world clock managers and invalidate the cache.
 * No player packet hooks and no scheduled work.
 */
final class LightClock {
    static final String ID = "festivallight:light";
    private final Method handle, manager, pack, states, paused, ticks, pause, set, dirty;
    private final Method server, shared;
    private final Object light;
    private final Class<?> managerClass;

    LightClock(World first) throws ReflectiveOperationException {
        Class<?> level = Class.forName("net.minecraft.server.level.ServerLevel");
        Class<?> holder = Class.forName("net.minecraft.core.Holder");
        Class<?> identifier = Class.forName("net.minecraft.resources.Identifier");
        managerClass = Class.forName("net.minecraft.world.clock.ServerClockManager");
        Class<?> state = Class.forName("net.minecraft.world.clock.ClockState");
        handle = first.getClass().getMethod("getHandle");
        manager = level.getMethod("clockManager");
        server = level.getMethod("getServer");
        shared = Class.forName("net.minecraft.server.MinecraftServer").getMethod("clockManager");
        pack = managerClass.getMethod("packState");
        states = pack.getReturnType().getMethod("clocks");
        paused = state.getMethod("paused");
        ticks = state.getMethod("totalTicks");
        pause = managerClass.getMethod("setPaused", holder, boolean.class);
        set = managerClass.getMethod("setTotalTicks", holder, long.class);
        dirty = managerClass.getMethod("setDirty");
        Object id = identifier.getMethod("parse", String.class).invoke(null, ID);
        Method is = holder.getMethod("is", identifier);
        for (Object key : snapshot(clock(first)).keySet()) {
            if ((boolean) is.invoke(key, id)) {
                light = key;
                return;
            }
        }
        throw new IllegalStateException("Missing world clock " + ID);
    }

    private Object clock(World world) throws ReflectiveOperationException {
        return manager.invoke(handle.invoke(world));
    }

    private Object global(World world) throws ReflectiveOperationException {
        return shared.invoke(server.invoke(handle.invoke(world)));
    }

    private Map<?, ?> snapshot(Object clock) throws ReflectiveOperationException {
        return (Map<?, ?>) states.invoke(pack.invoke(clock));
    }

    private Object read(Object clock) throws ReflectiveOperationException {
        Object state = snapshot(clock).get(light);
        if (state == null) throw new IllegalStateException("World is missing " + ID);
        return state;
    }

    private boolean matches(Object state, Brightness target) throws ReflectiveOperationException {
        return (boolean) paused.invoke(state) && (long) ticks.invoke(state) == target.ticks();
    }

    boolean synced(Collection<World> worlds, Brightness target) throws ReflectiveOperationException {
        for (World world : worlds) if (!matches(read(clock(world)), target)) return false;
        return true;
    }

    void apply(Collection<World> worlds, Brightness target) throws ReflectiveOperationException {
        Set<Object> managers = Collections.newSetFromMap(new IdentityHashMap<>());
        for (World world : worlds) managers.add(clock(world));
        for (Object m : managers) {
            Object state = read(m);
            if (matches(state, target)) continue;
            if (!(boolean) paused.invoke(state)) pause.invoke(m, light, true);
            set.invoke(m, light, target.ticks());
            if (!matches(read(m), target)) throw new IllegalStateException("Clock did not accept " + target.text());
        }
    }

    // Do not persist a plugin-only registry key in vanilla world_clocks.dat after shutdown.
    // The next launch restores the value from brightness.txt. Never clear other clocks.
    void beforeSave(World world, boolean stopping) throws ReflectiveOperationException {
        Object local = clock(world);
        Object common = global(world);
        if (local != common) detach(local);
        if (stopping) detach(common);
    }

    private void detach(Object m) throws ReflectiveOperationException {
        Field field = managerClass.getDeclaredField("clocks");
        field.setAccessible(true);
        Map<?, ?> registered = (Map<?, ?>) field.get(m);
        if (registered.remove(light) != null) dirty.invoke(m);
    }
}
