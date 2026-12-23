# Changelog

## 1.1.6 - Steadier guard and less network traffic

- You can attack with your guard up when Better Combat is installed. It used to ignore the swing.
- Fixed a crash with Better Combat when you switched to a two-handed weapon while guarding.
- Your guard stays up when you are hit. Each hit used to drop and raise it again.
- Raising a Defender while mining no longer uses your tool on the block, such as an axe stripping the log you are chopping.
- The guard's movement speed is only sent to other players when it changes, not twice per tick.
- A Silver Defender's parry deals exactly 1 extra damage to undead. It also picked up your attack bonuses before.

## 1.1.5 - Mexican Spanish and recipe book option

- Mexican Spanish translation, used for every Spanish language setting. English stays the default.
- Recipe book option: turn on `unlockRecipesInBook` in the config and players get all of this mod's recipes in the vanilla recipe book when they join. Off by default.

## 1.1.4 - Parry settings, new parry sound and Spanish

- Added a parry delay setting and a configurable list of parry potion effects.
- Weapon stats are now one config line per material, under `materialStats`.
  Changed weapon stats must be set again.
- Renamed the `perfectParrySoundVolume` and `perfectParryCost` settings to
  `parrySoundVolume` and `parryCost`. Set changed values again too.
- Added Defenders' own parry sound.
- Added a setting to keep Defender enchantments out of librarian trades.
- Deflection no longer reduces hunger damage.
- Added Spanish.

## 1.1.3 - Enchantments and recipe compatibility

- Restored Fortification and its configurable sustained melee guard reduction.
- Removed mutual exclusions between Defender enchantments so they can all be
  combined on the same Defender.
- Kept parries active with Deflection and allowed 6th Sense alongside it.
- Added optional Spartan Weaponry handle recipes with vanilla stick fallbacks.
- Added optional, configurable Reskillable Reimagined requirements. Attack,
  Defense, and Magic can be enabled independently, and every tier's required
  levels can be changed in `defenders-common.toml`.
- Updated the Defenders creative tab, configuration, and localization for the
  restored enchantment.

## 1.1.2 - Guard reliability and Netherite progression

- Made Defender guard immune to axe-style shield disabling.
- Ensured an off-hand Defender can begin guarding while an entity is targeted
  within interaction range.
- Removed the erroneous main-hand swing sound when guarding with a Defender in
  each hand.
- Restored vanilla Netherite progression: combine a Netherite Upgrade Smithing
  Template, Diamond Defender, and Netherite Ingot in a smithing table.
- Preserved attacking, continuous mining, and Forgotten Nunchakus compatibility
  while guarding.

## 1.1.1 - Initial Forge 1.20.1 release

- Ported the complete Defender combat system to Minecraft 1.20.1 and Forge 47.4.18.
- Added Wood, Stone, Copper, Gold, Iron, Diamond, and Netherite Defenders.
- Added conditional Bronze, Steel, Silver, Umbrium, Dragonbone, dragon-blooded,
  Myrmex, Myrmex Stinger, Living, and Sentient variants.
- Added parries, sustained melee guarding, Vulnerable, durability costs,
  configurable movement penalties, and configurable combat values.
- Added Footwork, Reprisal, Finesse, Reflexes, Deflection, and 6th Sense.
- Added configurable enchantment switches and an optional compatible-enchantment
  registry-ID list.
- Added Unbreaking, Mending, standard sword enchantment, and compatible Advanced
  Mending support.
- Added material-specific off-hand damage and flat attack-speed bonuses.
- Added Wood, Stone, Gold, Diamond, Steel, Umbrium, Silver, Myrmex, Stinger,
  elemental Dragonbone, Living, and Sentient effects.
- Added parasite-only Living-to-Sentient evolution by default with a config switch.
- Added the Diamond Defender creative-tab icon and enabled enchantment books.
- Kept enchantment descriptions on books instead of applied Defenders.
- Added normal shield-disabling behavior without allowing projectile blocking.
- Preserved full normal attacks and uninterrupted mining while guarding.
- Fixed vanilla-style main-hand attack-speed display.
- Added optional Forgotten Nunchakus continuous-attack compatibility while
  raising, holding, and lowering a Defender.
