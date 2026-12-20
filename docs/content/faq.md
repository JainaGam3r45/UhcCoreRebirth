---
description: Frequently Asked Questions about UhcCore
hide:
  - navigation
---

# Frequently Asked Questions (FAQ)

[q1]: #why-cant-i-join-my-server
[q2]: #why-does-my-server-crashfreeze-while-generating-the-world
[q3]: #how-and-where-does-uhccore-loadstore-worlds
[q4]: #where-can-i-find-the-default-configuration-values-how-do-i-reset-to-default
[q5]: #is-this-plugin-free-will-it-stay-that-way
[q6]: #i-want-to-help-contribute-code-to-this-project-where-do-i-start
[q7]: #when-will-the-next-update-be-released-what-features-will-it-have
[q8]: #does-uhccore-have-an-addon-api

[discord]: https://discord.gg/fDCaKMX

## Why can't I join my server?

Probably because the world is still being generated. By default, UhcCore
will pre-generate all chunks within the world border, which can take a while
depending on the border size and your server performance. Pre-generating
the world will greatly reduce the amount of lag while playing the game.

While the world is being generated, you can see the progress in your server
console, to get an idea of when it will be done.

??? example "Example: progress output in the server console"

    ```
    [16:28:48] [Server thread/INFO]: [UhcCore] Creating new world : 0e89517f-0988-47bf-82d6-4b3bb0ca36fd
    [16:28:55] [Server thread/INFO]: Preparing start region for dimension minecraft:0e89517f-0988-47bf-82d6-4b3bb0ca36fd
    [16:28:55] [Worker-Main-2/INFO]: Preparing spawn area: 0%
    [16:28:55] [Worker-Main-1/INFO]: Preparing spawn area: 0%
    [16:28:56] [Server thread/INFO]: Time elapsed: 722 ms
    [16:28:56] [Server thread/INFO]: [UhcCore] Creating new world : aa71a464-7d4b-4a86-8779-f1c6fce88289
    [16:28:59] [Server thread/INFO]: Preparing start region for dimension minecraft:aa71a464-7d4b-4a86-8779-f1c6fce88289
    [16:28:59] [Worker-Main-1/INFO]: Preparing spawn area: 0%
    [16:29:00] [Server thread/INFO]: Time elapsed: 1086 ms
    [16:29:00] [Server thread/INFO]: [UhcCore] Generating environment NORMAL
    [16:29:00] [Server thread/INFO]: [UhcCore] Loading a total 4225.0 chunks, up to chunk ( 32 , 32 )
    [16:29:00] [Server thread/INFO]: [UhcCore] Resting 20 ticks every 200 chunks
    [16:29:00] [Server thread/INFO]: [UhcCore] Loading map NORMAL 0.0%
    [16:29:00] [Server thread/INFO]: Done (38.684s)! For help, type "help"
    [16:29:00] [Server thread/INFO]: Timings Reset
    [16:31:37] [Craft Scheduler Thread - 4 - UhcCore/INFO]: [UhcCore] Loading map NORMAL 4.7% - 200/4225 chunks loaded
    [16:32:00] [Craft Scheduler Thread - 5 - UhcCore/INFO]: [UhcCore] Loading map NORMAL 9.4% - 400/4225 chunks loaded
    [16:32:19] [Craft Scheduler Thread - 6 - UhcCore/INFO]: [UhcCore] Loading map NORMAL 14.2% - 600/4225 chunks loaded
    [16:32:36] [Craft Scheduler Thread - 7 - UhcCore/INFO]: [UhcCore] Loading map NORMAL 18.9% - 800/4225 chunks loaded
    [16:32:51] [Craft Scheduler Thread - 8 - UhcCore/INFO]: [UhcCore] Loading map NORMAL 23.6% - 1000/4225 chunks loaded
    [16:33:04] [Craft Scheduler Thread - 9 - UhcCore/INFO]: [UhcCore] Loading map NORMAL 28.4% - 1200/4225 chunks loaded
    [16:33:16] [Craft Scheduler Thread - 10 - UhcCore/INFO]: [UhcCore] Loading map NORMAL 33.1% - 1400/4225 chunks loaded
    [16:33:30] [Craft Scheduler Thread - 11 - UhcCore/INFO]: [UhcCore] Loading map NORMAL 37.8% - 1600/4225 chunks loaded
    [16:33:41] [Craft Scheduler Thread - 12 - UhcCore/INFO]: [UhcCore] Loading map NORMAL 42.6% - 1800/4225 chunks loaded
    [16:33:55] [Craft Scheduler Thread - 13 - UhcCore/INFO]: [UhcCore] Loading map NORMAL 47.3% - 2000/4225 chunks loaded
    [16:34:09] [Craft Scheduler Thread - 14 - UhcCore/INFO]: [UhcCore] Loading map NORMAL 52.0% - 2200/4225 chunks loaded
    [16:34:20] [Craft Scheduler Thread - 15 - UhcCore/INFO]: [UhcCore] Loading map NORMAL 56.8% - 2400/4225 chunks loaded
    [16:34:31] [Craft Scheduler Thread - 16 - UhcCore/INFO]: [UhcCore] Loading map NORMAL 61.5% - 2600/4225 chunks loaded
    [16:34:45] [Craft Scheduler Thread - 17 - UhcCore/INFO]: [UhcCore] Loading map NORMAL 66.2% - 2800/4225 chunks loaded
    [16:35:00] [Craft Scheduler Thread - 18 - UhcCore/INFO]: [UhcCore] Loading map NORMAL 71.0% - 3000/4225 chunks loaded
    [16:35:18] [Craft Scheduler Thread - 19 - UhcCore/INFO]: [UhcCore] Loading map NORMAL 75.7% - 3200/4225 chunks loaded
    [16:35:35] [Craft Scheduler Thread - 20 - UhcCore/INFO]: [UhcCore] Loading map NORMAL 80.4% - 3400/4225 chunks loaded
    [16:35:51] [Craft Scheduler Thread - 21 - UhcCore/INFO]: [UhcCore] Loading map NORMAL 85.2% - 3600/4225 chunks loaded
    [16:36:08] [Craft Scheduler Thread - 22 - UhcCore/INFO]: [UhcCore] Loading map NORMAL 89.9% - 3800/4225 chunks loaded
    [16:36:29] [Craft Scheduler Thread - 23 - UhcCore/INFO]: [UhcCore] Loading map NORMAL 94.6% - 4000/4225 chunks loaded
    [16:36:48] [Craft Scheduler Thread - 24 - UhcCore/INFO]: [UhcCore] Loading map NORMAL 99.4% - 4200/4225 chunks loaded
    [16:36:50] [Server thread/INFO]: [UhcCore] Environment NORMAL 100% loaded
    [16:36:50] [Server thread/INFO]: [UhcCore] Generating environment NETHER
    [16:36:50] [Server thread/INFO]: [UhcCore] Loading a total 1225.0 chunks, up to chunk ( 17 , 17 )
    [16:36:50] [Server thread/INFO]: [UhcCore] Resting 20 ticks every 200 chunks
    [16:36:50] [Server thread/INFO]: [UhcCore] Loading map NETHER 0.0%
    [16:36:58] [Craft Scheduler Thread - 26 - UhcCore/INFO]: [UhcCore] Loading map NETHER 16.3% - 200/1225 chunks loaded
    [16:37:01] [Craft Scheduler Thread - 27 - UhcCore/INFO]: [UhcCore] Loading map NETHER 32.6% - 400/1225 chunks loaded
    [16:37:04] [Craft Scheduler Thread - 27 - UhcCore/INFO]: [UhcCore] Loading map NETHER 48.9% - 600/1225 chunks loaded
    [16:37:06] [Craft Scheduler Thread - 27 - UhcCore/INFO]: [UhcCore] Loading map NETHER 65.3% - 800/1225 chunks loaded
    [16:37:09] [Craft Scheduler Thread - 27 - UhcCore/INFO]: [UhcCore] Loading map NETHER 81.6% - 1000/1225 chunks loaded
    [16:37:15] [Craft Scheduler Thread - 27 - UhcCore/INFO]: [UhcCore] Loading map NETHER 97.9% - 1200/1225 chunks loaded
    [16:37:16] [Server thread/INFO]: [UhcCore] Environment NETHER 100% loaded
    [16:37:16] [Server thread/WARN]: A manual (plugin-induced) save has been detected while server is configured to auto-save. This may affect performance.
    [16:37:18] [Server thread/INFO]: [UhcCore] No WorldEdit/schematic installed so ending with deathmatch at 0 0
    [16:37:18] [Server thread/INFO]: [UhcCore] Players are now allowed to join
    ```

