package com.lambogenius.mule.extension.gsm.properties.provider.api;

import java.util.List;

import org.mule.runtime.extension.api.annotation.Configuration;
import org.mule.runtime.extension.api.annotation.param.Optional;
import org.mule.runtime.extension.api.annotation.param.Parameter;
import org.mule.runtime.extension.api.annotation.param.display.DisplayName;
import org.mule.runtime.extension.api.annotation.param.display.Placement;

import com.lambogenius.mule.extension.gsm.properties.provider.utils.GsmFile;

/**
 * @author Guotham.Li
 *
 */
@Configuration(name = "config")
public class GcpGsmPropertiesProviderConfiguration {

	@DisplayName("GCP Project Name")
	@Parameter
	@Optional(defaultValue = "${GCP_PROJECT_NAME}")
	private String gcpProjectName;

	@DisplayName("Fail on missing property?")
	@Parameter
	@Optional(defaultValue = "true")
	private boolean fail_on_missing_property;

    @Parameter
    @Optional
    @Placement(tab = "Files")
    @DisplayName("Files")
    private List<GsmFile> files;


}