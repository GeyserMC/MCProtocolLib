package org.geysermc.mcprotocollib.protocol.packet.common.clientbound;

import io.netty.buffer.ByteBuf;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.With;
import org.geysermc.mcprotocollib.protocol.codec.MinecraftPacket;
import org.geysermc.mcprotocollib.protocol.codec.MinecraftTypes;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

@Data
@With
@AllArgsConstructor
public class ClientboundTransferPacket implements MinecraftPacket {
    private final String host;
    private final int port;
    private final Map<String, String> properties;

    public ClientboundTransferPacket(ByteBuf in) {
        this.host = MinecraftTypes.readString(in);
        this.port = MinecraftTypes.readVarInt(in);

        int length = MinecraftTypes.readVarInt(in);
        this.properties = new HashMap<>();
        for (int i = 0; i < length; i++) {
            this.properties.put(MinecraftTypes.readString(in), MinecraftTypes.readString(in));
        }
    }

    @Override
    public void serialize(ByteBuf out) {
        MinecraftTypes.writeString(out, this.host);
        MinecraftTypes.writeVarInt(out, this.port);
        MinecraftTypes.writeVarInt(out, this.properties.size());
        this.properties.forEach((key, value) -> {
            MinecraftTypes.writeString(out, key);
            MinecraftTypes.writeString(out, value);
        });
    }

    @Override
    public boolean shouldRunOnGameThread() {
        // GAME THREAD DETAIL: Code runs before packet is made async.
        return false; // False, you need to handle making it async yourself
    }

    public String getHostString() {
        StringBuilder propsBuilder = new StringBuilder();
        boolean first = true;

        for (Map.Entry<String, String> entry : this.properties.entrySet()) {
            if (!first) {
                propsBuilder.append('&');
            }

            propsBuilder.append(URLEncoder.encode(entry.getKey(), StandardCharsets.UTF_8));
            String value = entry.getValue();
            if (!value.isEmpty()) {
                propsBuilder.append('=');
                propsBuilder.append(URLEncoder.encode(value, StandardCharsets.UTF_8));
            }

            first = false;
        }

        return this.host + "?" + propsBuilder;
    }
}
