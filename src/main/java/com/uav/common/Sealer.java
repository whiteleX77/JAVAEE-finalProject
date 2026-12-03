package com.uav.common;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

@Component
public class Sealer {
    private static final int IV = 12;
    private final SecureRandom rnd = new SecureRandom();
    private final SecretKeySpec key;

    public Sealer(@Value("${user.key}") String secret) throws GeneralSecurityException {
        byte[] hash = MessageDigest.getInstance("SHA-256").digest(secret.getBytes(StandardCharsets.UTF_8));
        key = new SecretKeySpec(hash, "AES");
    }

    public String seal(String plain) {
        byte[] iv = new byte[IV];
        rnd.nextBytes(iv);
        try {
            byte[] body = run(Cipher.ENCRYPT_MODE, iv, plain.getBytes(StandardCharsets.UTF_8), 0);
            byte[] out = new byte[IV + body.length];
            System.arraycopy(iv, 0, out, 0, IV);
            System.arraycopy(body, 0, out, IV, body.length);
            return Base64.getEncoder().encodeToString(out);
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException(e);
        }
    }

    public String open(String sealed) {
        if (sealed == null) {
            return "没有存，可重置";
        }
        try {
            byte[] in = Base64.getDecoder().decode(sealed);
            return new String(run(Cipher.DECRYPT_MODE, in, in, IV), StandardCharsets.UTF_8);
        } catch (GeneralSecurityException | IllegalArgumentException e) {
            return "解不开，可重置";
        }
    }

    private byte[] run(int mode, byte[] iv, byte[] data, int from) throws GeneralSecurityException {
        Cipher c = Cipher.getInstance("AES/GCM/NoPadding");
        c.init(mode, key, new GCMParameterSpec(128, iv, 0, IV));
        return c.doFinal(data, from, data.length - from);
    }
}
