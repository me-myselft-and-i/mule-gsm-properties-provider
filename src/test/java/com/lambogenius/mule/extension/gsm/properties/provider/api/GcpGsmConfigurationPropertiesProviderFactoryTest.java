package com.lambogenius.mule.extension.gsm.properties.provider.api;

import static org.junit.Assert.assertEquals;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.Spliterator;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.junit.Test;
import org.mule.metadata.api.model.MetadataType;
import org.mule.metadata.api.model.ObjectType;
import org.mule.runtime.api.component.ComponentIdentifier;
import org.mule.runtime.api.component.TypedComponentIdentifier;
import org.mule.runtime.api.component.TypedComponentIdentifier.ComponentType;
import org.mule.runtime.api.component.location.ComponentLocation;
import org.mule.runtime.api.component.location.LocationPart;
import org.mule.runtime.api.meta.Category;
import org.mule.runtime.api.meta.model.ExtensionModel;
import org.mule.runtime.api.meta.model.ExternalLibraryModel;
import org.mule.runtime.api.meta.model.ImportedTypeModel;
import org.mule.runtime.api.meta.model.ModelProperty;
import org.mule.runtime.api.meta.model.OutputModel;
import org.mule.runtime.api.meta.model.SubTypesModel;
import org.mule.runtime.api.meta.model.XmlDslModel;
import org.mule.runtime.api.meta.model.config.ConfigurationModel;
import org.mule.runtime.api.meta.model.connection.ConnectionProviderModel;
import org.mule.runtime.api.meta.model.construct.ConstructModel;
import org.mule.runtime.api.meta.model.display.DisplayModel;
import org.mule.runtime.api.meta.model.error.ErrorModel;
import org.mule.runtime.api.meta.model.function.FunctionModel;
import org.mule.runtime.api.meta.model.notification.NotificationModel;
import org.mule.runtime.api.meta.model.operation.OperationModel;
import org.mule.runtime.api.meta.model.parameter.ParameterGroupModel;
import org.mule.runtime.api.meta.model.source.SourceModel;
import org.mule.runtime.api.util.Pair;
import org.mule.runtime.ast.api.ComponentAst;
import org.mule.runtime.ast.api.ComponentGenerationInformation;
import org.mule.runtime.ast.api.ComponentMetadataAst;
import org.mule.runtime.ast.api.ComponentParameterAst;
import org.mule.runtime.ast.api.util.AstTraversalDirection;
import org.mule.runtime.config.api.dsl.model.ConfigurationParameters;
import org.mule.runtime.properties.api.ConfigurationPropertiesProvider;
import org.mule.runtime.properties.api.ResourceProvider;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class GcpGsmConfigurationPropertiesProviderFactoryTest {
    private final Logger LOGGER = LoggerFactory.getLogger(GcpGsmConfigurationPropertiesProviderFactoryTest.class);

    //@Test
    public void createProvider() {
        GcpGsmConfigurationPropertiesProviderFactory g =
                new GcpGsmConfigurationPropertiesProviderFactory();
        ConfigurationParameters parameters =
                new ConfigurationParameters() {
                    @Override
                    public String getStringParameter(String parameterName) {
                        if (parameterName.equals("gcpProjectName")) {
                            return "your-gcp-project-name-60772b";
                        } else if (parameterName.equals("fail_on_missing_property")) {
                            return "true";
                        }

                        return "";
                    }

                    @Override
                    public List<ConfigurationParameters> getComplexConfigurationParameter(
                            ComponentIdentifier componentIdentifier) {
                        return null;
                    }

                    @Override
                    public List<Pair<ComponentIdentifier, ConfigurationParameters>>
                            getComplexConfigurationParameters() {
                        return null;
                    }
                };
        ResourceProvider externalResourceProvider = null;
        ConfigurationPropertiesProvider actual =
                g.createProvider(new ComponentAst() {
                    @Override
                    public ComponentIdentifier getIdentifier() {
                        return ComponentIdentifier.builder().name("gsm-properties-provider").namespace("lg-gsm").build();
                    }

                    @Override
                    public ComponentType getComponentType() {
                        return ComponentType.OPERATION;
                    }

                    @Override
                    public ComponentLocation getLocation() {
                        return new ComponentLocation () {

                            @Override
                            public String getLocation() {
                                return UUID.randomUUID().toString();
                            }

                            @Override
                            public Optional<String> getFileName() {
                                return Optional.of(UUID.randomUUID().toString());
                            }

                            @Override
                            public Optional<Integer> getLineInFile() {
                                return Optional.of(Integer.valueOf(1));
                            }

                            @Override
                            public List<LocationPart> getParts() {
                                return Stream.of(new LocationPart() {
                                    @Override
                                    public String getPartPath() {
                                        return UUID.randomUUID().toString();
                                    }

                                    @Override
                                    public Optional<TypedComponentIdentifier> getPartIdentifier() {
                                        return Optional.of(TypedComponentIdentifier.builder().identifier(ComponentIdentifier.builder().name("gsm-properties-provider").namespace("lg-gsm").build())
                                                               .type(ComponentType.OPERATION).build());
                                    }

                                    @Override
                                    public Optional<String> getFileName() {
                                        return Optional.of(UUID.randomUUID().toString());
                                    }

                                    @Override
                                    public Optional<Integer> getLineInFile() {
                                        return Optional.of(1);
                                    }
                                }).collect(Collectors.toList());
                            }

                            @Override
                            public TypedComponentIdentifier getComponentIdentifier() {
                                return TypedComponentIdentifier.builder().identifier(ComponentIdentifier.builder().name("gsm-properties-provider").namespace("lg-gsm").build()).build();
                            }

                            @Override
                            public String getRootContainerName() {
                                return UUID.randomUUID().toString();
                            }
                        };
                    }

                    @Override
                    public ComponentMetadataAst getMetadata() {
                        return ComponentMetadataAst.EMPTY_METADATA;
                    }

                    @Override
                    public ComponentGenerationInformation getGenerationInformation() {
                        return ComponentGenerationInformation.EMPTY_GENERATION_INFO;
                    }

                    @Override
                    public Optional<String> getComponentId() {
                        return Optional.of(UUID.randomUUID().toString());
                    }

                    @Override
                    public Map<String, Object> getAnnotations() {
                        Map<String, Object> a = new HashMap<>();
                        return new HashMap<>();
                    }

                    @Override
                    public ExtensionModel getExtensionModel() {
                        return new ExtensionModel(){

                            @Override
                            public List<FunctionModel> getFunctionModels() {
                                return Stream.of(new FunctionModel() {
                                    @Override
                                    public OutputModel getOutput() {
                                        return null;
                                    }

                                    @Override
                                    public <T extends ModelProperty> Optional<T> getModelProperty(Class<T> aClass) {
                                        return Optional.empty();
                                    }

                                    @Override
                                    public Set<ModelProperty> getModelProperties() {
                                        return null;
                                    }

                                    @Override
                                    public Optional<DisplayModel> getDisplayModel() {
                                        return Optional.empty();
                                    }

                                    @Override
                                    public List<ParameterGroupModel> getParameterGroupModels() {
                                        return null;
                                    }

                                    @Override
                                    public String getDescription() {
                                        return null;
                                    }

                                    @Override
                                    public String getName() {
                                        return null;
                                    }
                                }).collect(Collectors.toList());
                            }

                            @Override
                            public Optional<FunctionModel> getFunctionModel(String s) {
                                return Optional.empty();
                            }

                            @Override
                            public Optional<DisplayModel> getDisplayModel() {
                                return Optional.empty();
                            }

                            @Override
                            public List<ConstructModel> getConstructModels() {
                                return null;
                            }

                            @Override
                            public Optional<ConstructModel> getConstructModel(String s) {
                                return Optional.empty();
                            }

                            @Override
                            public Set<ExternalLibraryModel> getExternalLibraryModels() {
                                return null;
                            }

                            @Override
                            public <T extends ModelProperty> Optional<T> getModelProperty(Class<T> aClass) {
                                return Optional.empty();
                            }

                            @Override
                            public Set<ModelProperty> getModelProperties() {
                                return null;
                            }

                            @Override
                            public String getDescription() {
                                return null;
                            }

                            @Override
                            public String getName() {
                                return null;
                            }

                            @Override
                            public String getVersion() {
                                return null;
                            }

                            @Override
                            public List<ConfigurationModel> getConfigurationModels() {
                                return null;
                            }

                            @Override
                            public Optional<ConfigurationModel> getConfigurationModel(String s) {
                                return Optional.empty();
                            }

                            @Override
                            public List<OperationModel> getOperationModels() {
                                return null;
                            }

                            @Override
                            public Optional<OperationModel> getOperationModel(String s) {
                                return Optional.empty();
                            }

                            @Override
                            public List<ConnectionProviderModel> getConnectionProviders() {
                                return null;
                            }

                            @Override
                            public Optional<ConnectionProviderModel> getConnectionProviderModel(String s) {
                                return Optional.empty();
                            }

                            @Override
                            public List<SourceModel> getSourceModels() {
                                return null;
                            }

                            @Override
                            public Optional<SourceModel> getSourceModel(String s) {
                                return Optional.empty();
                            }

                            @Override
                            public Set<ObjectType> getTypes() {
                                return null;
                            }

                            @Override
                            public Set<String> getResources() {
                                return null;
                            }

                            @Override
                            public Set<String> getPrivilegedPackages() {
                                return null;
                            }

                            @Override
                            public Set<String> getPrivilegedArtifacts() {
                                return null;
                            }

                            @Override
                            public String getVendor() {
                                return null;
                            }

                            @Override
                            public Category getCategory() {
                                return null;
                            }

                            @Override
                            public XmlDslModel getXmlDslModel() {
                                return null;
                            }

                            @Override
                            public Set<SubTypesModel> getSubTypes() {
                                return null;
                            }

                            @Override
                            public Set<ImportedTypeModel> getImportedTypes() {
                                return null;
                            }

                            @Override
                            public Set<ErrorModel> getErrorModels() {
                                return null;
                            }

                            @Override
                            public Set<NotificationModel> getNotificationModels() {
                                return null;
                            }
                        };
                    }

                    @Override
                    public <M> Optional<M> getModel(Class<M> aClass) {
                        return Optional.empty();
                    }

                    @Override
                    public MetadataType getType() {
                        return null;
                    }

                    @Override
                    public ComponentParameterAst getParameter(String s, String s1) {
                        return null;
                    }

                    @Override
                    public Collection<ComponentParameterAst> getParameters() {
                        return null;
                    }

                    @Override
                    public Stream<ComponentAst> recursiveStream() {
                        return null;
                    }

                    @Override
                    public Stream<ComponentAst> recursiveStream(AstTraversalDirection astTraversalDirection) {
                        return null;
                    }

                    @Override
                    public Spliterator<ComponentAst> recursiveSpliterator() {
                        return null;
                    }

                    @Override
                    public Spliterator<ComponentAst> recursiveSpliterator(AstTraversalDirection astTraversalDirection) {
                        return null;
                    }

                    @Override
                    public List<ComponentAst> directChildren() {
                        return null;
                    }

                    @Override
                    public Stream<ComponentAst> directChildrenStream() {
                        return null;
                    }

                    @Override
                    public Spliterator<ComponentAst> directChildrenSpliterator() {
                        return null;
                    }
                }, null, externalResourceProvider);

        String actualS1 =
                actual.provide("lg-gsm::@1@dynamics-username")
                        .get()
                        .toString();
        assertEquals("dynamics-username-v1", actualS1);
        String actualS =
                actual.provide("lg-gsm::dynamics-username")
                        .get()
                        .toString();
        assertEquals("dynamics-username-v2", actualS);
    }



    //@Test
    public void createProvider2() {
        GcpGsmConfigurationPropertiesProviderFactory g =
            new GcpGsmConfigurationPropertiesProviderFactory();
        ConfigurationParameters parameters =
            new ConfigurationParameters() {
                @Override
                public String getStringParameter(String parameterName) {
                    if (parameterName.equals("gcpProjectName")) {
                        return "my-gcp-project";
                    } else if (parameterName.equals("fail_on_missing_property")) {
                        return "true";
                    }

                    return "";
                }

                @Override
                public List<ConfigurationParameters> getComplexConfigurationParameter(
                    ComponentIdentifier componentIdentifier) {
                    return null;
                }

                @Override
                public List<Pair<ComponentIdentifier, ConfigurationParameters>>
                getComplexConfigurationParameters() {
                    return null;
                }
            };
        ResourceProvider externalResourceProvider = null;
        ConfigurationPropertiesProvider actual =
            g.createProvider(new ComponentAst() {
                @Override
                public ComponentIdentifier getIdentifier() {
                    return null;
                }

                @Override
                public ComponentType getComponentType() {
                    return null;
                }

                @Override
                public ComponentLocation getLocation() {
                    return null;
                }

                @Override
                public ComponentMetadataAst getMetadata() {
                    return null;
                }

                @Override
                public ComponentGenerationInformation getGenerationInformation() {
                    return null;
                }

                @Override
                public Optional<String> getComponentId() {
                    return Optional.empty();
                }

                @Override
                public Map<String, Object> getAnnotations() {
                    return null;
                }

                @Override
                public ExtensionModel getExtensionModel() {
                    return null;
                }

                @Override
                public <M> Optional<M> getModel(Class<M> aClass) {
                    return Optional.empty();
                }

                @Override
                public MetadataType getType() {
                    return null;
                }

                @Override
                public ComponentParameterAst getParameter(String s, String s1) {
                    return null;
                }

                @Override
                public Collection<ComponentParameterAst> getParameters() {
                    return null;
                }

                @Override
                public Stream<ComponentAst> recursiveStream() {
                    return null;
                }

                @Override
                public Stream<ComponentAst> recursiveStream(AstTraversalDirection astTraversalDirection) {
                    return null;
                }

                @Override
                public Spliterator<ComponentAst> recursiveSpliterator() {
                    return null;
                }

                @Override
                public Spliterator<ComponentAst> recursiveSpliterator(AstTraversalDirection astTraversalDirection) {
                    return null;
                }

                @Override
                public List<ComponentAst> directChildren() {
                    return null;
                }

                @Override
                public Stream<ComponentAst> directChildrenStream() {
                    return null;
                }

                @Override
                public Spliterator<ComponentAst> directChildrenSpliterator() {
                    return null;
                }
            }, null, externalResourceProvider);


        String key = "lg-gsm::file://./src/main/resources/partner_ssh_keys.pub@@dev_partner-ssh-public-key";
        //String key = "lg-gsm::dev_partner-ssh-public-key";
        String actualS1 =
            actual.provide(key)
                  .get()
                  .toString();

        LOGGER.debug("secret [" + key+"] value [" + actualS1 +"]");
        assertEquals("./src/main/resources/partner_ssh_keys.pub", actualS1);

    }

    //@Test
    public void createProvider3() {
        GcpGsmConfigurationPropertiesProviderFactory g =
            new GcpGsmConfigurationPropertiesProviderFactory();
        ConfigurationParameters parameters =
            new ConfigurationParameters() {
                @Override
                public String getStringParameter(String parameterName) {
                    if (parameterName.equals("gcpProjectName")) {
                        return "my-gcp-project";
                    } else if (parameterName.equals("fail_on_missing_property")) {
                        return "true";
                    }

                    return "";
                }

                @Override
                public List<ConfigurationParameters> getComplexConfigurationParameter(
                    ComponentIdentifier componentIdentifier) {
                    return null;
                }

                @Override
                public List<Pair<ComponentIdentifier, ConfigurationParameters>>
                getComplexConfigurationParameters() {
                    return null;
                }
            };
        ResourceProvider externalResourceProvider = null;
        ConfigurationPropertiesProvider actual =
            g.createProvider(new ComponentAst() {
                @Override
                public ComponentIdentifier getIdentifier() {
                    return null;
                }

                @Override
                public ComponentType getComponentType() {
                    return null;
                }

                @Override
                public ComponentLocation getLocation() {
                    return null;
                }

                @Override
                public ComponentMetadataAst getMetadata() {
                    return null;
                }

                @Override
                public ComponentGenerationInformation getGenerationInformation() {
                    return null;
                }

                @Override
                public Optional<String> getComponentId() {
                    return Optional.empty();
                }

                @Override
                public Map<String, Object> getAnnotations() {
                    return null;
                }

                @Override
                public ExtensionModel getExtensionModel() {
                    return null;
                }

                @Override
                public <M> Optional<M> getModel(Class<M> aClass) {
                    return Optional.empty();
                }

                @Override
                public MetadataType getType() {
                    return null;
                }

                @Override
                public ComponentParameterAst getParameter(String s, String s1) {
                    return null;
                }

                @Override
                public Collection<ComponentParameterAst> getParameters() {
                    return null;
                }

                @Override
                public Stream<ComponentAst> recursiveStream() {
                    return null;
                }

                @Override
                public Stream<ComponentAst> recursiveStream(AstTraversalDirection astTraversalDirection) {
                    return null;
                }

                @Override
                public Spliterator<ComponentAst> recursiveSpliterator() {
                    return null;
                }

                @Override
                public Spliterator<ComponentAst> recursiveSpliterator(AstTraversalDirection astTraversalDirection) {
                    return null;
                }

                @Override
                public List<ComponentAst> directChildren() {
                    return null;
                }

                @Override
                public Stream<ComponentAst> directChildrenStream() {
                    return null;
                }

                @Override
                public Spliterator<ComponentAst> directChildrenSpliterator() {
                    return null;
                }
            }, null, externalResourceProvider);


        String key = "lg-gsm::file-plain://./src/main/resources/partner_public_key@@qa_partner-public-key";
        //String key = "lg-gsm::dev_partner-ssh-public-key";
        String actualS1 =
            actual.provide(key)
                  .get()
                  .toString();

        LOGGER.debug("secret [" + key+"] value [" + actualS1 +"]");
        assertEquals("./src/main/resources/partner_public_key", actualS1);

    }



}
