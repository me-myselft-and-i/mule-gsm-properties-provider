# 1. Prerequisites

- JDK 8 or 11 (see the compatibility table in the release notes).
- Maven 3.9.x. Using the Maven Wrapper keeps the Maven version consistent across machines. If your project doesn't have one yet, generate it:

  ```bash
  mvn wrapper:wrapper -Dmaven=3.9.6
  ```

  This creates the following files, which should be committed:

  ```text
  ├── mvnw
  ├── mvnw.cmd
  └── .mvn
      └── wrapper
          └── maven-wrapper.properties
  ```

- Google Cloud credentials that can read secrets (`roles/secretmanager.secretAccessor`) in your GCP project. The plugin uses [Application Default Credentials](https://cloud.google.com/docs/authentication/application-default-credentials), so any of these work:
  - Locally: `gcloud auth application-default login`, or point `GOOGLE_APPLICATION_CREDENTIALS` at a service account key file.
  - On GKE / Runtime Fabric: Workload Identity.

# 2. Add the dependency to your project

Add a version property to `pom.xml` (`/project/properties`). Use the latest version listed in the release notes.

```xml
<properties>
    <mule-gcp-gsm-properties-provider.version>0.0.18</mule-gcp-gsm-properties-provider.version>
</properties>
```

Add the dependency. The `groupId` is the ID of the Anypoint organization the plugin is published to.

```xml
<dependency>
    <groupId>your-anypoint-org-id</groupId>
    <artifactId>mule-gcp-gsm-properties-provider</artifactId>
    <version>${mule-gcp-gsm-properties-provider.version}</version>
    <classifier>mule-plugin</classifier>
</dependency>
```

Once the dependency is added, the `LamboGenius GCP GSM Properties Provider` appears in the Mule Palette in Anypoint Studio.

![Mule Palette listing the LamboGenius GCP GSM Properties Provider](resources/mule-palette.png)

## 2.1. Additional dependencies

The `mule-maven-plugin` loads the provider while it builds your application, so these libraries must also be on the application's classpath. Without them the build fails with errors such as `A required class was missing ... Lcom/jayway/jsonpath/Configuration;`.

```xml
<dependency>
    <groupId>com.jayway.jsonpath</groupId>
    <artifactId>json-path</artifactId>
    <version>2.9.0</version>
    <exclusions>
        <exclusion>
            <groupId>org.slf4j</groupId>
            <artifactId>slf4j-api</artifactId>
        </exclusion>
    </exclusions>
</dependency>
<dependency>
    <groupId>com.google.cloud</groupId>
    <artifactId>google-cloud-secretmanager</artifactId>
    <version>2.37.0</version>
</dependency>
<dependency>
    <groupId>org.apache.commons</groupId>
    <artifactId>commons-lang3</artifactId>
    <version>3.12.0</version>
</dependency>
```

If the project used the MuleSoft Secure Configuration Properties module only for the secrets now held in GSM, you can remove `mule-secure-configuration-property-module`.

## 2.2. Repositories

The plugin is resolved from Anypoint Exchange. Use the Exchange URL of your control plane: `maven.anypoint.mulesoft.com` (US), `maven.eu1.anypoint.mulesoft.com` (EU) and so on.

```xml
<repositories>
    <repository>
        <id>anypoint-exchange-v3</id>
        <name>Anypoint Exchange</name>
        <url>https://maven.anypoint.mulesoft.com/api/v3/maven</url>
        <layout>default</layout>
    </repository>
</repositories>
<pluginRepositories>
    <pluginRepository>
        <id>mulesoft-releases</id>
        <name>MuleSoft Releases Repository</name>
        <url>https://repository.mulesoft.org/releases/</url>
        <layout>default</layout>
    </pluginRepository>
</pluginRepositories>
```

## 2.3. Troubleshooting

If the plugin doesn't show up in the palette:

- Check that Maven runs with a supported JDK: `./mvnw -v`.
- Check that Anypoint Studio is signed in to the right Anypoint Platform region and account (*Anypoint Studio → Settings → Anypoint Platform*).
- Refresh the project:
  1. Run `./mvnw clean install -DskipTests -U`.
  2. Close and delete the project in Anypoint Studio (keep the files on disk).
  3. Restart Anypoint Studio and re-import the project.

# 3. Configuration

## 3.1. Add the configuration

In Anypoint Studio, open **Global Elements → Create**, search for `LamboGenius GCP GSM Properties Provider Config` and fill in the attributes below.

![Choose Global Type dialog filtered to the provider configuration](resources/create-configuration.png)

![Global Element Properties dialog for the provider configuration](resources/configuration-attributes.png)

Place the provider configuration above every other global element except `global-property`, so that later configuration files can use `lg-gsm::` properties.

![global.xml with the provider configuration right after global-property](resources/global-xml-provider-config.png)

```xml
<lambogenius-gcp-gsm-properties-provider:config
    name="LamboGenius_GCP_GSM_Properties_Provider_Config"
    doc:name="LamboGenius GCP GSM Properties Provider Config"
    gcpProjectName="${GCP_PROJECT_NAME}"
    fail_on_missing_property="true" />
```

### 3.1.1. Attributes

| Attribute | Description | Default |
|---|---|---|
| `gcpProjectName` | ID or number of the GCP project that holds the secrets. | `${GCP_PROJECT_NAME}` |
| `fail_on_missing_property` | `true`: the application fails to start if a secret is missing or can't be read. `false`: the property resolves to an empty string and a warning is logged. Plain values and DataWeave literals (`#[true]`) are both accepted. | `true` |

## 3.2. Setting the GCP project

With the default `gcpProjectName`, the project comes from `GCP_PROJECT_NAME`, which can be an environment variable or a system/application property.

**Anypoint Studio (run, debug and MUnit):** in *Run → Run Configurations*, open the application or MUnit configuration and add these on the **Environment** tab:

- `GCP_PROJECT_NAME=your-gcp-project-id`
- `GOOGLE_APPLICATION_CREDENTIALS=/path/to/application_default_credentials.json` (only if you don't use `gcloud auth application-default login`)

![Run configuration Environment tab for a Mule application](resources/studio-run-app-configuration.png)

![Run configuration Environment tab for an MUnit test](resources/studio-run-munit-configuration.png)

**Maven on the command line:** add the property to `.mvn/maven.config`:

```text
-DGCP_PROJECT_NAME=your-gcp-project-id
```

![.mvn/maven.config containing the GCP_PROJECT_NAME property](resources/maven-config.png)

Add `.mvn/maven.config` to `.gitignore` so local values aren't committed:

![resources/gitignore_file_update.png](resources/gitignore_file_update.png)

**Runtime Fabric deployments:** add the property to the `mule-maven-plugin` deployment configuration:

```xml
<runtimeFabricDeployment>
    <properties>
        <GCP_PROJECT_NAME>your-gcp-project-id</GCP_PROJECT_NAME>
    </properties>
</runtimeFabricDeployment>
```

# 4. Reading property values

Prefix a property with `lg-gsm::` to read it from GSM, the same way `secure::` reads from the Secure Properties module.

## 4.1. At application startup

```yaml
db:
  # latest version of the 'db-password' secret
  password: "${lg-gsm::db-password}"

api:
  credentials:
    # version 2 of the 'api-client-secret' secret
    client_secret: "${lg-gsm::@2@api-client-secret}"
```

## 4.2. At runtime (DataWeave)

```dataweave
// version 2 of the secret
Mule::p("lg-gsm::@2@db-password")

// latest version of the secret
Mule::p("lg-gsm::db-password")
```

## 4.3. Key syntax

`lg-gsm::[?][[@]version@]secret-name`

| Part | Description | Default |
|---|---|---|
| `?` | Optional secret: if it's missing, the property is an empty string even when `fail_on_missing_property` is `true`. | not optional |
| `version` | Secret version number, or `latest`. | `latest` |
| `secret-name` | Name of the secret in GSM. | (required) |

These keys all read the latest version:

```dataweave
Mule::p("lg-gsm::db-password")
Mule::p("lg-gsm::@@db-password")
Mule::p("lg-gsm::@latest@db-password")
```

Prefixing each secret name with the environment (for example `dev_db-password`) lets one GCP project serve every environment; see the secret naming convention page.

# 5. Refreshing cached values

Secret values are cached after the first read. To clear the cache so the next read fetches the current values from GSM, run:

```dataweave
Mule::p("lg-gsm::##updateCache##")
```

The expression returns an empty string.

# 6. Writing secrets to files

Some secrets, such as SSH or PGP keys, are needed as files. With a `file://` or `file-plain://` key, the provider writes the secret to the given path and the property resolves to that path.

- Relative paths are resolved against the Mule runtime's working directory. Use a directory the runtime can write to.
- Files are written with the default permissions of the runtime user and contain the decrypted secret, so keep them out of shared or version-controlled directories.

## 6.1. Base64-encoded secrets

Use `file://` when the secret value was stored base64-encoded; it's decoded before writing.

```text
${lg-gsm::file:///tmp/secrets/partner_ssh_keys.pub@@dev_partner-ssh-public-key}
```

## 6.2. Plain-text secrets

Use `file-plain://` when the secret value is stored as-is.

```text
${lg-gsm::file-plain:///tmp/secrets/partner_public_key@@qa_partner-public-key}
```

The part after the file path follows the same `[[@]version@]secret-name` syntax as section 4.3.
