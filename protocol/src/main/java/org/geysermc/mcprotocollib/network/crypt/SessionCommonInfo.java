package org.geysermc.mcprotocollib.network.crypt;

import javax.crypto.Mac;
import java.nio.ByteBuffer;

public record SessionCommonInfo(int protocolVersion, long salt, boolean authenticationRequested) {
    public void addToDigest(Mac mac) {
        mac.update(ByteBuffer.allocate(4).putInt(this.protocolVersion).array());
        mac.update((byte)'+');
        mac.update(ByteBuffer.allocate(8).putLong(this.salt).array());
        mac.update((byte)'+');
        mac.update((byte)(this.authenticationRequested ? 1 : 2));
    }
}
