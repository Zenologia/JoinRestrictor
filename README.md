# 🌐 JoinRestrictor

Restrict who can join your Minecraft server by requiring a specific permission.  
Great for **permission‑whitelisting**, **staff-only test servers**, or **maintenance mode**.

Players still need to pass the server's own checks, including its whitelist and player limit. Use a separate plugin or proxy for reserved slots or overflow routing.

---
## Features
- 🔒 Permission‑gated joins — only players with the configured permission may join.  
- 🧰 Fully configurable kick message, permission node, and logging.  
- 🔁 Hot reload via `/joinrestrictor reload`.  
- 🧪 No player database required.
---
## Requirements
- Paper (1.17+)  
- Java 16+  
- Grant the join permission through Bukkit or a permissions plugin such as LuckPerms. JoinRestrictor checks it at `HIGHEST` priority in `PlayerLoginEvent`, so the grant needs to be available by then.
---
## Installation
1. Place the plugin jar in the `plugins` folder.  
2. Start the server to generate the config.  
3. Edit `plugins/JoinRestrictor/config.yml` if desired.  
4. Grant the join permission to allowed players/groups.  
---
## Configuration (`config.yml`)
```yaml
kick-message: "&cYou do not have permission to join this server."
log-denied-joins: true
required-permission: "essentials.joinfullserver"
```
---
### Notes
- Color codes supported (`&c`, `&l`, etc)
- By default, JoinRestrictor logs the player's name and IP address when it denies a join. Set `log-denied-joins: false` to turn this off. Paper may still log the connection.
- Set `required-permission` to a permission node. Leading and trailing spaces are ignored. A missing or blank node will prevent the config from loading.
---
## Commands
| Command | Description | Permission |
|--------|-------------|------------|
| `/joinrestrictor reload` | Reload the plugin config | `joinrestrictor.reload` |

If a reload fails, the previous settings stay in effect. If the server starts with an invalid config, nobody can join. Fix `config.yml`, then run `joinrestrictor reload` from the console.

---

## Permissions
| Node | Description |
|------|-------------|
| `joinrestrictor.reload` | Allows reloading the config |
| *(configurable)* | Permission required to join |

---

## Examples
**Allow only staff:**  
Set `required-permission: "server.staff"` and grant that to your staff group.

**VIP testing server:**  
Set `required-permission: "server.vip"` and grant to VIP donors.

**Maintenance Mode:**  
Set permission to something only admins have during maintenance.

---

## Troubleshooting
- If all players are kicked → Ensure the required join permission is granted.  
- If color codes show as `&c` → Use `&` formatting, it is supported.  
- If Paper reports an unknown command for `/joinrestrictor reload` → Check `joinrestrictor.reload`. Paper can hide the command from players without that permission.

---

## 🧑‍💻 Author

- **Zenologia**
- [GitHub Repository](https://github.com/Zenologia/JoinRestrictor)
- [License](https://github.com/Zenologia/JoinRestrictor/blob/main/LICENSE)
