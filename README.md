# 🐺 WWCore — Weerwolven van Wakkerdam Plugin

Een volledige Minecraft-implementatie van het kaartspel **Weerwolven van Wakkerdam**, gebouwd voor **Spigot/Paper 1.21**. Inclusief automatische roltoedeling, scoreboard, Discord-integratie en complete spellogica voor alle rollen.

---

## 📋 Vereisten

| Vereiste | Versie |
|---|---|
| Minecraft Server | Paper / Spigot 1.21 |
| Java | 21+ |
| Discord Bot (optioneel) | JDA-integratie ingebouwd |

---

## ⚙️ Installatie

1. Bouw de plugin met Maven: `mvn package`
2. Kopieer de gegenereerde `.jar` uit `/target` naar de `/plugins` map van je server
3. Start de server — `config.yml` wordt automatisch aangemaakt
4. Stel permissies in (zie [Permissies](#permissies))
5. Configureer optioneel de Discord-bot in `config.yml`

---

## 🚀 Spelverloop — Stap voor stap

### 1. Opzetten (Host)
```
/host create          → Maak een nieuw spel aan
/setspawn             → Stel de spawnlocatie in (waar spelers starten)
/addplayer <speler> <kleur>  → Voeg spelers toe met een kleurcode
```

> Elke speler krijgt automatisch een gekleurde leren wapenrusting die niet afgenomen kan worden.

### 2. Starten
```
/host start           → Verdeelt rollen automatisch op basis van spelercount
```

- Elke speler ontvangt hun rol via **chat + title + scoreboard**
- Weerwolven zien meteen wie hun medewolven zijn
- De host ziet alle rollen in zijn eigen scoreboard

### 3. Nacht
```
/host nacht           → Start de nacht (5 seconden countdown)
```

Elke speler krijgt instructies voor zijn rol. Rollen voeren hun nachtactie uit via hun commando's. Daarna:

```
/host dag             → Verwerkt alle nachtacties en start de dag
```

### 4. Dag & Stemmen
- Spelers discussiëren vrij in de chat
- Iedereen stemt anoniem met `/vote <speler>`
- De speler met de meeste stemmen wordt geëlimineerd
- Bij gelijkspel sterft de **Zondebok** (indien aanwezig), anders niemand

### 5. Herhalen
Herhaal nacht en dag totdat één team wint.

### 6. Afsluiten
```
/host end             → Beëindigt het spel en reset alles
```

---

## 👑 Host Commando's

| Commando | Beschrijving |
|---|---|
| `/host create` | Nieuw spel aanmaken |
| `/host start` | Rollen verdelen en spel starten |
| `/host nacht` | Nacht starten (5s countdown, teleporteert naar spawn) |
| `/host dag` | Dag starten (verwerkt nachtacties) |
| `/host freeze` | Alle spelers bevriezen / bevrijden |
| `/host status` | Spelstatus tonen (zonder rollen) |
| `/host list` | Spelstatus tonen **met** rollen |
| `/host eliminate <speler>` | Speler handmatig elimineren |
| `/host end` | Spel beëindigen |
| `/addplayer <speler> <kleur>` | Speler toevoegen met kleur |
| `/sethouse <speler>` | Huisje van speler instellen op jouw locatie |
| `/setspawn` | Spawnlocatie instellen op jouw locatie |
| `/setroleinfo <rol> <tekst>` | Rolbeschrijving aanpassen |
| `/reloadconfig` | Plugin configuratie herladen |
| `/mijnrol <speler>` | Rol van een specifieke speler bekijken |

> Host-commando's vereisen de permissie `wwcore.host` (standaard: OP).

---

## 🎮 Speler Commando's

| Commando | Beschrijving |
|---|---|
| `/vote <speler>` | Anoniem stemmen overdag |
| `/mijnrol` | Jouw eigen rol en instructies bekijken |
| `/help` | Helpscherm (rollen, regels, commando's) |
| `/help rollen` | Rollenlijst met beschrijvingen |
| `/help regels` | Spelregels |
| `/help commands` | Alle commando's |

---

## 🌙 Nacht Commando's (rol-specifiek)

| Commando | Rol | Beschrijving |
|---|---|---|
| `/ww <speler>` | Weerwolf / Alpha / Besmettelijke Wolf | Stem op een slachtoffer |
| `/wwchat <bericht>` | Alle wolven | Privékanaal voor wolven (alleen 's nachts) |
| `/alpha <speler>` | Alpha Wolf | Extra aanval naast de normale wolfsstem |
| `/besmetten <speler>` | Besmettelijke Wolf | Infecteer iemand (eenmalig) — wordt weerwolf |
| `/ziener <speler>` | Ziener | Bekijk de exacte rol van een speler |
| `/heks redden` | Heks | Red het weerwolfslachtoffer van die nacht |
| `/heks vergiftigen <speler>` | Heks | Vergiftig een speler |
| `/glur` | Onschuldig Meisje | Gluur naar de wolfsstemmen (wolven krijgen melding!) |
| `/bescherm <speler>` | Beschermengel | Bescherm een speler tegen wolven (max 3x) |
| `/cupido <speler>` | Cupido | Koppel jezelf aan één andere speler (eenmalig) |
| `/dief` | Dief | Bekijk de twee middenkaarten |
| `/dief <rol>` | Dief | Neem een middenkaart aan (eerste nacht) |
| `/jager <speler>` | Jager | Registreer doelwit (wordt neergeschoten bij eliminatie) |

---

## 🎭 Rollen

### 🔴 Slecht Team

#### 🐺 Weerwolf
Stemt elke nacht samen met andere wolven op een slachtoffer via `/ww`. Overlegt via `/wwchat`. Wint als het aantal wolven gelijk is aan of groter is dan het aantal burgers.

#### 🐺★ Alpha Wolf
Dezelfde kracht als de Weerwolf, **plus** een extra aanval per nacht via `/alpha <speler>`. Twee slachtoffers per nacht mogelijk. Ziet alle medewolven.

#### 🦠 Besmettelijke Wolf
Kan **één keer per spel** een speler infecteren via `/besmetten <speler>`. In plaats van gedood te worden, verandert het slachtoffer heimelijk in een weerwolf. Daarna stemt de wolf normaal mee met `/ww`.

---

### 🟢 Goed Team

#### 🏘 Burger
Geen speciale kracht. Ontmasker de wolven via discussie en stem ze weg met `/vote`.

#### 👁 Ziener
Mag elke nacht de **exacte rol** van één speler bekijken via `/ziener <speler>`. Alleen de ziener ziet het resultaat.

#### 🧙 Heks
Beschikt over twee drankjes:
- **Levensdrankje** (1×): redt het weerwolfslachtoffer van die nacht — `/heks redden`
- **Gifdrankje** (1×): vergiftigt een speler naar keuze — `/heks vergiftigen <speler>`
- Beide drankjes mogen in dezelfde nacht gebruikt worden.

#### 🏹 Jager
Bij eliminatie schiet de Jager automatisch zijn **vooraf geregistreerde doelwit** neer. Registreer je doelwit op elk moment (ook overdag) met `/jager <speler>`. Je kunt het doelwit wijzigen zolang je leeft.

#### 👧 Onschuldig Meisje
Mag 's nachts gluren naar de wolven via `/glur`. Je ziet de huidige wolfsstemmen. **Risico:** de wolven ontvangen een melding dat iemand gluurde — ze kunnen jou als doelwit kiezen.

#### 🛡 Beschermengel
Beschermt elke nacht één speler tegen de wolven via `/bescherm <speler>`. Maximaal **3 keer** in totaal. Dezelfde speler kan niet twee nachten achter elkaar beschermd worden.

#### 👑 Burgemeester
Jouw stem bij `/vote` telt **dubbel**. Bij gelijkspel in de dagelijkse stemming geeft jouw stem de doorslag (indien niet gelijk met Zondebok aanwezig).

#### 👴 Dorpsoudste
Overleeft de **eerste** wolfaanval automatisch. Bij de tweede aanval wordt hij gewoon geëlimineerd. Geen nachtactie.

---

### 🟡 Neutraal Team

#### 💘 Cupido
Koppelt zichzelf in de eerste nacht aan **één andere speler** via `/cupido <speler>`. De twee geliefden zijn voor altijd verbonden: sterft er één, sterft de ander ook aan liefdesverdriet.

#### 💰 Dief
Mag in de **eerste nacht** van rol wisselen. Gebruik `/dief` om de twee middenkaarten (ongebruikte rollen) te bekijken. Gebruik `/dief <rol>` om er één aan te nemen. Doe je niets, dan blijf je Dief.

#### 🐐 Zondebok
Sterft automatisch bij een **gelijkspel** in de dagelijkse stemming (normaal overleeft iedereen dan). Geen nachtactie.

---

## 📊 Scoreboard

Elke speler heeft een persoonlijk scoreboard met:
- **Eigen rol** + emoji
- **Teamkleur** (rood/groen/geel)
- **Korte hint** met het juiste commando
- Of hij **gekoppeld** is (Cupido-mechanic)

De host heeft een apart host-scoreboard met alle spelers, hun rollen en levende status.

---

## 🔗 Discord Integratie

De plugin kan verbinding maken met een Discord-bot voor voice channel management.

**Functies:**
- Bot joint automatisch een voice channel bij spelstart
- Dode spelers worden automatisch gemute
- Host kan spelers handmatig muten via Discord-commands

**Configuratie in `config.yml`:**
```yaml
discord:
  token: "JE_BOT_TOKEN"
  voice-channel-id: "CHANNEL_ID"
  host-discord-id: "HOST_DISCORD_ID"
```

---

## 🔑 Permissies

| Permissie | Beschrijving | Standaard |
|---|---|---|
| `wwcore.host` | Toegang tot alle host-commando's | OP |
| `wwcore.play` | Toegang tot speler-commando's | Iedereen |
| `wwcore.admin` | Toegang tot admin-commando's (`/reloadconfig`) | OP |

---

## 🎨 Beschikbare Kleuren (addplayer)

`rood`, `blauw`, `groen`, `geel`, `oranje`, `paars`, `roze`, `wit`, `zwart`, `cyaan`, `grijs`, `lichtgrijs`, `lichtblauw`, `limoen`, `magenta`, `bruin`

---

## 📁 Configuratie (`config.yml`)

```yaml
spawn:
  world: world
  x: 0.0
  y: 64.0
  z: 0.0

discord:
  token: ""
  voice-channel-id: ""

roles:
  ziener:
    description: "Aangepaste beschrijving..."
  # Andere rollen kunnen ook aangepast worden via /setroleinfo
```

---

## ⚙️ Rolverdelingstabel

| Spelers | Wolven | Speciale rollen |
|---|---|---|
| 3 | 1 Weerwolf | — |
| 4 | 1 Weerwolf | Ziener |
| 5 | 1 Weerwolf | Ziener, Heks |
| 6 | 2 Weerwolven | + Onschuldig Meisje |
| 7 | 2 Weerwolven | + Dorpsoudste, Jager |
| 8 | 2 Weerwolven | + Cupido, Dief |
| 9 | 2 Weerwolven | + Zondebok, Beschermengel |
| 10 | 2 Weerwolven + Alpha | + Burgemeester |
| 12+ | 2 Weerwolven + Alpha + Besmettelijke Wolf | Alle rollen |

> Bij aanwezigheid van de **Dief** worden 2 extra kaarten aan het midden toegevoegd zodat de Dief kan kiezen.

---

## 🏗️ Architectuur

```
WWCore (plugin hoofd)
├── ConfigManager       → config.yml lezen/schrijven
├── PlayerManager       → spelersbeheer, scoreboards, armor
├── GameManager         → spelstatus, voting, eliminatie, nacht/dag cyclus
├── RoleManager         → alle nachtacties per rol
├── DiscordBot          → JDA Discord-integratie
├── commands/           → alle /commando's
├── listeners/          → game events (armor bescherming, mob disable, etc.)
└── model/
    ├── Role            → enum met alle rollen + beschrijvingen
    ├── WWPlayer        → spelerdata (rol, kleur, alive, gekoppeld, etc.)
    └── GameState       → LOBBY / DAY / VOTING / NIGHT
```

---

## 📝 Licentie

Gemaakt door **PhoenixDev** voor privégebruik.
