# Changelog

## 1.1.8 - Steadier guard and less network traffic

- Your guard stays up when you are hit. Losing durability used to drop it for a moment, which could use your main-hand item by accident, such as eating a golden apple.
- The guard's movement speed is only sent to other players when it changes, not twice per tick.
- Diamond Defender parries now make their effects last 1 second longer, as promised in 1.1.0. The new `diamondDebuffDurationBonusTicks` setting changes it.

## 1.1.7 - Mexican Spanish and recipe book option

- Mexican Spanish translation, used for every Spanish language setting. English stays the default.
- Recipe book option: turn on `unlockRecipesInBook` in the config and players get all of this mod's recipes in the vanilla recipe book when they join. Off by default.

## 1.1.6 - Parry sound, level settings and fixes

- Deflection no longer reduces hunger or void damage.
- Attacking while guarding now works when attack is bound to another key or
  mouse button.
- Added Defenders' own parry sound, with a volume setting.
- Added a config list of other enchantments Defenders can receive.
- Added a setting to keep Defender enchantments out of librarian trades.
- Added Reskillable level requirements as editable config text. A pack's own
  locks always win.
- Added Spanish.
- Removed an unused network message.

## 1.1.5 - In-game configuration

- Added an in-game configuration screen; most settings apply without a restart.
- Removed the automatic Reskillable requirements.
- Shortened the tooltip, with details on Shift.

## 1.1.4 - Configurability and enchantment clarity

- Added configurable parry activation delay and configurable potion effects
  applied to attackers on a successful parry.
- Consolidated material combat statistics into an easier-to-edit config list.
- Removed the word "perfect" from parry terminology in tooltips, configuration,
  documentation, and internal names where save compatibility permits.
- Clarified the Footwork, Fortification, Reprisal, and Finesse descriptions.
- Buffed Reflexes from 0.1 to 0.2 seconds of additional parry time per level.

## 1.1.3 - Compatibility and progression update

- Added optional Spartan Weaponry handles and Spartan and Fire witherbone handles
  to Defender recipes while retaining vanilla stick fallbacks.
- Restored Fortification and made every Defender enchantment mutually compatible.
- Added optional, configurable Reskillable requirements matching comparable
  equipment tiers. Attack, Defense, and Magic can be enabled independently,
  and every tier's required levels can be changed in `defenders.cfg`.
- Gold now requires Attack 2 and Magic 4; Stone, Living, and Sentient Defenders
  have no level requirement.
- Steel Defender parries now deal 2 bonus damage to Nether mobs and elementals.
- Added the Vulnerable effect icon and kept Defender enchantment books available
  from the Defenders creative tab.
- Preserved the camera, uninterrupted mining, guarded-combat, and continuous-attack
  compatibility fixes from prior releases.

## 1.1.2 - Camera and blocking presentation fixes

- Removed the brief camera FOV zoom that could occur when lowering a Defender.
- Reduced the first-person blocking model scale and offset so Defenders no longer
  jump uncomfortably close to the camera.
- Preserved uninterrupted mining while raising, holding, lowering, and raising a
  Defender again.
- Preserved material-specific off-hand attack-speed modifiers and their standard
  equipment tooltip display.

## 1.1.1 - Combat and compatibility fixes

- Added configurable, material-specific flat attack-speed bonuses while a
  Defender is equipped off hand.
- Added a dedicated Defenders creative tab with the Diamond Defender as its icon.
- Added every enabled Defender enchantment book to the creative tab.
- Restricted enchantment descriptions to enchanted books so applied Defenders
  retain compact tooltips.
- Added normal shield-disabling weapon behavior without permitting ranged blocks.
- Added held-attack compatibility for Better Survival Nunchaku and Everything
  Nunchaku while entering, holding, and leaving Defender guard.
- Fixed guarded attacks to preserve full main-hand damage and combat hooks.
- Added uninterrupted block-breaking while guarding.
- Fixed normal mining being paused after lowering a Defender.
- Fixed raising a Defender again during the same uninterrupted mining action.
- Synchronizes Better Survival's spinning state so Nunchaku hits remain valid
  while a Defender is actively guarding.

## 1.1.0 - Enchantments and modpack configuration

- Added distinct configurable material traits: faster Wood guarding, stronger
  Stone parry knockback, faster Gold attacks, longer Diamond parry debuffs, and
  stronger Steel sustained guarding.
- Gold retains enchantability 22, and Umbrium now matches Defiled Lands'
  enchantability 20 while keeping Iron-equivalent combat stats.
- Documented every material identity in the player-facing README without adding
  more in-game tooltip lines.
- Shortened Myrmex and Myrmex Stinger effect descriptions for readability.
- Added the very rare 6th Sense I enchantment.
- 6th Sense has a configurable 10% chance to auto-parry an otherwise damaging
  direct-melee attack while its Defender is equipped off hand.
- Manual and automatic parries with 6th Sense apply vanilla Glowing to the
  attacker for a configurable 5 seconds.
- Auto-parries use normal parry durability and recovery costs.
- Added a dedicated configuration switch for 6th Sense availability.
- Added a master switch and individual switches for Defender enchantments.
- Disabled enchantments no longer generate on books or enchanting tables and
  provide no effects, while remaining registered for save compatibility.
- Added Reflexes I-III, originally extending the parry window by two ticks per level.
- Added Deflection I-III, adding 5% reduction per level to normal melee guard
  or reducing other damage by 10% per level while blocking. Deflection retains
  normal parries.
- Projectiles can no longer be enabled for parries through configuration.
- Added configurable parry sound volume.
- Added a registry-ID allow-list for optional modpack enchantment compatibility.
- Added explicit vanilla Mending and Unbreaking support.
- Added optional So Many Enchantments Advanced Mending compatibility by registry
  ID, without making the mod a required dependency.
- Preserved the Defender's raised guard pose in third person during attacks and mining.

## 1.0.1 - Guarded attack fix

- Fixed entity attacks being suppressed while blocking with a Defender.
- Guarded attacks now use Minecraft's normal attack packets, cooldown damage,
  enchantments, reach handling, and compatible combat hooks.
- Fixed guarded hit and air-whiff swing behavior.
- Added normal block breaking while guarding.
- Removed the obsolete custom guarded-attack network path.

## 1.0.0 - Initial release

- Added Wood, Stone, Gold, Iron, and Diamond Defenders.
- Added optional Bronze, Steel, Silver, Umbrium, Dragonbone, dragon-blooded,
  Myrmex, Myrmex Stinger, Living, and Sentient variants.
- Added parries, sustained melee guarding, attacks while blocking,
  durability costs, and configurable 50% blocking movement speed.
- Added configurable main-hand and off-hand combat values.
- Added Footwork, Fortification, Reprisal, and Finesse enchantments.
- Added native-style Silver, Myrmex, poison, elemental Dragonbone, and
  Scape and Run: Parasites compatibility effects.
- Added parasite-only Living-to-Sentient evolution using SRP's `srpkills`
  progression and native point display, with configurable kill eligibility.
- Added conditional recipes that keep the mod safe in vanilla Forge instances.
- Added original item sprites, first-person blocking models, localized effect
  tooltips, combined Finesse off-hand stats, and modpack configuration.
