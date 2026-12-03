# RPG Coins

**A tiered coinage, metallurgy, and banking mod for Minecraft 1.21.1 (NeoForge)**  
*Developed by Phoenix Alexander — Rogue Phoenix Games*

RPG Coins replaces vanilla emerald-barter abstractions with a structured 8-tier coin economy, dynamic strata ores, tiered coin minting, village banks, Banker villagers, coin pouches, and configurable cross-mod metallurgy compatibility.

---

## Features

### 1. Eight-Tier Coin Currency (`CC` → `OC`)
RPG Coins introduces eight ascending denominations backed by real metals and alloys:

| Coin | Abbrev. | Material | Tier Role |
| :--- | :---: | :--- | :--- |
| **Copper Coin** | `CC` | Copper | Base fractional currency |
| **Silver Coin** | `SC` | Silver | Common trade currency |
| **Gold Coin** | `GC` | Gold | Standard merchant currency |
| **Platinum Coin** | `PC` | Platinum | High-value trade currency |
| **Mithril Coin** | `MC` | Mithril | Rare arcane/fantasy currency |
| **Veridium Alloy Coin** | `VC` | Veridium Alloy | Synthesized emerald-quartz alloy currency |
| **Adamantine Coin** | `AC` | Adamantine | Endgame heavy-metal currency |
| **Orichalcum Alloy Coin** | `OC` | Orichalcum Alloy | Prestige-only endgame alloy currency |

* **Wooden Nickel (`rpgcoins:wooden_nickel`):** A novelty coin stamped at the base Coin Mint. Rejected by villagers and currency exchanges, self-returning when dropped, and grants a Luck bonus (with diminishing returns for multiple coins) that doubles once purified through the Banker's questline and an anvil cleanse.

### 2. Metallurgy, Dynamic Strata Ores & Alloys
* **Natural Ores:** Generates **Silver**, **Platinum**, **Mithril**, and **Adamantine** ores with dynamic strata rendering that adapts to surrounding stone types.
* **Custom Alloys:**
  * **Veridium Alloy:** Crafted from Emerald and Quartz (`rpgcoins:veridium_alloy_*`).
  * **Orichalcum Alloy:** Crafted from Adamantine and Mithril in a `5:4` ratio (`rpgcoins:orichalcum_alloy_*`), kept distinct from external mods' mined Orichalcum ores/ingots.
* **Standardized Forms:** Ingots, nuggets, dusts, and storage blocks across all eight metals/alloys.

### 3. Coin Minting & Currency Exchange
* **Coin Mint (`rpgcoins:coin_mint`) & Tiered Coin Mints:** Press coins using tier-specific **Minting Plates** (`CC` through `OC`), unlocked progressively via looted **Minting Plate Schematics**.
* **Star Forge (`rpgcoins:star_forge`):** Endgame core upgrade crafted from its schematic that provides infinite fuel and doubles Coin Mint speed.
* **Currency Exchange (`rpgcoins:currency_exchange`):** Block interface for converting coins up and down denominations with a configurable upward conversion commission (default `6%`).
* **Coin Pouch (`rpgcoins:coin_pouch`):** Dedicated coin-only storage pouch with integrated exchange access.

### 4. Village Banks, Banker Villagers & Quests
* **Village Banks:** Biome-adaptive bank structures (Plains/Guildhall, Stone Vault, Timber Counting House, Savanna, Taiga, Desert, Jungle/Swamp) generated in villages with a teller counter, Currency Exchange, loot chest, and resident Banker.
* **Banker Profession:** Custom villager profession (*Apprentice Banker* through *Grandmaster Banker*) offering coin exchange at a lower commission rate (default `3%`), trade services, safe-deposit access, and progressive quests with **Pufferfish's Skills** XP integration.
* **Villager & Loot Integration:** Replaces configurable percentages of vanilla gem/emerald villager trade costs/payouts and chest loot gems with RPG Coins.

---

## Modpack & Metallurgy Compatibility

RPG Coins is built to work cleanly inside heavily modded 1.21.1 NeoForge modpacks without recipe clutter or tag collisions:

* **Configurable Metallurgy Overrides (`override_mods`):**
  * Uses the `rpgcoins:metallurgy_enabled` recipe condition so external metalworking mods (such as **Overgeared** and **Base Metals**) automatically supersede RPG Coins's built-in dust, nugget, ingot, and block recipes when installed.
  * Keeps **Orichalcum Alloy** protected by default (`include_orichalcum_alloy = false`), with per-mod opt-in (`modid:orichalcum_alloy`) or a global toggle in `rpgcoins-common.toml` / the in-game NeoForge Config screen.
* **Overgeared Alloy Smelting Integration:**
  * When **Overgeared** is loaded, dedicated `overgeared:alloy_smelting` and `overgeared:nether_alloy_smelting` recipes alloy **Orichalcum Alloy Ingots** and **Veridium Alloy Ingots** directly in Overgeared's Alloy Furnaces.
* **Almost Unified Safe:**
  * Custom alloys use dedicated `orichalcum_alloy` and `veridium_alloy` item/tag namespaces so they never merge unintentionally with mined `c:ingots/orichalcum` items from other mods.

---

## Configuration

All settings are configurable in `config/rpgcoins-common.toml` or in-game via **Mods → RPG Coins → Config**:

* `features`: Toggle coin villager trades, Coin Mints, Banker villagers, loot coin replacement, and built-in metallurgy recipes.
* `loot_settings`: Adjust `replacement_chance` for gem-to-coin loot substitution (default `0.80`).
* `exchange_settings` & `banker_settings`: Tune upward conversion commissions for the Currency Exchange (`0.06`) and Banker villagers (`0.03`).
* `metallurgy_settings`: Manage `override_mods` (default `["overgeared", "basemetals"]`) and `include_orichalcum_alloy`.
* `bank_settings`: Configure `bank_spawn_chance` for newly generated villages.
* `quest_settings`: Configure priority `quest_skill_categories` (for Pufferfish's Skills) and `quest_xp_multiplier`.

---

## Building from Source

1. Clone the repository and open the project in **IntelliJ IDEA** (or a terminal with JDK 21).
2. Run the Gradle build task:
   ```bash
   ./gradlew build
