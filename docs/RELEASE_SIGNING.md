# Persistent Android release signing

The release workflow never creates a fresh signing key. Every signed release must use the same owner-controlled keystore so Android recognizes later builds as updates to the same app.

## Required GitHub Actions secrets

In the repository, open **Settings → Secrets and variables → Actions** and add these repository secrets:

- `ANDROID_KEYSTORE_BASE64`: the Base64 encoding of your `.jks` keystore file
- `ANDROID_STORE_PASSWORD`: the keystore password
- `ANDROID_KEY_ALIAS`: the alias of the signing key inside the keystore
- `ANDROID_KEY_PASSWORD`: the signing key password

Do not paste the keystore, its passwords, or the Base64 value into chat, issues, commits, or workflow logs.

## Create a keystore once

If you already have a release keystore for this application, reuse it. Do not create a replacement, or existing installations will not accept the new APK as an update.

Otherwise, create one locally with Android's `keytool`:

```sh
keytool -genkeypair -v \
  -keystore release-key.jks \
  -alias revolt-release \
  -keyalg RSA -keysize 4096 \
  -validity 10000
```

Store the keystore and passwords somewhere safe and backed up. Losing the keystore means you may be unable to update installations signed with it.

## Encode the keystore

On Linux:

```sh
base64 -w 0 release-key.jks
```

On macOS:

```sh
base64 < release-key.jks | tr -d '\n'
```

On Windows PowerShell:

```powershell
[Convert]::ToBase64String([IO.File]::ReadAllBytes("release-key.jks"))
```

Paste that output into the `ANDROID_KEYSTORE_BASE64` secret, then add the three password/alias secrets. Keep the original `.jks` file offline and secure.

## Workflow behavior

- Debug APKs use Android's debug signing and are for testing only.
- The release job checks for all four secrets before building.
- If any secret is missing, release signing is skipped. It does not silently create a new key.
- When configured, every release uses `release-key.jks` decoded from the same GitHub secret and the same alias/password values.
- The temporary keystore file is removed from the runner after the job.

The current connected GitHub integration cannot create repository secrets. The repository workflow and Gradle signing configuration are prepared, but the owner must add the four secrets in GitHub before a signed release APK can be produced.
