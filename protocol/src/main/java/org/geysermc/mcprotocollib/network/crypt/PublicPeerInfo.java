package org.geysermc.mcprotocollib.network.crypt;

import javax.crypto.Mac;
import java.nio.charset.StandardCharsets;
import java.security.PublicKey;

public record PublicPeerInfo(PublicKey publicKey, String name) {
    public void addToDigest(Mac mac) {
        mac.update(this.name.getBytes(StandardCharsets.UTF_8));
        mac.update((byte)'+');
        mac.update(this.publicKey.getEncoded());
    }
}
