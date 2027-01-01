# SpeedrunStats

SpeedrunStats targets Paper 26.1.2 and requires Java 25. Build with Maven using
`mvn package` and install the resulting plugin jar on a Paper server. The
existing MongoDB connection setup still requires a `.credentials` file containing
the connection string in the server's working directory.

Before starting a game, use `/config` for the existing team configuration chat
flow or `/config menu` for the inventory editor. The menu stages changes until
**Apply settings** is clicked; close it or select **Discard** to discard them.
Click a setting and enter its value in chat. Lists are comma-separated; enter
`default` to clear an optional list or custom height. Bingo advancement names
must exist on the server. Only settings for the selected mode are shown.

The menu saves mode, modifier, team, and game settings in `config.yml`. Team
formation and policy are stored as `team_formation`, `team_policy`, and
`team_size_or_count`. A team size of zero disables teams. Changing modes
refreshes the pre-game instance and category-specific ranks; settings cannot be
changed after the countdown starts.
For the player-choice policy, use `/config choices` after runners have joined to
send or resend their team selection prompts.

After a game, `/results` opens a paginated results and statistics view. It is
available until the plugin is reloaded or the server restarts. The statistic
leader entries use Minecraft's cumulative player statistics, not just values
earned in the most recent game. `/stats` remains available for personal
statistics.
