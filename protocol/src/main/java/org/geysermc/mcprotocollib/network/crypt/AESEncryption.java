package org.geysermc.mcprotocollib.network.crypt;

import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import java.security.GeneralSecurityException;
import java.security.Key;

/**
 * An encryption implementation using "AES/CFB8/NoPadding" encryption.
 */
public class AESEncryption implements PacketEncryption {
    private final Cipher inCipher;
    private final Cipher outCipher;

    /**
     * Creates a new AESEncryption instance.
     *
     * @param inKey Key to use when decrypting data.
     * @param outKey Key to use when encrypting data.
     * @param inIv IV to use when decrypting data.
     * @param outIv IV to use when encrypting data.
     * @throws GeneralSecurityException If a security error occurs.
     */
    public AESEncryption(Key inKey, Key outKey, IvParameterSpec inIv, IvParameterSpec outIv) throws GeneralSecurityException {
        this.inCipher = Cipher.getInstance("AES/CFB8/NoPadding");
        this.inCipher.init(Cipher.DECRYPT_MODE, inKey, inIv);

        this.outCipher = Cipher.getInstance("AES/CFB8/NoPadding");
        this.outCipher.init(Cipher.ENCRYPT_MODE, outKey, outIv);
    }

    @Override
    public void decrypt(byte[] input, int inputOffset, int inputLength, byte[] output, int outputOffset) throws Exception {
        this.inCipher.update(input, inputOffset, inputLength, output, outputOffset);
    }

    @Override
    public void encrypt(byte[] input, int inputOffset, int inputLength, byte[] output, int outputOffset) throws Exception {
        this.outCipher.update(input, inputOffset, inputLength, output, outputOffset);
    }
}
