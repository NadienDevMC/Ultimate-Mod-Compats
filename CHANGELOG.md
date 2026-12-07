# ⚡ Ultimate Mod Compats — Changelog

## 🚀 [1.0.5-1.21.1] 07/12/2026 16:41

### Additions
- 47 Mystical Agriculture crops for Void Miners Remastered and Ad Astra Planets: all their gems (including the Solar ones and the Umbraline Shard), the 23 planet ingots and the 7 crystal shards. Their seeds are made from the blocks (the Umbraline one from the shard) and they only load when their mod is installed.

### Fixes
-

### Changes
-

### Lineas de codigo cambiadas
+12879 −1

## 🚀 [1.0.4-1.21.1] 28/11/2026 23:25

### Additions
-

### Fixes
- Version 1.0.3 was never published because its build could not download Mystical Agriculture. 1.0.4 contains everything listed for 1.0.3.

### Changes
-

### Lineas de codigo cambiadas
+18 −21

## 🚀 [1.0.3-1.21.1] 28/11/2026 22:55

### Additions
- Mutants compatibility for Mutant Monsters (switch `compat.items.mutants.enabled` in `umc.toml`). Every mutant can replace its normal mob with a 1% chance when it spawns.
- 16 new mutant creatures: Wither Skeleton (built on the Mutant Skeleton), Husk, Frozen Zombie and Jungle Zombie (built on the Mutant Zombie), Blaze, Shulker, Hoglin, Iron Golem, Wolf, Axolotl, Cat, Bat, Drowned, Spider, Ravager and Warden. The Ravager and the Warden are mini bosses with a boss bar, and the Ravager can join raids.
- Friendly mutants: Mythical A turns an iron golem, wolf, axolotl, cat or ocelot into a tamed mutant. Formula Y and Compound Z mutate hostile mobs.
- 9 mutant bosses: the Void Colossus (Wither Storm model), the End Hydra (Ender Dragon) and, with Twilight Forest, the mutant Naga, Lich, Minoshroom, Hydra, Ur-Ghast, Snow Queen and Thor in the Final Castle.
- With Ultimate Bosses installed, a mutant version of each of its 18 bosses.
- Kill scaling: every time a player kills a kind of mutant, the next ones of that kind have 10% more health and damage against them, up to +100%. With FTB Teams, the whole party shares the count.
- Every mutant has a special drop (0.1% chance when a player kills it) that makes a unique late game item: 42 weapons, tools, armor pieces and charms with their own powers.
- Thor's Mace and Pikachu's Attack Mace: the 3D Mjölnir, thrown with use, it comes back and chains lightning. Pikachu's Attack Mace is sold by the Wandering Trader.
- Infinity Gauntlet, dropped by the Mutant Pikachu Empresario, and the six Infinity Stones, dropped by mutants (0.1%). Set the stones in the gauntlet at the crafting table, wear it in the chestplate slot and press G (or right click with an empty hand) to snap: every living thing within 15 chunks turns to dust. It protects like four netherite and two diamond sets, is unbreakable, takes chestplate enchantments and has a 60 s cooldown (`infinity_gauntlet_cooldown_seconds`); killing players can be turned off (`infinity_gauntlet_kills_players`).
- 3D armors for the mutant armor pieces (Golden Protector, Nether Fortress, Invaderling and Royal Guard models).
- Animated textures for the mutant swords (shine, and frost, fire, wither, venom or water effects).
- 4 Mystical Agriculture crops for the Thaumaturge Tech Compats metals: crimson, fibric, rifting and salis. Their seeds are made from the metal blocks.
- JEI: the empty and full gauntlet, examples of setting the stones and info pages for the gauntlet and the stones.

### Fixes
-

### Changes
- Optional dependency on FTB Teams.
- Credits for the CC-BY models used (Wither Storm, mutant Ravager and Warden, armors, Infinity Gauntlet and stones) in the description.

### Lineas de codigo cambiadas
+72435 −56

## 🚀 [1.0.2-1.21.1] 15/11/2026 21:01

### Additions

