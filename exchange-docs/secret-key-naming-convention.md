# Secret Naming Convention

Store every secret value in Google Secret Manager.

## Google Cloud project

One GCP project holds the secrets for all environments. The provider reads the project from `GCP_PROJECT_NAME` by default; see *Usage → Setting the GCP project*.

## Secret names

Prefix every secret name with the short name of the environment it belongs to, such as `dev` or `qa`, followed by an underscore. Then add the application name and the secret's purpose.

For example, in the *dev* environment the secret `dev_my-mule-app_pub-sub-project-id` is read like this:

```yaml
gcp:
  pub-sub:
    project-id: "${lg-gsm::dev_my-mule-app_pub-sub-project-id}"
```
