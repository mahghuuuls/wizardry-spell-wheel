Adds a spell selection wheel for [Electroblob's Wizardry](https://www.curseforge.com/minecraft/mc-mods/electroblobs-wizardry) wands. The wheel opens while **C** is held and keeps the camera steady as the selection moves between spells. Releasing **C** prepares the highlighted spell. A release at the center keeps the current spell prepared. Casting remains a separate right-click.
<br>

<span style="color:#d6a100">**AI usage disclaimer:** This mod was developed with AI-agent assistance using [this agent workflow](https://github.com/mahghuuuls/minecraft-1.12.2-mod-agent-workflow). The project owner reviewed the work during development.</span>

## Prepared spells, school colors, and cooldowns

Gold corners mark the spell currently prepared on the wand. The aimed slice and its caption take on the discovered spell's school color, so the wheel can show the current spell and the highlighted spell at the same time.

![Firebolt is aimed in red with a cooldown timer. Gold corners mark a different spell near the top.](https://raw.githubusercontent.com/mahghuuuls/wizardry-spell-wheel/main/docs/images/firebolt-cooldown.png)

*Firebolt is highlighted in red with 47 seconds of cooldown remaining. Gold corners still mark the prepared spell near the top. A release here prepares Firebolt while it cools.*

Each visible cooldown counts down while the wheel is open and disappears at zero. Casting still requires the usual mana. An undiscovered spell remains selectable. Its slice shows a neutral icon and the **Undiscovered** label while its name, school, and cooldown stay hidden.

## Wand slots and hand selection

The wheel gives each bound spell a slice in wand order and skips empty slots. An upgraded wand with two bound spells gets two half-circle choices, even with empty slots between them. Extra attunement slots and addon spells appear whenever the wand can normally select them.

![Two spells fill the two halves of an upgraded wand's wheel, with the lower half labeled Undiscovered.](https://raw.githubusercontent.com/mahghuuuls/wizardry-spell-wheel/main/docs/images/two-bound-spells.png)

*The lower half corresponds to the undiscovered spell's original wand slot. The upper half contains the only other bound spell.*

A main-hand wand takes priority. The wheel also supports an offhand wand when the main hand is empty or holds an ordinary item. A wand swap before release cancels the choice and preserves the replacement wand's prepared spell.

## Multiplayer installation

Multiplayer requires Wizardry Spell Wheel, [Radiality](https://www.curseforge.com/minecraft/mc-mods/radiality), and Electroblob's Wizardry on both client and server. Wizardry's normal spell controls remain available on servers without wheel support.

## Ancient Spellcraft

On servers with wheel support, this mod replaces [Ancient Spellcraft](https://www.curseforge.com/minecraft/mc-mods/ancient-spellcraft)'s wheel by default. Setting `B:replaceAncientSpellWheel=false` in `config/wizardryspellwheel-client.cfg` restores Ancient's wheel after a client restart.

[Source](https://github.com/mahghuuuls/wizardry-spell-wheel)
