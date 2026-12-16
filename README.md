# RocketTrades

A lightweight, multi-loader Minecraft mod for adding custom villager trades via in-game commands or JSON configuration — supporting **Fabric**, **NeoForge**, and **Forge** from **1.20.1 through 26.4**, including modded items, modded villager professions, and item tag trade results.

## Features

- **In-game commands** (OP level 2 or singleplayer):
  - `/addTrade <name> <villagerLevel> <villagerProfession> [<maxTrades> <xp> <priceMultiplier>]`
    - Uses your **offhand** item as the price (input) and your **main hand** item as the sold (output) item.
    - Preserves stack counts, enchantments, custom names, and modded item components/NBT.
    - Supports both vanilla (`minecraft:cartographer` or `cartographer`) and modded villager professions (`modid:profession`).
  - `/removeTrade <name>` — Deletes a trade and saves immediately to disk.
  - `/listTrades` — Lists all configured trades.
  - `/reloadTrades` — Reloads `config/rockettrades/trades.json` from disk.
- **Direct JSON editing & Item Tag results**:
  - Trades are stored in `config/rockettrades/trades.json`.
  - You can define an **item tag** (such as `#minecraft:music_discs`) as the `soldItem` directly in `trades.json`. Whenever a villager generates that offer, it picks a random item from the tag:
    ```json
    {
      "name": "Random Music Disc",
      "profession": "minecraft:cartographer",
      "villagerLevel": 2,
      "priceItem": {
        "id": "minecraft:emerald",
        "count": 12
      },
      "soldItem": "#minecraft:music_discs",
      "maxTrades": 4,
      "xp": 10,
      "priceMultiplier": 0.05
    }
    ```
  - You can also specify a count with a tag object:
    ```json
    "soldItem": {
      "tag": "#minecraft:music_discs",
      "count": 1
    }
    ```

## Building (Stonecutter)

This repository uses [Stonecutter](https://stonecutter.kikugie.dev/) to build all supported Minecraft versions and mod loaders from a single source tree:

- Build a single target: `./gradlew :26.4-fabric:build`
- Build all targets: `./gradlew chiseledBuild`
- Switch active IDE version: `./gradlew "Set active project to 1.21.1-neoforge"`

Built jars are collected in `build/libs/`.

## Releasing (GitHub Actions)

Publishing a GitHub Release targeting a tag on the `prod` branch automatically builds all targets and publishes them to Modrinth and CurseForge using the GitHub Release notes as the changelog. Configure these repository settings in GitHub:

- **Secrets:** `MODRINTH_TOKEN`, `CURSEFORGE_TOKEN`
- **Variables:** `MODRINTH_PROJECT_ID`, `CURSEFORGE_PROJECT_ID`

## Contributing & Help

- Pull requests are welcome under the MIT license.
- Join [our Discord server](https://discord.gg/NeAHRgKrGs) for help or [open an issue on GitHub](https://github.com/junglehornet/rocketTrades/issues/new/choose).
