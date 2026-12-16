# Azure Entra PostgreSQL Passwordless Auth

[![JetBrains Marketplace](https://img.shields.io/jetbrains/plugin/v/37317?label=JetBrains%20Marketplace)](https://plugins.jetbrains.com/plugin/37317-azure-entra-postgresql-passwordless-auth)

Adds an **Azure Entra (az CLI)** authentication method to PostgreSQL data sources in IntelliJ IDEA
Ultimate. On connect, the plugin runs the Azure CLI to fetch a fresh Microsoft Entra access token
and injects it as the connection password — so passwordless Azure Database for PostgreSQL just works
without copy-pasting tokens every hour.

> [!IMPORTANT]
> **This plugin does not work without the Azure CLI (`az`).** It does not sign you in to Azure. It only runs
> `az` and uses the token that `az` returns.
>
> Before you use it:
> 1. Install the [Azure CLI](https://learn.microsoft.com/en-us/cli/azure/install-azure-cli).
> 2. Run `az login` in a terminal.
> 3. Check that `az account get-access-token --resource-type oss-rdbms` prints a token.

## FAQ

**Is this AI slop?**\
The code was written by AI, but I gave the instructions. I read almost all of the code, and I made the AI go back and clean up its own slop a few times before I was happy with it.

**Is this plugin safe? Why should I trust you?**\
You shouldn't, but the whole plugin is tiny, so you can read all of it yourself in a couple of minutes, or paste it into your AI and ask it to check. And if you can't verify it and you still don't trust me, then you probably shouldn't install software from strangers like me anyway. :)

**Why does this plugin exist? Does IntelliJ not do this?**\
No. There are several requests on the JetBrains issue tracker
([DBE-27529](https://youtrack.jetbrains.com/issue/DBE-27529),
[DBE-23992](https://youtrack.jetbrains.com/issue/DBE-23992),
[DBE-24039](https://youtrack.jetbrains.com/issue/DBE-24039)),
but as of writing this, none of them has been implemented.

## What problem does this plugin solve?

Azure Database for PostgreSQL with Entra authentication has no password. The password is an access token
that expires after up to an hour (see
[Use Microsoft Entra ID authentication with Azure Database for PostgreSQL](https://learn.microsoft.com/en-us/azure/postgresql/security/security-entra-configure)
for more details). Without this plugin, each time it expires you need to:

1. Run this in a terminal:
   ```
   az account get-access-token --resource-type oss-rdbms --query accessToken --output tsv
   ```
2. Copy the output.
3. Open the data source settings in the IDE.
4. Paste the output into the **Password** field.
5. Click **Test Connection**, then **OK**.

Then you do it again an hour later. And again for every other data source.

This plugin simply runs the command from step 1 and provides the output as the password for the connection.

## Install

You can install the plugin from the
[JetBrains Marketplace](https://plugins.jetbrains.com/plugin/37317-azure-entra-postgresql-passwordless-auth).

## Usage

Create a PostgreSQL data source as usual and choose **Azure Entra (az CLI)** under **Authentication**.
You don't have to enter a password. The plugin fetches it from `az` and provides it during the connection.

Optional: type arguments for the `az` command in **Extra az arguments**, for example `--tenant <id>`
when the database is in a different tenant than your default `az` account.

<p><img src="images/authentication-method.png" alt="Choosing Azure Entra (az CLI) under Authentication" width="70%"></p>

<p><img src="images/data-source.png" alt="Data source with Azure Entra (az CLI) authentication" width="70%"></p>

## Settings

Configure the plugin under **Settings | Tools | Azure Entra PostgreSQL Passwordless Auth**:

| Setting | Description |
|---|---|
| **Azure CLI path** | Full path to the `az` executable. The plugin uses the `az` on your `PATH` by default. |
| **Test token fetch** button | You can use this button to debug the generated token. |

## How it works

For each new connection, the plugin runs (see [Sign in to Azure](https://learn.microsoft.com/en-us/azure/postgresql/security/security-entra-configure#sign-in-to-azure)):

```
az account get-access-token --resource-type oss-rdbms --query accessToken --output tsv
```

The plugin reads the output of the command and sends it as the PostgreSQL connection password. Azure
checks the token only when a connection opens, so open sessions continue to work after the token
expires.

> [!TIP]
> The plugin does not keep the token, and it never writes the token to disk.

## Building from source

```
./gradlew buildPlugin   # produces build/distributions/*.zip
./gradlew runIde        # launch a sandbox IDE with the plugin installed
```

## Releasing

1. Make sure that you committed all changes.
2. Run `./release.sh <version>`, for example `./release.sh 0.2.0`.

The script sets `pluginVersion` in `gradle.properties`, commits the change, creates the tag `v<version>`, and
pushes the commit and the tag. The tag starts the release workflow. The workflow builds the zip and attaches it
to a new GitHub release.

## License

[GPL-3.0](LICENSE)
