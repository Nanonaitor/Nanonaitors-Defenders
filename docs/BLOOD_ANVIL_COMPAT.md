# Blood Anvil compatibility

EnchantmentControl's Blood Anvil checks `Enchantment.canApply` before moving an
enchantment. Defenders already returns true for Defender-only enchantments on
every `ItemDefender`. EnchantmentControl can additionally replace that decision
with its configured item-type rules, so modpacks using that override should add
an explicit Defender type.

In `config/enchantmentcontrol.cfg`, add this line to `Custom Item Types`:

```text
DEFENDER, class, com.vnano.defenders.item.ItemDefender
```

Add this line to both the `general` and `anvil` `Item Types` lists:

```text
DEFENDER = defenders:footwork, defenders:fortification, defenders:reprisal, defenders:finesse
```

Keep Blood Anvil's `Allow unapplicable` set to `false`. The explicit mapping
allows only the four Defender enchantments on Defender items and does not enable
illegal enchantment transfers globally.
