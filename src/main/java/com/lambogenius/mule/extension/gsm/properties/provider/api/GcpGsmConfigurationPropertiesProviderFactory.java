package com.lambogenius.mule.extension.gsm.properties.provider.api;

import com.jayway.jsonpath.Configuration;
import com.jayway.jsonpath.JsonPath;
import com.jayway.jsonpath.Option;
import com.jayway.jsonpath.ParseContext;
import com.lambogenius.mule.extension.gsm.properties.provider.api.GcpSecretManager;
import com.lambogenius.mule.extension.gsm.properties.provider.utils.GsmProperty;
import com.lambogenius.mule.extension.gsm.properties.provider.utils.SecretFileUtil;

import org.apache.commons.lang3.StringUtils;
//import org.identityconnectors.common.security.GuardedString;
import org.mule.runtime.api.component.ComponentIdentifier;
import org.mule.runtime.api.i18n.I18nMessageFactory;
//import org.mule.runtime.config.api.dsl.model.ConfigurationParameters;
import org.mule.runtime.ast.api.ComponentParameterAst;
import org.mule.runtime.properties.api.ResourceProvider;
import org.mule.runtime.properties.api.ConfigurationPropertiesProvider;
import org.mule.runtime.properties.api.ConfigurationPropertiesProviderFactory;
import org.mule.runtime.properties.api.ConfigurationProperty;
import org.mule.runtime.ast.api.ComponentAst;
import org.mule.runtime.deployment.model.api.DeploymentInitException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.file.Paths;
import java.util.Optional;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.LinkedBlockingDeque;
import java.util.function.UnaryOperator;

/**
 * @author Guotham.Li
 *
 */
public class GcpGsmConfigurationPropertiesProviderFactory implements ConfigurationPropertiesProviderFactory {
	
	private final Logger LOGGER = LoggerFactory.getLogger(GcpGsmConfigurationPropertiesProviderFactory.class);
	private static final String CUSTOM_PROPERTIES_PREFIX = "lg-gsm::";
	public static final ComponentIdentifier SECURE_CONFIGURATION_PROPERTIES = ComponentIdentifier.builder()
			.namespace("lambogenius-gcp-gsm-properties-provider").name("config").build();
    String fail_on_missing_property;

	static BlockingQueue<String> blockingQueue = new LinkedBlockingDeque<>(1);

    //static ConcurrentMap<String, GuardedString> propertyCache;
    static ConcurrentMap<String, String> propertyCache;

	Configuration conf = Configuration.defaultConfiguration();
	Configuration conf2 = conf.addOptions(new Option[] { Option.DEFAULT_PATH_LEAF_TO_NULL })
			.addOptions(new Option[] { Option.SUPPRESS_EXCEPTIONS });

	ParseContext pasrer = JsonPath.using(conf2);
    GcpSecretManager gcpSecretManager;
    private String gcpProjectName = null;

    public GcpGsmConfigurationPropertiesProviderFactory() {
		this.LOGGER.info("LamboGenius GCP GSM Properties Provider factory instantiating");
	}

	public ComponentIdentifier getSupportedComponentIdentifier() {
        LOGGER.trace("calling getSupportedComponentIdentifier()");
		return GcpGsmPropertiesProviderExtension.REGISTRY_PROPERTIES_PROVIDER;

	}

	public ConfigurationPropertiesProvider createProvider(ComponentAst parameters, UnaryOperator<String> var2, ResourceProvider externalResourceProvider) { //ComponentAst parameters, ResourceProvider externalResourceProvider) {
        LOGGER.trace("calling createProvider()");
        for(ComponentParameterAst param: parameters.getParameters()){
            LOGGER.debug("parameter groupModel(" + param.getGroupModel().getName() + "): "+ param.getModel().getName() + " = " + param.getResolvedRawValue());
            if(param.getModel().getName().equals("gcpProjectName")){
                gcpProjectName = param.getResolvedRawValue();
            }else if(param.getModel().getName().equals("fail_on_missing_property")){
                fail_on_missing_property = param.getResolvedRawValue();
            }

        }

		gcpSecretManager = new GcpSecretManager(gcpProjectName);
		propertyCache = new ConcurrentHashMap<>();

        LOGGER.trace("createProvider() returning new provider");

       return new ConfigurationPropertiesProvider() {
           private final Logger LOGGER2 = LoggerFactory.getLogger(GcpGsmConfigurationPropertiesProviderFactory.class);

           @Override
           public String getDescription() {
               LOGGER2.trace("getDescription() is called");

               return "LamboGenius GCP GSM Properties Provider";
			}

            @Override
			public Optional<ConfigurationProperty> provide(String configurationAttributeKey) {
               LOGGER2.debug("getConfigurationProperty(" + configurationAttributeKey + ")");

				if (configurationAttributeKey.startsWith(CUSTOM_PROPERTIES_PREFIX)) {
					final String effectiveKey = configurationAttributeKey.substring(CUSTOM_PROPERTIES_PREFIX.length());
                    LOGGER2.debug("effectiveKey(" + effectiveKey + ")");

                    return Optional.of(new ConfigurationProperty() {
						public Object getSource() {
							return "custom provider source";
						}

                        @Override
                        public String getValue() {
                            return getRawValue().toString();
                        }

                        public Object getRawValue() {
							return getKeyValue(effectiveKey, gcpProjectName);
						}

						public String getKey() {
							return effectiveKey;
						}
					});
				}
				return Optional.empty();
			}
		};
	}

