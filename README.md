# Azure Entra PostgreSQL Passwordless Auth

Adds an **Azure Entra (az CLI)** authentication method to PostgreSQL data sources in IntelliJ IDEA
Ultimate. On connect, the plugin runs the Azure CLI to fetch a fresh Microsoft Entra access token
and injects it as the connection password — so passwordless Azure Database for PostgreSQL just works
without copy-pasting tokens every hour.

## Requirements

- **IntelliJ IDEA Ultimate 2026.2.3+ (build 262.10968+)** — the bundled Database tools are required, so
  **IntelliJ IDEA Community is not supported**.
- **macOS or Linux.** Windows is not supported.
- **Azure CLI** installed and logged in (`az login`).
- An **Azure Database for PostgreSQL** server with Microsoft Entra authentication enabled, and your
  Entra identity provisioned as a database role on that server.

## Install

1. Download the plugin `.zip` from the [Releases](../../releases) page.
2. In the IDE, open **Settings | Plugins**, click the **⚙** (gear) icon, and choose
   **Install Plugin from Disk…**.
3. Select the downloaded zip and restart the IDE when prompted.

You can also just drag and drop the zip file onto the IDE window to install it.

## Usage

Set up a data source:

1. Open the **Database** tool window and click **+** → **Data Source → PostgreSQL**.
2. Fill in **Host**, **Database**, and **Port** as usual.
3. Under **Authentication**, choose **Azure Entra (az CLI)**.
4. In the **User** field, type the Postgres role name to connect as. The plugin only supplies the
   password, so this name does not have to match the identity that is logged in to `az`.
5. Optional: in the **Extra az arguments** field, type arguments for the `az` command. For example,
   type `--tenant <id>` when the database is in a different tenant than your default `az` account.
6. Make sure SSL/TLS is required — Azure Database for PostgreSQL requires an encrypted connection.
7. Click **Test Connection**. The plugin will invoke the Azure CLI, fetch a token, and use it as the
   password for the test.

## Settings

Configure the plugin under **Settings | Tools | Azure Entra PostgreSQL Passwordless Auth**:

| Setting | Description |
|---|---|
| **Azure CLI path** | Full path to the `az` executable. Leave blank to find `az` on your `PATH`. The hint under the field shows which `az` the plugin finds, or tells you that it finds none. |
| **Test token fetch** button | Runs `az` once. It shows the command and the token, with a **Copy token** button. You do not need a data source for this test. |

## How it works

For each new connection, the plugin runs:

```
az account get-access-token --resource-type oss-rdbms --query accessToken --output tsv
```

The plugin adds the **Extra az arguments** of the data source to this command. It sends the output
as the PostgreSQL connection password. The plugin does not keep the token, and it never writes the
token to disk. The Azure CLI keeps its own token cache, so the command is fast after the first call.

`--resource-type oss-rdbms` selects the correct token address for the Azure cloud that you are logged
in to. Azure checks the token only when a connection opens. Open sessions continue to work after the
token expires.

## Troubleshooting

When `az` fails, the connection error shows the `az` command and the full error output of `az`.

- **"Please run 'az login'"** — Run `az login` in a terminal, then try again.
- **`az` is not found** — Set the full path to the executable in Settings.
- **"did not finish within 10 seconds"** — Run the command from **How it works** in a terminal to
  see why it is slow.
- **PostgreSQL error `28P01` (password authentication failed)** — Your Entra identity likely isn't
  provisioned as a role in that database, or the username you entered doesn't match the provisioned
  role name.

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

[MIT](LICENSE)
