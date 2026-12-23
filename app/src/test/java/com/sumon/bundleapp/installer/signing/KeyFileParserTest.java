package com.sumon.bundleapp.installer.signing;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.nio.charset.StandardCharsets;
import java.security.KeyPairGenerator;
import java.security.PrivateKey;
import java.util.Base64;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertThrows;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28)
public class KeyFileParserTest {
    @Test
    public void parsesDerAndPemPkcs8ForRsaAndEc() throws Exception {
        for (String algorithm : new String[]{"RSA", "EC"}) {
            KeyPairGenerator generator = KeyPairGenerator.getInstance(algorithm);
            generator.initialize(algorithm.equals("RSA") ? 2048 : 256);
            PrivateKey key = generator.generateKeyPair().getPrivate();
            byte[] der = key.getEncoded();
            byte[] pem = ("-----BEGIN PRIVATE KEY-----\n" +
                    Base64.getMimeEncoder().encodeToString(der) +
                    "\n-----END PRIVATE KEY-----\n").getBytes(StandardCharsets.US_ASCII);
            assertArrayEquals(der, KeyFileParser.parsePrivateKey(der, null).getEncoded());
            assertArrayEquals(der, KeyFileParser.parsePrivateKey(pem, null).getEncoded());
        }
    }

    @Test
    public void rejectsInvalidKey() {
        assertThrows(Exception.class, () -> KeyFileParser.parsePrivateKey(new byte[]{1, 2, 3}, null));
    }
}
