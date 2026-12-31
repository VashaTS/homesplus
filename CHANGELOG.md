# 1.1.5

Added German (`de_de`) and French (`fr_fr`) translations for every player-facing Homes+ message. Clients whose locale is German or French now see those languages; other locales still fall back to English, and Simplified Chinese (`zh_cn`) is unchanged.

# 1.1.4

Added Simplified Chinese (`zh_cn`) translations for every player-facing Homes+ message. The dedicated server resolves text from the player's client locale and sends the result as a literal, so vanilla clients without the mod still see readable English (or Chinese when their locale is `zh_cn`).

# 1.1.3

Added `/homeversion`, which any player can use to see the installed Homes+ version. The command reads the version from Fabric Loader metadata so it always matches the running jar.

# 1.1.2

Tagged Homes+ system messages (such as `/listhomes`) with an insertion marker so client filters like No Text Wall can leave them visible. No gameplay change.

# 1.1.1

Fixed `/listhomes` (and `/sethome`, `/home`, and `/delhome` confirmations) showing no chat output for regular players when the `sendCommandFeedback` gamerule is false. Command results are now sent as system messages so they always appear. `/listhomes <player>` remains op-only.
