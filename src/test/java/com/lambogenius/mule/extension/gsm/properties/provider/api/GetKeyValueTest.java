package com.lambogenius.mule.extension.gsm.properties.provider.api;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.junit.Before;
import org.junit.Test;
import org.mule.runtime.deployment.model.api.DeploymentInitException;

/** Exercises GcpGsmConfigurationPropertiesProviderFactory.getKeyValue against a stubbed Secret Manager. */
public class GetKeyValueTest {

    /** Stub that serves secrets from a map and counts lookups; unknown secrets return null like the real client. */
    static class StubSecretManager extends GcpSecretManager {
        final Map<String, String> secrets = new HashMap<>();
        int lookups = 0;

        StubSecretManager() {
            super("test-project");
        }

        @Override
        public String getKeyValue(String key, String version) {
            lookups++;
            return secrets.get(key + "/" + version);
        }
    }

    private GcpGsmConfigurationPropertiesProviderFactory factory;
    private StubSecretManager stub;

    @Before
    public void setUp() {
        factory = new GcpGsmConfigurationPropertiesProviderFactory();
        stub = new StubSecretManager();
        factory.gcpSecretManager = stub;
        GcpGsmConfigurationPropertiesProviderFactory.propertyCache = new ConcurrentHashMap<>();
        stub.secrets.put("db-password/latest", "s3cret");
        stub.secrets.put("db-password/2", "old-s3cret");
    }

    @Test
    public void returnsLatestAndPinnedVersions() {
        factory.fail_on_missing_property = "true";
        assertEquals("s3cret", factory.getKeyValue("db-password", "test-project"));
        assertEquals("s3cret", factory.getKeyValue("@@db-password", "test-project"));
        assertEquals("old-s3cret", factory.getKeyValue("@2@db-password", "test-project"));
        assertEquals("old-s3cret", factory.getKeyValue("2@db-password", "test-project"));
    }

    @Test(expected = DeploymentInitException.class)
    public void missingSecretFailsWhenFailOnMissingIsTrue() {
        factory.fail_on_missing_property = "true";
        factory.getKeyValue("does-not-exist", "test-project");
    }

    @Test(expected = DeploymentInitException.class)
    public void missingSecretFailsWithDataWeaveTrueLiteral() {
        factory.fail_on_missing_property = "#[true]";
        factory.getKeyValue("does-not-exist", "test-project");
    }

    @Test(expected = DeploymentInitException.class)
    public void missingSecretFailsWhenAttributeIsAbsent() {
        factory.fail_on_missing_property = null;
        factory.getKeyValue("does-not-exist", "test-project");
    }

    @Test
    public void missingSecretIsEmptyWhenFailOnMissingIsFalse() {
        factory.fail_on_missing_property = "#[false]";
        assertEquals("", factory.getKeyValue("does-not-exist", "test-project"));
    }

    @Test
    public void optionalMarkerReturnsEmptyForMissingSecretAndStripsMarker() {
        factory.fail_on_missing_property = "true";
        assertEquals("", factory.getKeyValue("?does-not-exist", "test-project"));
        assertEquals("s3cret", factory.getKeyValue("?db-password", "test-project"));
    }

    @Test
    public void updateCacheForcesFreshLookup() {
        factory.fail_on_missing_property = "true";
        assertEquals("s3cret", factory.getKeyValue("db-password", "test-project"));
        assertEquals("s3cret", factory.getKeyValue("db-password", "test-project"));
        assertEquals(1, stub.lookups);

        stub.secrets.put("db-password/latest", "rotated");
        assertEquals("", factory.getKeyValue("##updateCache##", "test-project"));
        assertEquals(1, stub.lookups);

        assertEquals("rotated", factory.getKeyValue("db-password", "test-project"));
        assertEquals(2, stub.lookups);
    }

    @Test
    public void parseBooleanParameter() {
        assertTrue(GcpGsmConfigurationPropertiesProviderFactory.parseBooleanParameter(null, true));
        assertTrue(GcpGsmConfigurationPropertiesProviderFactory.parseBooleanParameter("", true));
        assertTrue(GcpGsmConfigurationPropertiesProviderFactory.parseBooleanParameter("TRUE", false));
        assertTrue(GcpGsmConfigurationPropertiesProviderFactory.parseBooleanParameter(" #[ true ] ", false));
        assertFalse(GcpGsmConfigurationPropertiesProviderFactory.parseBooleanParameter("false", true));
        assertFalse(GcpGsmConfigurationPropertiesProviderFactory.parseBooleanParameter("#[false]", true));
    }
}
