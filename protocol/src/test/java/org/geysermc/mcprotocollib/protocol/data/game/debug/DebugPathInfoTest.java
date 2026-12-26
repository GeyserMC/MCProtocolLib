package org.geysermc.mcprotocollib.protocol.data.game.debug;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import org.cloudburstmc.math.vector.Vector3i;
import org.geysermc.mcprotocollib.protocol.codec.MinecraftTypes;
import org.geysermc.mcprotocollib.protocol.data.game.debug.DebugPathInfo.Node;
import org.geysermc.mcprotocollib.protocol.data.game.debug.DebugPathInfo.Path;
import org.geysermc.mcprotocollib.protocol.data.game.debug.DebugPathInfo.Path.DebugData;
import org.geysermc.mcprotocollib.protocol.data.game.debug.DebugPathInfo.PathType;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class DebugPathInfoTest {
    @Test
    void comparesOpenAndClosedNodesAfterDecoding() {
        Node open = new Node(1, 2, 3, 1, 0, false, PathType.OPEN, 2);
        Node closed = new Node(2, 2, 3, 2, 0, true, PathType.WALKABLE, 3);
        DebugData data = new DebugData(List.of(), List.of(open), List.of(closed));
        Path path = new Path(false, 0, Vector3i.ZERO, List.of(open, closed), data);
        DebugPathInfo info = new DebugPathInfo(path, 4);
        ByteBuf buffer = Unpooled.buffer();
        try {
            MinecraftTypes.writeDebugSubscription(buffer, info.getType(), info);
            DebugInfo decoded = MinecraftTypes.readDebugSubscription(buffer, info.getType());
            assertEquals(info, decoded);
            assertEquals(info.hashCode(), decoded.hashCode());
            assertFalse(buffer.isReadable());
            assertNotEquals(data, new DebugData(List.of(), List.of(), List.of(closed)));
            assertNotEquals(data, new DebugData(List.of(), List.of(open), List.of()));
        } finally {
            buffer.release();
        }
    }
}
