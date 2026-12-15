# Back to Future

This mod brings Minecraft 26.4 to 1.7.10: its blocks, items, mobs, world generation and mechanics.

## What's inside

- **Blocks and items.** Over 900 blocks and 300 items with their recipes: copper, sculk, netherite, shulker boxes, bundles, elytra, the trident, the mace, spears.
- **Mobs.** Over 50 new ones, from bees and foxes to the warden, the breeze and the happy ghast. Villagers, farm animals and the ender dragon are updated too.
- **World.** The Overworld, the Nether and the End of 26.4 with their biomes, caves and structures.
- **Mechanics.** Raids, villager professions, trial chambers, archaeology, armor trims, waterlogging, new enchantments, potions and advancements.
- **Look and sound.** Textures, sounds and music of 26.4, for the old blocks and mobs as well. No resource pack needed.

## Not only Java Edition

Most of the mod follows Java Edition 26.4. Some things don't.

**From Bedrock Edition:**

- Armor stands have arms and 13 poses. Sneak and right-click to change the pose, or use a redstone signal.
- Leaves in cold biomes turn white while it snows. Can be turned off in the video settings.
- Rain and snow bring thick gray fog.
- Anything set on fire by soul fire burns blue.

**Added by me:**

- Free elytra flight with loops and rolls. Off by default: `elytraControls=realistic`.
- The mouse wheel zooms the spyglass from 2x to 50x. To turn it off: `spyglassScrollZoom=false`.
- Milk can be poured out of a bucket, onto the ground or into a cauldron. It flows like water, and diving into it clears effects just like drinking it.
- A lead can be stretched between two fences.
- Crossbows accept Power and Flame.
- More blocks can hold water: doors, beds, buttons, carpets and others. Exceptions go in `excludedBlocks`.

These settings are in `config/futureold.cfg`.

**Don't like one of these? Write a comment and tell me why.**

## Installation

You need Minecraft 1.7.10 with Forge 10.13.4.1614. Install the mod on both the client and the server.

| Mod | Required | What for |
| --- | --- | --- |
| [UniMixins](https://github.com/LegacyModdingMC/UniMixins) | Yes | Lets the mod change the game's code |
| [Modern Poses](https://github.com/Grihail/Modern-Poses) Last | Yes | Swimming, crawling, off hand, modern combat |
| [ExtendedHeight](https://github.com/Grihail/extended-height) Last | No | 26.4 world generation |
| NotEnoughItems (GTNH) | No | Recipes, villager trades, mob drops |
| Angelica | No | Better performance and shaders |

To get the new world, create one with the **Default (26.4)** world type. Other world types keep the 1.7.10 terrain.

Back up your world before adding the mod to it.

## License

The code is under [PolyForm Shield 1.0.0](https://github.com/Grihail/back-to-future/blob/main/LICENSE.md). Minecraft's textures, sounds and names belong to Mojang.