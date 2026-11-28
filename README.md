# Thaumaturge: Goety Focuses

A NeoForge 1.21.1 addon that lets **Goety** magic foci be used in **Thaumaturge** wands, staves and sceptres, and in **Caster's Gauntlets**. Spells cast this way cost **vis** instead of soul energy.

## How it works

- **Selecting a focus.** Goety foci appear in Thaumaturge's focus radial menu and fit in the focus pouch. You pick and socket them exactly like Thaumaturge foci.
- **Shared bags.** Thaumaturge's radial menu also lists the foci in your Goety focus bag, and Goety's focus menu also accepts Thaumaturge's focus pouch as a focus bag (showing the Goety foci in it), so either bag works with either mod's casters. Goety's focus menu shows your Goety bag followed by the Goety foci of your Thaumaturge pouch; with no Goety bag, the pouch alone. Removing a Goety focus from a Thaumaturge caster puts it back into the Goety bag.
- **Translation layer.** A socketed Goety focus is interpreted as a Thaumaturge spell: `origin -> goety_focuses:<school>`. There is one hidden effect spell part per Goety school (`data/goety_focuses/thaumaturge/spell_part`). Thaumaturge's own casting runs the spell, and the effect part performs the Goety spell itself with Goety's spell stats.
- **Cast style** follows Goety's Dark Wand:

  | Goety spell | Thaumaturge style |
  |---|---|
  | no cast time | instant |
  | has a cast time | charged: hold, it fires by itself when Goety's cast time is reached |
  | charging spells (Feasting, Steam) | channelled: one shot every Goety cooldown, at most Goety's number of shots |
  | ever-charging and breath spells | channelled: one result every Goety cooldown while held |
  | touch spells (Banish, Charge, Recall) | instant, on the entity under the crosshair |
  | block spells (Pulverize, Rotation, Tunnel) | instant, on the block under the crosshair (Ignite: entity first, else block) |

  While a spell is held, its per-tick Goety logic (sounds, breath, channel effects) runs as on the Dark Wand.
- **Vis cost.** The Goety soul cost is converted at `visPerSoul` (server config, default `0.1` vis per soul) and shown in Thaumaturge's HUD. Cooldowns come from the Goety spell.
- **Aspects.** The vis is paid in the primal aspect of the spell's school:

  | Goety school | Aspect |
  |---|---|
  | Necromancy, Void | Perditio |
  | Nether | Ignis |
  | Illager, other | Ordo |
  | Frost, Abyss | Aqua |
  | Geomancy, Wild | Terra |
  | Wind, Storm | Aer |

  The caster's caps (finger caps on a gauntlet) and vis discounts apply as usual. Creative-mode players cast for free.
- **Look.** A socketed Goety focus is shown like on Goety's Dark Wand: a translucent, purple-framed case with the focus slowly turning inside, at the wand tip; on a Caster's Gauntlet the case takes the place of the normal focus on the back of the hand, with the focus lying flat inside and turning in its own plane.
- **Special looks.** `assets/goety_focuses/focus_display.json` gives some foci their own look inside the case (Crafting Focus is a crafting table, Biting Focus snapping fangs). Resource packs can add entries: `{"type": "item", "item": "<any item or block>"}` or `{"type": "fangs", "texture": "<texture>"}`, with optional `scale` and `spin`.

## Thaumaturge foci in Goety wands

The bridge also works the other way: a Thaumaturge focus can be socketed into Goety's Dark Wand or a Goety staff.

- **Socketing.** Goety focus bags and packs, the Thaumaturge pouch seen from Goety's menu, and the wand's own focus slot all accept Thaumaturge foci. You pick them in Goety's focus menu as usual. Loose foci in the inventory are listed by Goety for Goety foci only.
- **Casting.** The spell is cast by Thaumaturge's own spell engine, with the same style (instant / charged / channelled), power, charge time and cooldown as on a Thaumaturge wand. Spell parts still need their Thaumaturge research.
- **Cost.** The vis cost is paid in soul energy instead, at the same `visPerSoul` rate (default 0.1 vis = 1 soul, at least 1 soul per cast).

## Requirements

- Minecraft 1.21.1, NeoForge 21.1.265+
- Thaumaturge 1.1.1+
- Goety 3.2.3+ (with Curios)

Optional:
- Caster's Gauntlet 1.3.0+

## Building

```bash
./gradlew build
```

The jar is written to `build/libs/`.

Goety is compiled against from the Modrinth Maven. Thaumaturge is not published to a Maven repository, so it is compiled against minimal API stubs in `src/stubs`. The stubs are not packaged into the jar.

### Running in dev

Put the jars of Thaumaturge, Goety and Curios into `libs/` (optionally also Caster's Gauntlet). Then run:

```bash
./gradlew runClient
```

## License

MIT
