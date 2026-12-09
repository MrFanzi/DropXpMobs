<div align="center">

# 🧪 DropXpMobs

**Опыт с мобов от давки и визер-розы + гаст, который поднимает лодки с игроками**

[![Paper](https://img.shields.io/badge/Paper-26.3-blue?style=for-the-badge)](https://papermc.io/)
[![Java](https://img.shields.io/badge/Java-25-orange?style=for-the-badge)](https://adoptium.net/)
[![License](https://img.shields.io/badge/License-GPL--3.0-green?style=for-the-badge)](LICENSE)
[![Release](https://img.shields.io/github/v/release/MrFanzi/DropXpMobs?style=for-the-badge)](https://github.com/MrFanzi/DropXpMobs/releases/latest)

Плагин от игрока **MrFanzi** · только сервер · [English below](#english)

</div>

---

## ✨ Возможности

### 💀 Опыт с мобов от давки и визер-розы
| Как умер моб | Ваниль | С DropXpMobs |
|---|:---:|:---:|
| Давка (entity cramming, например 24+ вагонеток в блоке) | ❌ | ✅ |
| Иссушение от **визер-розы** | ❌ | ✅ |
| Иссушение от визер-скелета, визера, `/effect` | ❌ | ❌ |
| Убит игроком | ✅ | ✅ (без двойного опыта) |

- Опыта выпадает столько же, сколько при убийстве моба игроком.
- Плагин отличает визер-розу от других источников иссушения.

### 👻 Лодки на поводке у счастливого гаста
В ваниле лодку с игроком, привязанную к счастливому гасту, поднять нельзя: гаст улетает, а поводок рвётся. DropXpMobs это исправляет:

- 🎈 гаст поднимает и переносит лодку с игроком, лодка висит под ним;
- 🔗 поводок не рвётся, пока лодка немного отстаёт (обрывается только при отставании больше 28 блоков);
- 🛡️ игрока **не кикает** за «полёт на транспорте»;
- 🚂 работают цепочки: **гаст → лодка → лодка с игроком**;
- 🛬 обычное поведение возвращается, когда лодка садится на землю или воду, когда игрок выходит и когда функция выключена.

<details>
<summary>🔧 Почему так происходит в ваниле</summary>

Лодкой, в которой сидит игрок, управляет клиент, а не сервер. Сервер считает силу натяжения поводка, но в том же тике обнуляет скорость такой лодки и не отправляет её клиенту. Гаст улетает, лодка стоит, и поводок рвётся по расстоянию. Плагин после тика лодки сам считает натяжение поводка и отправляет скорость клиенту. Пока гаст несёт лодку, плагин сам управляет её гравитацией, чтобы сервер не кикнул игрока за полёт.
</details>

---

## 📜 Команды

| Команда | Описание |
|---|---|
| `/dropxpmobs true` · `false` | вкл/выкл опыт с мобов от давки и визер-розы |
| `/dropxpmobs ghast true` · `false` | вкл/выкл подъём лодок с игроками гастом |
| `/dropxpmobs status` | статус плагина и статистика |
| `/dropxpmobs help` | список команд |

## 🔑 Права

| Право | По умолчанию | Описание |
|---|---|---|
| `dropxpmobs.admin` | OP | доступ к команде `/dropxpmobs` |

## ⚙️ Конфиг

`plugins/DropXpMobs/config.yml`
```yaml
# Опыт с мобов, умерших от давки и визер-розы
enabled: true

# Гаст поднимает лодки с игроками на поводке
ghast-boats: true
```

---

## 📦 Установка
1. Скачайте jar из [последнего релиза](https://github.com/MrFanzi/DropXpMobs/releases/latest).
2. Положите его в папку `plugins` сервера Paper 26.3.
3. Перезапустите сервер.

## 🛠️ Сборка из исходников
Нужна **JDK 25**.
```bash
git clone https://github.com/MrFanzi/DropXpMobs.git
cd DropXpMobs
./gradlew build
```
Готовый jar появится в `build/libs/`.

---

<a name="english"></a>
## 🇬🇧 English

**DropXpMobs** is a Paper 26.3 plugin by **MrFanzi**.

- **XP from cramming and wither roses.** Mobs killed by entity cramming (for example, a minecart cramming farm) or by a wither rose drop the same XP as if a player had killed them. Wither from other sources gives no XP, and there is never double XP.
- **Happy ghasts lift leashed boats with players.** In vanilla, the ghast can't lift a player-controlled boat and the lead snaps. With this plugin the boat hangs under the ghast and follows it. The lead holds, the player isn't kicked for flying, and chains like ghast → boat → boat with a player work.

**Commands:** `/dropxpmobs true|false`, `/dropxpmobs ghast true|false`, `/dropxpmobs status`, `/dropxpmobs help`.
**Permission:** `dropxpmobs.admin` (OP by default).
**Requirements:** Paper 26.3, Java 25, server-side only.

---

<div align="center">

Made with ❤️ by **MrFanzi** · [GPL-3.0](LICENSE)

</div>
