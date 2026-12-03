# Vein Mine Configuration File

This reference covers every field in `config/veinmine.json`. Edit the existing fields in the generated file. The mod manages `version`.

- **Client.** Edit `config/veinmine.json` in your Minecraft game directory, then restart the game.
- **Dedicated server.** Edit `config/veinmine.json` in the server directory. After saving, run `veinmine reload` in the server console or `/veinmine reload` in-game as an administrator.

The integrated server for single-player and LAN hosting reads the local file, so you can also change search settings there. When you join another server, that server's file controls the search settings.

## Multiplayer Rules

Change the existing `serverRuleMode` string in the server file to control how player and server tool protection settings and ignore lists are applied. The server uses its own values until it receives the player's settings.

| `serverRuleMode` | Which settings apply |
|---|---|
| `CLIENT` (default) | Use the player's tool protection settings and ignore list. |
| `OVERRIDE` | Use the server's tool protection settings and ignore list for everyone. |
| `APPEND` | Combine the ignore lists and apply any tool protection enabled by either side. When both sides protect the same tool, keep the higher minimum durability. |

## Search Settings

| Key | Type | Scope | Default | Description |
|---|---|---|---|---|
| `searchRadius` | Integer | Server | `1` | How far range search looks in each direction from the first block. A radius of `1` checks a `3 × 3 × 3` area. |
| `BFSLimit` | Integer | Server | `50` | Maximum number of blocks in a chain search, including the starting block. |
| `ignoredBlocks` | String array | Player / Server | `[]` | Use range search when mining starts from a listed block. With range search off, those blocks do not start a chain. Use full block IDs, such as `["minecraft:stone"]`. |
| `useBFS` | Boolean | Server | `true` | Enable chain search. When off, try range search directly. |
| `useRadiusSearch` | Boolean | Server | `true` | Enable range search. |
| `useRadiusSearchWhenReachBFSLimit` | Boolean | Server | `true` | Try range search when the chain exceeds its limit. Requires range search to be enabled. |

When normal and deepslate variants match, adding either variant to `ignoredBlocks` applies to both. The same applies to dyed blocks in a family set to match across colors.

## Block Matching

| Key | Type | Scope | Default | Description |
|---|---|---|---|---|
| `distinguishCropMaturity` | Boolean | Server | `false` | Match mature and immature crops separately for blocks in the `minecraft:crops` tag. |
| `distinguishDyedBlockColors` | Boolean | Server | `true` | Match dyed blocks by color. Turn this off to let colors in the same family join the same chain. |
| `distinguishDeepslateOres` | Boolean | Server | `false` | Match normal and deepslate variants separately. Turn this off to let both variants of the same ore join the same chain. |
| `bridgeOneBlockGap` | Boolean | Server | `false` | Continue a chain search past one non-matching block in the same direction. The skipped block stays in place. |

## Tools & Protection

| Key | Type | Scope | Default | Description |
|---|---|---|---|---|
| `protectTools` | Boolean | Player / Server | `true` | Enable tool protection. If durability is too low, the chain stops after the block you broke by hand. |
| `protectedTools` | String array | Player / Server | `[]` | Full item IDs of protected tools, such as `["minecraft:iron_pickaxe"]`. |
| `protectAllDefaultValuableTools` | Boolean | Player / Server | `true` | When tool protection is enabled, automatically protect gold, diamond, and netherite pickaxes, axes, shovels, swords, and hoes. |
| `durabilityThreshold` | Integer | Player / Server | `10` | Minimum durability a protected tool should have left after vein mining. Negative values are treated as `0`. |

## Client Settings

Edit these fields in the local client's `config/veinmine.json`.

### Highlights and Messages

| Key | Type | Scope | Default | Description |
|---|---|---|---|---|
| `enableHighlights` | Boolean | Client | `true` | Show outlines around the blocks found by the search. |
| `highlightBlocksMessage` | Boolean | Client | `true` | Show how many blocks the search found. |
| `useIntrusiveCode` | Boolean | Client | `true` | Allow highlight outlines to show through blocks. |
| `red` | Integer 0–255 | Client | `255` | Red component of the highlight color. |
| `green` | Integer 0–255 | Client | `255` | Green component of the highlight color. |
| `blue` | Integer 0–255 | Client | `255` | Blue component of the highlight color. |
| `alpha` | Integer 0–255 | Client | `255` | Highlight opacity. `0` is fully transparent and `255` is fully opaque. |

### Keys & Bindings

| Key | Type | Scope | Default | Description |
|---|---|---|---|---|
| `useHoldInsteadOfToggle` | Boolean | Client | `false` | Hold the key to activate vein mining. |
| `configScreenKey` | String array | Client | `["key.keyboard.v", "key.keyboard.m"]` | Key combination that opens the configuration screen. |

