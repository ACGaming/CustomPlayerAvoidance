## Custom Player Avoidance

###### Social distancing made easy!

A simple mod that adds configurable player avoidance AI to specified mobs, triggered by an NBT tag.

### Features

* Configurable list of mobs that gain EntityAIAvoidPlayer AI as top priority
* Two configurable radii ("far" and "near") with different movement speeds
* `CustomAvoidPlayer` NBT boolean tag to enable/disable avoidance dynamically (e.g., via GroovyScript/CraftTweaker)
* Supports vanilla and modded mobs (that extend from at least EntityLiving)

### Configuration

Format: `modid:entity,spawnWithTag,farRadius,nearRadius,farSpeed,nearSpeed`

Example: `minecraft:pig,true,10,5,1.0,1.5`

* `modid:entity`: Mob resource location (e.g., minecraft:pig)
* `spawnWithTag`: `true` to apply AI on spawn, `false` to require `CustomAvoidPlayer` tag
* `farRadius`: Distance (in blocks) for slower speed
* `nearRadius`: Distance (in blocks) for faster speed (takes precedence)
* `farSpeed`: Movement speed for far radius
* `nearSpeed`: Movement speed for near radius

### Usage

Mobs specified in the config with `spawnWithTag=true` automatically avoid players.
For `spawnWithTag=false`, use external tools (e.g., GroovyScript/CraftTweaker) to add the `CustomAvoidPlayer` NBT tag to enable avoidance.

---

This mod was commissioned for Minecraft 1.12.2.