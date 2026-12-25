package org.geysermc.mcprotocollib.network.crypt;

import javax.crypto.Mac;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.security.GeneralSecurityException;

// Remove this after changing to Java 25+ (See javax.crypto.KDF)
public class HKDF {
    private static final String HMAC = "HmacSHA256";
    private static final int HASH_LEN = 32;

    private final byte[] prk;

    public HKDF(byte[] ikm, byte[] salt) throws GeneralSecurityException {
        Mac hmacObj = Mac.getInstance("HmacSHA256");
        hmacObj.init(new SecretKeySpec(salt, "HmacSHA256"));
        this.prk = hmacObj.doFinal(ikm);
    }

    private byte[] expand(byte[] info, int length) throws GeneralSecurityException {
        if (length > 255 * HASH_LEN) throw new IllegalArgumentException("length too large");
        Mac mac = Mac.getInstance(HMAC);
        mac.init(new SecretKeySpec(prk, HMAC));

        byte[] out = new byte[length];
        byte[] t = new byte[0];
        int pos = 0;
        for (int i = 1; pos < length; i++) {
            mac.update(t);
            mac.update(info);
            mac.update((byte) i);
            t = mac.doFinal();
            int n = Math.min(t.length, length - pos);
            System.arraycopy(t, 0, out, pos, n);
            pos += n;
        }
        return out;
    }

    public SecretKey deriveKey(String alg, byte[] info, int length) throws GeneralSecurityException {
        return new SecretKeySpec(expand(info, length), alg);
    }
}
