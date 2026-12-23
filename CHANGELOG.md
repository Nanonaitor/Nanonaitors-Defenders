# Changelog

## 1.1.5 - Caught up with 1.20.1

- Attacking and mining with your guard up now work exactly like normal attacks. Quick clicks are no longer missed, attack cooldown and weapon reach count, spears stab, and other mods such as Nanonaitor's Arsenal see the attack.
- Raise your guard while mining without your tool using the block, such as an axe stripping the log you are chopping.
- 6th Sense and Deflection now work together on the same Defender.
- Deflection reduces melee damage by 5% per level and other damage by 10% per level, like the other versions. It does not work against hunger.
- Finesse is part of the attack itself, so it follows the attack cooldown and critical hits.
- Fortification helps against every kind of damage your guard is set to stop.
- Parries have their own sound, with a caption.
- Enchanted books explain what each Defender enchantment does.
- The `materialStats` and `mainHandAttackSpeed` settings work now. They were ignored before.
- New settings for enchantments (turn each one off or change its strength), material traits and main-hand durability cost. `debuffTicks` now sets how long Reprisal waits for your next attack.

## 1.1.4 - Mexican Spanish and recipe book option

- Mexican Spanish translation, used for every Spanish language setting. English stays the default.
- Recipe book option: turn on `unlockRecipesInBook` in the config and players get all of this mod's recipes in the vanilla recipe book when they join. Off by default.

## 1.1.3 - Configurability and enchantment compatibility

- Restored Fortification I-III with configurable sustained melee reduction.
- Removed mutual exclusions so all Defender enchantments can coexist.
- Added configurable parry activation delay and effects applied on parry.
- Consolidated each material's combat values into an easier configuration list.
- Simplified parry terminology in descriptions and configuration.
- Added explicit durability-enchantment support for Mending and Unbreaking on
  every Defender tier.
- Preserved the Vulnerable icon, Netherite upgrade, mining, guarding, and combat
  behavior from version 1.1.1.

## 1.1.1 - Initial Forge 26.1.2 release

- Ported the Defender combat system to Minecraft 26.1.2 and Forge 64.0.12.
- Added Wood, Stone, Copper, Gold, Iron, Diamond, and Netherite Defenders.
- Added parries, continued melee guarding, configurable movement and
  durability costs, and off-hand damage and attack-speed bonuses.
- Added Footwork, Reprisal, Finesse, Reflexes, Deflection, and 6th Sense.
- Added compatible vanilla weapon, Unbreaking, and Mending enchantments.
- Added the Diamond Defender creative-tab icon.
- Added vanilla-style Netherite smithing-table progression that preserves the
  Diamond Defender's data and enchantments.
- Kept projectile damage outside the base Defender blocking mechanic.
- Added dedicated client input handling so normal mining can continue while
  raising and lowering a Defender.