- 12 new Mystical Agriculture crops for the Ultimate Armoury materials that had no seeds yet: amberite, lustrous dust, tenebrite, gorium, luminite, viridite, osmirite, umbrite, ionite, pyrestone crystal, aurelite crystal and infernium They only load when Ultimate Armoury is installed.
- 9 more crops for materials of Advanced AE, Extended AE, Excessive Utilities and vanilla glass: quantum infused dust, quantum alloy, entro ingot, unstable ingot, enchanted ingot, demon ingot, evil infused iron, bedrockium ingot and glass (85 crops in total). The tier 6 ones are made from blocks, bedrockium is tier 10 and glass tier 3.
- The essence of the Thaumaturge crystal crops now gives the vis crystal (essentia crystal) of its aspect instead of the raw crystal.
- Every tinted crop has its own seed, essence and flower textures, colored like the material it makes.
- The Elevatium crop now uses Ultimate Armoury's ascendium ingot (`ultimatearmoury:ascendium_ingot`) instead of a KubeJS item.
- A single creative tab built with Fractal, with the sub tabs Seeds, Altars, Pedestals, Witchcraft, Essences, Crystals, Machines and Tables, and only the name of the mod at the top. The Example sub tab only shows with no compatibility installed, and always in development.
- Every compatibility loads only when its mod is installed, and none is required.
- Dependencies: official Maven where the mod has one (Mystical Agriculture and its addons, Applied Energistics 2, GuideME, Create, Kotlin for Forge, Fractal) and CurseMaven at the end for the rest, including Thaumaturge. `neoforge.mods.toml` now uses `[${mod_version},)` for every dependency.
- Compatibilities for the Ultimate Armoury materials (mushashite, joanfoite, nadienite) and the Allthemodium ones (allthemodium, vibranium, unobtainium, piglich), each one with its own creative sub tab and its own switch in `umc.toml` (`compat.items.<name>.enabled`):
  - EnderIO: grinding balls, capacitors and energy, item and fluid conduits, with two recipes for the conduits.
  - Industrial Foregoing: range, speed, efficiency and processing addons.
  - Thaumaturge: wand caps and rods.
  - Ars Nouveau: source jars.
  - Solar Flux Reborn: solar panels, mirrors and coatings.
  - Functional Storage: seven storage upgrades from x64 to x30000 that add up with each other instead of multiplying, and normal drawers of the woods of vanilla and of other mods with the planks on the front and the log on the rest.
- Crops: the entro crystal is only made from the ring of entro essence, the essence of the entro ingot makes dust and ingots, nadienite uses its 1x block, the AllTheCompressed blocks are no longer used, the fat entro seed and the Mercurio, quicksilver and salis mundus colors are fixed.
- A key (J by default, in Controls) shows and hides the box of the spirit infusions in the corner of the screen.
- New optional dependencies: Allthemodium, AllTheCompressed and XyCraft, Solar Flux Reborn and HammerLib.
- Enchanted and GeckoLib are optional: with none of the optional mods the game opens with only NeoForge and Fractal, and the creative tab only has the Example sub tab. The creatures, the spirit world and the crafting (the witchcraft) only load when Enchanted is installed, and the data of the spirit world and the creatures is turned off without it, so a world can be created and opened.
- The tags of the game (logs, planks, leaves, flowers...) no longer fail to load when a mod this one adds to them is not installed: its entries are optional.
- The game no longer fails to start without Mystical Agriculture.

### Fixes
-

### Changes
-

### Lineas de codigo cambiadas
+19064 −789

## 🚀 [1.0.1-1.21.1] 02/11/2026 22:48

### Additions

- Mystical Agriculture tier system: infusion and awakening altars, pedestals, essence vessels, seed reprocessors and furnaces from level 1 to 10, upgraded in the altar of the previous level.
- Tiered infusion crystals (the Master Infusion Crystal also works in their place) and a new Master Infusion Crystal recipe. The original crystal and essence recipes of Mystical Agriculture, Agradditions and Extended Tier are replaced.
- Altar rules by level for seeds, essences, augments, essence gear and awakened items. The base altar only makes air, earth, fire and water seeds, and the crafting table seed recipes are removed.
- JEI: one category per level with its altar and pedestals as catalysts, and the tiered furnaces and reprocessors as catalysts.
- A creative tab for Mystical Agriculture, sorted by kind and level.
- 64 extra Mystical Agriculture crops (new Extended Tier essences, soul dust and soulstone cobblestone). Seed and reprocessor recipes are generated by datagen, and every seed has the same thickness.
- AgriCraft ReReloaded plants for every crop.
- CurseForge workflow: the file name is the jar name without `.jar` and the metadata is sent as a plain form string.

### Fixes
-

### Changes
-

### Lineas de codigo cambiadas
+24245 −134

## 🚀 [1.0.0-1.21.1] 22/10/2026 22:36

### Additions

First release.

- Werewolves, vampires and hunters for Enchanted: curses, transformations that keep your skin with glowing eyes, new abilities and weaknesses, cures and new mobs.
- Necromancy and demonology rites, a spirit world with dreams, infusions and covens, and witch crafting (familiars, clothing and plants) with an in-game guide.
- KubeJS support for Enchanted (`EnchantedEvents` / `EnchantedStartup`), Thaumaturge, Applied Energistics 2, Advanced AE, Extended AE, Create, Generator Galore, Excessive Utilities and Functional Storage.
- Create: `item_application` recipes and mysterious conversions that can run in the world with `.haunting()` or `.entity(...)`, shown in JEI.
- 54 extra Mystical Agriculture crops with their seed and essence recipes.
- Everything configurable in a single `config/umc.toml`, with a switch for each compatibility.
- Texts in English and Spanish.

### Fixes
-

### Changes
-

### Lineas de codigo cambiadas
+46900 −0
