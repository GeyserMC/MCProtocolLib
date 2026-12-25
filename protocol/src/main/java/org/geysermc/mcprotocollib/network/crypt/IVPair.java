package org.geysermc.mcprotocollib.network.crypt;

import javax.crypto.spec.IvParameterSpec;
import java.util.Arrays;
import java.util.Random;

public record IVPair(IvParameterSpec serverToClient, IvParameterSpec clientToServer) {
    public IVPair(byte[] seed) {
        this(new Random(Arrays.hashCode(seed)));
    }

    private IVPair(Random random) {
        this(new IvParameterSpec(nextIv(random)), new IvParameterSpec(nextIv(random)));
    }

    private static byte[] nextIv(Random random) {
        byte[] bytes = new byte[16];
        random.nextBytes(bytes);
        return bytes;
    }
}
