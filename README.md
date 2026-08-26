### 🇬🇧 English Version (`README.md`)

# AutoWhitelist 🛡️

[🇷🇺 Русская версия](README.ru.md)

## Description
**AutoWhitelist** is a lightweight, multi-platform Minecraft server solution designed to automate the player whitelisting process. It fetches player names from a remote CSV file, verifies their premium status via the Mojang API, and automatically adds them to the server's whitelist. Built with a multi-module architecture, it natively supports both **Fabric** and **Paper** server environments.

## Features
- **Multi-Platform Support**: Compatible with both Fabric and Paper server environments.
- **CSV Integration**: Automatically parses player names from a remote CSV file URL.
- **Premium Verification**: Checks the Mojang API to distinguish between premium and non-premium accounts, adding them to the whitelist accordingly.
- **Localization**: Built-in multi-language support. Change the plugin language on the fly.
- **On-Demand Fetching**: Manually trigger the whitelist update process via in-game or console commands.

## Installation
1. Download the latest release `.jar` file for your platform (**Fabric** or **Paper**) from the [Releases](https://github.com/Miemdert/autowhitelist/releases) page.
2. Place the `.jar` file into your server's `plugins` (Paper) or `mods` (Fabric) folder.
3. Start or restart your Minecraft server to generate the configuration files.
4. Configure the plugin in the generated config files (set your remote CSV URL and other preferences).
5. Restart the server or use the reload command to apply changes.

## Commands & Usage
| Command | Description |
| :--- | :--- |
| `/autowhitelist fetch` | Manually triggers the CSV parsing and whitelisting process.|
| `/autowhitelist locale <langcode>` | Changes the plugin's display language (e.g., `en`, `ru`).|

> **Note:** The plugin will log the fetching process in the console, indicating whether players were added as premium or standard users, or if they were already whitelisted.

> **Important:** Ensure your remote CSV file is formatted correctly. The internal `CSVparser` expects player names to be located in the **second column** (index 1) of the CSV file.

## Building from Source
This project uses a multi-module Gradle (Kotlin DSL) setup. To build it from source:

1. Clone the repository:
   ```bash
   git clone https://github.com/Miemdert/autowhitelist.git
   cd autowhitelist
   ```
2. Build the project using Gradle:
   ```bash
   ./gradlew build
   ```
3. The compiled `.jar` files for both Fabric and Paper will be located in their respective `build/libs/` directories.

## Contributing
Contributions are welcome! Please feel free to submit a Pull Request or open an Issue for bugs, questions, and feature requests.

## License
This project is licensed under the MIT License. See the [LICENSE](LICENSE) file for details.
