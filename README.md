# Sable:Player Ragdoll - Unofficial

Sable:Player Ragdoll - Unofficial is a NeoForge mod that adds player and mob ragdolls powered by
Sable's physics system. It can ragdoll players, seat the real player onto the
simulated body, spawn playerless dummy ragdolls, and expose a small public API
for addon mods.

This project is still early and experimental. The goal is to keep the core mod
small while giving addon developers enough hooks to trigger ragdolls from their
own gameplay.

## Features

- Manual player ragdoll trigger through a client keybind.
- Physics-backed ragdoll body parts using Sable sublevels.
- Automatic player seating so the camera follows the ragdoll.
- Playerless dummy ragdolls with position, heading, skin profile, velocity, and
  despawn options.
- Per-limb spawn pose and joint stiffness/damping control through the public API.
- Playerless ragdoll equipment snapshots for vanilla equipment, Curios, and
  Accessories visual state.
- Simple API for addon mods to launch ragdolls or query active sessions.
- Ragdoll part interaction events for addon mods.
- Datapack item tag support for weapons that ragdoll players on hit, with an
  optional critical-hit-only variant.
- `/ragdoll` command to fling players into a ragdoll from a position or entity.
- Test commands for spawning dummies and giving a ragdoll test stick.

## Requirements

- Minecraft `1.21.1`
- NeoForge `21.1.219` or newer
- Sable `1.1.0` or newer
- Java `21`

## License

This project is licensed under the Apache License, Version 2.0. See [LICENSE](LICENSE)
for the full license text. Copyright and attribution details are in [NOTICE](NOTICE).
