# Defenders for Forge 1.12.2

<p align="center">
  <img src="media/defenders-logo.png" alt="Defenders logo" width="256">
</p>

Version 1.1.6 of Nanonaitor's off-hand melee Defenders. The same JAR runs with
vanilla Forge or enables its optional RLCraft/Dregora materials when their mods
and ingredients are present.

## Combat

- Hold a Defender in the off hand and right-click to guard.
- A permitted hit in the first 20 ticks is perfectly parried for zero damage.
- Parries apply Slowness III and personal Vulnerable for 40 ticks,
  knock back the attacker, play a sound/particle cue, and cost 2 durability.
- Later permitted hits are reduced by 30% and cost 1 durability.
- Only direct melee damage is permitted by default. Projectiles cannot be
  perfectly parried. The config can separately enable other supported damage
  categories for normal blocking.
- Blocking moves at 50% normal walking speed and still permits main-hand attacks.
- Better Survival Nunchaku and Everything Nunchaku held attacks continue while
  entering, holding, or leaving Defender guard.
- Axes and other shield-disabling weapons do not disable Defenders.
- Attacking while guarding works with whatever key or mouse button attack is
  bound to.
- The parry sound's volume is `parrySoundVolume` in the config.
- Defenders can be used as fast, short main-hand weapons, but cannot guard from
  the main hand. A second Defender in the off hand contributes its normal bonus.

## Tiers and default stats

Main-hand damage is 80% of the corresponding sword value, rounded down to the
nearest 0.5. Every value and attack speed can be changed in the config.

| Tier | Off-hand damage | Off-hand attack speed | Main-hand damage |
|---|---:|---:|---:|
| Wood | 1 | +0.15 | 3 |
| Stone | 1.25 | +0.05 | 4 |
| Gold | 1.25 | +0.25 | 3 |
| Iron | 2 | +0.10 | 4.5 |
| Umbrium | 2 | +0.15 | 4.5 |
| Diamond | 3 | +0.15 | 5.5 |
| Silver | 2.25 | +0.20 | 4 |
| Bronze | 1.5 | +0.10 | 4.5 |
| Steel | 2.5 | +0.05 | 5 |
| Dragonbone / dragon-blooded | 3.25 / 3.5 | +0.10 | 6 / 7.5 |
| Desert / Jungle Myrmex and Stinger | 2.5 | +0.20 | 4 |
| Living | 4 | +0.15 | 12 |
| Sentient | 4.5 | +0.20 | 16 |

## Optional compatibility

- When Reskillable is present, Defenders get level requirements matching
  comparable equipment. They are text lines under `reskillable` in
  `config/defenders.cfg`, such as
  `defenders:defender_iron:*=reskillable:attack|8,reskillable:defense|8`, and
  can be edited or turned off. A pack's own Reskillable lock always wins.
- Silver adds 2 main-hand damage against undead and parries deal 1
  damage to undead attackers.
- All Myrmex variants add 4 main-hand damage against non-arthropods and retain
  Ice and Fire's separate Death Worm handling.
- Dragon-blooded variants apply their native fire, frozen, or chain-lightning
  behavior on main-hand hits and parries.
- Desert and Jungle Myrmex Stinger variants apply Poison III for 10 seconds on
  main-hand hits and parries. Their recipes replace the top chitin in
  the normal Myrmex Defender recipe with a Myrmex Stinger.
- Living parries apply Immalleable I for 5 seconds. Sentient also
  applies Viral I for 5 seconds.
- Living Defenders record defeated parasites' maximum health in the native
  `srpkills` NBT value, use SRP's native point display, and evolve in the same hand slot at SRP's configured
  Living-to-Sentient threshold. NBT, enchantments, name, lore, and relative
  durability are retained. Parasite-only progression is enabled by default and
  can be changed to all living creatures in the config.
- Optional items have stable registry names but are hidden and have no recipes
  when their source material is unavailable.

## Enchantments

- Footwork I-III raises blocking movement speed to 60%, 70%, and 80%.
- Fortification I-III adds 5 percentage points of guarded reduction per level.
- Reprisal I-III adds its level as damage to the next melee hit after a parry.
- Finesse I-III adds 0.5 melee damage per level while its Defender is equipped
  in the off hand. Finesse has Rare enchantment weight.
- Reflexes I-III adds 4 ticks (0.2 seconds) to the parry window per level.
- Deflection I-III reduces guarded damage further while retaining parries. It
  does not work on hunger or void damage.
- 6th Sense I has a chance to auto-parry direct melee attacks and makes an
  attacker glow after any successful parry.
- Defender enchantments can be combined without mutual exclusions.
- Unbreaking, Mending, and standard sword enchantments are supported. Packs can
  allow more with `extraEnchantments` in the config.
- `librarianTrades` in the config decides whether librarians can sell books with
  Defender enchantments.
- Descriptions appear on enchanted Defenders and enchanted books.
- Defender-only enchantments declare both Forge anvil and enchanting-table
  applicability. EnchantmentControl packs must also map their custom item type;
  see [Blood Anvil compatibility](docs/BLOOD_ANVIL_COMPAT.md).

## Test commands

    /give @p defenders:defender_iron
    /give @p defenders:defender_flamed_dragonbone
    /give @p defenders:defender_living
    /enchant @p defenders:footwork 3
    /enchant @p defenders:fortification 3
    /enchant @p defenders:reprisal 3
    /enchant @p defenders:finesse 3
    /enchant @p defenders:reflexes 3
    /enchant @p defenders:deflection 3
    /enchant @p defenders:sixth_sense 1

## Build

Use Java 8 and the supplied Gradle wrapper:

```powershell
.\gradlew.bat clean build
```

The distributable JAR is created at
`build/libs/defenders-1.12.2-1.1.6.jar`.

See [CHANGELOG.md](CHANGELOG.md) for release notes.

## License

Copyright 2026 Nanonaitor. See [LICENSE.md](LICENSE.md).
