# ZeroStats

Tiny Paper/Folia plugin (Minecraft 26.1, Java 25) that sets stats back to 0 for **every player on the whitelist**.

- `/zerostats` - preview (how many players/commands), changes nothing
- `/zerostats confirm` - runs `setstat <player> <stat> 0` for `bestcombo`, `combo`, `deaths`, `kills` for each whitelisted player
- `/zerostats reload` - reload `config.yml`

The whitelist is read every time you run it, so added or removed players are always handled. The command template and stat list
are in `config.yml`. Permission: `zerostats.use` (op by default). Commands run as the console.

## Build

    mvn package

The jar is `target/ZeroStats-1.0.0.jar` (pushing to GitHub also builds it under Actions).
