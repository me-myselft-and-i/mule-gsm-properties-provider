/* (C)2024 */
package com.lambogenius.mule.extension.gsm.properties.provider.api;

import com.google.cloud.secretmanager.v1.AccessSecretVersionResponse;
import com.google.cloud.secretmanager.v1.SecretManagerServiceClient;
import com.google.cloud.secretmanager.v1.SecretVersionName;
//import org.identityconnectors.common.security.GuardedString;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.charset.Charset;
import java.util.Map;
import java.util.Properties;
import java.util.concurrent.ConcurrentHashMap;

public class GcpSecretManager {

    private static Logger LOGGER = LoggerFactory.getLogger(GcpSecretManager.class);

    private static Map<String, String> secrets = new ConcurrentHashMap<String, String>();
    private final String gcpProjectId;
    private Properties propertiesOverride;

    public GcpSecretManager(String gcpProjectId) {

        this.gcpProjectId = gcpProjectId;

        if (secrets == null) {
            secrets = new ConcurrentHashMap<String, String>();
        }


    }

    /** Drops every cached secret so the next lookup reads from GCP again. */
    public static void clearCache() {
        secrets.clear();
    }

    /** @return the latest secret value, or {@code null} if it doesn't exist or can't be read */
    public String getKeyValue(String key) {
        return getCacheOrRefresh(key, "latest");
    }

    /** @return the secret value for the version, or {@code null} if it doesn't exist or can't be read */
    public String getKeyValue(String key, String version) {
        return getCacheOrRefresh(key, version);
    }

    private String getCacheOrRefresh(String secretName, String version) {
        if (!secrets.containsKey(secretName + "/" + version)) {
            LOGGER.debug("Refreshing secret value from GCP: " + secretName + "/" + version);
            String result = getSecret(secretName, version);
            if (result != null) {
                secrets.putIfAbsent(secretName + "/" + version, result);
            }
            return result;
        } else {
            LOGGER.debug("Retrieving secret value from Cache: " + secretName + "/" + version);
            return secrets.get(secretName + "/" + version);
        }
    }

    private String getSecret(String secretName, String version) {

        LOGGER.debug("Starting to retrieve secret from GCP Secret Manager: " + this.toString());

        try (SecretManagerServiceClient client = SecretManagerServiceClient.create()) {
            LOGGER.debug("Retrieving secret (" + secretName + ") from GCP Secret Manager");
            SecretVersionName secretVersionName = SecretVersionName.of(gcpProjectId, secretName, version);
            AccessSecretVersionResponse response = client.accessSecretVersion(secretVersionName);
            return new String(response.getPayload()
                                             .getData()
                                             .toString(Charset.defaultCharset())
                                             .toCharArray());

        } catch (Exception e) {
            LOGGER.error("Failed to retrieve secret (" + secretName + ", version " + version + ") from GCP Secret Manager", e);
        }finally{
            LOGGER.debug("finished retrieving secret from GCP Secret Manager: " + this.toString());

        }

        return null;
    }



}
