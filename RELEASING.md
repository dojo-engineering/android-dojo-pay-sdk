Publishing
============

Before starting the release process, ensure that the milestone is up-to-date as per [CONTRIBUTING.md](CONTRIBUTING.md).

### To Publish Using GitHub Actions (Recommended Approach)

Releases publish signed artifacts for `tech.dojo.pay:sdk` and `tech.dojo.pay:uisdk` to both **Maven Central (Sonatype Central Portal)** and **GitHub Packages**, create a GitHub Release with auto-generated notes, and open back-merge PRs to `develop` and `master`.

> **Release Order Note:** `:uisdk` depends on `:sdk`. When releasing both SDKs together, release **Core SDK (`:sdk`) first** so the referenced `:sdk` version is published to Maven Central before releasing `:uisdk`.

#### Standard Production Release (Tag Trigger)

1. Create a release branch from `develop`:
   - For Core SDK: `releases/CORE_<version>` (e.g. `releases/CORE_1.9.0`)
   - For UI SDK: `release/UI_<version>` (e.g. `release/UI_1.8.0`)
   - For releasing both together: `releases/CORE_<core_ver>_UI_<ui_ver>`
2. Check out the release branch and run the release script:
   - Core SDK: `sh scripts/publish_core_sdk_release.sh`
   - UI SDK: `sh scripts/publish_ui_sdk_release.sh`
3. The script bumps the module's `version`, commits the change, pushes the branch, and pushes an annotated tag (`tag/core_v<version>` or `tag/ui_v<version>`).
4. Pushing a release tag automatically triggers `.github/workflows/release-sdk.yml` in **`release`** mode.

#### Pre-Release Dry-Runs, Staging & Snapshots (`workflow_dispatch`)

From the **Actions → Release SDK → Run workflow** menu, you can select `module` (`sdk` or `uisdk`) and `mode`:

| Mode | Behavior |
|---|---|
| `dry-run` *(default)* | Zero remote writes. Builds, signs with GPG, publishes to `<module>/build/staging-repo`, verifies `.aar`/`.pom`/`-sources.jar`/`-javadoc.jar`/`.asc` files, and uploads the bundle as a workflow artifact. |
| `central-staging` | Uploads and validates the signed bundle on Sonatype Central Portal with `automaticRelease=false` so it can be inspected and dropped without releasing publicly. |
| `snapshot` | Publishes a `-SNAPSHOT` build (`-PUSE_SNAPSHOT=true`) to GitHub Packages without creating a GitHub Release or back-merge PRs. |
| `release` | Publishes to both GitHub Packages and Maven Central (auto-release), with an optional checkbox to create the GitHub Release and back-merge PRs. |

#### Retryability on Partial Failure

`release-sdk.yml` splits publishing and post-publish steps into isolated, idempotent jobs (`publish-github-packages`, `publish-maven-central`, `create-github-release`, `create-backmerge-prs`). If one target fails (e.g. GitHub Packages succeeds while Maven Central times out), click **Re-run failed jobs** in GitHub Actions to retry only the failed job. Even a full workflow re-run skips targets whose artifacts, release, or PRs already exist.

---

### Localization Sync (Lokalise)

Run **Actions → Routine Localization → Run workflow** manually whenever strings need syncing from Lokalise. The workflow downloads XML strings, pushes `task/localisation_<dd-mm-yyyy>`, and opens (or updates) a PR against `develop`.

---

### GitHub Actions Secrets & Variables

Configure these under **Settings → Secrets and variables → Actions** and keep the **Setup Notes / Owner** column updated as credentials are provisioned or rotated.

#### Repository Secrets
| Secret Name | Workflow Env Var | Purpose | Used By | Setup Notes / Owner |
|---|---|---|---|---|
| `CARDINAL_JFROG_USER` | `CARDINAL_JFROG_USER` | Cardinal Commerce JFrog username | `ci.yml`, `release-sdk.yml` | *Add owner / source note* |
| `CARDINAL_JFROG_KEY` | `CARDINAL_JFROG_KEY` | Cardinal Commerce JFrog API key | `ci.yml`, `release-sdk.yml` | *Add owner / source note* |
| `MAVEN_CENTRAL_USERNAME` | `ORG_GRADLE_PROJECT_mavenCentralUsername` | Sonatype Central Portal User Token username | `release-sdk.yml` | *Add account / owner note* |
| `MAVEN_CENTRAL_PASSWORD` | `ORG_GRADLE_PROJECT_mavenCentralPassword` | Sonatype Central Portal User Token password | `release-sdk.yml` | *Add account / owner note* |
| `SIGNING_IN_MEMORY_KEY` | `ORG_GRADLE_PROJECT_signingInMemoryKey` | ASCII-armored GPG private key | `release-sdk.yml` | *Add GPG fingerprint / owner note* |
| `SIGNING_IN_MEMORY_KEY_ID` | `ORG_GRADLE_PROJECT_signingInMemoryKeyId` | GPG signing key ID | `release-sdk.yml` | *Add key ID / expiry note* |
| `SIGNING_IN_MEMORY_KEY_PASSWORD` | `ORG_GRADLE_PROJECT_signingInMemoryKeyPassword` | GPG private key passphrase | `release-sdk.yml` | *Add vault / owner note* |
| `BOT_APP_PRIVATE_KEY` | *(GitHub App action input)* | GitHub App `.pem` private key for automated PRs | `release-sdk.yml`, `routine-localization.yml` | *Add GitHub App name / owner note* |
| `LOKALISE_API_TOKEN` | `LOKALISE_API_TOKEN` | Lokalise API token | `routine-localization.yml` | *Add account / rotation note* |

#### Repository Variables
| Variable Name | Purpose | Used By | Setup Notes / Owner |
|---|---|---|---|
| `BOT_APP_ID` | GitHub App ID for automated PRs | `release-sdk.yml`, `routine-localization.yml` | *Add GitHub App name / ID note* |
| `LOKALISE_PROJECT_ID` | Lokalise project ID (`2788129165366864951415.87759872`) | `routine-localization.yml` | *Confirm project ID* |

---

### Local / Manual Publishing (Debugging Only)

This method is not recommended and must only be used for debugging or if asked by a CODEOWNER. All credentials are read exclusively from environment variables:

```bash
export CARDINAL_JFROG_USER="<jfrog-user>"
export CARDINAL_JFROG_KEY="<jfrog-key>"
export GITHUB_ACTOR="<github-username>"
export GITHUB_TOKEN="<github-pat-with-write-packages>"
export ORG_GRADLE_PROJECT_mavenCentralUsername="<central-portal-username>"
export ORG_GRADLE_PROJECT_mavenCentralPassword="<central-portal-password>"
export ORG_GRADLE_PROJECT_signingInMemoryKey="$(gpg --export-secret-keys --armor <KEY_ID>)"
export ORG_GRADLE_PROJECT_signingInMemoryKeyId="<KEY_ID>"
export ORG_GRADLE_PROJECT_signingInMemoryKeyPassword="<passphrase>"

# Local signed dry-run (writes to <module>/build/staging-repo)
./gradlew :sdk:publishAllPublicationsToLocalStagingRepository

# Publish to GitHub Packages
./gradlew :sdk:publishAllPublicationsToGitHubPackagesRepository

# Publish to Maven Central
./gradlew :sdk:publishToMavenCentral
```
