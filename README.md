# ChatSolver

**Your chat, but supercharged.**

ChatSolver transforms vanilla Minecraft chat with HEX colors, custom prefixes/suffixes, emoji placeholders, and advanced formatting. Say goodbye to boring default chat.

---

## ✨ Features

### Design Features
- 🎨 **HEX color support** - Use `&#RRGGBB` format in chat, prefixes, and suffixes
- 👤 **Custom prefixes & suffixes** - Per-player customization for chat and TabList
- 🌈 **Automatic message coloring** - Set default chat colors for players
- 🔧 **Custom color codes** - Replace default `&x` colors with your own HEX values
- ⭐ **Pretty Tablist** _(Currently Fabric's special)_ - Adds Header and Footer to Tablist 

### Enhanced Chat
- 😊 **Emoji placeholders** - Type `:heart:` → get ❤️ _(currently works only on Paper\Purpur verison)_
- 📊 **Ping display** - Show player ping in TabList
- 🌍 **Multi-language** - English, Russian, Ukrainian (add your own!)

---

## 📋 Commands

### `/prefix <set/clear> <player> [prefix]`
Sets or clears player's chat/TabList prefix. Supports HEX colors.

**Examples:**
```
/prefix set N0rM1x &#ffBB00Friend &e
/prefix clear N0rM1x
```

### `/suffix <set/clear> <player> [suffix]`
Sets or clears player's chat/TabList suffix. Supports HEX colors.

**Examples:**
```
/suffix set N0rM1x &#ffBB00 cool
/suffix clear N0rM1x
```

### `/chatcolor <set/clear> <player> [chat color]`
Sets or clears player's default chat message color. Supports HEX.

**Examples:**
```
/chatcolor set N0rM1x &#ffBB00
/chatcolor clear N0rM1x
```


## ⚙️ Configuration

### Emoji Placeholders (`emojis.yml`)
Create custom emoji shortcuts:
```yaml
heart: "❤️"
star: "⭐"
fire: "🔥"
```
Type `:heart:` in chat → displays ❤️
_(currently works only on Paper\Purpur verison)_

### Custom Color Codes (`colors_config.yml`)
Replace default Minecraft color codes with HEX:
```yaml
d: "<#ff0000>"  # Makes &d show red instead of light purple
```

### Language (`config.yml`)
Change command feedback language:
```yaml
lang: en-US  # Options: en-US, ru-RU, ua-UA
```
You can add your own language files in `ChatSolver/message_lang/` directory.

### Tablist _(Currently Fabric's special)_ (`tablist.yml`)
Enchance your tablist with cool footer and header features:
```yaml
header:
  enabled: true
  text:
    - ""
    - "&eWelcome, %player%"
    - "&7Your ping: &f%ping% &7TPS: &f%tps%"
    - ""
```
Supports multiple placeholders for most of needed information.
---

## 📦 Installation

1. Download `ChatSolver.jar` from [Modrinth](https://modrinth.com/plugin/chatsolver)
2. Place in your server's `plugins/` or `mods` folder
3. Restart server
4. Configure in `plugins/ChatSolver/` or `config/ChatSolver/`

**Requirements:**
- Paper/Purpur 1.21–1.21.4 server *(Currently working on Spigot/Folia support. Doesnt work on those now. Currently updating and optimising for newest versions.)*
- Fabric 1.21–1.21.11 server *(Not sure about every exact version support. Currently works perfect on 1.21.4 and 1.21.11.)*

---

## 📝 License

Licensed under GPL-3.0 - see LICENSE file for details.

---

## 🐛 Issues & Support

Found a bug? Have a suggestion? Open an issue on [GitHub](https://github.com/N0rM1x/ChatSolver/issues).

---

## 💡 Why ChatSolver?

Vanilla chat is functional but boring. ChatSolver gives server owners and players the tools to make chat truly theirs - with modern HEX colors, emojis, and flexible formatting that actually works.

**Made by [N0rM1x](https://github.com/N0rM1x/ChatSolver)**
