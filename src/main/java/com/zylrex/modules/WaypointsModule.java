package com.zylrex.modules;

import com.zylrex.core.Module;
import net.minecraft.util.math.BlockPos;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class WaypointsModule extends Module {

    public record Waypoint(String name, BlockPos pos, int color) {}

    private final List<Waypoint> waypoints = new ArrayList<>();

    public WaypointsModule() {
        super("waypoints", "Waypoints", "Save and show world positions", Category.WORLD);
    }

    public void add(String name, BlockPos pos, int color) {
        waypoints.add(new Waypoint(name, pos, color));
    }

    public void remove(String name) {
        waypoints.removeIf(w -> w.name().equalsIgnoreCase(name));
    }

    public List<Waypoint> getWaypoints() {
        return Collections.unmodifiableList(waypoints);
    }

    public void clear() {
        waypoints.clear();
    }
}
