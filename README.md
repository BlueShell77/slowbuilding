# Slow Building

A [NeoForge](https://neoforged.net/) mod for **Minecraft 1.21.1** that makes placing certain blocks deliberate: hold right-click, watch the progress bar, then the block is placed.

Licensed under the [MIT License](LICENSE).

Notice: This mod was made with AI. If you don't like AI, don't use it.

## Features

- **Hold to place** — Configured blocks cannot be placed instantly; you must hold right-click (main hand) until the bar fills.
- **Progress bar** — A grey bar under the crosshair shows placement progress.
- **Look-away cancel** — Turn your crosshair off the target block face and placement is cancelled (even if you keep holding right-click).
- **Building sounds** — Scaffolding-style hit sounds while holding and a place sound when the block is set.
- **Server-friendly** — On dedicated servers, the server config is authoritative and is synced to clients when they join.

## Installation

1. Install **NeoForge** for Minecraft 1.21.1.
2. Download the latest `slowbuilding-*.jar` from this repository’s **Releases** page.
3. Put the JAR in your `mods` folder (client and/or server).
4. Launch the game. The config file is created on first run.

## Configuration

Use the in-game mod config screen (**Mods → Slow Building → Config**) or edit:

`config/slowbuilding-common.toml`

### Options

| Option | Description | Default |
| --- | --- | --- |
| `blockHoldTicks` | Blocks that use hold-to-place, each with its own duration. Format: `namespace:block_id=ticks` (`20` ticks ≈ 1 second, range `1`–`100`). | `minecraft:scaffolding=60`, `minecraft:ladder=20` |

### Example

```toml
blockHoldTicks = [
    "minecraft:scaffolding=60",
    "minecraft:ladder=20",
    "minecraft:dirt=40",
    "minecraft:cobblestone=80"
]
```

Scaffolding takes 3 seconds, ladders 1 second, dirt 2 seconds, and cobblestone 4 seconds.

## How it plays

1. Hold a configured block in your main hand.
2. Look at the face where you want to place and **hold right-click**.
3. Keep your crosshair on that same block face until the bar completes.
4. The block is placed; release early or look away to cancel.

## License

This project is licensed under the MIT License — see [LICENSE](LICENSE).