## Why does my server crash/freeze while generating the world?

The chunk pre-generator used by UhcCore does not play well with some
older versions of Minecraft (in particular, `1.12.2`). If you are running
UhcCore on such a version, or if your server doesn't have enough performance,
the server might crash or freeze during pre-generation. Here are a few tips
on how you can solve this problem:

1. If the server just appears frozen, wait a few more minutes.

2. If you're using Spigot, try using [Paper](https://papermc.io) instead.

3. Play around with the `pre-generate-world` settings in config.yml.

4. Try increasing `timeout-time` in [spigot.yml](https://www.spigotmc.org/wiki/spigot-configuration/).

One way to completely avoid this problem is to set `enable: false` under
`pre-generate-world` in config.yml. This will disable pre-generation completely,
which is NOT recommended. Doing so will likely increase the amount of lag while
playing. As a workaround, you could use another plugin to pre-generate the world,
such as [Chunky](https://www.spigotmc.org/resources/chunky.81534/).

## Can I use this plugin on a free hosting service, such as Aternos?

While the plugin should "work", it might not work *well* on a free hosting
service, because you probably won't get a server with good performance for free.
What this means is that you should expect it to take a bit longer to generate
the world (see ["Why can't I join my server?"][q1]), among other things.

If your server crashes while generating the world, there's not much you
can do except upgrade to a server with better performance, or try
the tips mentioned in
["Why does my server crash/freeze while generating the world?"][q2].

## How can I add a custom kit/craft to the game?

You can add them in the kits.yml and crafts.yml configuration files. There are
a few examples included in [the default configuration files][q4], to help you
get started (those examples can also be removed if you prefer).

Kits are written as plain YAML: the symbol shown in the kit menu (`material`,
`name`, `lore`, `slot`, `glow`, `custom-model-data`) and the list of `items`
the player receives (`material`, `amount`, `name`, `lore`, `enchantments`...).
Names and lore accept `&` colors and `&#RRGGBB` hex colors. The menu itself
(title, rows, filler, close button and sounds) is configured in the `gui`
section of the same file. The default kits.yml has examples for each of
these. Kits written with the older JSON strings still load, and both
styles can be mixed in one file.

In crafting recipes, and in kits that still use JSON, the value for an item is
a custom JSON format that UhcCore uses for items. This format is
not documented and is generally not meant to be edited directly. Instead, you
can use the `/iteminfo` command (provided by UhcCore) to get a correctly
formatted JSON string to paste into your configuration file. The `/iteminfo`
command will include all information about the item stack in your hand,
such as item type, amount, display name, lore, enchantments etc.

!!! warning

    When upgrading (or downgrading) the Minecraft version of your server,
    it is possible that some of your kits/crafts no longer work correctly if
    the Minecraft item format has changed significantly. One example of such
    an update would be ["The Flattening"][flattening] which happened in
    Minecraft 1.13.

    In order to fix the items in your configuration files, you can put all
    the items into your inventory (or a chest) before upgrading, and then use
    the `/iteminfo` command again after Minecraft has upgraded your items to
    the new format. Note that this only works when upgrading your Minecraft
    version. If you are downgrading, you will need to re-create the items.

[flattening]: https://minecraft.fandom.com/wiki/Java_Edition_1.13/Flattening

## How can I change the items the plugin gives to players?

Use the `lobby-items` section of config.yml. It has one entry for each item
that opens a menu or does something: `kit-selection`, `scenario-viewer`,
`team-selection` (the team menu), `team-list`, `craft-book` (custom crafts),
`bungee-return` and `compass` (the playing compass, given when the game
starts). Each one takes `enabled`, `slot` (0 to 35, the hotbar is 0-8),
`material`, `name`, `lore`, `glow`, `hide-attributes` and
`custom-model-data`. Without any of them the items are the same ones the
plugin always gave: the first free hotbar slot (the bungee return keeps slot 8),
the usual materials and the text of your lang.yml. An item that has nothing to
do, like the team menu in a solo game, is skipped whatever you set here. A value
that doesn't work is reported in the console and only that value goes back to
its default. `/uhccore reload` hands the items out again to the players
waiting in the lobby, the compass and the craft book of a running game stay as
they were.

Two items that can be in the inventory together can't share a slot, the later
one in the config goes to the first free slot and the console says so. Two items
that look exactly the same can't be told apart on a click either, the later one
goes back to its default look.

The gray "UHC Item" line always stays on top of the lore, it is how the plugin
knows the item is its own and can't be dropped or moved.

## How can I change how the scenario menus look?

Use the `gui` section at the top of scenarios.yml. It has one block for each
menu (`main` for the active scenarios, `edit` for the editor and `vote` for the
vote) with `title`, `rows`, a `filler` for the empty slots and the buttons
(`edit_button`, `back_button`, `next_button`, each with `enabled`, `material`,
`name` and `slot`). `item` sets the name and the lore of every scenario, where
`%description%`, `%status%` and `%name%` are replaced, and `sounds` turns on
click, toggle and error sounds. Slots are numbers and ranges like `[0-8, 18]`,
0 being the top left corner.

The description of a scenario is part of its lore now, nothing is sent to the
chat when you click it. If your scenarios.yml has no `gui` section the plugin
adds it with its default values on the next start, so the menus look the same
until you edit them. A value that doesn't work is reported in the console and
only that value goes back to its default.

## What are the Christmas scenarios and how do I tune them?

There are five, all off until you enable them like any other scenario, and
every number lives in its own block of scenarios.yml:

- **Advent Calendar** (`advent_calendar`): a door opens every few minutes with
  a gift, and the last one lines up with the deathmatch. `doors`, `interval`
  and the `rewards` lists.
- **Snowball Fight** (`snowball_fight`): snowballs hurt and slow down, headshots
  hurt more. Start amount, regeneration, damage and headshot multiplier.
  A snowball that hurts also pushes, and 26.4 pushes harder than 26.3 did.
  `knockback: false` cancels the push so every version plays the same. Ice balls
  are an extra for 26.4, see below.
- **Santa's Presents** (`santas_presents`): a chest lands inside the border
  every few minutes and everybody is told where. Golden ones have better loot,
  a few are a coal trap that never kills (`trap-chance`).
- **Blizzard** (`blizzard`): storms that freeze whoever stays in the open.
  Shelter and heat lower the cold meter. Leather slows its rise. Swimming does not.
  Only players in the overworld are warned or affected, and `can-kill` is off by
  default.
- **Scrooge** (`scrooge`): one random player is secretly Scrooge and gets
  tougher with every kill until the cover is blown. Needs `min-players` playing
  when PvP opens.

The action bar hud is not available on 1.8.8 (the chat and titles carry the
same information), the frost on the screen of Blizzard needs 1.17 or newer and
the glow of an exposed Scrooge needs 1.9 or newer. Rewards are written like the
items of a kit.

### Minecraft 26.4 extras

On Minecraft 26.4.x, these extras turn on automatically when you play the
matching scenario. Older servers keep the original rules. To opt out, set
`ice-balls` or either `winter-loot` option to `false`, or set `cold-damage`
to `plugin`. Your existing settings take precedence.

There was no stable Paper 26.4.x build available to test at release time.

- `snowball_fight.ice-balls`: one of every `ice-ball-every` regenerated
  snowballs is an ice ball (the start kit is always snowballs). An
  ice ball hurts for what vanilla gives it, 2 on a normal throw and more if it
  flies faster, never above `max-ice-damage` (headshots included), and freezes
  who it hits for `ice-ball-freeze-seconds`. Freezing needs about 7 seconds to
  start hurting, so a short one only frosts the screen and slows, and a single
  piece of leather armor makes the target immune to it. Ice balls push like
  snowballs do, so `knockback: false` covers both.
- `blizzard.cold-damage: vanilla`: at full cold the real Freezing effect hurts
  instead of our own damage. It takes 1.5 every 2 seconds, armor doesn't reduce
  it and there is no grace period, `damage` and `damage-interval` don't apply.
  `min-health` and `can-kill` still do. One piece of leather armor stops it
  completely (in `plugin` mode leather only slows the cold down), and so does
  burning. Campfires and other heat sources lower the cold meter and end
  the blizzard's Freezing effect. To have the same cold on every version, keep
  `plugin`.
- `santas_presents.winter-loot` and `advent_calendar.winter-loot`: add ice balls,
  a potion and a splash potion of Freezing and Freezing arrows to the golden
  presents, and ice balls plus a splash potion to the Sunday doors.

## What is the Christmas snow and how do I tune or turn it off?

From December 1 to January 6, each player sees snow around them. The particles
leave the world untouched. In the glass lobby, look through the walls or up
through the roof. Elsewhere the snow needs open sky and skips the Nether and
the End. Snow is lighter in games and thins out further during combat.

Everything lives in `plugins/UhcCore/snowfall.yml`, created on first start. Edit
it and run `/snowfall reload`, no restart needed:

- `window` holds the dates (`MM-DD`, it can cross the new year). `force: true`
  makes it snow whatever the date, handy to try it out in July.
- `preset` is `calm`, `default` or `magical` (denser, more sparkles, brighter
  lights). Pick one by eye first, then touch `density` and the `tuning` block.
- `welcome`: when a player joins the lobby, a short swirl of snow climbs round
  them with a chime and a line saying `Merry Christmas, <name>!` (action bar, or
  chat on 1.8). Once a day per player, never in the middle of a game.
- `shooting-star`: every 2 to 5 minutes a golden star crosses the sky in front
  of each player in the lobby (`lobby-only: false` lets it fly in games too).
- `wind`, `day-night`, `sparkle` and `festive-colors` shape the look.

Players type `/snowfall` to switch it off or on for themselves (saved across
restarts). Admins (`uhc-core.snowfall.admin`) get `/snowfall reload`, `preset
<name>`, `density <factor>`, `force <on|off>` and `stats`, and two commands to
try the shows on a real client without waiting: `/snowfall welcome [player]` and
`/snowfall star [player]`. They ignore the dates and the opt-out.

The cost is capped three ways: a packet budget per player (`budget`), a ramp that
thins the snow as more players are served (`scale`, full snow up to 40 players)
and `max-ms-per-tick`, which lowers the density by itself when the task takes
longer than that. `/snowfall stats` shows packets per second and the time it
takes, so you can check it on your own server before an event. If it ever fails
five ticks in a row it switches itself off with a console warning, and
`/snowfall reload` brings it back.

On 1.8.8 the snow is simpler: the old particle system can't bend flakes with
the wind or draw colour well, and the shooting star is a plain firework spark.
To turn the whole thing off set `enabled: false` in `snowfall.yml`. Players keep
`/snowfall off` for themselves, and the permission `uhc-core.snowfall` (on for
everybody by default) can be taken away.

## Why is my config/kit/craft not working or missing?

The most likely reason is that you have a syntax error in your YAML file,
which means that UhcCore can't read the configuration properly. To resolve
the issue, try the following steps:

1. Make sure you have saved the config file and restarted your server.

2. Check the YAML code for syntax errors. You can use an editor with
YAML support, or an online tool like [YAML Checker](https://yamlchecker.com).

3. Check the server console output for any errors or warnings.
Even if your config is valid YAML, it might contain an invalid setting value.

4. If the steps above didn't help, or you've run into an error message that you
don't understand, feel free to ask for help on [the Discord server][discord]!
Please tell us what you were trying to do, what (if any) error message you got,
and any other relevant details about what went wrong.

## Can I add this plugin to my existing server? Does it have multi-world support?

While there's nothing stopping you from adding the UhcCore plugin to an existing
server, keep in mind that the plugin has its own world management system,
and may delete player data from your default world. See
["How and where does UhcCore load/store worlds?"][q3] for more details.

UhcCore does not support multi-world plugins such as MultiWorld or Multiverse,
because it uses its own world management system, and may need to modify global
settings that would affect all worlds on the server.

!!! tip

    As an alternative, you can use a proxy server, which allows your players
    to switch between your UHC server and other servers with other worlds.
    Here are some alternatives to consider:

    - [Velocity][velocity]: A modern and fast alternative.

    - [Waterfall][waterfall]: An improved fork of BungeeCord.

    - [BungeeCord][bungeecord]: An old project with a large plugin ecosystem.

    You may also be interested in the `bungee-support` section in the
    config.yml file. As the name implies, those settings only work when using
    a BungeeCord (or Waterfall) proxy, but Velocity support could be added in
    a future UhcCore update.

[velocity]: https://velocitypowered.com
[waterfall]: https://github.com/PaperMC/Waterfall
[bungeecord]: https://github.com/SpigotMC/BungeeCord

## How do I add a custom lobby, deathmatch arena or underground nether?

UhcCore has support for loading custom [WorldEdit][worldedit] schematics
for these purposes. The schematics should be located in the `plugins/UhcCore/`
directory, and the filename should be `X.schem` or `X.schematic`, where `X`
is the name of the schematic (see below).

| Schematic name | Description | Related settings in config.yml |
| --- | --- | --- |
| `lobby` | Lobby used before the game starts. | `lobby-in-default-world` |
| `arena` | Deathmatch arena for the end of the game. | `arena-deathmatch` |
| `nether` | Underground nether template. | `underground-nether` |

!!! note

    Note that in order to use this feature, you must have WorldEdit installed
    on your UhcCore server. You can use WorldEdit on any server to create the
    schematic file, and then rename and copy the file to the right location.
    A usage guide for schematics [can be found here][schematic-docs], but you
    can also search the internet for more in-depth tutorials and video guides.

[worldedit]: https://enginehub.org/worldedit/
[schematic-docs]: https://worldedit.enginehub.org/en/latest/usage/clipboard/#loading-and-saving

## How and where does UhcCore load/store worlds?

Each time the server is started, UhcCore will create a world to play the
game in. By default, a random world is generated, but you can also use the
`pick-random-seed-from-list` or `pick-random-world-from-list` options in
config.yml to use a specific seed or custom map instead.

Regardless, UhcCore will create a new world with a random name for the
overworld, nether and end dimensions (if `enable-nether` and `enable-the-end`
respectively are set to `true` in config.yml). These random world names can be
found in the storage.yml file after the worlds have been created
(note that the overworld is called `normal`).

??? example "Example: storage.yml file"

    ```yaml
    worlds:
      normal: 61337d18-59ba-4a0e-a054-62a059da282a
      nether: 9898f9c1-1bd5-4181-a4f1-dec8587d0858
      the_end: 0e1361ca-9776-4730-a111-21e87302429d
    ```

Before creating the new world, UhcCore will also look in the storage.yml
file to see what the previous worlds were called, and then try to delete
those worlds automatically. The UhcCore worlds are stored in the same directory
as your other worlds, the location of which can be configured in Spigot/Paper.

!!! note

    One of the main takeaways from the above is that UhcCore ***does not use
    the default worlds***, specified using `level-name` in server.properties,
    excepting a few circumstances:

    - The `lobby-in-default-world` setting in config.yml.

    - Player data and other global information which is always stored in the
    default overworld by Spigot/Paper.

## How can I play on a custom map or use a custom world seed?

Please have a look at the `world-seeds` and `world-list` sections in your
config.yml file. By default, both of these features are disabled in the config,
but if you do enable them, make sure you *don't* enable both at the same time.

UhcCore can pick a random seed or map from the configured list, but you can
also choose to create a list with a single option, to always use the same one.

!!! note

    Note that if you use the `world-list` settings, UhcCore ***does not***
    actually load the world you list in the configuration. When the server
    starts, UhcCore will create ***a copy*** of the listed world (think of it
    as a template), and then load ***the copy*** as described in
    ["How and where does UhcCore load/store worlds?"][q3]. This means that
    you will need to load the world in singleplayer or on a different server
    if you want to make changes to the map.

    If the overworld, nether or end world is not present for the listed world,
    a new one will be generated instead of creating a copy.

## How can I configure the server to restart after each game?

When the game ends, UhcCore will issue the `/restart` command, or if that
fails, the `/stop` command. The restart command is [documented here][restart],
but you can also search the internet for more in-depth guides.

As an alternative, if you are using a server control panel (for example, one
provided by a hosting service), there may be an option for automatically
restarting stopped/crashed servers. But there is no standardized way of doing
this, so you will need to find out how it's done and whether or not it's
supported on your control panel yourself, by searching the internet.

[restart]: https://www.spigotmc.org/wiki/spigot-commands/

## How can I send you my log and/or config files?

If you are experiencing an issue, such as a bug or a crash, you will usually
need to send us your server log and/or config files. Without them, it's
really hard for us to tell what went wrong. Because these files are
usually quite large and contain a lot of text, you usually can't send them
to us directly in [the Discord server][discord]. There are a few alternatives:

- Upload the file automatically using the `/upload log` or `/upload config`
commands provided by UhcCore. The files are then uploaded to
<https://paste.md-5.net> and a message is sent to you in the chat with a link
to the file. This link can then be shared with a helper on Discord,
so they can see the file.

- You can also upload the files manually yourself, to <https://paste.md-5.net>
or an alternative like <https://paste.gg>, <https://pastebin.com> or
<https://gist.github.com>. The server log file is located at `logs/latest.log`,
and the main config file is located at `plugins/UhcCore/config.yml`.

- You can also send the log files as a private message to an `@Helper` on
the Discord server, but we highly recommend one of the alternatives described
above. If you only send the log/config as a private message, you can only get
help from one person, whereas anyone can help you if you send a paste link.

## Where can I find the default configuration values? How do I reset to default?

The default configuration values for most files in the `plugins/UhcCore`
directory [can be found here][configs]. That link shows the `main` branch, so
use the branch/tag selector on GitHub to pick the release tag (for example
`v1.21.0`) that matches the version you have installed. Up to 1.21.0 these
files live in `src/main/resources` instead.

In order to reset all of the settings in a configuration file to their default
values, just delete the file (or move/rename it, to keep a backup). When the
server is started, UhcCore will generate a new config file with the default
values.

[configs]: https://github.com/JainaGam3r45/UhcCoreRebirth/tree/main/uhccore-common/src/main/resources

## Where can I read more about configuration, commands etc? Is there a wiki?

There is currently not a complete wiki, but it will be added to this website
at some point in the (hopefully not-so-distant) future. The previous plugin
maintainer [did create a wiki][old-wiki] which you are free to use if it
helps you, but keep in mind that it is slightly outdated and far from complete.

As an alternative while the new wiki is being created, you can find information
about all configuration options as comments in the respective files (see
["Where can I find the default configuration values? How do I reset to default?"][q4]).
You can also find information about the UhcCore commands by running
`/help uhccore`, `/help uhccore 2` for the next help page and so on.
In order to view more details about a specific command, use `/help <command>`.

If there's something you can't find information about using the above methods,
you can always ask in [the Discord server][discord], or look at the plugin
source code, if that's your thing.

[old-wiki]: https://github.com/Mezy/UhcCore/wiki/

## Does UhcCore have an addon API?

There is currently not a proper API for UhcCore, but stay tuned, because this
is planned for a future UhcCore release! As of yet, there is no ETA (see also:
["When will the next update be released? What features will it have?"][q7]),
but I would estimate it to be at least a few months away, because it takes time
to design a *good* and easy-to-use API. There are also a number of old systems
in UhcCore that will need to be rewritten to better support such an API.

Either way, if you're *really* eager to make an addon, and you are already
familiar with Java programming and plugin development, you *can* technically
use the UhcCore plugin JAR as a dependency and pretend that it's an API.
This has been done in the past, since the previous plugin maintainer used
to refer to the plugin JAR as an API.

!!! note

    UhcCore Rebirth does not publish a Maven artifact. The old upstream
    `net.zerodind:uhccore` package on GitLab is not updated for Rebirth.
    To compile against the plugin, build it from source (see the README) or
    use a jar from [the GitHub releases][releases] as a local `compileOnly`
    dependency.

[releases]: https://github.com/JainaGam3r45/UhcCoreRebirth/releases

!!! warning

    Again, the plugin JAR is ***not*** a proper API, so you should expect
    breakages even for "patch" versions (for example, a method may be renamed,
    or a class might be removed). There will be no documentation on how to use
    the plugin JAR as some kind of API, you will have to look at the source code
    yourself. With that said, if you have questions about the source code, you
    are welcome to ask in the `#dev` channel on [the Discord server][discord].

## Can I add my own custom scenarios?

You will be able to in the future, once UhcCore has an API. Technically you
can already create an addon with scenarios by compiling against the plugin JAR,
but this is not recommended unless you know what you're getting into. See
["Does UhcCore have an addon API?"][q8] for more details.

Another way of adding your own scenario would be to edit the source code of
the plugin, which might be easier until there is an API, since you don't have
to deal with dependencies. If you do this, please consider making a contribution
to add your scenario to the plugin, which means that everyone can enjoy it
once the next UhcCore update is released. See
["I want to help contribute code to this project, where do I start?"][q6]
for more details on how to contribute your code.

## Who is the main developer/maintainer/owner of this plugin?

UhcCore Rebirth is maintained by
[JainaGam3r45](https://github.com/JainaGam3r45), with hosting support from
[JiferCloud](https://www.jifercraft.com).

Rebirth continues the work of the previous maintainers: val59000 created
the plugin, Mezy maintained it after that, and ZeroDind took it over in
June of 2022 and maintained the upstream
[GitLab project](https://gitlab.com/uhccore/uhccore) up to version `1.20.15`.

## How can I increase the chances of a feature being added?

I am not currently accepting donations or any other kinds of payment for
implementing a specific feature. That's because this is a hobby project of
mine which I do besides my studies and work, which means that my time is
limited.

With that said, there are a number of ways in which you can increase the
chances of a feature being added, or speed up the development rate:

- When requesting a feature, help me out by clearly describing how you think
it should work (for example, game mechanics, edge-cases to think about or
implementation alternatives). The more details you go into, the less work it is
for me when implementing the feature.

- While you *can* discuss feature requests and bug fixes on the Discord server,
consider [opening an issue][issues] on GitHub. This helps me keep track of
the feature request or bug, and makes sure it doesn't get lost in an old
Discord conversation if it takes a while before I have time to fix it.

- You can of course also contribute code yourself in order to implement the
feature, and I highly appreciate your help! This does require you to have some
previous knowledge of Java programming and/or Minecraft plugin development.
To get started, see
["I want to help contribute code to this project, where do I start?"][q6].

[issues]: https://github.com/JainaGam3r45/UhcCoreRebirth/issues

## When will the next update be released? What features will it have?

There is currently no complete roadmap, but you can always take a look at
[the open issues on GitHub][issues] to get some insight into current and
future work. Please note that I
generally won't be able to give out an ETA unless the release is almost ready.
That's simply because I don't have that much time (and can't reliably predict
when I have it), seeing as this is a hobby project that I work on
besides my studies and work.

Having said that, you can always search through the message history on the
Discord server in case I've hinted at a thing or two, and I may answer some
questions about updates if you ask nicely (and accept "I don't know" for
an answer).

You can also read the `[Unreleased]` section at the top of
[the changelog][changelog] if it exists to see what features and bug fixes have
already been implemented and will be released in the next update. If you are
familiar with Git, you can also [view the list of commits][compare] since the
previous version (using its tag) and the head of the `main` branch. Just make
sure to select the right tag matching the version you want to compare from.

[changelog]: https://github.com/JainaGam3r45/UhcCoreRebirth/blob/main/CHANGELOG.md
[compare]: https://github.com/JainaGam3r45/UhcCoreRebirth/compare/v1.21.0...main

## How can I try the latest improvements to UhcCore before they are released?

UhcCore Rebirth does not publish snapshot builds. To try changes that have
not made it into a release yet, check out the `main` branch (or the commit you
want) using Git and build the plugin from source, using the instructions in
the project README file. Keep in mind that unreleased features may not be
finalized yet, and could change again before the final release.

Please report any problems you find via [GitHub issues][issues].

## I want to help contribute code to this project, where do I start?

A good starting point is to read the [README][readme] and
[CONTRIBUTING][contributing] files. That information may help you get started,
but it doesn't go into all the details and is probably not as beginner-friendly
as it should be. Until I've had time to improve that piece of documentation,
I would highly encourage you to join [the Discord server][discord] and ask in
the `#dev` channel if you have any questions. You can also use this channel
to ask questions about and discuss the UhcCore source code.

[readme]: https://github.com/JainaGam3r45/UhcCoreRebirth/blob/main/README.md
[contributing]: https://github.com/JainaGam3r45/UhcCoreRebirth/blob/main/CONTRIBUTING.md

## Is this plugin free? Will it stay that way?

Yes! This plugin is licensed under the terms of the [GPLv3][gplv3], which
means that it is [free software][free-sw] (in addition to being free of
charge). It will most likely stay that way forever, because
[changing the license][converting] would require permission from *all*
previous code contributors.

[gplv3]: https://www.gnu.org/licenses/quick-guide-gplv3.html
[free-sw]: https://www.gnu.org/philosophy/free-sw.html
[converting]: https://www.gnu.org/licenses/gpl-faq.html#Consider

## Am I allowed to make my own version of (fork) the plugin?

Yes, this is one of the basic rights granted by the GPLv3 license (see
["Is this plugin free? Will it stay that way?"][q5]). However, do note
that if you decide to release your fork to the public, it must also be
licensed under the GPLv3 or a compatible license, and
[you must release the source code][release-source] to the public.

!!! note

    Using a privately made fork of the plugin on your public server
    without releasing the source code *is* allowed, as long as you
    [don't release the fork][release-source] to the public.

[release-source]: https://www.gnu.org/licenses/gpl-faq.html#GPLRequireSourcePostedPublic
