package com.lambogenius.mule.extension.gsm.properties.provider.utils;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.security.InvalidParameterException;
import org.junit.Test;

public class GsmPropertyTest {

    @Test
    public void versionWithoutLeadingAt() {
        GsmProperty p = GsmProperty.parse("2@db-password");
        assertEquals("db-password", p.getKey());
        assertEquals("2", p.getVersion());
        assertFalse(p.isFile());
    }

    @Test
    public void allLatestNotationsAreEquivalent() {
        assertEquals(GsmProperty.parse("db-password"), GsmProperty.parse("@@db-password"));
        assertEquals(GsmProperty.parse("db-password"), GsmProperty.parse("@latest@db-password"));
        assertEquals(GsmProperty.parse("db-password"), GsmProperty.parse("@db-password"));
    }

    @Test
    public void fileWithSingleSeparatorUsesSecretNameNotPath() {
        GsmProperty p = GsmProperty.parse("file://keys/id_rsa.pub@ssh-public-key");
        assertEquals("ssh-public-key", p.getKey());
        assertEquals("latest", p.getVersion());
        assertEquals("keys", p.getFilePath());
        assertEquals("id_rsa.pub", p.getFileName());
        assertTrue(p.isFileEncoded());
    }

    @Test
    public void plainFileWithoutDirectory() {
        GsmProperty p = GsmProperty.parse("file-plain://partner_public_key@3@partner-public-key");
        assertEquals("partner-public-key", p.getKey());
        assertEquals("3", p.getVersion());
        assertEquals("", p.getFilePath());
        assertEquals("partner_public_key", p.getFileName());
        assertFalse(p.isFileEncoded());
    }

    @Test(expected = InvalidParameterException.class)
    public void fileWithoutSecretIsRejected() {
        GsmProperty.parse("file://keys/id_rsa.pub");
    }

    @Test(expected = InvalidParameterException.class)
    public void missingSecretNameIsRejected() {
        GsmProperty.parse("@2@");
    }
}
