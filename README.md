# Thaumaturge: Goety Focuses

A NeoForge 1.21.1 addon that connects the focus systems of **Thaumaturge** and **Goety**:

- Goety foci work in Thaumaturge wands, staves, sceptres and **Caster's Gauntlets**, and cost **vis**.
- Thaumaturge foci work in Goety's **Dark Wand** and staves, and cost **soul energy**.
- Goety focus bags and packs and Thaumaturge's focus pouch work with either mod's casters.

## Goety foci in Thaumaturge casters

### Selecting a focus
Goety foci appear in Thaumaturge's focus radial menu. You pick and socket them exactly like Thaumaturge foci. They can come from the inventory, the Thaumaturge focus pouch, or a Goety focus bag or pack.

### Translation layer
A socketed Goety focus is interpreted as a Thaumaturge spell: `origin -> goety_focuses:<school>`. There is one hidden effect spell part per Goety school (`data/goety_focuses/thaumaturge/spell_part`). Thaumaturge's own casting runs the spell, so the HUD shows its vis cost. The effect part performs the Goety spell itself with Goety's spell stats, timed like Goety's Dark Wand:

| Goety spell | Thaumaturge style |
|---|---|
| no cast time | instant |
| has a cast time | charged: hold, it fires by itself when Goety's cast time is reached |
| charging spells (Feasting, Steam) | channelled: one shot every Goety cooldown, at most Goety's number of shots |
| ever-charging and breath spells | channelled: one result every Goety cooldown while held |
| touch spells (Banish, Charge, Recall) | instant, on the entity under the crosshair |
| block spells (Pulverize, Rotation, Tunnel) | instant, on the block under the crosshair (Ignite: entity first, else block) |

While a spell is held, its per-tick Goety logic (sounds, breath, channel effects) runs as on the Dark Wand, and releasing it ends the spell the same way. Crouch abilities work (crouching with Barricade summons totemic bombs), and Goety's beams (Burrowing laser, Water Jet, Prisma Beam) start at the tip of the Thaumaturge wand. Command, Order, Call and Recall foci keep part of their data on Goety's own wand and may not fully work from a Thaumaturge caster.

### Vis cost
The Goety soul cost is converted at `visPerSoul` (server config, default `0.1` vis per soul). Held spells (channelled: Burrowing, breath spells, beams) pay per pulse at the cheaper `channelledVisPerSoul` (default `0.02` vis per soul), since Goety charges them every tick. Cooldowns come from the Goety spell. The vis is paid in the primal aspect of the spell's school:

| Goety school | Aspect |
|---|---|
| Necromancy, Void | Perditio |
| Nether | Ignis |
| Illager, other | Ordo |
| Frost, Abyss | Aqua |
| Geomancy, Wild | Terra |
| Wind, Storm | Aer |

The caster's caps (finger caps on a gauntlet) and vis discounts apply as usual. Creative-mode players cast for free.

### Look
A socketed Goety focus is shown the way Goety's Dark Wand shows it: a translucent, purple-framed case with the focus inside.

- **Wand:** the case sits on the end of the caps, with the focus turning upright inside.
- **Caster's Gauntlet:** the case takes the place of the normal focus on the back of the hand. The focus lies flat inside and turns in its own plane.

Some foci have their own look inside the case, set in `assets/goety_focuses/focus_display.json`:
- Crafting Focus: a crafting table.
- Biting Focus: snapping fangs.

Resource packs can add entries:
- `{"type": "item", "item": "<any item or block>"}`
- `{"type": "fangs", "texture": "<texture>"}`

Both take optional `scale` and `spin`.

## Thaumaturge foci in Goety wands

- **Socketing.** The Dark Wand's focus slot, Goety focus bags and packs, and the Thaumaturge pouch as seen from Goety's menu all accept Thaumaturge foci. You pick them in Goety's focus menu as usual. Loose foci in the inventory are listed by Goety for Goety foci only.
- **Casting.** The spell is cast by Thaumaturge's own spell engine. Style (instant / charged / channelled), power, charge time and cooldown are the same as on a Thaumaturge wand. Spell parts still need their Thaumaturge research.
- **Cost.** The vis cost is paid in soul energy instead, at the same `visPerSoul` rate (0.1 vis = 1 soul, at least 1 soul per cast).

## Shared focus bags

- **Thaumaturge's radial menu** lists the foci of your Goety focus bag or pack next to those in your inventory and pouch.
  - Swapping puts the previous focus back into the bag.
  - Removing a Goety focus returns it to the Goety bag.
- **Goety's focus menu** shows your Goety bag followed by the contents of your Thaumaturge pouch. With no Goety bag, it uses the pouch alone.
- **Hidden slot 0.** Goety reserves slot 0 of its bags and packs. Its windows show slots 1 and up, so foci are only ever placed from slot 1.
- **Syncing.** After every swap the bag contents are synced to the client, as Goety does itself.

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

Put the jars of Thaumaturge, Goety, Curios and Lithostitched into `libs/` (optionally also Caster's Gauntlet). Then run:

```bash
./gradlew runClient
```

### Integration test

`src/itest` plays the focus-bag and cross-mod scenarios on a NeoForge test server with the real mods, then logs where every focus ends up:
- Focus Bag and Focus Pack;
- bags in the inventory and in Curios;
- swaps and removal from a Thaumaturge wand;
- swaps in Goety's menu;
- a Thaumaturge focus in the Dark Wand;
- casting from a Thaumaturge wand: Burrowing mines in creative and survival, Barricade summons totemic bombs while crouching.

A second job starts the client under a virtual display, checks that the beam mixins apply and takes screenshots of Burrowing held in first and third person (published to the `itest-screenshots` draft release).

Run it from the Actions tab: **Integration test**. It takes Thaumaturge, Goety and Curios from the repository's draft release assets.

## License

MIT