	/** Reserved key that clears every cached secret instead of reading one. */
	static final String UPDATE_CACHE_KEY = "##updateCache##";

	/** A key starting with this marker is optional: a missing secret resolves to "" even when fail_on_missing_property is true. */
	static final String OPTIONAL_MARKER = "?";

	String getKeyValue(String param, String gcpProjectName) {
		LOGGER.debug("getKeyValue(" + param + ", " + gcpProjectName + ")");

		if (UPDATE_CACHE_KEY.equals(param)) {
			LOGGER.info("Clearing GSM secret caches");
			propertyCache.clear();
			GcpSecretManager.clearCache();
			return "";
		}

		boolean optional = param.startsWith(OPTIONAL_MARKER);
		String effectiveParam = optional ? param.substring(OPTIONAL_MARKER.length()) : param;

		try {
			GsmProperty gsmProperties = GsmProperty.parse(effectiveParam);

			String secretCachedKey = "gsm/key/" + gsmProperties.getKey() + "/version/" + gsmProperties.getVersion();
			LOGGER.debug("secretCachedKey ::" + secretCachedKey);

			String secretValue = propertyCache.get(secretCachedKey);
			if (secretValue == null) {
				secretValue = gcpSecretManager.getKeyValue(gsmProperties.getKey(), gsmProperties.getVersion());
				if (secretValue == null) {
					throw new IllegalStateException("Secret '" + gsmProperties.getKey() + "' (version "
							+ gsmProperties.getVersion() + ") was not found or could not be read in GCP project '"
							+ gcpProjectName + "'");
				}
				propertyCache.putIfAbsent(secretCachedKey, secretValue);
			}

			if (gsmProperties.isFile()) {
				SecretFileUtil.storeSecret(gsmProperties.getFileName(), gsmProperties.getFilePath(), secretValue, Optional.empty(), gsmProperties.isFileEncoded());
				return Paths.get((StringUtils.isNotEmpty(gsmProperties.getFilePath()) ? (gsmProperties.getFilePath() + System.getProperty("file.separator")) : "") + gsmProperties.getFileName()).toString();
			}

			return secretValue;

		} catch (Exception e) {
			if (isFailOnMissingProperty() && !optional) {
				LOGGER.warn("Failed to resolve property (" + param + "): " + e.getMessage());
				throw new DeploymentInitException(
						I18nMessageFactory.createStaticMessage("Failed to resolve property (" + param + "): " + e.getMessage()));
			}
			LOGGER.warn("Failed to resolve property (" + param + "), using empty value: " + e.getMessage());
			return "";
		}
	}

	boolean isFailOnMissingProperty() {
		return parseBooleanParameter(fail_on_missing_property, true);
	}

	/**
	 * Reads a boolean config attribute from its raw XML value. Accepts plain values ("true") and
	 * DataWeave literals ("#[true]"); anything other than "false" falls back to the safe default.
	 */
	static boolean parseBooleanParameter(String rawValue, boolean defaultValue) {
		if (rawValue == null) {
			return defaultValue;
		}
		String value = rawValue.trim();
		if (value.startsWith("#[") && value.endsWith("]")) {
			value = value.substring(2, value.length() - 1).trim();
		}
		if (value.isEmpty()) {
			return defaultValue;
		}
		return !"false".equalsIgnoreCase(value);
	}

}
