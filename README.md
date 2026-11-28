# Thaumaturge: Goety Focuses

A NeoForge 1.21.1 addon that lets **Goety** magic foci be used in **Thaumaturge** wands, staves and sceptres, and in **Caster's Gauntlets**. Spells cast this way cost **vis** instead of soul energy.

## How it works

- **Selecting a focus.** Goety foci appear in Thaumaturge's focus radial menu and fit in the focus pouch. You pick and socket them exactly like Thaumaturge foci.
- **Casting.** With a Goety focus socketed, the caster behaves like Goety's Dark Wand: instant spells, charged spells, channelled spells, summons and cooldowns all run on Goety's own logic.
- **Vis cost.** Every soul-energy check and payment is converted to vis at `visPerSoul` (server config, default `0.1` vis per soul). The cost is paid from the primal aspects that match the spell's school:

  | Goety school | Aspects |
  |---|---|
  | Necromancy | Perditio, Terra |
  | Nether | Ignis |
  | Illager | Perditio, Ordo |
  | Frost | Aqua |
  | Geomancy | Terra |
  | Wind | Aer |
  | Storm | Aer, Ignis |
  | Abyss | Aqua, Perditio |
  | Wild | Terra, Aqua |
  | Void | Perditio, Ordo |
  | other | all six primals |

  The caster's caps (finger caps on a gauntlet) and vis discounts apply as usual. Creative-mode players cast for free.
- **Wand look.** The focus colour on the wand or gauntlet follows the spell's school.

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
