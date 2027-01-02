package org.geysermc.mcprotocollib.protocol.data.game.debug;

import org.cloudburstmc.math.vector.Vector3i;

import java.util.List;

public record DebugPathInfo(Path path, float maxNodeDistance) implements DebugInfo {
    @Override
    public DebugSubscriptions getType() {
        return DebugSubscriptions.ENTITY_PATHS;
    }

    public record Path(boolean reached, int nextNodeIndex, Vector3i target, List<Node> nodes,
                       DebugData debugData) {
        public record DebugData(List<Node> targetNodes, List<Node> openSet, List<Node> closedSet) {}
    }

    public record Node(int x, int y, int z, float walkedDistance, float costMalus,
                       boolean closed, PathType type, float f) {}

    public enum PathType {
        BLOCKED,
        OPEN,
        WALKABLE,
        WALKABLE_DOOR,
        DROP_DOWN,
        POWDER_SNOW,
        ON_TOP_OF_POWDER_SNOW,
        FENCE,
        LAVA,
        WATER,
        WATER_BORDER,
        RAIL,
        UNPASSABLE_RAIL,
        FIRE_IN_NEIGHBOR,
        FIRE,
        DAMAGING_IN_NEIGHBOR,
        DAMAGING,
        DOOR_OPEN,
        DOOR_WOOD_CLOSED,
        DOOR_IRON_CLOSED,
        BREACH,
        LEAVES,
        STICKY,
        AVOID_IN_AIR,
        DAMAGE_CAUTIOUS,
        ON_TOP_OF_DROP_DOWN,
        BIG_MOBS_CLOSE_TO_DANGER;

        private static final PathType[] VALUES = values();

        public static PathType from(int id) {
            return VALUES[id];
        }
    }
}
