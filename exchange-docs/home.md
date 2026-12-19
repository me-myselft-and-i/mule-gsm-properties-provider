The `LamboGenius GCP GSM Properties Provider` is a MuleSoft plugin, built with the Mule SDK, that lets a Mule application read configuration property values from Google Cloud Secret Manager (GSM).

## Use cases

### Centralize secrets, keys and passwords

Instead of storing encrypted property values in each API project's property files, store the secrets in GSM and read them at startup or at runtime. Every secret is managed and rotated in one place.

### Secrets as files

SSH keys, PGP keys and certificates can be stored in GSM and written to disk when the application starts, so they never have to be committed to source control.

## Project

* Source: [mule-gsm-properties-provider](https://github.com/me-myselft-and-i/mule-gsm-properties-provider)
* Maintainer: Guotham Li
