# Thaumaturge: Goety Focuses

A NeoForge 1.21.1 addon that lets **Goety** magic foci be used in **Thaumaturge** wands, staves and sceptres, and in **Caster's Gauntlets**. Spells cast this way cost **vis** instead of soul energy.

## How it works

- **Selecting a focus.** Goety foci appear in Thaumaturge's focus radial menu and fit in the focus pouch. You pick and socket them exactly like Thaumaturge foci.
- **Translation layer.** A socketed Goety focus is interpreted as a Thaumaturge spell: `origin -> goety_focuses:<school>`. There is one hidden effect spell part per Goety school (`data/goety_focuses/thaumaturge/spell_part`). Thaumaturge's own casting runs the spell, and the effect part performs the Goety spell itself with Goety's spell stats.
- **Cast style** follows the Goety spell:

  | Goety spell | Thaumaturge style |
  |---|---|
  | no cast time | instant |
  | has a cast time | charged (hold for the Goety cast time, then release) |
  | charging / breathing spells (volleys, breaths) | channelled (one Goety shot per Goety shot interval) |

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
- **Wand look.** A socketed Goety focus is shown at the wand tip like on Goety's Dark Wand: a translucent, purple-framed case with the focus itself slowly turning inside. On a Caster's Gauntlet the case replaces the pulsing focus on the back of the hand, and the focus floats and turns beside it.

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
