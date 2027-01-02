package com.kryzowatch.test;

import android.content.Context;
import android.security.keystore.KeyGenParameterSpec;
import android.security.keystore.KeyProperties;

import org.json.JSONObject;

import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.security.KeyPairGenerator;
import java.security.KeyStore;
import java.security.MessageDigest;
import java.security.Signature;
import java.security.interfaces.ECPublicKey;
import java.security.spec.ECGenParameterSpec;
import java.util.Arrays;
import java.util.Base64;

/**
 * Per-install Kryzowatch device identity.
 * The private key is generated and retained by Android Keystore and is never exported.
 */
public final class DeviceKeyStore {
    private static final String PROVIDER = "AndroidKeyStore";
    private static final String ALIAS = "kryzowatch.drm.device.p256.v1";

    private DeviceKeyStore() {}

    private static KeyStore loadStore() throws Exception {
        KeyStore store = KeyStore.getInstance(PROVIDER);
        store.load(null);
        return store;
    }

    public static synchronized JSONObject getOrCreatePublicJwk(Context context) throws Exception {
        KeyStore store = loadStore();
        if (!store.containsAlias(ALIAS)) {
            KeyPairGenerator generator = KeyPairGenerator.getInstance(
                    KeyProperties.KEY_ALGORITHM_EC, PROVIDER);
            generator.initialize(new KeyGenParameterSpec.Builder(
                    ALIAS,
                    KeyProperties.PURPOSE_SIGN | KeyProperties.PURPOSE_VERIFY)
                    .setAlgorithmParameterSpec(new ECGenParameterSpec("secp256r1"))
                    .setDigests(KeyProperties.DIGEST_SHA256)
                    .build());
            generator.generateKeyPair();
            store = loadStore();
        }
        ECPublicKey publicKey = (ECPublicKey) store.getCertificate(ALIAS).getPublicKey();
        return new JSONObject()
                .put("kty", "EC")
                .put("crv", "P-256")
                .put("x", base64Url(fixed32(publicKey.getW().getAffineX())))
                .put("y", base64Url(fixed32(publicKey.getW().getAffineY())));
    }

    public static synchronized String sign(Context context, String message) throws Exception {
        KeyStore store = loadStore();
        if (!store.containsAlias(ALIAS)) {
            throw new IllegalStateException("Device DRM key has not been created");
        }
        Signature signer = Signature.getInstance("SHA256withECDSA");
        signer.initSign((java.security.PrivateKey) store.getKey(ALIAS, null));
        signer.update(message.getBytes(StandardCharsets.UTF_8));
        return base64Url(derToRaw(signer.sign()));
    }

    public static synchronized String fingerprint(Context context) throws Exception {
        byte[] digest = MessageDigest.getInstance("SHA-256")
                .digest(getOrCreatePublicJwk(context).toString().getBytes(StandardCharsets.UTF_8));
        StringBuilder result = new StringBuilder();
        for (int i = 0; i < 8; i++) result.append(String.format("%02X", digest[i]));
        return result.toString();
    }

    private static byte[] fixed32(BigInteger value) {
        byte[] source = value.toByteArray();
        byte[] out = new byte[32];
        int start = Math.max(0, source.length - 32);
        int length = Math.min(32, source.length);
        System.arraycopy(source, start, out, 32 - length, length);
        return out;
    }

    private static String base64Url(byte[] value) {
        return Base64.getUrlEncoder().withoutPadding().encodeToString(value);
    }

    // Android's Signature API returns ASN.1 DER; WebCrypto ECDSA verification expects r||s.
    private static byte[] derToRaw(byte[] der) throws Exception {
        if (der.length < 8 || der[0] != 0x30) throw new IllegalArgumentException("Invalid ECDSA signature");
        int offset = 2;
        if ((der[1] & 0xff) > 0x80) {
            int count = (der[1] & 0x7f);
            offset = 2 + count;
        }
        if (der[offset++] != 0x02) throw new IllegalArgumentException("Invalid ECDSA r");
        int rLength = der[offset++] & 0xff;
        byte[] r = Arrays.copyOfRange(der, offset, offset + rLength);
        offset += rLength;
        if (der[offset++] != 0x02) throw new IllegalArgumentException("Invalid ECDSA s");
        int sLength = der[offset++] & 0xff;
        byte[] s = Arrays.copyOfRange(der, offset, offset + sLength);
        byte[] raw = new byte[64];
        copyInteger(r, raw, 0);
        copyInteger(s, raw, 32);
        return raw;
    }

    private static void copyInteger(byte[] integer, byte[] output, int targetOffset) {
        int start = integer.length > 32 && integer[0] == 0 ? integer.length - 32 : Math.max(0, integer.length - 32);
        int length = Math.min(32, integer.length);
        System.arraycopy(integer, start, output, targetOffset + 32 - length, length);
    }
}
