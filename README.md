# mule-gsm-properties-provider

A custom MuleSoft configuration properties provider that reads secrets from Google Cloud Secret Manager (GSM).

Instead of storing encrypted property values in each API project's property files, keep the secrets in GSM. The provider reads them when the application starts, or at runtime with `Mule::p(...)`:

```yaml
db:
  password: "${lg-gsm::db-password}"
```

## Authentication

The provider uses Google [Application Default Credentials](https://cloud.google.com/docs/authentication/application-default-credentials), including:
- `gcloud auth application-default login` for local development
- a service account key referenced by `GOOGLE_APPLICATION_CREDENTIALS`
- Workload Identity on GKE / Runtime Fabric

## Documentation

- [Overview](exchange-docs/home.md)
- [Usage](exchange-docs/usage.md)
- [Secret naming convention](exchange-docs/secret-key-naming-convention.md)
- [Release notes](exchange-docs/release-note.md)

## Building

```bash
./mvnw clean install
```
