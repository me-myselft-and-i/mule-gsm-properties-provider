package com.lambogenius.mule.extension.gsm.properties.provider.api;

// import org.identityconnectors.common.security.GuardedString;
import static org.junit.Assert.assertEquals;

import com.lambogenius.mule.extension.gsm.properties.provider.utils.GsmProperty;
import org.junit.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class GcpSecretManagerTest {
    private final Logger LOGGER = LoggerFactory.getLogger(GcpSecretManagerTest.class);

    //@Test
    public void getKeyValue() {
        GcpSecretManager g = new GcpSecretManager("my-gcp-project");
        String key = "dev_db-username";
        String expectedS = "**********************";
        LOGGER.debug("getting secret for " + key);

        String actualS = g.getKeyValue(key);

        LOGGER.debug("secret is " + actualS);

        assertEquals(expectedS, actualS);
    }

    @Test
    public void gsm_secret_is_file_encodedparse_test() {
        // String param1 =
        // "lg-gsm::file://./src/main/resources/partner_ssh_keys.pri@@qa_partner-ssh-private-key";
        String param1 =
                "file://./src/main/resources/partner_ssh_keys.pri@@qa_partner-ssh-private-key";
        LOGGER.debug("testing " + param1);
        GsmProperty gsmProperties = GsmProperty.parse(param1);

        assertEquals("qa_partner-ssh-private-key", gsmProperties.getKey());
        assertEquals("latest", gsmProperties.getVersion());
        assertEquals(true, gsmProperties.isFile());
        assertEquals(true, gsmProperties.isFileEncoded());
        assertEquals("partner_ssh_keys.pri", gsmProperties.getFileName());
        assertEquals("./src/main/resources", gsmProperties.getFilePath());
    }

    @Test
    public void gsm_secret_is_file_encodedparse_test2() {
        // String param1 =
        // "lg-gsm::file://./src/main/resources/partner_ssh_keys.pri@@qa_partner-ssh-private-key";
        String param1 =
                "file://./src/main/resources/partner_ssh_keys.pri@2@qa_partner-ssh-private-key";
        LOGGER.debug("testing " + param1);
        GsmProperty gsmProperties = GsmProperty.parse(param1);

        assertEquals("qa_partner-ssh-private-key", gsmProperties.getKey());
        assertEquals("2", gsmProperties.getVersion());
        assertEquals(true, gsmProperties.isFile());
        assertEquals(true, gsmProperties.isFileEncoded());
        assertEquals("partner_ssh_keys.pri", gsmProperties.getFileName());
        assertEquals("./src/main/resources", gsmProperties.getFilePath());
    }

    @Test
    public void gsm_secret_is_file_encodedparse_test3() {
        // String param1 =
        // "lg-gsm::file://./src/main/resources/partner_ssh_keys.pri@@qa_partner-ssh-private-key";
        String param1 = "@2@qa_partner-ssh-private-key";
        LOGGER.debug("testing " + param1);
        GsmProperty gsmProperties = GsmProperty.parse(param1);

        assertEquals("qa_partner-ssh-private-key", gsmProperties.getKey());
        assertEquals("2", gsmProperties.getVersion());
        assertEquals(false, gsmProperties.isFile());
        assertEquals(false, gsmProperties.isFileEncoded());
        assertEquals(null, gsmProperties.getFileName());
        assertEquals(null, gsmProperties.getFilePath());
    }

    @Test
    public void gsm_secret_is_file_encodedparse_test4() {
        // String param1 =
        // "lg-gsm::file://./src/main/resources/partner_ssh_keys.pri@@qa_partner-ssh-private-key";
        String param1 = "qa_partner-ssh-private-key";
        LOGGER.debug("testing " + param1);
        GsmProperty gsmProperties = GsmProperty.parse(param1);

        assertEquals("qa_partner-ssh-private-key", gsmProperties.getKey());
        assertEquals("latest", gsmProperties.getVersion());
        assertEquals(false, gsmProperties.isFile());
        assertEquals(false, gsmProperties.isFileEncoded());
        assertEquals(null, gsmProperties.getFileName());
        assertEquals(null, gsmProperties.getFilePath());
    }

    @Test
    public void gsm_secret_is_file_plain_parse_test() {
        // String param1 =
        // "lg-gsm::file://./src/main/resources/partner_ssh_keys.pri@@qa_partner-ssh-private-key";
        String param1 =
            "file-plain://./src/main/resources/partner_ssh_keys.pri@2@qa_partner-ssh-private-key";
        LOGGER.debug("testing " + param1);
        GsmProperty gsmProperties = GsmProperty.parse(param1);

        assertEquals("qa_partner-ssh-private-key", gsmProperties.getKey());
        assertEquals("2", gsmProperties.getVersion());
        assertEquals(true, gsmProperties.isFile());
        assertEquals(false, gsmProperties.isFileEncoded());
        assertEquals("partner_ssh_keys.pri", gsmProperties.getFileName());
        assertEquals("./src/main/resources", gsmProperties.getFilePath());
    }
    

}
