# Changelog

## v1.0.1
- Burrowing now digs from Thaumaturge wands and gauntlets (Goety reset its mining progress every tick unless the held spell was seen as Burrowing)
- Crouch abilities of Goety foci work from Thaumaturge casters (e.g. Barricade summons totemic bombs while crouching)
- Held spells end properly on release (Goety's stopSpell) and pay vis at the cheaper `channelledVisPerSoul` rate (default 0.02 vis per soul)
- Goety beams (Burrowing laser, Water Jet, Prisma Beam) start at the Thaumaturge wand tip and on the casting hand
- No more Thaumaturge aspect cast sounds (explosions) on every pulse of a Goety spell
- Integration tests now post player ticks and include a client run with screenshots

## v1.0.0
- First release
