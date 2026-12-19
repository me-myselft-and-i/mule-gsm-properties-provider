package com.lambogenius.mule.extension.gsm.properties.provider.api;

import org.mule.runtime.api.component.ComponentIdentifier;
import org.mule.runtime.extension.api.annotation.Configurations;
import org.mule.runtime.extension.api.annotation.Export;
import org.mule.runtime.extension.api.annotation.Extension;
import org.mule.runtime.extension.api.annotation.dsl.xml.Xml;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** @author Guotham.Li */
@Xml(prefix = "lambogenius-gcp-gsm-properties-provider")
@Extension(name = "LamboGenius GCP GSM Properties Provider")
@Configurations({GcpGsmPropertiesProviderConfiguration.class})
@Export(
    classes = {GcpGsmConfigurationPropertiesProviderFactory.class},
    resources = {
        "META-INF/services/org.mule.runtime.properties.api.ConfigurationPropertiesProviderFactory"
    })
public class GcpGsmPropertiesProviderExtension {
  public static final String EXTENSION_NAMESPACE = "lambogenius-gcp-gsm-properties-provider";

  public static final ComponentIdentifier REGISTRY_PROPERTIES_PROVIDER =
      ComponentIdentifier.builder()
          .namespace("lambogenius-gcp-gsm-properties-provider")
          .name("config")
          .build();

  @SuppressWarnings("unused")
  private static final Logger LOGGER =
      LoggerFactory.getLogger(GcpGsmPropertiesProviderExtension.class);
}
