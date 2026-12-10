# TACZ Auto Fire

A Forge 1.20.1 addon for TACZ that must be installed on both the server and every client. It lets semi-automatic and burst fire modes continue firing while the shoot key is held. TACZ still controls cooldowns, RPM modifiers, burst timing, animations, recoil, ammo use, and server-side validation.

## Configuration

Forge creates the server-authoritative configuration after the world first starts:

```text
<world>/serverconfig/tacz_autofire-server.toml
```

For a modpack-wide default, place a prepared copy at `defaultconfigs/tacz_autofire-server.toml` before creating a world. Forge synchronizes the active server value to clients when they join; a normal client cannot select a different mode with a local configuration file.

```toml
GLOBAL = true
GLOBAL_BLACKLIST = []
GLOBAL_WHITELIST = []
GLOBAL_EXCLUDE_AUTO = true
NBT = true
EFFECT = true
ATTRIBUTE = true
FIRE_INTERVAL_LIMITS = []
```

- `GLOBAL`: allow eligible TACZ guns in `SEMI` or `BURST` mode to fire continuously. When enabled, `NBT`, `EFFECT`, and `ATTRIBUTE` do not restrict the result.
- `GLOBAL_BLACKLIST`: complete TACZ gun IDs denied while `GLOBAL` is enabled, for example `["tacz:ak47"]`.
- `GLOBAL_WHITELIST`: complete TACZ gun IDs allowed while `GLOBAL` is enabled, for example `["tacz:some_gun"]`.
- `GLOBAL_EXCLUDE_AUTO`: when `GLOBAL` is enabled, exclude guns whose TACZ data contains the `AUTO` fire mode. This prevents multi-mode guns from getting continuous fire in `SEMI` or `BURST`; their native `AUTO` mode is unchanged.
- `NBT`: allow gun stacks whose root tag contains `AUTOallow:1b`.
- `EFFECT`: allow players carrying the `tacz_autofire:autofire` effect.
- `ATTRIBUTE`: allow players whose `tacz_autofire:autofire` attribute value is greater than zero.
- `FIRE_INTERVAL_LIMITS`: per-gun minimum interval between two shots, described below.

When `GLOBAL` is disabled, the enabled `NBT`, `EFFECT`, and `ATTRIBUTE` conditions work independently and are combined with OR logic. Enabling multiple conditions allows any of them to grant continuous fire.

The global rules are evaluated in this order: `GLOBAL_BLACKLIST` > `GLOBAL_WHITELIST` > `GLOBAL_EXCLUDE_AUTO`. These lists are ignored when `GLOBAL` is disabled. Use the complete TACZ `gunid` shown in the gun item's NBT, including its namespace, such as `tacz:ak47`. If a gun ID appears in both lists, the blacklist wins.

### Fire rate limiter

`FIRE_INTERVAL_LIMITS` slows selected guns down so they stay controllable when this addon lets them fire continuously. Every entry is `gun_id=milliseconds`, and `*` is the fallback for all other guns:

```toml
FIRE_INTERVAL_LIMITS = [
    "tacz:glock_18c=300",
    "tacz:ak47=150",
    "*=250"
]
```

- The value is the minimum time between the start of two shots, in milliseconds. `300` is roughly 200 rounds per minute; TACZ's own interval is `60000 / RPM`.
- A per-gun entry wins over `*=`.
- The limiter can only slow a gun down. If a value is shorter than the interval the gun already has from its TACZ data (or from an RPM-modifying attachment), it has no effect, so it never speeds a gun up.
- TACZ reads this value on both the client and the server; the same limit gates client prediction and server-side shot validation.
- It is independent of `GLOBAL`, and it also applies to native automatic guns and to manual clicking.

`TaCZ` `BURST` fire mode keeps the gun pack's own burst timing for both the rounds inside a volley and the gap between volleys, so this limiter does not change it. Use `GLOBAL_BLACKLIST` if a burst weapon should not auto-fire at all.

To opt in an existing gun with vanilla commands, drop it on the ground and run:

```mcfunction
/data modify entity @e[type=minecraft:item,sort=nearest,limit=1] Item.tag.AUTOallow set value 1b
```

Remove the opt-in tag:

```mcfunction
/data remove entity @e[type=minecraft:item,sort=nearest,limit=1] Item.tag.AUTOallow
```

Pick the gun back up afterward. Modpack scripts can set the same root `AUTOallow` byte/boolean tag directly on the gun `ItemStack`.

Example effect command:

```mcfunction
/effect give @s tacz_autofire:autofire infinite
```

Native automatic weapons and TACZ burst weapons already marked as continuously firing retain their original behavior in either mode.

The addon uses a required versioned network channel, so clients missing the addon or using an incompatible protocol cannot join. This establishes server control for normal modded clients, but it is not a replacement for anti-cheat against a deliberately modified client or an external click macro.

## CurseForge 自动发布

`.github/workflows/curseforge-publish.yml` 会在 GitHub Release 发布后自动构建并上传 Forge 1.20.1 和 NeoForge 1.21.1 两个 JAR，也支持从 Actions 页面手动选择 loader 和 tag。

首次使用前，在 GitHub 仓库的 `Settings -> Secrets and variables -> Actions` 中配置：

- Repository variable `CURSEFORGE_PROJECT_ID`: `1627202`
- Repository secret `CURSEFORGE_TOKEN`: CurseForge API token

## Development

The default `tacz_jar` in `gradle.properties` points to a local TACZ build inside the project, which is ignored by Git:

```text
libs/tacz-forge-1.20.1-1.2.0-hotfix2.jar
```

Place the TACZ `1.2.0-hotfix2` Forge 1.20.1 JAR there, or change that property when using a different development layout. The release workflow builds TACZ from the `MCModderAnchor/TACZ` `1.20.1` branch and passes its output with `-Ptacz_jar`.
