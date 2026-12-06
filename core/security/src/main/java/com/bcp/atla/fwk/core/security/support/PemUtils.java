package com.bcp.atla.fwk.core.security.support;

import jakarta.xml.bind.DatatypeConverter;
import java.security.KeyFactory;
import java.security.NoSuchAlgorithmException;
import java.security.PublicKey;
import java.security.spec.EncodedKeySpec;
import java.security.spec.InvalidKeySpecException;
import java.security.spec.X509EncodedKeySpec;
import org.jboss.logging.Logger;

public class PemUtils {

    private static final Logger LOG = Logger.getLogger(PemUtils.class);

    public static PublicKey readPublicKeyFromString(String pemContent, String algorithm) {
        byte[] bytes = DatatypeConverter.parseBase64Binary(pemContent);
        return getPublicKey(bytes, algorithm);
    }

    private static PublicKey getPublicKey(byte[] keyBytes, String algorithm) {
        PublicKey publicKey = null;
        try {
            KeyFactory kf = KeyFactory.getInstance(algorithm);
            EncodedKeySpec keySpec = new X509EncodedKeySpec(keyBytes);
            publicKey = kf.generatePublic(keySpec);
        } catch (NoSuchAlgorithmException e) {
            LOG.error("Could not reconstruct the public key, the given algorithm could not be found");
        } catch (InvalidKeySpecException e) {
            LOG.error("Could not reconstruct the public key");
        }
        return publicKey;
    }
}
