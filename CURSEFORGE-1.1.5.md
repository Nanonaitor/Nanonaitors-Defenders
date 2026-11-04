# Defenders 1.1.5 — Minecraft 1.12.2

## Configuration

- Added an in-game configuration screen accessible from the Forge mod list.
- Added a configuration-change listener. Runtime-safe combat, timing, durability, damage-type and special-effect settings now reload after saving the config.
- Material compatibility switches remain restart-only because they control which items are registered.
- Removed Defenders' automatic Reskillable requirement registration. Modpacks can now keep progression rules in their own Reskillable configuration alongside equivalent equipment.

## Tooltip cleanup

- Replaced the long always-visible tooltip with a concise summary.
- Hold Shift to view the configured parry window, guarded-damage reduction and ranged-parry restriction.
- Living Defender evolution progress remains available in the expanded tooltip.
- Removed the large material-effect text block so other installed tooltip and damage-description mods can present those details consistently.

## Notes

- Replace the previous Defenders JAR; do not keep multiple active Defenders versions installed.
- Restart Minecraft after updating.
- Back up important worlds before changing mod versions.
- Install the same Defenders version on the client and server for multiplayer.
