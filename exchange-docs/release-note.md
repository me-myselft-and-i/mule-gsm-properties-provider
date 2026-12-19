# GcpGsm Properties Provider Release Notes for Mule 4

`GcpGsm Properties Provider` is a custom configuration properties provider that lets a Mule application read configuration property values from Google Cloud Secret Manager.


## **0.0.18** (unreleased)

### _Compatibility_
| Software | Version |
|--|--|
| Mule | 4.5.2 and later |
| Anypoint Studio | 7.16 and later |
| OpenJDK | 8 and 11 |

### _Breaking Changes_
- Java packages moved to `com.lambogenius.mule.extension.gsm.properties.provider`.
- XML namespace renamed to `lambogenius-gcp-gsm-properties-provider`. Update the `xmlns`, `schemaLocation` and `<…:config>` element in your Mule configuration.
- Property prefix renamed from `pcln-gsm::` to `lg-gsm::`.
- A missing or unreadable secret now fails application startup when `fail_on_missing_property` is `true` (the default). Previously it silently resolved to an empty string. Prefix the key with `?` to make an individual secret optional.
- Removed the unused **Files** tab (`files` parameter) from the configuration; its values were never read. Remove any `files` element from the `<…:config>` element. Use `file://` or `file-plain://` keys to write secrets to files.

### _Fixed Issues_
| Description |
|--|
| `##updateCache##` now clears every cached secret, so the next read fetches the current value from GSM. Previously one cache layer was never cleared and the expression also tried to read a secret named `##updateCache##`. |
| `fail_on_missing_property` now accepts DataWeave literals (`#[true]`) and defaults to `true` when omitted. |
| Keys written as `version@secret-name` (without a leading `@`) are now parsed instead of throwing an error. |
| `file://path@secret-name` now reads `secret-name` instead of using the file path as the secret name. |


## **0.0.17**
June 5, 2024

### _Compatibility_
| Software | Version |
|--|--|
| Mule | 4.5.2 and later |
| Anypoint Studio | 7.16 and later |
| OpenJDK | 8 and 11 |

### _What's New_
- Read plain-text (not base64-encoded) file contents from GSM with `file-plain://`.


## **0.0.16**
May 22, 2024

### _Compatibility_
| Software | Version |
|--|--|
| Mule | 4.5.2 and later |
| Anypoint Studio | 7.16 and later |
| OpenJDK | 8 and 11 |

### _What's New_
- Replaced the deprecated **org.mule.runtime.config.api.dsl.model.properties.ConfigurationPropertiesProviderFactory** with **org.mule.runtime.properties.api.ConfigurationPropertiesProviderFactory**.
- Compatible with Mule Runtime 4.6.3.


## **0.0.15**
May 14, 2024

### _Compatibility_
| Software | Version |
|--|--|
| Mule | 4.3.0 and later |
| Anypoint Studio | 7.3 and later |
| OpenJDK | 8 and 11 |

### _What's New_
The first versions stored runtime secrets in GSM, which is much more secure than keeping them in property files, but only supported key-value secrets.
Other secrets, such as SSH private keys and PGP encryption keys, shouldn't be stored in source control either.
This release adds secret **files**: a secret can be downloaded from GSM and written to disk at startup, and each environment's application properties control which files are written.

It also includes:
- Running and testing applications locally with secrets read from GSM.
- Support for SFTP certificate-based authentication through secret files.
- Support for alternate authentication methods.


## **0.0.14**
May 1, 2024

### _Compatibility_
| Software | Version |
|--|--|
| Mule | 4.3.0 and later |
| Anypoint Studio | 7.3 and later |
| OpenJDK | 8 and 11 |

### _Fixed Issues_
| Description | Cause |
|--|--|
| Applications failed to build in some environments: `mule-maven-plugin:process-classes` reported `A required class was missing ... Lcom/jayway/jsonpath/Configuration;` | Dependency version collision |


## **0.0.7**
March 25, 2024

### _Compatibility_
| Software | Version |
|--|--|
| Mule | 4.3.0 and later |
| Anypoint Studio | 7.3 and later |
| OpenJDK | 8 and 11 |

### _What's New_
- Removed the dependency on `GuardedString.Accessor`.


## **0.0.5**
March 14, 2024

### _Compatibility_
| Software | Version |
|--|--|
| Mule | 4.3.0 and later |
| Anypoint Studio | 7.3 and later |
| OpenJDK | 8 and 11 |

### _What's New_
- Initial release.
