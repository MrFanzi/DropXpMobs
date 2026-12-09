<div align="center">

# 🧪 DropXpMobs

**Mobs killed by entity cramming or wither roses drop XP again**

[![Paper](https://img.shields.io/badge/Paper-26.3-blue?style=for-the-badge)](https://papermc.io/)
[![Java](https://img.shields.io/badge/Java-25-orange?style=for-the-badge)](https://adoptium.net/)
[![License](https://img.shields.io/badge/License-GPL--3.0-green?style=for-the-badge)](LICENSE)
[![Release](https://img.shields.io/github/v/release/MrFanzi/DropXpMobs?style=for-the-badge)](https://github.com/MrFanzi/DropXpMobs/releases/latest)

[![Support me on Ko-fi](https://img.shields.io/badge/Support_the_author-Ko--fi-FF5E5B?style=for-the-badge&logo=ko-fi&logoColor=white)](https://ko-fi.com/mrfanzi)

Made by **MrFanzi** · server-side only · [Русский ниже](#русский)

</div>

---

## ✨ Features

| How the mob died | Vanilla | With DropXpMobs |
|---|:---:|:---:|
| Entity cramming (e.g. 24+ minecarts in one block) | ❌ | ✅ |
| Wither effect from a **wither rose** | ❌ | ✅ |
| Wither from a wither skeleton, the Wither, `/effect` | ❌ | ❌ |
| Killed by a player | ✅ | ✅ (no double XP) |

- The mob drops the same XP as if a player had killed it.
- The plugin tracks where the wither effect came from, so only wither roses count.
- Great for minecart cramming farms and wither rose farms.
- 🔔 Admins get a chat message when a new version (with bug fixes) is released.
- 🌐 Messages in English and Russian (auto-detected from each player's game language).

### ❓ Does a mob die from touching a single minecart?
**No.** We tested it on Paper 26.3:

| Minecarts in the block with the mob | Result |
|:---:|---|
| 1, 2, 23 | the mob stays alive |
| **24** and more | the mob dies from cramming and drops XP |

The limit is the vanilla game rule `max_entity_cramming` (24 by default): a mob takes cramming damage when it touches **24 or more** other pushable entities. Also, Paper puts mobs far from players to sleep (entity activation range), and a sleeping mob doesn't take cramming damage. Keep a player nearby or use [ChunkLoaderFix](https://github.com/MrFanzi/ChunkLoaderFix) to keep farms in loaded chunks working.

> 👻 Looking for happy ghasts that lift leashed boats with players? That feature now lives in its own plugin: **[LeashBoats](https://github.com/MrFanzi/LeashBoats)**.

---

## 📜 Commands

| Command | Description |
|---|---|
| `/dropxpmobs true` · `false` | turn XP from cramming and wither roses on / off |
| `/dropxpmobs status` | plugin status, statistics and update info |
| `/dropxpmobs reload` | reload `config.yml` |
| `/dropxpmobs help` | list of commands |

## 🔑 Permissions

| Permission | Default | Description |
|---|---|---|
| `dropxpmobs.admin` | OP | access to `/dropxpmobs` and update notifications |

## ⚙️ Config

`plugins/DropXpMobs/config.yml`
```yaml
enabled: true            # XP from cramming and wither roses
language: auto           # auto | en | ru
check-for-updates: true  # tell admins in chat about new versions
```

## 📦 Installation
1. Download the jar from the [latest release](https://github.com/MrFanzi/DropXpMobs/releases/latest).
2. Put it into your Paper 26.3 server's `plugins` folder.
3. Restart the server.

## 🛠️ Building
Requires **JDK 25**.
```bash
git clone https://github.com/MrFanzi/DropXpMobs.git
cd DropXpMobs
./gradlew build
```
The jar will be in `build/libs/`.

---

<a name="русский"></a>
## 🇷🇺 Русский

**DropXpMobs** — плагин для Paper 26.3 от игрока **MrFanzi**.

- Мобы, умершие от **давки** (например, 24+ вагонетки в одном блоке) или от **визер-розы**, снова роняют опыт, столько же, сколько при убийстве игроком.
- Иссушение от визер-скелета, визера или `/effect` опыта не даёт, двойного опыта не бывает.
- **От одной вагонетки моб не умирает.** Нужно 24 вагонетки и больше (игровое правило `max_entity_cramming`). Моб должен быть «активен»: рядом игрок или установлен [ChunkLoaderFix](https://github.com/MrFanzi/ChunkLoaderFix).
- 🔔 Админам приходит сообщение в чат, когда выходит новая версия с исправлениями.
- 🌐 Сообщения на русском и английском (по языку игры каждого игрока).

**Команды:** `/dropxpmobs true|false`, `/dropxpmobs status`, `/dropxpmobs reload`, `/dropxpmobs help`. **Право:** `dropxpmobs.admin` (по умолчанию у операторов).

Гаст, поднимающий лодки с игроками, теперь в отдельном плагине [LeashBoats](https://github.com/MrFanzi/LeashBoats).

---

<div align="center">

Made with ❤️ by **MrFanzi** · [Support me on Ko-fi](https://ko-fi.com/mrfanzi) · [GPL-3.0](LICENSE)

</div>
